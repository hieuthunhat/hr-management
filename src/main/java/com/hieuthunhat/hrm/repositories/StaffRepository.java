package com.hieuthunhat.hrm.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.hieuthunhat.hrm.models.Staff;

/**
 * Implementation of the StaffRepository interface.
 * StaffRepositoryImp
 */
public interface StaffRepository extends JpaRepository<Staff, UUID> {

  boolean existsByEmailIgnoreCase(String email);

  /** Uniqueness check for update: skip the staff member being updated. */
  boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);
}
