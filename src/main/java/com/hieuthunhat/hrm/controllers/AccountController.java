package com.hieuthunhat.hrm.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.daos.AccountRepositoryImpl;
import com.hieuthunhat.hrm.models.Account;

/**
 * REST controller for managing Account entities.
 * AccountController
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {
  private final AccountRepositoryImpl accountRepositoryImpl;

  /**
   * Constructor for AccountController.
   * @param accountRepositoryImpl
   */
  public AccountController(AccountRepositoryImpl accountRepositoryImpl) {
    this.accountRepositoryImpl = accountRepositoryImpl;
  }

  /**
   * Get an account by its ID.
   * @param id
   * @return
   */
  @GetMapping ("{id}")
  public Account getAccount(@PathVariable Long id) {
    return accountRepositoryImpl.find(id);
  }

  /**
   * Create a new account in the database.
   * @param account
   */
  @PostMapping ("")
  public void createAccount(Account account) {
    accountRepositoryImpl.create(account);
  }

  /**
   * Update an existing account by its ID.
   * @param id
   * @param account
   */
  @PutMapping ("{id}")
  public void updateAccount(@PathVariable Long id, Account account) {
    accountRepositoryImpl.update(account);
  }

  /**
   * Soft delete an account by its ID.
   * @param id
   */
  @DeleteMapping ("{id}")
  public void deleteAccount(@PathVariable Long id) {
    accountRepositoryImpl.softDelete(id);
  }

  /**
   * Get a paginated list of accounts.
   * @param page
   * @param size
   * @return
   */
  @GetMapping ("")
  public List<Account> getPaginatedAccounts(@RequestParam (defaultValue = "1") int page, @RequestParam (defaultValue = "25") int size) {
    return accountRepositoryImpl.findByPaginate(page, size);
  }
}
