package com.hieuthunhat.hrm.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.dtos.AccountResponse;
import com.hieuthunhat.hrm.mappers.AccountMapper;
import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.services.AccountService;

/**
 * REST controller for managing Account entities.
 * AccountController
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {
  private final AccountService accountService;
  private final AccountMapper accountMapper;

  /**
   * Constructor for AccountController.
   * @param accountService
   * @param accountMapper
   */
  public AccountController(AccountService accountService, AccountMapper accountMapper) {
    this.accountService = accountService;
    this.accountMapper = accountMapper;
  }

  /**
   * Get an account by its ID.
   * @param id
   * @return
   */
  @GetMapping ("{id}")
  public Account getAccount(@PathVariable UUID id) {
    return accountService.getAccountById(id);
  }

  /**
   * Create a new account in the database.
   * @param account
   */
  @PostMapping ("")
  public void createAccount(Account account) {
    accountService.createAccount(account);
  }

  /**
   * Update an existing account by its ID.
   * @param id
   * @param account
   */
  @PutMapping ("{id}")
  public void updateAccount(@PathVariable UUID id, Account account) {
    accountService.updateAccount(account);
  }

  /**
   * Soft delete an account by its ID.
   * @param id
   */
  @DeleteMapping ("{id}")
  public void deleteAccount(@PathVariable UUID id) {
    accountService.softDeleteAccount(id);
  }

  /**
   * Get a paginated list of accounts.
   * @param page
   * @param size
   * @return
   */
  @GetMapping ("")
  public List<AccountResponse> getPaginatedAccounts(
    @RequestParam (defaultValue = "1") int page,
    @RequestParam (defaultValue = "25") int size
  ) {
    System.out.println("AccountController.getPaginatedAccounts: page=" + page + ", size=" + size);
    return accountMapper.toResponseList(
      accountService.getAccountsByPaginate(page, size)
    );
  }
}
