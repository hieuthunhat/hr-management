package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateAccountRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.models.Staff;
import com.hieuthunhat.hrm.repositories.AccountRepository;
import com.hieuthunhat.hrm.repositories.StaffRepository;

@Service
public class AccountService {
  private final AccountRepository accountRepository;
  private final StaffRepository staffRepository;

  /**
   * Constructor for AccountService.
   * @param accountRepository
   */
  public AccountService(AccountRepository accountRepository, StaffRepository staffRepository) {
    this.accountRepository = accountRepository;
    this.staffRepository = staffRepository;
  }

  /**
   * Create a new account linked to an existing staff member.
   * @param request validated request body
   * @return the saved account
   */
  @Transactional
  public Account createAccount(CreateAccountRequest request) {
    String username = request.username().trim();
    String email = request.email().trim();

    Staff staff = staffRepository.findById(request.staffId())
        .orElseThrow(() -> ApiException.notFound("Staff not found: " + request.staffId()));
    if (accountRepository.existsByStaff_Id(staff.getId())) {
      throw ApiException.conflict("Staff already has an account: " + staff.getId());
    }
    if (isUsernameExists(username)) {
      throw ApiException.conflict("Username already exists: " + username);
    }
    if (isEmailExists(email)) {
      throw ApiException.conflict("Email already exists: " + email);
    }

    Account account = new Account();
    account.setStaff(staff);
    account.setUsername(username);
    // TODO(security): hash the password (BCrypt) once Spring Security is enabled.
    // Stored as given for now.
    account.setPassword(request.password());
    account.setEmail(email);
    account.setActive(true);
    account.setLocked(false);
    account.setCreatedAt(new Date());
    return accountRepository.save(account);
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
