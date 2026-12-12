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
  /**
   * Find staff members by page and size.
   *
   * @param page
   * @param size
   * @return
   */
  @Query("""
          SELECT s
          FROM Staff s
          ORDER BY s.id ASC
      """)
  List<Staff> findByPageAndSize(Pageable pageable);
}
