package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateDepartmentRequest;
import com.hieuthunhat.hrm.dtos.UpdateDepartmentRequest;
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

  /**
   * Partially update a department. Name and code (if given) must stay unique.
   * Sending an empty code clears it.
   * @param id department ID
   * @param request validated request body (null fields = unchanged)
   * @return the saved department
   * @throws ApiException 404 if not found, 409 if name/code is taken
   */
  @Transactional
  public Department updateDepartment(Long id, UpdateDepartmentRequest request) {
    Department department = departmentRepository.findById(id)
        .orElseThrow(() -> ApiException.notFound("Department not found: " + id));

    String name = request.name() == null ? null : request.name().trim();
    if (name != null && departmentRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
      throw ApiException.conflict("Department name already exists: " + name);
    }

    // code: null = unchanged, "" = clear, otherwise trimmed value
    String code = request.code() == null || request.code().isBlank() ? null : request.code().trim();
    if (code != null && departmentRepository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
      throw ApiException.conflict("Department code already exists: " + code);
    }

    departmentMapper.updateEntity(request, department);
    if (name != null) {
      department.setName(name);
    }
    if (request.code() != null) {
      department.setCode(code);
    }
    department.setUpdated_at(new Date());
    return departmentRepository.save(department);
  }

  public void deleteDepartment(Long id) {
    departmentRepository.deleteById(id);
  }
}
