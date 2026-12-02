package com.hieuthunhat.hrm.repositories;

import com.hieuthunhat.hrm.models.Account;

/**
 * Repository interface for managing Account entities in the database.
 * AccountRepository
 */
public interface AccountRepository {
    int update(Account account);
    int remove(Long id);
    Account find(Long id);
    int create(Account account);
}
