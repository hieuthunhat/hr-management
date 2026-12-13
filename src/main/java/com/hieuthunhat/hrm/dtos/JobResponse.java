package com.hieuthunhat.hrm.dtos;

import java.util.Date;

/**
 * Response DTO for a job. Built by JobMapper.
 */
public record JobResponse(
    Long id,
    String name,
    Date createdAt,
    Date updatedAt
) {
}
