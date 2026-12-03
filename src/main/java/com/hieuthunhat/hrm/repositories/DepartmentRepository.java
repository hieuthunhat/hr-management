package com.hieuthunhat.hrm.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hieuthunhat.hrm.enums.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>{

}
