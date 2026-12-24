package com.hieuthunhat.hrm.securities;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.repositories.AccountRepository;

@Service
public class AccountUserDetailsService implements UserDetailsService {
  private final AccountRepository accountRepository;

  public AccountUserDetailsService(AccountRepository accountRepository) {
    this.accountRepository = accountRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    Account account = accountRepository.findByUsername(username)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    return User
        .withUsername(account.getUsername())
        .password(account.getPassword())
        .roles(account.getRole().getName())
        .disabled(!account.isActive())
        .accountLocked(account.isLocked())
        .build();
  }

}
