package com.hieuthunhat.hrm.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.hieuthunhat.hrm.dtos.AccountResponse;
import com.hieuthunhat.hrm.models.Account;

@Mapper(componentModel = "spring")
public interface AccountMapper {
  @Mapping(target = "staffId", source = "staff.id")
  AccountResponse toResponse(Account account);

  List<AccountResponse> toResponseList(List<Account> accounts);

}
