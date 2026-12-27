# HANDOFF — HRM: user tự học Spring Security theo level

## Goal
User đang **tự học và tự viết** Spring Security cho HRM ("hướng dẫn tôi implement security như người mới bắt đầu để hiểu bản chất và escalate lên được"). Claude **không viết code security hộ**, chỉ hướng dẫn, giải thích, review khi user bảo "check". Có thể dùng test tạm (probe) để kiểm chứng, chạy xong phải xoá. Roadmap gồm 7 level: (1) bật starter; (2) SecurityFilterChain + phân quyền URL + user trong RAM; (3) user từ DB + BCrypt; (4) @PreAuthorize, rule "chỉ của mình", JSON 401/403; (5) JWT qua header; (6) cookie HttpOnly + CSRF spa + CORS; (7) refresh token. Đích cuối: `docs/security-spec.md`.

## Current state
- Branch `feature/crud-update-endpoints`, HEAD `ff5669a add security spec`. Chưa push, chưa merge vào main.
- Uncommitted (là code của user): `pom.xml` (bật security + security-test; **jdbc-test bị comment nhầm**), `models/Account.java` (`@ManyToOne Role role` qua `role_id`), `repositories/AccountRepository.java` (`findByUsername`), `configs/SecurityConfig.java`, `securities/AccountUserDetailsService.java`.
- `./mvnw -q compile` pass (đã chạy session này).
- Probe với repo giả: login trả 200, role sai 403, sai pw / user không tồn tại / disabled / locked đều 401. Kết quả đúng.
- **Với DB thật thì mọi login đều 401.** Log user gửi cho thấy nguyên nhân gốc: `PSQLException: column r1_0.name does not exist`. `Role.java` map cột `name`, `created_at`, `updated_at`, nhưng bảng `roles` (theo `db/roles.sql`) có `role_name` và có thể không có created_at/updated_at.

## Done this session
- Revert bản security Claude viết trước đó. Backup nằm ở ref `refs/backup/security-impl`.
- Commit CRUD/update endpoints thành 5 commit (`e9d2385`..`ff5669a`) trên branch feature.
- Level 1 xong (user xác nhận). Level 2 xong phần chính (ma trận phân quyền đã kiểm bằng probe).
- Level 3: code đúng, lỗi còn lại là mapping `Role` không khớp DB.

## In progress
User tự sửa `src/main/java/com/hieuthunhat/hrm/models/Role.java` cho khớp DB. Đã gửi user câu SQL:
`SELECT column_name, data_type FROM information_schema.columns WHERE table_name='roles';`
Bước tiếp theo: user restart app và chạy `curl -i -u admin:123456 localhost:8080/api/accounts`, kỳ vọng 200. User gọi "check" thì review lại.

## Next steps
1. Xác nhận Level 3 trên DB thật: admin 200, an.nguyen 403, sai pw 401.
2. Phần còn lại Level 3: `PasswordEncoder.encode` ở TODO trong `AccountService.createAccount`; thêm `roleId` vào `CreateAccountRequest` + `RoleRepository.findById` (404). Thí nghiệm: encode 2 lần, so sánh.
3. Nợ từ Level 2: sửa `StaffControllerTest` (`@WithMockUser(roles="HR")`, `@Import(SecurityConfig.class)`); mở comment `spring-boot-starter-jdbc-test`; xoá đoạn `users()` đã comment và các import thừa trong SecurityConfig; gộp rule theo method thành rule không chỉ method (PATCH đang lọt qua). Sau đó user commit.
4. Level 4: `@EnableMethodSecurity`, `@PreAuthorize`, bean `staffAccess.isSelf`, AuthenticationEntryPoint/AccessDeniedHandler JSON.
5. Level 5–7 theo roadmap.

## Blockers / open questions
- Cấu trúc thật của bảng `roles` và `accounts` (các file `.sql` trong repo đã cũ: accounts.sql còn `role VARCHAR`, `id BIGSERIAL`). Chỉ user chạy được SQL (memory `sql-write-only`).
- Mật khẩu DB cũ vẫn nằm trong git history (`0419871`), cần đổi.

## Key paths & commands
- Spec: `docs/security-spec.md`. App chạy bằng nút Run trong VS Code, log ở terminal của VS Code. Shell của Claude không có `DB_PASSWORD`, nên không tự chạy app được.
- Verify: `./mvnw -q compile`; probe test tạm đặt ở `src/test/java/com/hieuthunhat/hrm/Tmp*ProbeTest.java` (`@WebMvcTest` + `@Import(SecurityConfig, AccountUserDetailsService)` + `@MockitoBean` services/mappers/repo), chạy xong `rm`.
- Kiểm tra app đang chạy có phải code cũ không: so `ps -o lstart= -p $(lsof -tiTCP:8080 -sTCP:LISTEN)` với mtime của file.
- Không có file tạm nào còn sót.
