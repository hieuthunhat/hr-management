package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.hieuthunhat.hrm.dtos.AccountResponse;
import com.hieuthunhat.hrm.dtos.UpdateAccountRequest;
import com.hieuthunhat.hrm.models.Account;

@Mapper(componentModel = "spring")
public interface AccountMapper {
  @Mapping(target = "staffId", source = "staff.id")
  AccountResponse toResponse(Account account);

  List<AccountResponse> toResponseList(List<Account> accounts);

  /**
   * Copy the non-null fields of the request onto an existing entity (partial update).
   * Null fields in the request leave the entity's value unchanged.
   */
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "staff", ignore = true)
  @Mapping(target = "password", ignore = true)
  @Mapping(target = "active", ignore = true)
  @Mapping(target = "locked", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  void updateEntity(UpdateAccountRequest request, @MappingTarget Account account);
}
