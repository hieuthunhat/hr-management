package com.hieuthunhat.hrm.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.models.Department;
import com.hieuthunhat.hrm.repositories.DepartmentRepository;

@Service
public class DepartmentService {
  private final DepartmentRepository departmentRepository;

  public DepartmentService(DepartmentRepository departmentRepository) {
    this.departmentRepository = departmentRepository;
  }

  public List<Department> getAllDepartments() {
    return departmentRepository.findAll();
  }

  public Department createDepartment(Department department) {
    return departmentRepository.save(department);
  }

  public Department getDepartmentById(Long id) {
    return departmentRepository.findById(id).orElse(null);
  }

  public void updateDepartment(Department department) {
    departmentRepository.save(department);
  }

  public void deleteDepartment(Long id) {
    departmentRepository.deleteById(id);
  }
}
