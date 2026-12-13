package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.hieuthunhat.hrm.dtos.CreateStaffRequest;
import com.hieuthunhat.hrm.dtos.StaffResponse;
import com.hieuthunhat.hrm.models.Staff;

/**
 * Maps between Staff entity and its DTOs.
 * Implementation is generated at compile time (target/generated-sources).
 * unmappedTargetPolicy = ERROR: a new field that is not mapped fails the build.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StaffMapper {
  @Mapping(target = "departmentId", source = "department.id")
  @Mapping(target = "departmentName", source = "department.name")
  @Mapping(target = "jobId", source = "job.id")
  @Mapping(target = "jobName", source = "job.name")
  StaffResponse toResponse(Staff staff);

  List<StaffResponse> toResponseList(List<Staff> staffs);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "department", ignore = true)
  @Mapping(target = "job", ignore = true)
  Staff toEntity(CreateStaffRequest request);
}
