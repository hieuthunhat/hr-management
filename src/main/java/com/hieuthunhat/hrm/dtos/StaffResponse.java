package com.hieuthunhat.hrm.dtos;

import java.util.Date;
import java.util.UUID;

/**
 * Response DTO for a staff member.
 * Flattens the lazy department/job relations into plain fields so the
 * entity (and its Hibernate proxies) is never serialized directly.
 * Built by StaffMapper.
 */
public record StaffResponse(
    UUID id,
    String code,
    String name,
    String gender,
    String avatar,
    String email,
    String phone,
    Date dob,
    String address,
    Long departmentId,
    String departmentName,
    Long jobId,
    String jobName,
    Date createdAt,
    Date updatedAt
) {
}
