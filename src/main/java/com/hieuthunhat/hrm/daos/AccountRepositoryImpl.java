package com.hieuthunhat.hrm.daos;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.hieuthunhat.hrm.models.Account;
import com.hieuthunhat.hrm.repositories.AccountRepository;

/**
 * Implementation of the AccountRepository interface for managing Account
 * entities in the database.
 * AccountRepositoryImpl
 */
@Component
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountRowMapper accountRowMapper = new AccountRowMapper();
    private final JdbcTemplate jdbcTemplate;

    public AccountRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Update an existing account in the database.
     *
     * @param account
     * @return the number of rows affected
     */
    @Override
    public int update(Account account) {
        String sql = "UPDATE accounts SET username = ?, password = ?, role = ?, is_active = ?, is_locked = ?, email = ? WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql,
                account.getUsername(),
                account.getPassword(),
                account.getRole(),
                account.isActive(),
                account.isLocked(),
                account.getEmail(),
                account.getId());
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Account not found");
        }
        return rowsAffected;
    }

    /**
     * Remove an account from the database by its ID.
     *
     * @param id
     * @return
     */
    @Override
    public int remove(Long id) {
        String sql = "DELETE FROM accounts WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Account not found");
        }
        return rowsAffected;
    }

    /**
     * Find an account by its ID.
     *
     * @param id
     * @return
     */
    @Override
    public Account find(Long id) {
        String sql = "SELECT * FROM accounts WHERE id = ?";
        List<Account> accounts = jdbcTemplate.query(sql, accountRowMapper, id);
        if (accounts.isEmpty()) {
            throw new IllegalArgumentException("Account not found");
        }
        return accounts.get(0);
    }

    /**
     * Create a new account in the database.
     *
     * @param account
     * @return
     */
    @Override
    public int create(Account account) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * Get a paginated list of accounts from the database.
     *
     * @param page
     * @param size
     * @return
     */
    public List<Account> findByPaginate(int page, int size) {
        String sql = "SELECT * FROM accounts LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql, accountRowMapper, size, (page - 1) * size);
    }

    /**
     * Check if an account with the given username exists in the database.
     *
     * @param username
     * @return
     */
    public boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE username = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
        return count != null && count > 0;
    }

    /**
     * Check if an account with the given email exists in the database.
     *
     * @param email
     * @return
     */
    public boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    /**
     * Soft delete an account by setting the deleted_at timestamp.
     *
     * @param id
     * @return
     */
    public int softDelete(Long id) {
        String sql = "UPDATE accounts SET deleted_at = NOW() WHERE id = ?";
        int rowsAffected = jdbcTemplate.update(sql, id);
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Account not found");
        }
        return rowsAffected;
    }
}
