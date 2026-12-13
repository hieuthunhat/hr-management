package com.hieuthunhat.hrm.dtos;

import java.util.UUID;

public record AccountResponse(
  UUID id,
  UUID staffId,
  String username,
  String email
) {

}
