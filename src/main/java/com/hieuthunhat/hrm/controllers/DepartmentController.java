package com.hieuthunhat.hrm.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.models.Department;
import com.hieuthunhat.hrm.services.DepartmentService;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {
  private final DepartmentService departmentService;

  public DepartmentController(DepartmentService departmentService) {
    this.departmentService = departmentService;
  }


  @GetMapping("")
  public List<Department> getAllDepartments() {
    return departmentService.getAllDepartments();
  }

  @PostMapping("")
  public void createDepartment(Department department) {
    departmentService.createDepartment(department);
  }

  @GetMapping("{id}")
  public Department getDepartmentById(Long id) {
    return departmentService.getDepartmentById(id);
  }

  @PutMapping("{id}")
  public void updateDepartment(@PathVariable Long id, Department department) {
    department.setId(id);
    departmentService.updateDepartment(department);
  }

  @DeleteMapping("{id}")
  public void deleteDepartment(Long id) {
    departmentService.deleteDepartment(id);
  }
}
