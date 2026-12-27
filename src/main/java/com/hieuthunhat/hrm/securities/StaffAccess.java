package com.hieuthunhat.hrm.securities;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.repositories.AccountRepository;

@Component
public class StaffAccess {
  private final AccountRepository accountRepository;

  public StaffAccess(AccountRepository accountRepository) {
    this.accountRepository = accountRepository;
  }

  public boolean isSelf(UUID staffId, Authentication authentication) {
    String username = authentication.getName();
    Account account = accountRepository.findByUsername(username).orElseThrow();
    return account.getStaff().getId().equals(staffId);
  }
}
