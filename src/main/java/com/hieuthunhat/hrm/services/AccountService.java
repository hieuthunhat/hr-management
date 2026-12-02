package com.hieuthunhat.hrm.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.daos.AccountRepositoryImpl;
import com.hieuthunhat.hrm.models.Account;

@Service
public class AccountService {
  private final AccountRepositoryImpl accountRepositoryImpl;

  /**
   * Constructor for AccountService.
   * @param accountRepositoryImpl
   */
  public AccountService(AccountRepositoryImpl accountRepositoryImpl) {
    this.accountRepositoryImpl = accountRepositoryImpl;
  }

  /**
   * Check if a username already exists in the database.
   * @param username
   * @return
   */
  private boolean isUsernameExists(String username) {
    return accountRepositoryImpl.isUsernameExists(username);
  }

  /**
   * Check if an email already exists in the database.
   * @param email
   * @return
   */
  private boolean isEmailExists(String email) {
    return accountRepositoryImpl.isEmailExists(email);
  }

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
   * Create a new account in the database.
   * @param account
   */
  public void createAccount(Account account) {
    if (isAccountExists(account.getUsername(), account.getEmail())) {
      throw new IllegalArgumentException("Account with the same username or email already exists");
    }
    int rowsAffected = accountRepositoryImpl.create(account);
    if (rowsAffected == 0) {
      throw new RuntimeException("Failed to create account");
    }
  }

  /**
   * Update an existing account in the database.
   * @param account
   */
  public void updateAccount(Account account) {
    int rowsAffected = accountRepositoryImpl.update(account);
    if (rowsAffected == 0) {
      throw new RuntimeException("Failed to update account");
    }
  }

  /**
   * Remove an account from the database by ID.
   * @param id
   */
  public void removeAccount(Long id) {
    int rowsAffected = accountRepositoryImpl.remove(id);
    if (rowsAffected == 0) {
      throw new RuntimeException("Failed to remove account");
    }
  }

  /**
   * Get an account by ID.
   * @param id
   * @return
   */
  public Account getAccountById(Long id) {
    return accountRepositoryImpl.find(id);
  }

  /**
   * Get a paginated list of accounts.
   * @param page
   * @param size
   * @return
   */
  public List<Account> getAccountsByPaginate(int page, int size) {
    return accountRepositoryImpl.findByPaginate(page, size);
  }

  /**
   * Soft delete an account by ID.
   * @param id
   * @return
   */
  public int softDeleteAccount(Long id) {
    int rowsAffected = accountRepositoryImpl.softDelete(id);
    return rowsAffected;
  }
}
