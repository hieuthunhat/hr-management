package com.hieuthunhat.hrm.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.dtos.CreateDepartmentRequest;
import com.hieuthunhat.hrm.dtos.DepartmentResponse;
import com.hieuthunhat.hrm.dtos.UpdateDepartmentRequest;
import com.hieuthunhat.hrm.mappers.DepartmentMapper;
import com.hieuthunhat.hrm.models.Department;
import com.hieuthunhat.hrm.services.DepartmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
  private final DepartmentService departmentService;
  private final DepartmentMapper departmentMapper;

  public DepartmentController(DepartmentService departmentService, DepartmentMapper departmentMapper) {
    this.departmentService = departmentService;
    this.departmentMapper = departmentMapper;
  }


  @GetMapping("")
  public List<Department> getAllDepartments() {
    return departmentService.getAllDepartments();
  }

  /**
   * Create a new department.
   * @param request validated request body
   * @return the created department
   */
  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public DepartmentResponse createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
    return departmentMapper.toResponse(departmentService.createDepartment(request));
  }

  @GetMapping("{id}")
  public Department getDepartmentById(Long id) {
    return departmentService.getDepartmentById(id);
  }

  /**
   * Partially update a department. Omitted fields are unchanged.
   * @param id department ID
   * @param request validated request body
   * @return the updated department
   */
  @PutMapping("{id}")
  public DepartmentResponse updateDepartment(@PathVariable Long id,
                                             @Valid @RequestBody UpdateDepartmentRequest request) {
    return departmentMapper.toResponse(departmentService.updateDepartment(id, request));
  }

  @DeleteMapping("{id}")
  public void deleteDepartment(Long id) {
    departmentService.deleteDepartment(id);
  }
}
