package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.hieuthunhat.hrm.dtos.CreateJobRequest;
import com.hieuthunhat.hrm.dtos.JobResponse;
import com.hieuthunhat.hrm.dtos.UpdateJobRequest;
import com.hieuthunhat.hrm.models.Job;

/**
 * Maps between Job entity and its DTOs.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface JobMapper {
  @Mapping(target = "createdAt", source = "created_at")
  @Mapping(target = "updatedAt", source = "updated_at")
  JobResponse toResponse(Job job);

  List<JobResponse> toResponseList(List<Job> jobs);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "created_at", ignore = true)
  @Mapping(target = "updated_at", ignore = true)
  Job toEntity(CreateJobRequest request);

  /**
   * Copy the non-null fields of the request onto an existing entity (partial update).
   * Null fields in the request leave the entity's value unchanged.
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "created_at", ignore = true)
  @Mapping(target = "updated_at", ignore = true)
  void updateEntity(UpdateJobRequest request, @MappingTarget Job job);
}
