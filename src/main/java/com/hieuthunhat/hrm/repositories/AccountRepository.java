package com.hieuthunhat.hrm.repositories;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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
    List<Account> findByIsActiveTrue(Pageable pageable);

    /**
     * Soft remove an account by ID.
     * @param id
     * @return the number of rows affected
     */
    @Modifying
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
    boolean existsByUsernameIgnoreCase(String username);

    /**
     * Check if an email exists in the database.
     * @param email
     * @return true if the email exists, false otherwise
     */
    boolean existsByEmailIgnoreCase(String email);

    /**
     * Check if a staff member already has an account.
     * @param staffId
     * @return true if an account is linked to this staff
     */
    boolean existsByStaff_Id(UUID staffId);

    /** Same as existsByUsernameIgnoreCase, but skips the account being updated. */
    boolean existsByUsernameIgnoreCaseAndIdNot(String username, UUID id);

    /** Same as existsByEmailIgnoreCase, but skips the account being updated. */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    Optional<Account> findByUsername(String username);
}
