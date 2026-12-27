package com.hieuthunhat.hrm.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.dtos.AccountResponse;
import com.hieuthunhat.hrm.dtos.CreateAccountRequest;
import com.hieuthunhat.hrm.dtos.UpdateAccountRequest;
import com.hieuthunhat.hrm.mappers.AccountMapper;
import com.hieuthunhat.hrm.services.AccountService;

import jakarta.validation.Valid;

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
   *
   * @param accountService
   * @param accountMapper
   */
  public AccountController(AccountService accountService, AccountMapper accountMapper) {
    this.accountService = accountService;
    this.accountMapper = accountMapper;
  }

  /**
   * Get an account by its ID.
   *
   * @param id
   * @return the account (password is never returned)
   */
<<<<<<< Updated upstream
  @GetMapping ("{id}")
<<<<<<< HEAD
  public AccountResponse getAccount(@PathVariable UUID id) {
    return accountMapper.toResponse(accountService.getAccountById(id));
=======
  public Account getAccount(@PathVariable UUID id) {
    return accountService.getAccountById(id);
=======
  @GetMapping("{id}")
  public AccountResponse getAccount(@PathVariable UUID id) {
    return accountMapper.toResponse(accountService.getAccountById(id));
>>>>>>> Stashed changes
>>>>>>> e2f324d (wip)
  }

  /**
   * Create a new account for an existing staff member.
   *
   * @param request validated request body
   * @return the created account (password is never returned)
   */
  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public AccountResponse createAccount(@Valid @RequestBody CreateAccountRequest request) {
    return accountMapper.toResponse(accountService.createAccount(request));
  }

  /**
   * Partially update an account (username/email). Omitted fields are unchanged.
   *
   * @param id      account ID
   * @param request validated request body
   * @return the updated account (password is never returned)
   */
  @PutMapping("{id}")
  public AccountResponse updateAccount(@PathVariable UUID id, @Valid @RequestBody UpdateAccountRequest request) {
    return accountMapper.toResponse(accountService.updateAccount(id, request));
  }

  /**
   * Soft delete an account by its ID.
   *
   * @param id
   */
  @DeleteMapping("{id}")
  public void deleteAccount(@PathVariable UUID id) {
    accountService.softDeleteAccount(id);
  }

  /**
   * Get a paginated list of accounts.
   *
   * @param page
   * @param size
   * @return
   */
  @GetMapping("")
  public List<AccountResponse> getPaginatedAccounts(
<<<<<<< Updated upstream
    @RequestParam (defaultValue = "1") int page,
    @RequestParam (defaultValue = "25") int size
  ) {
<<<<<<< HEAD
=======
    System.out.println("AccountController.getPaginatedAccounts: page=" + page + ", size=" + size);
=======
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(defaultValue = "25") int size) {
>>>>>>> Stashed changes
>>>>>>> e2f324d (wip)
    return accountMapper.toResponseList(
        accountService.getAccountsByPaginate(page, size));
  }
}
