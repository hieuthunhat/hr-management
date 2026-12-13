package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateDepartmentRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.mappers.DepartmentMapper;
import com.hieuthunhat.hrm.models.Department;
import com.hieuthunhat.hrm.repositories.DepartmentRepository;

@Service
public class DepartmentService {
  private final DepartmentRepository departmentRepository;
  private final DepartmentMapper departmentMapper;

  public DepartmentService(DepartmentRepository departmentRepository, DepartmentMapper departmentMapper) {
    this.departmentRepository = departmentRepository;
    this.departmentMapper = departmentMapper;
  }

  public List<Department> getAllDepartments() {
    return departmentRepository.findAll();
  }

  /**
   * Create a new department. Name and code (if given) must be unique.
   * @param request validated request body
   * @return the saved department
   */
  @Transactional
  public Department createDepartment(CreateDepartmentRequest request) {
    String name = request.name().trim();
    String code = request.code() == null || request.code().isBlank() ? null : request.code().trim();

    if (departmentRepository.existsByNameIgnoreCase(name)) {
      throw ApiException.conflict("Department name already exists: " + name);
    }
    if (code != null && departmentRepository.existsByCodeIgnoreCase(code)) {
      throw ApiException.conflict("Department code already exists: " + code);
    }

    Department department = departmentMapper.toEntity(request);
    department.setName(name);
    department.setCode(code);
    department.setCreated_at(new Date());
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
