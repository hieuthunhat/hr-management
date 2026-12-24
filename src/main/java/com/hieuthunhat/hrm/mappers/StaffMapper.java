package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.hieuthunhat.hrm.dtos.CreateStaffRequest;
import com.hieuthunhat.hrm.dtos.StaffResponse;
import com.hieuthunhat.hrm.dtos.UpdateStaffRequest;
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

  /**
   * Copy the non-null fields of the request onto an existing entity (partial update).
   * Null fields in the request leave the entity's value unchanged.
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "department", ignore = true)
  @Mapping(target = "job", ignore = true)
  void updateEntity(UpdateStaffRequest request, @MappingTarget Staff staff);
}
