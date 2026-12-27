package com.hieuthunhat.hrm.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.dtos.CreateStaffRequest;
import com.hieuthunhat.hrm.dtos.StaffResponse;
import com.hieuthunhat.hrm.dtos.UpdateStaffRequest;
import com.hieuthunhat.hrm.mappers.StaffMapper;
import com.hieuthunhat.hrm.services.StaffService;

import jakarta.validation.Valid;

/**
 * Controller for managing staff members.
 * StaffController
 */
@RestController
@RequestMapping("/api/employees")
public class StaffController {
  private final StaffService staffService;
  private final StaffMapper staffMapper;

  public StaffController(StaffService staffService, StaffMapper staffMapper) {
    this.staffService = staffService;
    this.staffMapper = staffMapper;
  }

  /**
   * Get a staff member by ID.
   *
   * @param id
   * @return StaffResponse
   */
  @GetMapping("{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER') or @staffAccess.isSelf(#id, authentication)")
  public StaffResponse getStaffById(@PathVariable UUID id) {
    if (id == null || id.equals(UUID.randomUUID())) {
      throw new IllegalArgumentException("Invalid staff ID: " + id);
    }
    return staffMapper.toResponse(staffService.getStaffById(id));
  }

  /**
   * Get a paginated list of staff members.
   *
   * @param page
   * @param size
   * @return List<StaffResponse>
   */
  @GetMapping("")
  public List<StaffResponse> getStaffByPaginate(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "25") int size) {
    return staffMapper.toResponseList(staffService.getStaffByPaginate(page, size));
  }

  /**
   * Create a new staff member.
   * The body is validated by @Valid; errors are returned by
   * GlobalExceptionHandler.
   *
   * @param request
   * @return the created staff member
   */
  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
  public StaffResponse createStaff(@Valid @RequestBody CreateStaffRequest request) {
    return staffMapper.toResponse(staffService.createStaff(request));
  }

<<<<<<< HEAD
  /**
   * Partially update a staff member. Omitted fields are unchanged.
   * The body is validated by @Valid; errors are returned by GlobalExceptionHandler.
   * @param id staff ID
   * @param request validated request body
   * @return the updated staff member
   */
=======
<<<<<<< Updated upstream
=======
  /**
   * Partially update a staff member. Omitted fields are unchanged.
   * The body is validated by @Valid; errors are returned by
   * GlobalExceptionHandler.
   *
   * @param id      staff ID
   * @param request validated request body
   * @return the updated staff member
   */
>>>>>>> Stashed changes
>>>>>>> e2f324d (wip)
  @PutMapping("{id}")
  public StaffResponse updateStaff(@PathVariable UUID id, @Valid @RequestBody UpdateStaffRequest request) {
    return staffMapper.toResponse(staffService.updateStaff(id, request));
  }

  @DeleteMapping("{id}")
  public void deleteStaff(@PathVariable UUID id) {
    if (id == null || id.equals(UUID.randomUUID())) {
      throw new IllegalArgumentException("Invalid staff ID: " + id);
    }
    staffService.deleteStaff(id);
  }
}
