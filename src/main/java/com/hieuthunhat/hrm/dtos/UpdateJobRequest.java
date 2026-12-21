package com.hieuthunhat.hrm.dtos;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request body for updating a job (partial update).
 * A field that is null/omitted keeps its current value.
 */
public record UpdateJobRequest(
    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    @Size(max = 255, message = "Name must be at most 255 characters")
    String name
) {
}
