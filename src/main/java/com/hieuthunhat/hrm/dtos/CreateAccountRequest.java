package com.hieuthunhat.hrm.dtos;

import jakarta.validation.Valid;

public record CreateAccountRequest(
  String username,
  String password,
  String email
) {

}
