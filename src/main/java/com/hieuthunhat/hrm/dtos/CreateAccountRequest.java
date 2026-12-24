package com.hieuthunhat.hrm.dtos;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for creating an account.
 * Validated by @Valid in AccountController before reaching the service.
 */
public record CreateAccountRequest(
        @NotNull(message = "Staff ID is required") UUID staffId,

        @NotBlank(message = "Username is required") @Size(min = 3, max = 50, message = "Username must be 3-50 characters") @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "Username may only contain letters, digits, '.' and '_'") String username,

        @NotBlank(message = "Password is required") @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password,

        @NotBlank(message = "Email is required") @Email(message = "Email is invalid") @Size(max = 255, message = "Email must be at most 255 characters") String email,

        @NotNull(message = "Role ID is required") Long roleId
    ) {
}
