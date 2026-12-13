package com.hieuthunhat.hrm.dtos;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating a staff member.
 * Validated by @Valid in StaffController before reaching the service.
 */
public record CreateStaffRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must be at most 255 characters")
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    @Size(max = 255, message = "Email must be at most 255 characters")
    String email,

    @Pattern(regexp = "^0\\d{9}$", message = "Phone must be 10 digits and start with 0")
    String phone,

    @Pattern(regexp = "^(MALE|FEMALE|OTHER)$", message = "Gender must be MALE, FEMALE or OTHER")
    String gender,

    @Past(message = "Date of birth must be in the past")
    LocalDate dob,

    @Size(max = 255, message = "Address must be at most 255 characters")
    String address,

    @Size(max = 50, message = "Code must be at most 50 characters")
    String code,

    @Size(max = 500, message = "Avatar must be at most 500 characters")
    String avatar,

    @Positive(message = "Department ID must be positive")
    Long departmentId,

    @Positive(message = "Job ID must be positive")
    Long jobId
) {
}
