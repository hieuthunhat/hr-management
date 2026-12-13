package com.hieuthunhat.hrm.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hieuthunhat.hrm.models.Department;


@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{
  boolean existsByNameIgnoreCase(String name);

  boolean existsByCodeIgnoreCase(String code);

}
