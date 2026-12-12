package com.hieuthunhat.hrm.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hieuthunhat.hrm.models.Account;

/**
 * Repository interface for managing Account entities in the database.
 * AccountRepository
 */
public interface AccountRepository extends JpaRepository<Account, UUID> {
    /**
     * Find accounts by page and size.
     * @param page
     * @param size
     * @return
     */
    @Query("""
        SELECT a
        FROM Account a
        WHERE a.isActive = true
        ORDER BY a.id ASC
    """)
    List<Account> findByPageAndSize(Pageable pageable);

    /**
     * Soft remove an account by ID.
     * @param id
     * @return the number of rows affected
     */
    @Query("""
        UPDATE Account a
        SET a.isActive = false
        WHERE a.id = :id
    """)
    int softRemove(@Param("id") UUID id);

    /**
     * Check if a username exists in the database.
     * @param username
     * @return true if the username exists, false otherwise
     */
    @Query("""
        SELECT COUNT(a) > 0
        FROM Account a
        WHERE a.username = :username
    """)
    boolean isUsernameExists(@Param("username") String username);

    /**
     * Check if an email exists in the database.
     * @param email
     * @return true if the email exists, false otherwise
     */
    @Query("""
        SELECT COUNT(a) > 0
        FROM Account a
        WHERE a.email = :email
    """)
    boolean isEmailExists(@Param("email") String email);
}
