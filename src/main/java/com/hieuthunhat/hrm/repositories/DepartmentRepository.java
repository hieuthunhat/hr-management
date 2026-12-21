package com.hieuthunhat.hrm.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hieuthunhat.hrm.models.Department;


@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{
  boolean existsByNameIgnoreCase(String name);

  boolean existsByCodeIgnoreCase(String code);

  /** Uniqueness checks for update: skip the department being updated. */
  boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

  boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

}
