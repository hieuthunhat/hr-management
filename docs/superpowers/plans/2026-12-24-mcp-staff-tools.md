# MCP Server cho quản lý nhân viên — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Mở endpoint MCP `POST /mcp` trong app HRM để AI client (Claude Code, Claude Desktop, MCP Inspector) xem, tạo, sửa và xoá nhân viên qua 5 tool, dùng lại `StaffService` hiện có.

**Architecture:** Thêm Spring AI MCP Server (WebMVC, protocol `STREAMABLE`, SYNC) chạy chung app và cổng 8080 với REST API. Một lớp `mcp/StaffTools` (adapter mỏng, ngang hàng `StaffController`) gom tham số đơn giản thành `CreateStaffRequest`/`UpdateStaffRequest`, tự validate, gọi `StaffService`, rồi trả về `StaffResponse` qua `StaffMapper`. Bảo mật dùng lại `SecurityFilterChain` + HTTP Basic + `AccountUserDetailsService`, và phân quyền từng tool bằng `@PreAuthorize`.

**Tech Stack:** Spring Boot 4.1.1, Java 25, Spring AI 2.0.3 (`spring-ai-starter-mcp-server-webmvc`), Spring Security (HTTP Basic), MapStruct, JUnit 5 + Mockito + spring-security-test.

**Spec:** Không có file spec riêng. Plan dựa trên research ngày 2026-12-24 (tóm tắt ở mục *Bối cảnh*), và bảng quyền lấy theo `SecurityConfig` hiện tại cho `/api/employees`.

## Bối cảnh (kết quả research)

- Spring AI **2.1.x đòi Boot 4.2**. Spring AI **2.0.x** hỗ trợ Boot 4.0/4.1, nên dự án dùng **2.0.3**.
- Nếu không khai `spring.ai.mcp.server.protocol`, server WebMVC rơi về `SSE` (đã deprecated), nên phải ghi rõ `STREAMABLE`.
- Starter **không tự thêm xác thực**. Trong app này, `/mcp` rơi vào `anyRequest().authenticated()` nên đã bị đòi Basic auth.
- Không dùng `mcp-server-security-spring-boot`: nó tự tắt khi app có `SecurityFilterChain` riêng, mà app này có.
- mcp-security docs (0.1.15) hướng dẫn dùng `@EnableMethodSecurity` + `@PreAuthorize` trên method `@McpTool`, và đọc `SecurityContextHolder` trong tool.
- Tài liệu 2.0 chỉ có ví dụ tool với tham số đơn giản (`String`, số) có `@McpToolParam`. Vì vậy **không dùng record làm tham số tool**.

## Global Constraints

- Spring AI BOM: `org.springframework.ai:spring-ai-bom:2.0.3` (type `pom`, scope `import`).
- Starter: `org.springframework.ai:spring-ai-starter-mcp-server-webmvc` (version lấy từ BOM).
- `spring.ai.mcp.server.protocol=STREAMABLE`, `spring.ai.mcp.server.type=SYNC`, `spring.ai.mcp.server.name=hrm-mcp`.
- Endpoint: `POST /mcp` (mặc định, không đổi).
- Tên tool (snake_case, cố định): `list_staff`, `get_staff`, `create_staff`, `update_staff`, `delete_staff`.
- Quyền, khớp với REST `/api/employees`:
  - Tool đọc: `ADMIN`, `HR`, `MANAGER`.
  - Tool ghi/xoá: `ADMIN`, `HR`.
- Tool **chỉ trả DTO** (`StaffResponse`), không bao giờ trả entity.
- Phân trang: `page` bắt đầu từ 1 (mặc định 1), `size` mặc định 25, kẹp trong `[1, 100]`.
- Ngày (`dob`) nhận chuỗi `yyyy-MM-dd`.
- Không ghi secret vào file commit: mật khẩu DB lấy từ `${DB_PASSWORD}`, header Basic auth của client đặt ở cấu hình local của Claude Code.
- Branch đang có thay đổi bảo mật L3 chưa commit (`pom.xml`, `Account*`, `Role.java`, `SecurityConfig.java`…). Mỗi bước commit chỉ `git add` đúng file của task đó.
- **Task 4 (bảo mật) do người dùng tự viết.** Code trong task đó là hướng dẫn tham khảo.

## Review Focus

1. **Lazy load ngoài transaction:** `get_staff`/`list_staff` map `department.name`/`job.name` từ proxy LAZY. Gọi qua MCP thì không chắc có Open-Session-In-View, nên dễ gặp `LazyInitializationException`. Kỳ vọng là trả đủ `departmentName`. Cách chặn: `@Transactional(readOnly = true)` trên tool đọc. Kiểm bằng E2E ở Task 5, bước 3.
2. **AI gửi chuỗi rỗng cho field tuỳ chọn** (ví dụ `phone: ""`): kỳ vọng hiểu là "không gửi", không phải lỗi `@Pattern`. Có test `updateStaff_blankOptionalFields_becomeNull` (Task 3).
3. **`size` quá lớn, bằng 0 hoặc âm, `page` ≤ 0:** kỳ vọng không văng `IllegalArgumentException` của `PageRequest` và không tải cả bảng. Có test `listStaff_clampsSize` (Task 2).
4. **Role không đủ quyền gọi tool ghi** (MANAGER gọi `delete_staff`, EMPLOYEE gọi `list_staff`): kỳ vọng bị từ chối và service không bị gọi. Có test `StaffToolsSecurityTest` (Task 4) và E2E ở Task 5, bước 5.
5. **Định dạng đầu vào sai** (`id` không phải UUID, `dob` là `2000/01/01`): kỳ vọng nhận thông báo lỗi rõ ràng mà AI tự sửa được, không phải stacktrace. Có test `getStaff_invalidUuid_throws` và `createStaff_badDobFormat_throws` (Task 2, 3).

Giới hạn đã biết, chưa xử lý: exception không lường trước (ví dụ `DataIntegrityViolationException` khi hai request trùng email cùng lúc) có thể mang chi tiết SQL về client. Ghi nhận ở đây và để sau.

---

### Task 1: Thêm Spring AI MCP server và chạy được `initialize`

**Files:**
- Modify: `pom.xml` (thêm `<dependencyManagement>` và 1 dependency)
- Modify: `src/main/resources/application.properties`

**Interfaces:**
- Produces: endpoint `POST /mcp` (STREAMABLE, SYNC), annotation scanner bật, để Task 2 chỉ cần tạo bean có `@McpTool`.

- [ ] **Step 1: Thêm BOM và starter vào `pom.xml`**

```xml
<!-- after </properties> -->
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-bom</artifactId>
      <version>2.0.3</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>

<!-- inside <dependencies> -->
<dependency>
  <groupId>org.springframework.ai</groupId>
  <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
</dependency>
```

- [ ] **Step 2: Kiểm tra dependency được resolve đúng bản**

Run: `./mvnw -q dependency:tree -Dincludes=org.springframework.ai`
Expected: có `spring-ai-starter-mcp-server-webmvc:jar:2.0.3`, không lỗi resolve.

- [ ] **Step 3: Thêm cấu hình MCP vào `application.properties`**

```properties
spring.ai.mcp.server.name=hrm-mcp
spring.ai.mcp.server.version=0.0.1
spring.ai.mcp.server.type=SYNC
# Must be explicit: without it WebMVC falls back to deprecated SSE.
spring.ai.mcp.server.protocol=STREAMABLE
spring.ai.mcp.server.annotation-scanner.enabled=true
spring.ai.mcp.server.instructions=HRM staff tools. Staff ids are UUIDs; call list_staff first to find one.
```

Cùng lúc, đổi `spring.datasource.password=<giá trị thật>` thành `spring.datasource.password=${DB_PASSWORD}`, cho khớp với comment ngay phía trên.

- [ ] **Step 4: Compile**

Run: `./mvnw -q compile`
Expected: BUILD SUCCESS.

- [ ] **Step 5: Chạy app và gọi `initialize`**

Run (terminal 1): `DB_PASSWORD=... ./mvnw spring-boot:run`

Run (terminal 2, `<user>:<pass>` là một account ADMIN trong DB):
```bash
curl -i -u '<user>:<pass>' -X POST http://localhost:8080/mcp \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json, text/event-stream' \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"curl","version":"0"}}}'
```
Expected: HTTP 200, có header `Mcp-Session-Id`, body chứa `"serverInfo":{"name":"hrm-mcp"`.
Gọi lại không có `-u`: Expected HTTP 401.

- [ ] **Step 6: Commit**

```bash
git add pom.xml
git commit -m "add spring ai mcp server starter (streamable, sync)"
```
Lưu ý: `application.properties` **không nằm trong git** (đã kiểm ngày 2026-12-24), nên không cần add. Nếu `pom.xml` đang có thay đổi L3 chưa commit thì dùng `git add -p pom.xml` để chỉ add phần MCP.

---

### Task 2: Tool đọc — `list_staff`, `get_staff`

**Files:**
- Create: `src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java`
- Test: `src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsTest.java`

**Interfaces:**
- Consumes: `StaffService.getStaffByPaginate(int page, int size): List<Staff>` (page tính từ 1), `StaffService.getStaffById(UUID): Staff` (ném `ApiException.notFound`), `StaffMapper.toResponse/toResponseList`.
- Produces:
  - `public StaffTools(StaffService staffService, StaffMapper staffMapper, jakarta.validation.Validator validator)`
  - `public List<StaffResponse> listStaff(Integer page, Integer size)`
  - `public StaffResponse getStaff(String id)`
  - Helper `private static UUID parseId(String id)`: ném `IllegalArgumentException("Invalid staff id: " + id)`.
  - Hằng `static final int DEFAULT_PAGE_SIZE = 25`, `static final int MAX_PAGE_SIZE = 100`.

- [ ] **Step 1: Viết test (thất bại)**

```java
package com.hieuthunhat.hrm.mcp;

class StaffToolsTest {
  private StaffService staffService;
  private StaffTools tools;

  @BeforeEach
  void setUp() {
    staffService = mock(StaffService.class);
    StaffMapper mapper = Mappers.getMapper(StaffMapper.class); // generated StaffMapperImpl
    Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    tools = new StaffTools(staffService, mapper, validator);
  }

  @Test
  void listStaff_defaultsToPage1Size25() {
    when(staffService.getStaffByPaginate(1, 25)).thenReturn(List.of());
    assertThat(tools.listStaff(null, null)).isEmpty();
    verify(staffService).getStaffByPaginate(1, 25);
  }

  @Test
  void listStaff_clampsSize() {
    tools.listStaff(2, 500);
    verify(staffService).getStaffByPaginate(2, 100);
    tools.listStaff(0, 0);
    verify(staffService).getStaffByPaginate(0, 1); // service already maps page<=0 to first page
  }

  @Test
  void getStaff_returnsMappedResponseWithDepartment() {
    UUID id = UUID.randomUUID();
    Staff staff = new Staff();
    staff.setId(id);
    staff.setName("An");
    Department d = new Department();
    d.setId(3L);
    d.setName("IT");
    staff.setDepartment(d);
    when(staffService.getStaffById(id)).thenReturn(staff);

    StaffResponse r = tools.getStaff(id.toString());
    assertThat(r.id()).isEqualTo(id);
    assertThat(r.departmentName()).isEqualTo("IT");
  }

  @Test
  void getStaff_invalidUuid_throws() {
    assertThatThrownBy(() -> tools.getStaff("abc"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid staff id: abc");
    verifyNoInteractions(staffService);
  }

  @Test
  void getStaff_notFound_propagatesApiException() {
    UUID id = UUID.randomUUID();
    when(staffService.getStaffById(id)).thenThrow(ApiException.notFound("Staff not found: " + id));
    assertThatThrownBy(() -> tools.getStaff(id.toString()))
        .isInstanceOf(ApiException.class)
        .hasMessage("Staff not found: " + id);
  }
}
```
(Kiểm tra `Department` có setter `setId`/`setName` qua Lombok. Nếu tên khác thì sửa theo `models/Department.java`.)

- [ ] **Step 2: Chạy test, xác nhận FAIL**

Run: `./mvnw test -Dtest=StaffToolsTest`
Expected: lỗi compile `cannot find symbol: class StaffTools`.

- [ ] **Step 3: Viết `StaffTools` (phần đọc)**

```java
package com.hieuthunhat.hrm.mcp;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
// Spring AI 2.0 package; if the IDE can't find it, use auto-import (1.x used org.springaicommunity.mcp.annotation)
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

import com.hieuthunhat.hrm.dtos.StaffResponse;
import com.hieuthunhat.hrm.mappers.StaffMapper;
import com.hieuthunhat.hrm.services.StaffService;

import jakarta.validation.Validator;

/**
 * MCP tools for staff management. Thin adapter over StaffService, like StaffController
 * but for AI clients: plain parameters in, StaffResponse out (never the entity).
 * Tools are not called through @Valid, so request records are validated here by hand.
 */
@Component
public class StaffTools {
  static final int DEFAULT_PAGE_SIZE = 25;
  static final int MAX_PAGE_SIZE = 100;

  private final StaffService staffService;
  private final StaffMapper staffMapper;
  private final Validator validator;

  public StaffTools(StaffService staffService, StaffMapper staffMapper, Validator validator) { /* assign */ }

  /** Read in a transaction so lazy department/job can be mapped (no OSIV guarantee over MCP). */
  @Transactional(readOnly = true)
  @McpTool(name = "list_staff",
      description = "List staff members, paginated. Returns id, name, email, department and job.",
      annotations = @McpTool.McpAnnotations(readOnlyHint = true))
  public List<StaffResponse> listStaff(
      @McpToolParam(description = "Page number starting at 1. Default 1.", required = false) Integer page,
      @McpToolParam(description = "Page size 1-100. Default 25.", required = false) Integer size) {
    int p = page == null ? 1 : page;
    int s = size == null ? DEFAULT_PAGE_SIZE : Math.clamp(size, 1, MAX_PAGE_SIZE);
    return staffMapper.toResponseList(staffService.getStaffByPaginate(p, s));
  }

  @Transactional(readOnly = true)
  @McpTool(name = "get_staff", description = "Get one staff member by UUID.",
      annotations = @McpTool.McpAnnotations(readOnlyHint = true))
  public StaffResponse getStaff(
      @McpToolParam(description = "Staff UUID", required = true) String id) {
    return staffMapper.toResponse(staffService.getStaffById(parseId(id)));
  }

  private static UUID parseId(String id) {
    try {
      return UUID.fromString(id.trim());
    } catch (RuntimeException e) { // IllegalArgumentException or NullPointerException
      throw new IllegalArgumentException("Invalid staff id: " + id);
    }
  }
}
```
Nếu compile báo không có `McpTool.McpAnnotations` thì bỏ thuộc tính `annotations = …`. Đó chỉ là gợi ý cho client, không ảnh hưởng chức năng.

- [ ] **Step 4: Chạy test, xác nhận PASS**

Run: `./mvnw test -Dtest=StaffToolsTest`
Expected: 5 tests, 0 failures.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsTest.java
git commit -m "add mcp read tools list_staff and get_staff"
```

---

### Task 3: Tool ghi — `create_staff`, `update_staff`, `delete_staff`

**Files:**
- Modify: `src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java`
- Test: `src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsTest.java` (thêm test)

**Interfaces:**
- Consumes: `StaffService.createStaff(CreateStaffRequest): Staff`, `updateStaff(UUID, UpdateStaffRequest): Staff`, `deleteStaff(UUID): void`; record `CreateStaffRequest` và `UpdateStaffRequest` (10 field, cùng thứ tự `name, email, phone, gender, dob, address, code, avatar, departmentId, jobId`). Các helper `parseId` và `MAX_PAGE_SIZE` của Task 2.
- Produces:
  - `public StaffResponse createStaff(String name, String email, String phone, String gender, String dob, String address, String code, String avatar, Long departmentId, Long jobId)`
  - `public StaffResponse updateStaff(String id, String name, String email, String phone, String gender, String dob, String address, String code, String avatar, Long departmentId, Long jobId)`
  - `public String deleteStaff(String id)`: trả về `"Deleted staff " + uuid`.
  - Helper `private <T> T validated(T request)`: ném `IllegalArgumentException("Validation failed: " + "<field>: <message>; …")`, các lỗi được sắp xếp theo alphabet.
  - Helper `private static String blankToNull(String s)`
  - Helper `private static LocalDate parseDate(String s)`: null hoặc rỗng thì trả null; sai định dạng thì ném `IllegalArgumentException("Invalid date, expected yyyy-MM-dd: " + s)`.

- [ ] **Step 1: Thêm test (thất bại)**

```java
@Test
void createStaff_validInput_callsServiceWithRequest() {
  Staff saved = new Staff();
  saved.setId(UUID.randomUUID());
  saved.setEmail("an@hrm.vn");
  when(staffService.createStaff(any())).thenReturn(saved);

  StaffResponse r = tools.createStaff("An", "an@hrm.vn", "0912345678", "MALE",
      "1995-04-30", null, null, null, 3L, null);

  ArgumentCaptor<CreateStaffRequest> c = ArgumentCaptor.forClass(CreateStaffRequest.class);
  verify(staffService).createStaff(c.capture());
  assertThat(c.getValue().dob()).isEqualTo(LocalDate.of(1995, 4, 30));
  assertThat(c.getValue().departmentId()).isEqualTo(3L);
  assertThat(r.email()).isEqualTo("an@hrm.vn");
}

@Test
void createStaff_invalidEmailAndMissingName_throwsAndSkipsService() {
  assertThatThrownBy(() -> tools.createStaff("  ", "not-an-email", null, null,
      null, null, null, null, null, null))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Validation failed: email: Email is invalid; name: Name is required");
  verifyNoInteractions(staffService);
}

@Test
void createStaff_badDobFormat_throws() {
  assertThatThrownBy(() -> tools.createStaff("An", "an@hrm.vn", null, null,
      "2000/01/01", null, null, null, null, null))
      .hasMessage("Invalid date, expected yyyy-MM-dd: 2000/01/01");
}

@Test
void updateStaff_blankOptionalFields_becomeNull() {
  UUID id = UUID.randomUUID();
  when(staffService.updateStaff(eq(id), any())).thenReturn(new Staff());

  tools.updateStaff(id.toString(), null, null, "", " ", null, null, null, null, null, 5L);

  ArgumentCaptor<UpdateStaffRequest> c = ArgumentCaptor.forClass(UpdateStaffRequest.class);
  verify(staffService).updateStaff(eq(id), c.capture());
  assertThat(c.getValue().phone()).isNull();
  assertThat(c.getValue().gender()).isNull();
  assertThat(c.getValue().jobId()).isEqualTo(5L);
}

@Test
void updateStaff_invalidGender_throws() {
  assertThatThrownBy(() -> tools.updateStaff(UUID.randomUUID().toString(), null, null, null,
      "male", null, null, null, null, null, null))
      .hasMessage("Validation failed: gender: Gender must be MALE, FEMALE or OTHER");
  verifyNoInteractions(staffService);
}

@Test
void deleteStaff_callsServiceAndReturnsMessage() {
  UUID id = UUID.randomUUID();
  assertThat(tools.deleteStaff(id.toString())).isEqualTo("Deleted staff " + id);
  verify(staffService).deleteStaff(id);
}

@Test
void deleteStaff_withLinkedAccount_propagatesConflict() {
  UUID id = UUID.randomUUID();
  doThrow(ApiException.conflict("Staff still has an account; delete the account first: " + id))
      .when(staffService).deleteStaff(id);
  assertThatThrownBy(() -> tools.deleteStaff(id.toString())).isInstanceOf(ApiException.class);
}
```

- [ ] **Step 2: Chạy test, xác nhận FAIL**

Run: `./mvnw test -Dtest=StaffToolsTest`
Expected: lỗi compile `cannot find symbol: method createStaff(...)`.

- [ ] **Step 3: Thêm 3 tool và các helper vào `StaffTools`**

Quy tắc chung cho cả ba tool:
- Mọi tham số `String` đi qua `blankToNull` trước khi đưa vào record. Nhờ đó `name` rỗng bị `@NotBlank` bắt với thông báo "Name is required", còn field tuỳ chọn rỗng được hiểu là "không đổi".
- `dob` đi qua `parseDate`.
- Record đi qua `validated(...)` trước khi gọi service.
- Mô tả `@McpToolParam` cho `gender` ghi rõ `MALE|FEMALE|OTHER`, cho `phone` ghi "10 digits starting with 0", cho `dob` ghi `yyyy-MM-dd`.
- `required = true` chỉ cho `name` và `email` của `create_staff`, và `id` của `update_staff` và `delete_staff`.
- Không đặt `@Transactional` trên tool ghi, vì service đã có. `department` và `job` do service nạp bằng `findById` là entity thật, không phải proxy, nên map ngoài transaction vẫn an toàn.

```java
@McpTool(name = "delete_staff",
    description = "Permanently delete a staff member. Fails if an account is still linked to it.",
    annotations = @McpTool.McpAnnotations(destructiveHint = true))
public String deleteStaff(@McpToolParam(description = "Staff UUID", required = true) String id) {
  UUID uuid = parseId(id);
  staffService.deleteStaff(uuid);
  return "Deleted staff " + uuid;
}

private <T> T validated(T request) {
  Set<ConstraintViolation<T>> violations = validator.validate(request);
  if (!violations.isEmpty()) {
    String details = violations.stream()
        .map(v -> v.getPropertyPath() + ": " + v.getMessage())
        .sorted()
        .collect(Collectors.joining("; "));
    throw new IllegalArgumentException("Validation failed: " + details);
  }
  return request;
}
```
(`createStaff`, `updateStaff`, `blankToNull` và `parseDate` theo đúng chữ ký ở mục Interfaces. Thân hàm tự viết theo quy tắc trên.)

- [ ] **Step 4: Chạy test, xác nhận PASS**

Run: `./mvnw test -Dtest=StaffToolsTest`
Expected: 12 tests, 0 failures.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsTest.java
git commit -m "add mcp write tools create_staff, update_staff, delete_staff"
```

---

### Task 4: Phân quyền từng tool (người dùng tự viết; code bên dưới là hướng dẫn)

**Files:**
- Modify: `src/main/java/com/hieuthunhat/hrm/configs/SecurityConfig.java`
- Modify: `src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java` (thêm `@PreAuthorize`)
- Test: `src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsSecurityTest.java`

**Interfaces:**
- Consumes: 5 method public của `StaffTools` (Task 2 và 3). Role `ADMIN`, `HR`, `MANAGER`, `EMPLOYEE` lấy từ `AccountUserDetailsService`.
- Produces: tool đọc yêu cầu `hasAnyRole('ADMIN','HR','MANAGER')`, tool ghi yêu cầu `hasAnyRole('ADMIN','HR')`. `/mcp` yêu cầu ít nhất một trong ba role đọc.

- [ ] **Step 1: Viết test (thất bại)**

```java
@SpringJUnitConfig(StaffToolsSecurityTest.Config.class)
class StaffToolsSecurityTest {

  @Configuration
  @EnableMethodSecurity
  static class Config {
    @Bean StaffMapper staffMapper() { return Mappers.getMapper(StaffMapper.class); }
    @Bean Validator validator() { return Validation.buildDefaultValidatorFactory().getValidator(); }
    @Bean StaffTools staffTools(StaffService s, StaffMapper m, Validator v) { return new StaffTools(s, m, v); }
  }

  @MockitoBean StaffService staffService;
  @Autowired StaffTools tools;

  @Test @WithMockUser(roles = "MANAGER")
  void manager_canList() {
    tools.listStaff(null, null);
    verify(staffService).getStaffByPaginate(1, 25);
  }

  @Test @WithMockUser(roles = "MANAGER")
  void manager_cannotDelete() {
    assertThatThrownBy(() -> tools.deleteStaff(UUID.randomUUID().toString()))
        .isInstanceOf(AccessDeniedException.class);
    verifyNoInteractions(staffService);
  }

  @Test @WithMockUser(roles = "EMPLOYEE")
  void employee_cannotList() {
    assertThatThrownBy(() -> tools.listStaff(null, null)).isInstanceOf(AccessDeniedException.class);
  }

  @Test @WithMockUser(roles = "HR")
  void hr_canDelete() {
    UUID id = UUID.randomUUID();
    tools.deleteStaff(id.toString());
    verify(staffService).deleteStaff(id);
  }
}
```
(Config không bật `@EnableTransactionManagement`, nên `@Transactional` bị bỏ qua và không cần DB.)

- [ ] **Step 2: Chạy test, xác nhận FAIL**

Run: `./mvnw test -Dtest=StaffToolsSecurityTest`
Expected: `manager_cannotDelete` và `employee_cannotList` FAIL (chưa có `@PreAuthorize`).

- [ ] **Step 3: Thêm phân quyền**

- `SecurityConfig`:
  - Thêm `@EnableMethodSecurity` lên class.
  - Thêm rule `.requestMatchers("/mcp", "/mcp/**").hasAnyRole("ADMIN", "HR", "MANAGER")` **trước** `.anyRequest()`.
  - Giữ `csrf.disable()`. Nếu bật lại CSRF thì `POST /mcp` sẽ bị chặn.
- `StaffTools`:
  - `@PreAuthorize("hasAnyRole('ADMIN','HR','MANAGER')")` cho `listStaff` và `getStaff`.
  - `@PreAuthorize("hasAnyRole('ADMIN','HR')")` cho `createStaff`, `updateStaff` và `deleteStaff`.

- [ ] **Step 4: Chạy test, xác nhận PASS, kèm test Task 2–3**

Run: `./mvnw test -Dtest='StaffTools*Test'`
Expected: 16 tests, 0 failures.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/hieuthunhat/hrm/mcp/StaffTools.java src/test/java/com/hieuthunhat/hrm/mcp/StaffToolsSecurityTest.java
git add -p src/main/java/com/hieuthunhat/hrm/configs/SecurityConfig.java   # only the MCP hunks
git commit -m "restrict mcp staff tools by role"
```

---

### Task 5: Kết nối client và kiểm thử end-to-end

**Files:** không sửa code. Cấu hình client nằm ở máy local, không commit.

**Interfaces:**
- Consumes: endpoint `POST /mcp` và 5 tool ở trên.

- [ ] **Step 1: Thêm server vào Claude Code (scope local, không ghi secret vào repo)**

```bash
HRM_BASIC=$(printf '%s' '<user>:<pass>' | base64)
claude mcp add --transport http hrm http://localhost:8080/mcp \
  --header "Authorization: Basic $HRM_BASIC"
claude mcp list
```
Expected: `hrm: http://localhost:8080/mcp (HTTP) - ✓ Connected`.

- [ ] **Step 2: Mở MCP Inspector để kiểm từng tool**

Run: `npx @modelcontextprotocol/inspector`. Chọn transport *Streamable HTTP*, URL `http://localhost:8080/mcp`, thêm header `Authorization: Basic <base64>`.
Expected: *List Tools* trả đúng 5 tool: `list_staff`, `get_staff`, `create_staff`, `update_staff`, `delete_staff`.

- [ ] **Step 3: Lazy load (Review Focus 1)**

Gọi `get_staff` với id của một nhân viên **có** phòng ban.
Expected: kết quả có `departmentName` khác null, log không có `LazyInitializationException`.

- [ ] **Step 4: Lỗi nghiệp vụ trả về được cho AI**

- `create_staff` với `email = "abc"`. Expected: kết quả lỗi (`isError: true`), text chứa `Email is invalid`.
- `get_staff` với UUID ngẫu nhiên. Expected: lỗi chứa `Staff not found`.

- [ ] **Step 5: Phân quyền (Review Focus 4)**

Đổi header sang account role MANAGER rồi gọi `delete_staff`. Expected: lỗi chứa `Access Denied`, nhân viên vẫn còn.
Gọi không có header. Expected: HTTP 401, Inspector không kết nối được.

- [ ] **Step 6: Thử bằng ngôn ngữ tự nhiên trong Claude Code**

Prompt: "Liệt kê 5 nhân viên đầu tiên, rồi đổi số điện thoại của người thứ nhất thành 0912345678."
Expected: Claude gọi `list_staff`, sau đó `update_staff` (có hỏi xác nhận), và `get_staff` cho thấy số mới.

---

## Mở rộng sau (ngoài phạm vi)

- `search_staff(keyword, departmentId)`: cần thêm query method trong `StaffRepository`. Giúp AI tìm theo tên thay vì phải biết UUID.
- Tool cho department và job theo cùng pattern (`mcp/DepartmentTools`, `mcp/JobTools`).
- Bọc exception lạ thành thông báo chung để không lộ chi tiết SQL (giới hạn đã biết ở trên).
- API key hoặc OAuth2 bằng `org.springaicommunity:mcp-server-security:0.1.15` (bản thủ công) nếu cần client ngoài localhost. Khi đó cấu hình thêm Origin validation.
