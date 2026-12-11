package com.hieuthunhat.hrm.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hieuthunhat.hrm.models.Staff;

/**
 * Implementation of the StaffRepository interface.
 * StaffRepositoryImp
 */
public interface StaffRepository extends JpaRepository<Staff, UUID> {
  /**
   * Find staff members by page and size.
   * @param page
   * @param size
   * @return
   */
  @Query(value = "SELECT s FROM staff s WHERE s.is_active = true ORDER BY s.id ASC LIMIT :size OFFSET :page * :size", nativeQuery = false)
  List<Staff> findByPageAndSize( @Param("page") int page, @Param("size") int size);

  /**
   * Soft remove a staff member by ID.
   * @param id
   * @return the number of rows affected
   */
  @Query(value = "UPDATE staff s SET s.is_active = false WHERE s.id = :id", nativeQuery = true)
  int softRemove(@Param("id") Long id);

}
