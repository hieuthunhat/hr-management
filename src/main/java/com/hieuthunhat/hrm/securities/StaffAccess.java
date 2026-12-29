package com.hieuthunhat.hrm.securities;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.hieuthunhat.hrm.repositories.AccountRepository;

@Component
public class StaffAccess {
  private final AccountRepository accountRepository;

  public StaffAccess(AccountRepository accountRepository) {
    this.accountRepository = accountRepository;
  }

  public boolean isSelf(UUID staffId, Authentication authentication) {
    String username = authentication.getName();
    return accountRepository.findByUsername(username)
                            .map(a -> a.getStaff().getId().equals(staffId))
                            .orElse(false);
  }
}
