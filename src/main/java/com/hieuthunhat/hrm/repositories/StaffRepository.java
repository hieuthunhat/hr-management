package com.hieuthunhat.hrm.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.hieuthunhat.hrm.models.Staff;

/**
 * Implementation of the StaffRepository interface.
 * StaffRepositoryImp
 */
public interface StaffRepository extends JpaRepository<Staff, UUID> {

  boolean existsByEmailIgnoreCase(String email);
}
