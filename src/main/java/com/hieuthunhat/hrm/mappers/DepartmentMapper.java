package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.hieuthunhat.hrm.dtos.CreateDepartmentRequest;
import com.hieuthunhat.hrm.dtos.DepartmentResponse;
import com.hieuthunhat.hrm.dtos.UpdateDepartmentRequest;
import com.hieuthunhat.hrm.models.Department;

/**
 * Maps between Department entity and its DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DepartmentMapper {
  @Mapping(target = "createdAt", source = "created_at")
  @Mapping(target = "updatedAt", source = "updated_at")
  DepartmentResponse toResponse(Department department);

  List<DepartmentResponse> toResponseList(List<Department> departments);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "created_at", ignore = true)
  @Mapping(target = "updated_at", ignore = true)
  Department toEntity(CreateDepartmentRequest request);

  /**
   * Copy the non-null fields of the request onto an existing entity (partial update).
   * Null fields in the request leave the entity's value unchanged.
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "created_at", ignore = true)
  @Mapping(target = "updated_at", ignore = true)
  void updateEntity(UpdateDepartmentRequest request, @MappingTarget Department department);
}
