package com.hieuthunhat.hrm.repositories;

import java.util.List;
import java.util.UUID;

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
    @Query(value = "SELECT a FROM account a WHERE a.is_active = true ORDER BY a.id ASC LIMIT :size OFFSET :page * :size", nativeQuery = false)
    List<Account> findByPageAndSize(@Param("page") int page, @Param("size") int size);

    /**
     * Soft remove an account by ID.
     * @param id
     * @return the number of rows affected
     */
    @Query(value = "UPDATE account a SET a.is_active = false WHERE a.id = :id", nativeQuery = true)
    int softRemove(@Param("id") UUID id);

    /**
     * Check if a username exists in the database.
     * @param username
     * @return true if the username exists, false otherwise
     */
    @Query(value = "SELECT COUNT(a) > 0 FROM account a WHERE a.username = :username", nativeQuery = false)
    boolean isUsernameExists(@Param("username") String username);

    /**
     * Check if an email exists in the database.
     * @param email
     * @return true if the email exists, false otherwise
     */
    @Query(value = "SELECT COUNT(a) > 0 FROM account a WHERE a.email = :email", nativeQuery = false)
    boolean isEmailExists(@Param("email") String email);
}
