package com.hieuthunhat.hrm.dtos;

import java.util.Date;

/**
 * Response DTO for a department. Built by DepartmentMapper.
 */
public record DepartmentResponse(
    Long id,
    String code,
    String name,
    Date createdAt,
    Date updatedAt
) {
}
