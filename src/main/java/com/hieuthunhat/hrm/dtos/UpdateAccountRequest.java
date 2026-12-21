package com.hieuthunhat.hrm.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for updating an account (partial update).
 * Every field is optional: a field that is null/omitted keeps its current value.
 * Password and the linked staff cannot be changed here.
 */
public record UpdateAccountRequest(
    @Size(min = 3, max = 50, message = "Username must be 3-50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username may only contain letters, digits, '.' and '_'")
    String username,

    @Pattern(regexp = ".*\\S.*", message = "Email must not be blank")
    @Email(message = "Email is invalid")
    @Size(max = 255, message = "Email must be at most 255 characters")
    String email
) {
}
