package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateAccountRequest;
import com.hieuthunhat.hrm.dtos.UpdateAccountRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.mappers.AccountMapper;
import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.models.Role;
import com.hieuthunhat.hrm.models.Staff;
import com.hieuthunhat.hrm.repositories.AccountRepository;
import com.hieuthunhat.hrm.repositories.RoleRepository;
import com.hieuthunhat.hrm.repositories.StaffRepository;

@Service
public class AccountService {
  private final AccountRepository accountRepository;
  private final StaffRepository staffRepository;
  private final AccountMapper accountMapper;
  private final RoleRepository roleRepository;
  private final PasswordEncoder passwordEncoder;

  /**
   * Constructor for AccountService.
   *
   * @param accountRepository
   * @param staffRepository
   * @param accountMapper
   */
  public AccountService(AccountRepository accountRepository,
      StaffRepository staffRepository,
      AccountMapper accountMapper,
      PasswordEncoder passwordEncoder,
      RoleRepository roleRepository) {
    this.accountRepository = accountRepository;
    this.staffRepository = staffRepository;
    this.accountMapper = accountMapper;
    this.passwordEncoder = passwordEncoder;
    this.roleRepository = roleRepository;
  }

  /**
   * Create a new account linked to an existing staff member.
   * 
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

    Role role = roleRepository.findById(request.roleId())
        .orElseThrow(() -> ApiException.notFound("Role not found: " + request.roleId()));

    Account account = new Account();
    account.setStaff(staff);
    account.setUsername(username);
    account.setPassword(passwordEncoder.encode(request.password()));
    account.setEmail(email);
    account.setActive(true);
    account.setLocked(false);
    account.setCreatedAt(new Date());
    account.setRole(role);
    return accountRepository.save(account);
  }

  /**
   * Partially update an account. Only username and email can change here;
   * password and the linked staff are not touched.
   *
   * @param id      account ID
   * @param request validated request body (null fields = unchanged)
   * @return the saved account
   * @throws ApiException 404 if the account does not exist, 409 if username/email
   *                      is taken
   */
  @Transactional
  public Account updateAccount(UUID id, UpdateAccountRequest request) {
    Account account = accountRepository.findById(id)
        .orElseThrow(() -> ApiException.notFound("Account not found: " + id));

    String username = request.username() == null ? null : request.username().trim();
    String email = request.email() == null ? null : request.email().trim();

    if (username != null && accountRepository.existsByUsernameIgnoreCaseAndIdNot(username, id)) {
      throw ApiException.conflict("Username already exists: " + username);
    }
    if (email != null && accountRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
      throw ApiException.conflict("Email already exists: " + email);
    }

    accountMapper.updateEntity(request, account);
    if (username != null) {
      account.setUsername(username);
    }
    if (email != null) {
      account.setEmail(email);
    }
    account.setUpdatedAt(new Date());
    return accountRepository.save(account);
  }

  /**
   * Remove an account from the database by ID.
   *
   * @param id
   */
  public void removeAccount(UUID id) {
    accountRepository.deleteById(id);
  }

  /**
   * Get an account by ID.
   *
   * @param id
   * @return the account
   * @throws ApiException 404 if it does not exist
   */
  public Account getAccountById(UUID id) {
    return accountRepository.findById(id)
        .orElseThrow(() -> ApiException.notFound("Account not found: " + id));
  }

  /**
   * Get a paginated list of accounts.
   *
   * @param page
   * @param size
   * @return
   */
  public List<Account> getAccountsByPaginate(int page, int size) {
    Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
    return accountRepository.findByIsActiveTrue(pageable);
  }

  /**
   * Soft delete an account by ID (is_active = false).
   *
   * @param id
   * @throws ApiException 404 if it does not exist
   */
  @Transactional
  public void softDeleteAccount(UUID id) {
    if (accountRepository.softRemove(id) == 0) {
      throw ApiException.notFound("Account not found: " + id);
    }
  }

  /**
   * _____________________________________________________________________________________
   */
  // Private helper methods
  /**
   * Check if a username already exists in the database.
   *
   * @param username
   * @return
   */
  private boolean isUsernameExists(String username) {
    return accountRepository.existsByUsernameIgnoreCase(username);
  }

  /**
   * Check if an email already exists in the database.
   *
   * @param email
   * @return
   */
  private boolean isEmailExists(String email) {
    return accountRepository.existsByEmailIgnoreCase(email);
  }
}
