package com.hieuthunhat.hrm.services;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.repositories.AccountRepository;

@Service
public class AccountService {
  private final AccountRepository accountRepository;

  /**
   * Constructor for AccountService.
   * @param accountRepository
   */
  public AccountService(AccountRepository accountRepository) {
    this.accountRepository = accountRepository  ;
  }

  /**
   * Create a new account in the database.
   * @param account
   */
  public void createAccount(Account account) {
    if (isAccountExists(account.getUsername(), account.getEmail())) {
      throw new IllegalArgumentException("Account with the same username or email already exists");
    }
    Account savedAccount = accountRepository.save(account);
    if (savedAccount == null) {
      throw new RuntimeException("Failed to create account");
    }
  }

  /**
   * Update an existing account in the database.
   * @param account
   */
  public void updateAccount(Account account) {
    Account savedAccount = accountRepository.save(account);
    if (savedAccount == null) {
      throw new RuntimeException("Failed to update account");
    }
  }

  /**
   * Remove an account from the database by ID.
   * @param id
   */
  public void removeAccount(UUID id) {
    accountRepository.deleteById(id);
  }

  /**
   * Get an account by ID.
   * @param id
   * @return
   */
  public Account getAccountById(UUID id) {
    return accountRepository.findById(id).orElse(null);
  }

  /**
   * Get a paginated list of accounts.
   * @param page
   * @param size
   * @return
   */
  public List<Account> getAccountsByPaginate(int page, int size) {
    Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
    return accountRepository.findByIsActiveTrue(pageable);
  }

  /**
   * Soft delete an account by ID.
   * @param id
   * @return
   * the number of rows affected
   */
  public int softDeleteAccount(UUID id) {
    return accountRepository.softRemove(id);
  }

  /** _____________________________________________________________________________________*/
  // Private helper methods
  /**
   * Check if an account with the same username or email already exists in the database.
   * @param username
   * @param email
   * @return
   */
  private boolean isAccountExists(String username, String email) {
    return isUsernameExists(username) || isEmailExists(email);
  }

    /**
   * Check if a username already exists in the database.
   * @param username
   * @return
   */
  private boolean isUsernameExists(String username) {
    return accountRepository.existsByUsernameIgnoreCase(username);
  }

  /**
   * Check if an email already exists in the database.
   * @param email
   * @return
   */
  private boolean isEmailExists(String email) {
    return accountRepository.existsByEmailIgnoreCase(email);
  }
}
