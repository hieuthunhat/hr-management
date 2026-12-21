# Spec & Checklist: Bảo mật HRM API (JWT + Cookie + Validation + Authorization)

> Stack: Spring Boot 4.1.1 / Spring Security 7, PostgreSQL, JPA.
> Cách dùng: làm theo thứ tự các Phase, tick `[x]` khi xong. Mỗi Phase có **Acceptance** — chỉ sang Phase sau khi pass hết.

---

## 1. Mục tiêu

- Xác thực bằng **JWT** (access token ngắn hạn) + **refresh token** (lưu DB, thu hồi được).
- Token gửi qua **cookie HttpOnly** (JS không đọc được → chống XSS đánh cắp token).
- Có **CSRF protection** (vì dùng cookie).
- **Validation** input bằng Bean Validation, lỗi trả JSON thống nhất.
- **Phân quyền** 2 lớp: theo URL + theo method (`@PreAuthorize`); có endpoint chỉ ADMIN.
- Không bao giờ trả `password` ra API, không hardcode secret.

### Ngoài phạm vi
- OAuth2 login (Google…), SSO/Keycloak, 2FA, rate limit nâng cao.

---

## 2. Kiến trúc luồng request

```
Request
  ├─ CorsFilter            → origin không hợp lệ: chặn
  ├─ CsrfFilter            → POST/PUT/DELETE thiếu X-XSRF-TOKEN: 403
  ├─ BearerTokenFilter     → đọc JWT từ cookie access_token → verify → SecurityContext   (401)
  ├─ AuthorizationFilter   → rule theo URL                                               (403)
  ▼
Controller
  ├─ @Valid DTO            → sai dữ liệu                                                  (400)
  ├─ @PreAuthorize         → rule nghiệp vụ                                               (403)
  ▼
Service → Repository
```

---

## 3. Spec chi tiết

### 3.1 Dependencies (pom.xml)

| Dependency | Lý do |
|---|---|
| `spring-boot-starter-oauth2-resource-server` | ký/verify JWT (Nimbus), `BearerTokenAuthenticationFilter` |
| `spring-boot-starter-validation` | `@Valid`, `@NotBlank`, `@Email`… (**pom hiện chưa có**) |

Đã có sẵn: `spring-boot-starter-security`, `spring-boot-starter-security-test`.

### 3.2 Cấu hình (application.properties)

```properties
app.jwt.secret=${JWT_SECRET}            # >= 32 byte, đọc từ env, KHÔNG commit
app.jwt.issuer=hrm
app.jwt.access-ttl=15m
app.jwt.refresh-ttl=7d
app.cookie.secure=true                  # false khi dev bằng http://localhost
app.cors.allowed-origins=http://localhost:3000
```

Đồng thời: chuyển password DB trong `DatabaseConnection` / `application.properties` sang biến môi trường.

### 3.3 Roles

Giá trị lưu trong `accounts.role`: `ADMIN`, `HR`, `MANAGER`, `EMPLOYEE`.

| Lưu trong DB | Authority trong Spring | Viết trong code |
|---|---|---|
| `ADMIN` | `ROLE_ADMIN` | `hasRole("ADMIN")` |

> Spring tự thêm prefix `ROLE_` khi dùng `hasRole`/`.roles(...)`. Lệch prefix = lỗi 403 phổ biến nhất.

### 3.4 Ma trận phân quyền

| Endpoint | Public | EMPLOYEE | MANAGER | HR | ADMIN |
|---|:-:|:-:|:-:|:-:|:-:|
| `POST /api/auth/login` | ✅ | | | | |
| `POST /api/auth/refresh` | ✅ (cần cookie refresh) | | | | |
| `POST /api/auth/logout` | | ✅ | ✅ | ✅ | ✅ |
| `GET /api/auth/me` | | ✅ | ✅ | ✅ | ✅ |
| `GET/POST/PUT/DELETE /api/accounts/**` | | ❌ | ❌ | ❌ | ✅ **(chỉ admin)** |
| `GET /api/employees` (list) | | ❌ | ✅ | ✅ | ✅ |
| `GET /api/employees/{id}` | | ✅ *chỉ của mình* | ✅ | ✅ | ✅ |
| `POST /api/employees` | | ❌ | ❌ | ✅ | ✅ |
| `PUT /api/employees/{id}` | | ❌ | ❌ | ✅ | ✅ |
| Mọi endpoint khác | | cần đăng nhập (`anyRequest().authenticated()`) | | | |

> Điều chỉnh ma trận theo nghiệp vụ thực tế, nhưng giữ nguyên nguyên tắc **deny by default**.

### 3.5 JWT access token

- Thuật toán: `HS256` (khóa đối xứng `app.jwt.secret`).
- TTL: 15 phút.
- Claims:

| Claim | Giá trị |
|---|---|
| `iss` | `hrm` |
| `sub` | username |
| `uid` | account id (UUID) |
| `sid` | staff id (UUID) — dùng cho rule "chỉ xem của mình" |
| `roles` | `["ADMIN"]` (không có prefix `ROLE_`) |
| `iat`, `exp` | thời điểm phát hành / hết hạn |

- `JwtAuthenticationConverter`: đọc claim `roles`, prefix `ROLE_` (mặc định Spring đọc `scope` với prefix `SCOPE_` → phải đổi).

### 3.6 Refresh token

- Là **chuỗi ngẫu nhiên** (32 byte `SecureRandom`, Base64URL) — không phải JWT.
- DB chỉ lưu **SHA-256 hash**, không lưu raw.
- TTL 7 ngày.
- **Rotation:** mỗi lần `/refresh` → revoke token cũ, cấp token mới.
- **Reuse detection (nên có):** nếu token đã revoked mà vẫn bị dùng → revoke toàn bộ token của account đó.
- Khi refresh: kiểm tra lại `account.isActive` và `account.isLocked`.

Bảng (bạn tự chạy SQL):

```sql
CREATE TABLE refresh_tokens (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id  UUID         NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    expires_at  TIMESTAMP    NOT NULL,
    revoked     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_refresh_tokens_account_id ON refresh_tokens(account_id);
```

> ⚠️ `db/accounts.sql` hiện tạo `accounts.id` là `BIGSERIAL`, nhưng entity `Account` dùng `UUID`. Phải thống nhất trước (đổi `accounts.id` sang UUID), nếu không FK trên sẽ lỗi.

### 3.7 Cookies

| Cookie | HttpOnly | Secure | SameSite | Path | Max-Age |
|---|:-:|:-:|:-:|---|---|
| `access_token` | ✅ | ✅ | Strict | `/` | 900 |
| `refresh_token` | ✅ | ✅ | Strict | `/api/auth` | 604800 |
| `XSRF-TOKEN` (Spring tạo) | ❌ (JS cần đọc) | ✅ | Strict | `/` | session |

- Tạo bằng `ResponseCookie.from(...)`, gắn vào header `Set-Cookie`.
- Logout: set lại cùng tên/path với `Max-Age=0`.
- `BearerTokenResolver` custom: đọc cookie `access_token`, fallback header `Authorization: Bearer` (cho Postman/mobile).

### 3.8 CSRF

- **Không tắt CSRF** (vì auth bằng cookie).
- `http.csrf(csrf -> csrf.spa())` → Spring set cookie `XSRF-TOKEN`; frontend gửi lại qua header `X-XSRF-TOKEN` cho POST/PUT/PATCH/DELETE.
- Frontend phải gọi 1 request GET (vd. `/api/auth/me` hoặc endpoint csrf) để nhận cookie `XSRF-TOKEN` trước khi login.

### 3.9 CORS

- `allowedOrigins` = `app.cors.allowed-origins` (không dùng `*`).
- `allowCredentials(true)` (bắt buộc để gửi cookie).
- `allowedHeaders`: `Content-Type`, `X-XSRF-TOKEN`, `Authorization`.
- `allowedMethods`: `GET, POST, PUT, PATCH, DELETE, OPTIONS`.

### 3.10 Auth API contract

**`POST /api/auth/login`**
```json
// request
{ "username": "admin", "password": "secret123" }
// 200 — Set-Cookie: access_token, refresh_token
{ "id": "uuid", "username": "admin", "email": "...", "role": "ADMIN" }
```
Lỗi: 400 (validation), 401 `BAD_CREDENTIALS`, 403 `ACCOUNT_DISABLED` / `ACCOUNT_LOCKED`.

**`POST /api/auth/refresh`** — không body, đọc cookie `refresh_token`.
200: set cặp cookie mới, body như login. 401 `INVALID_REFRESH_TOKEN` nếu thiếu/hết hạn/revoked.

**`POST /api/auth/logout`** — revoke refresh token hiện tại, xóa 2 cookie. 204.

**`GET /api/auth/me`** — 200 trả user hiện tại (lấy từ `Authentication` / JWT claims).

### 3.11 Validation (DTO)

Controller **nhận DTO, trả DTO** — không nhận/trả entity.

| DTO | Ràng buộc |
|---|---|
| `LoginRequest` | `username` `@NotBlank`; `password` `@NotBlank` |
| `CreateAccountRequest` | `username` `@NotBlank @Size(min=3,max=50) @Pattern("^[a-zA-Z0-9._]+$")`; `email` `@NotBlank @Email`; `password` `@NotBlank @Size(min=8,max=72)`; `role` `@NotNull` (enum hoặc `@Pattern` 4 giá trị); `staffId` `@NotNull` |
| `UpdateAccountRequest` | như trên nhưng các field optional, không cho đổi password ở đây |
| `CreateStaffRequest` / `UpdateStaffRequest` | theo field của `Staff` (`@NotBlank` tên, `@Email`, `@Past` ngày sinh…) |
| `AccountResponse` | `id, username, email, role, isActive, isLocked, createdAt` — **không có password** |

> BCrypt chỉ dùng 72 byte đầu → `max=72` cho password.

### 3.12 Format lỗi thống nhất

```json
{
  "timestamp": "2026-12-13T01:47:00Z",
  "status": 400,
  "error": "VALIDATION_FAILED",
  "message": "Request body is invalid",
  "path": "/api/accounts",
  "fields": { "email": "must be a well-formed email address" }
}
```

| Exception | Status | `error` | Xử lý ở |
|---|---|---|---|
| `MethodArgumentNotValidException` | 400 | `VALIDATION_FAILED` | `@RestControllerAdvice` |
| `HttpMessageNotReadableException` | 400 | `MALFORMED_JSON` | `@RestControllerAdvice` |
| `BadCredentialsException` | 401 | `BAD_CREDENTIALS` | `@RestControllerAdvice` (ném từ login) |
| `DisabledException` / `LockedException` | 403 | `ACCOUNT_DISABLED` / `ACCOUNT_LOCKED` | `@RestControllerAdvice` |
| Không có / sai / hết hạn JWT | 401 | `UNAUTHORIZED` | **`AuthenticationEntryPoint`** (tầng filter) |
| Thiếu quyền ở URL rule / CSRF sai | 403 | `FORBIDDEN` | **`AccessDeniedHandler`** (tầng filter) |
| `AccessDeniedException` từ `@PreAuthorize` | 403 | `FORBIDDEN` | `@RestControllerAdvice` |
| Không tìm thấy entity | 404 | `NOT_FOUND` | `@RestControllerAdvice` |
| Mọi lỗi khác | 500 | `INTERNAL_ERROR` | `@RestControllerAdvice` — log stack trace, **không trả ra client** |

> Lỗi 401/403 ở tầng filter xảy ra **trước** DispatcherServlet → `@RestControllerAdvice` không bắt được → bắt buộc có EntryPoint/AccessDeniedHandler riêng.

### 3.13 Cấu trúc package

```
com.hieuthunhat.hrm
├── security/
│   ├── SecurityConfig.java             filter chain, rules, CORS, CSRF, PasswordEncoder, AuthenticationManager, BearerTokenResolver
│   ├── JwtConfig.java                  SecretKey, JwtEncoder, JwtDecoder, JwtAuthenticationConverter
│   ├── AccountUserDetailsService.java
│   ├── TokenService.java               access JWT + refresh token (tạo, hash, rotate, revoke)
│   ├── CookieService.java
│   ├── JsonAuthEntryPoint.java         401
│   └── JsonAccessDeniedHandler.java    403
├── controllers/AuthController.java
├── models/RefreshToken.java
├── repositories/RefreshTokenRepository.java
├── dto/
│   ├── request/  LoginRequest, CreateAccountRequest, UpdateAccountRequest, CreateStaffRequest, UpdateStaffRequest
│   └── response/ AccountResponse, StaffResponse, ErrorResponse
└── exceptions/
    ├── GlobalExceptionHandler.java
    └── NotFoundException.java
```

---

## 4. Checklist triển khai

### Phase 0 — Chuẩn bị
- [ ] Thống nhất kiểu `accounts.id` (UUID) giữa entity và `db/accounts.sql`
- [ ] Thêm `spring-boot-starter-oauth2-resource-server` vào pom
- [ ] Thêm `spring-boot-starter-validation` vào pom
- [ ] Thêm các property `app.jwt.*`, `app.cookie.secure`, `app.cors.allowed-origins`
- [ ] Đưa password DB + `JWT_SECRET` vào biến môi trường, xóa hardcode trong `DatabaseConnection`
- [ ] Đảm bảo DB có ít nhất 1 account `ADMIN` với password BCrypt

**Acceptance:** `./mvnw compile` pass; app khởi động được.

### Phase 1 — Authentication cơ bản
- [ ] `AccountRepository.findByUsername(String)` → `Optional<Account>`
- [ ] `AccountUserDetailsService` map `Account` → `UserDetails` (`roles(role)`, `disabled(!isActive)`, `accountLocked(isLocked)`)
- [ ] Bean `PasswordEncoder` = `BCryptPasswordEncoder`
- [ ] Bean `AuthenticationManager` = `ProviderManager(DaoAuthenticationProvider)`
- [ ] `AccountService` create/update password: `passwordEncoder.encode(...)`
- [ ] `SecurityConfig` tạm: `httpBasic()` + `anyRequest().authenticated()` để test

**Acceptance:** Postman Basic Auth đúng user/pass → 200; sai → 401; account `isActive=false` → 401/403.

### Phase 2 — JWT
- [ ] `JwtConfig`: `SecretKey` (HmacSHA256), `NimbusJwtEncoder`, `NimbusJwtDecoder.withSecretKey(...)`
- [ ] `JwtAuthenticationConverter` đọc claim `roles`, prefix `ROLE_`
- [ ] `TokenService.generateAccessToken(Account)` với đủ claims mục 3.5
- [ ] `SecurityConfig`: bỏ `httpBasic`, thêm `.oauth2ResourceServer(o -> o.jwt(...))`, `SessionCreationPolicy.STATELESS`

**Acceptance:** gọi API với `Authorization: Bearer <token>` hợp lệ → 200; token sai chữ ký / hết hạn → 401. Decode token trên jwt.io thấy đúng claims.

### Phase 3 — Cookie + Login/Me
- [ ] `CookieService`: tạo/xóa `access_token`, `refresh_token` theo mục 3.7
- [ ] Bean `BearerTokenResolver` đọc cookie `access_token`, fallback header
- [ ] `AuthController.login`: authenticate → set cookie → trả `AccountResponse`
- [ ] `AuthController.me`
- [ ] `permitAll` cho `/api/auth/login`, `/api/auth/refresh`

**Acceptance:** login → response có 2 `Set-Cookie` HttpOnly; gọi `/api/auth/me` không cần header (chỉ cookie) → 200; body login **không** chứa token hay password.

### Phase 4 — Authorization
- [ ] `@EnableMethodSecurity` trên `SecurityConfig`
- [ ] URL rules theo ma trận 3.4 (`/api/accounts/**` → `hasRole("ADMIN")`)
- [ ] `anyRequest().authenticated()` ở cuối
- [ ] `@PreAuthorize` cho rule "EMPLOYEE chỉ xem hồ sơ của mình" (so `#id` với claim `sid`)
- [ ] `@PreAuthorize("hasRole('ADMIN')")` trên các method xóa/khóa account (phòng thủ lớp 2)

**Acceptance:** EMPLOYEE gọi `GET /api/accounts` → 403; ADMIN → 200; EMPLOYEE xem `/api/employees/{id-của-mình}` → 200, id người khác → 403; không login → 401.

### Phase 5 — DTO & Validation & Error handling
- [ ] Tạo request DTO với annotation theo mục 3.11
- [ ] Tạo response DTO, controller không trả entity nữa
- [ ] `@Valid @RequestBody` ở mọi POST/PUT
- [ ] `ErrorResponse` record theo mục 3.12
- [ ] `GlobalExceptionHandler` xử lý đủ bảng 3.12
- [ ] `JsonAuthEntryPoint` (401) + `JsonAccessDeniedHandler` (403), đăng ký trong `SecurityConfig` (`exceptionHandling` và `oauth2ResourceServer`)

**Acceptance:** body thiếu email → 400 có `fields.email`; JSON hỏng → 400 `MALFORMED_JSON`; không cookie → 401 JSON (không phải HTML/trống); 500 không lộ stack trace; không response nào chứa `password`.

### Phase 6 — CSRF + CORS
- [ ] `.csrf(csrf -> csrf.spa())`
- [ ] Bean `CorsConfigurationSource` theo mục 3.9, `.cors(withDefaults())`
- [ ] Kiểm tra login vẫn hoạt động khi gửi kèm `X-XSRF-TOKEN`

**Acceptance:** POST không có `X-XSRF-TOKEN` → 403; có header đúng → pass; request từ origin lạ bị trình duyệt chặn.

### Phase 7 — Refresh token & Logout
- [ ] Chạy SQL tạo bảng `refresh_tokens` (mục 3.6)
- [ ] Entity `RefreshToken` + `RefreshTokenRepository` (`findByTokenHash`, revoke all by account)
- [ ] `TokenService`: tạo raw token, hash SHA-256, lưu, verify, rotate
- [ ] `login` cấp refresh token
- [ ] `POST /api/auth/refresh` (rotation + kiểm tra `isActive`/`isLocked`)
- [ ] `POST /api/auth/logout` (revoke + xóa cookie)
- [ ] (Nên có) reuse detection
- [ ] (Nên có) khi ADMIN khóa account → revoke toàn bộ refresh token của account đó

**Acceptance:** sau 15 phút access hết hạn → `/refresh` → nhận cookie mới; dùng lại refresh token cũ → 401; logout → `/refresh` → 401; account bị khóa → `/refresh` → 403.

### Phase 8 — Test
- [ ] `@WebMvcTest`/`@SpringBootTest` + `MockMvc` với `spring-security-test`
- [ ] `@WithMockUser(roles="ADMIN")` → `/api/accounts` 200
- [ ] `@WithMockUser(roles="EMPLOYEE")` → `/api/accounts` 403
- [ ] Không auth → 401
- [ ] Dùng `.with(jwt().authorities(...))` để test rule theo claim `sid`
- [ ] Dùng `.with(csrf())` cho POST/PUT/DELETE
- [ ] Body không hợp lệ → 400 đúng format
- [ ] Test `TokenService`: token hết hạn, rotation, revoke

**Acceptance:** `./mvnw test` pass.

---

## 5. Lỗi hay gặp

| Triệu chứng | Nguyên nhân thường gặp |
|---|---|
| Luôn 403 dù là admin | lệch prefix `ROLE_` (DB lưu `ROLE_ADMIN` + dùng `.roles()` → `ROLE_ROLE_ADMIN`), hoặc converter vẫn đọc `scope` |
| POST luôn 403, GET bình thường | thiếu header `X-XSRF-TOKEN` |
| Cookie không được gửi | thiếu `allowCredentials(true)` / frontend thiếu `credentials: 'include'` / `Secure=true` trên http |
| 401 trả body rỗng/HTML | chưa cấu hình `AuthenticationEntryPoint` |
| Login trả 401 dù đúng pass | password trong DB không phải BCrypt hoặc thiếu prefix `$2a$` |
| Vòng lặp vô hạn khi serialize | trả entity có quan hệ 2 chiều (`Account` ↔ `Staff`) → dùng DTO |
| `@PreAuthorize` không có tác dụng | quên `@EnableMethodSecurity`, hoặc gọi method trong cùng class (self-invocation, bỏ qua proxy) |
