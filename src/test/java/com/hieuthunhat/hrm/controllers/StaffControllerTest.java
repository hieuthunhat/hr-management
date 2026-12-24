package com.hieuthunhat.hrm.controllers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import com.hieuthunhat.hrm.dtos.CreateStaffRequest;
import com.hieuthunhat.hrm.dtos.UpdateStaffRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.mappers.StaffMapperImpl;
import com.hieuthunhat.hrm.models.Department;
import com.hieuthunhat.hrm.models.Job;
import com.hieuthunhat.hrm.models.Staff;
import com.hieuthunhat.hrm.services.StaffService;


/**
 * Controller-layer tests for /api/employees.
 * Only the web layer is started: StaffService is mocked, no database needed.
 * The real StaffMapper is used so the JSON shape is tested too.
 * GlobalExceptionHandler is picked up automatically (@RestControllerAdvice).
 */
@WebMvcTest(StaffController.class)
@Import(StaffMapperImpl.class)
class StaffControllerTest {

  private static final String BASE_URL = "/api/employees";
  private static final UUID STAFF_ID = UUID.fromString("fe75e9c3-39b8-4a63-b45c-0459740d419e");

  @Autowired
  private MockMvcTester mvc;

  @MockitoBean
  private StaffService staffService;

  // ------------------------------------------------------------------
  // Fixtures
  // ------------------------------------------------------------------

  private static Staff sampleStaff() {
    Department it = new Department();
    it.setId(1L);
    it.setName("IT");

    Job swe = new Job();
    swe.setId(2L);
    swe.setName("Software Engineer");

    Staff staff = new Staff();
    staff.setId(STAFF_ID);
    staff.setName("Nguyen Van An");
    staff.setEmail("an.nguyen@company.com");
    staff.setPhone("0901234567");
    staff.setAddress("Cau Giay, Hanoi");
    staff.setCreatedAt(new Date());
    staff.setDepartment(it);
    staff.setJob(swe);
    return staff;
  }

  private MvcTestResult postJson(String body) {
    return mvc.post().uri(BASE_URL)
        .contentType(MediaType.APPLICATION_JSON)
        .content(body)
        .exchange();
  }

  private MvcTestResult putJson(UUID id, String body) {
    return mvc.put().uri(BASE_URL + "/{id}", id)
        .contentType(MediaType.APPLICATION_JSON)
        .content(body)
        .exchange();
  }

  // ------------------------------------------------------------------
  // GET
  // ------------------------------------------------------------------

  @Nested
  class GetStaff {

    @Test
    void list_returns200_withFlattenedDepartmentAndJob() {
      given(staffService.getStaffByPaginate(anyInt(), anyInt())).willReturn(List.of(sampleStaff()));

      MvcTestResult result = mvc.get().uri(BASE_URL).exchange();

      assertThat(result).hasStatusOk();
      assertThat(result).bodyJson().extractingPath("$.length()").isEqualTo(1);
      assertThat(result).bodyJson().extractingPath("$[0].name").isEqualTo("Nguyen Van An");
      assertThat(result).bodyJson().extractingPath("$[0].departmentId").isEqualTo(1);
      assertThat(result).bodyJson().extractingPath("$[0].departmentName").isEqualTo("IT");
      assertThat(result).bodyJson().extractingPath("$[0].jobName").isEqualTo("Software Engineer");
    }

    @Test
    void list_usesDefaultPaging_whenNoParams() {
      given(staffService.getStaffByPaginate(anyInt(), anyInt())).willReturn(List.of());

      assertThat(mvc.get().uri(BASE_URL).exchange()).hasStatusOk();

      verify(staffService).getStaffByPaginate(0, 25);
    }

    @Test
    void list_passesPagingParams() {
      given(staffService.getStaffByPaginate(anyInt(), anyInt())).willReturn(List.of());

      assertThat(mvc.get().uri(BASE_URL + "?page=2&size=5").exchange()).hasStatusOk();

      verify(staffService).getStaffByPaginate(2, 5);
    }

    @Test
    void byId_returns200() {
      given(staffService.getStaffById(STAFF_ID)).willReturn(sampleStaff());

      MvcTestResult result = mvc.get().uri(BASE_URL + "/{id}", STAFF_ID).exchange();

      assertThat(result).hasStatusOk();
      assertThat(result).bodyJson().extractingPath("$.id").isEqualTo(STAFF_ID.toString());
      assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("an.nguyen@company.com");
    }

    @Test
    void byId_staffWithoutDepartmentOrJob_returnsNullFields() {
      Staff staff = sampleStaff();
      staff.setDepartment(null);
      staff.setJob(null);
      given(staffService.getStaffById(STAFF_ID)).willReturn(staff);

      MvcTestResult result = mvc.get().uri(BASE_URL + "/{id}", STAFF_ID).exchange();

      assertThat(result).hasStatusOk();
      assertThat(result).bodyJson().extractingPath("$.departmentId").isNull();
      assertThat(result).bodyJson().extractingPath("$.jobName").isNull();
    }

    @Test
    void byId_invalidUuid_returns400() {
      assertThat(mvc.get().uri(BASE_URL + "/abc").exchange()).hasStatus(HttpStatus.BAD_REQUEST);

      verifyNoInteractions(staffService);
    }

    @Test
    void byId_notFound_returns404() {
      given(staffService.getStaffById(any())).willThrow(ApiException.notFound("Staff not found"));

      assertThat(mvc.get().uri(BASE_URL + "/{id}", UUID.randomUUID()).exchange())
          .hasStatus(HttpStatus.NOT_FOUND);
    }
  }

  // ------------------------------------------------------------------
  // POST
  // ------------------------------------------------------------------

  @Nested
  class CreateStaff {

    @Test
    void validBody_returns201_andPassesRequestToService() {
      given(staffService.createStaff(any())).willReturn(sampleStaff());

      MvcTestResult result = postJson("""
          {
            "name": "Nguyen Van An",
            "email": "an.nguyen@company.com",
            "phone": "0901234567",
            "gender": "MALE",
            "dob": "1995-03-12",
            "departmentId": 1,
            "jobId": 2
          }
          """);

      assertThat(result).hasStatus(HttpStatus.CREATED);
      assertThat(result).bodyJson().extractingPath("$.id").isEqualTo(STAFF_ID.toString());
      assertThat(result).bodyJson().extractingPath("$.departmentName").isEqualTo("IT");

      ArgumentCaptor<CreateStaffRequest> captor = ArgumentCaptor.forClass(CreateStaffRequest.class);
      verify(staffService).createStaff(captor.capture());
      assertThat(captor.getValue().email()).isEqualTo("an.nguyen@company.com");
      assertThat(captor.getValue().dob()).hasToString("1995-03-12");
      assertThat(captor.getValue().departmentId()).isEqualTo(1L);
    }

    @Test
    void onlyRequiredFields_returns201() {
      given(staffService.createStaff(any())).willReturn(sampleStaff());

      assertThat(postJson("""
          { "name": "Minimal User", "email": "minimal@company.com" }
          """)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void emptyBody_returns400_withRequiredErrors() {
      MvcTestResult result = postJson("{}");

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Validation failed");
      assertThat(result).bodyJson().extractingPath("$.errors.name").isEqualTo("Name is required");
      assertThat(result).bodyJson().extractingPath("$.errors.email").isEqualTo("Email is required");
      verifyNoInteractions(staffService);
    }

    @Test
    void invalidFields_returns400_withOneErrorPerField() {
      MvcTestResult result = postJson("""
          {
            "name": "Bad Input",
            "email": "not-an-email",
            "phone": "123",
            "gender": "UNKNOWN",
            "dob": "2999-01-01",
            "departmentId": -1,
            "jobId": 0
          }
          """);

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.errors.email").isEqualTo("Email is invalid");
      assertThat(result).bodyJson().extractingPath("$.errors.phone")
          .isEqualTo("Phone must be 10 digits and start with 0");
      assertThat(result).bodyJson().extractingPath("$.errors.gender")
          .isEqualTo("Gender must be MALE, FEMALE or OTHER");
      assertThat(result).bodyJson().extractingPath("$.errors.dob")
          .isEqualTo("Date of birth must be in the past");
      assertThat(result).bodyJson().extractingPath("$.errors.departmentId")
          .isEqualTo("Department ID must be positive");
      assertThat(result).bodyJson().extractingPath("$.errors.jobId")
          .isEqualTo("Job ID must be positive");
      verifyNoInteractions(staffService);
    }

    @Test
    void nameTooLong_returns400() {
      String longName = "a".repeat(256);

      MvcTestResult result = postJson("""
          { "name": "%s", "email": "long@company.com" }
          """.formatted(longName));

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.errors.name")
          .isEqualTo("Name must be at most 255 characters");
    }

    @Test
    void wrongDobFormat_returns400_malformedBody() {
      MvcTestResult result = postJson("""
          { "name": "Bad Dob", "email": "dob@company.com", "dob": "20/05/1999" }
          """);

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Malformed request body");
      verifyNoInteractions(staffService);
    }

    @Test
    void brokenJson_returns400_malformedBody() {
      MvcTestResult result = postJson("{ \"name\": \"Broken\",");

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Malformed request body");
    }

    @Test
    void duplicateEmail_returns409() {
      given(staffService.createStaff(any()))
          .willThrow(ApiException.conflict("Email already exists: an.nguyen@company.com"));

      MvcTestResult result = postJson("""
          { "name": "Duplicate", "email": "an.nguyen@company.com" }
          """);

      assertThat(result).hasStatus(HttpStatus.CONFLICT);
      assertThat(result).bodyJson().extractingPath("$.detail")
          .isEqualTo("Email already exists: an.nguyen@company.com");
    }

    @Test
    void departmentNotFound_returns404() {
      given(staffService.createStaff(any()))
          .willThrow(ApiException.notFound("Department not found: 9999"));

      MvcTestResult result = postJson("""
          { "name": "Bad Dept", "email": "dept@company.com", "departmentId": 9999 }
          """);

      assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
      assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Department not found: 9999");
    }
  }

  // ------------------------------------------------------------------
  // PUT (partial update)
  // ------------------------------------------------------------------

  @Nested
  class UpdateStaff {

    @Test
    void partialBody_returns200_andPassesIdAndRequestToService() {
      Staff updated = sampleStaff();
      updated.setPhone("0999999999");
      given(staffService.updateStaff(eq(STAFF_ID), any())).willReturn(updated);

      MvcTestResult result = putJson(STAFF_ID, """
          { "phone": "0999999999" }
          """);

      assertThat(result).hasStatusOk();
      assertThat(result).bodyJson().extractingPath("$.phone").isEqualTo("0999999999");
      assertThat(result).bodyJson().extractingPath("$.departmentName").isEqualTo("IT");

      ArgumentCaptor<UpdateStaffRequest> captor = ArgumentCaptor.forClass(UpdateStaffRequest.class);
      verify(staffService).updateStaff(eq(STAFF_ID), captor.capture());
      assertThat(captor.getValue().phone()).isEqualTo("0999999999");
      assertThat(captor.getValue().name()).isNull();
      assertThat(captor.getValue().email()).isNull();
    }

    @Test
    void emptyBody_returns200_nothingRequired() {
      given(staffService.updateStaff(eq(STAFF_ID), any())).willReturn(sampleStaff());

      assertThat(putJson(STAFF_ID, "{}")).hasStatusOk();
    }

    @Test
    void invalidFields_returns400_withOneErrorPerField() {
      MvcTestResult result = putJson(STAFF_ID, """
          {
            "name": "   ",
            "email": "not-an-email",
            "phone": "123",
            "gender": "UNKNOWN",
            "dob": "2999-01-01",
            "departmentId": 0
          }
          """);

      assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
      assertThat(result).bodyJson().extractingPath("$.errors.name").isEqualTo("Name must not be blank");
      assertThat(result).bodyJson().extractingPath("$.errors.email").isEqualTo("Email is invalid");
      assertThat(result).bodyJson().extractingPath("$.errors.phone")
          .isEqualTo("Phone must be 10 digits and start with 0");
      assertThat(result).bodyJson().extractingPath("$.errors.gender")
          .isEqualTo("Gender must be MALE, FEMALE or OTHER");
      assertThat(result).bodyJson().extractingPath("$.errors.dob")
          .isEqualTo("Date of birth must be in the past");
      assertThat(result).bodyJson().extractingPath("$.errors.departmentId")
          .isEqualTo("Department ID must be positive");
      verifyNoInteractions(staffService);
    }

    @Test
    void invalidUuid_returns400() {
      assertThat(mvc.put().uri(BASE_URL + "/abc")
          .contentType(MediaType.APPLICATION_JSON).content("{}").exchange())
          .hasStatus(HttpStatus.BAD_REQUEST);

      verifyNoInteractions(staffService);
    }

    @Test
    void staffNotFound_returns404() {
      given(staffService.updateStaff(any(), any()))
          .willThrow(ApiException.notFound("Staff not found: " + STAFF_ID));

      MvcTestResult result = putJson(STAFF_ID, """
          { "name": "Ghost" }
          """);

      assertThat(result).hasStatus(HttpStatus.NOT_FOUND);
      assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Staff not found: " + STAFF_ID);
    }

    @Test
    void duplicateEmail_returns409() {
      given(staffService.updateStaff(any(), any()))
          .willThrow(ApiException.conflict("Email already exists: taken@company.com"));

      MvcTestResult result = putJson(STAFF_ID, """
          { "email": "taken@company.com" }
          """);

      assertThat(result).hasStatus(HttpStatus.CONFLICT);
      assertThat(result).bodyJson().extractingPath("$.detail")
          .isEqualTo("Email already exists: taken@company.com");
    }
  }
}
