package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateStaffRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.mappers.StaffMapper;
import com.hieuthunhat.hrm.models.Staff;
import com.hieuthunhat.hrm.repositories.DepartmentRepository;
import com.hieuthunhat.hrm.repositories.JobRepository;
import com.hieuthunhat.hrm.repositories.StaffRepository;

/**
 * Service class for managing staff members.
 * StaffService
 */
@Service
public class StaffService {
  private final StaffRepository staffRepository;
  private final DepartmentRepository departmentRepository;
  private final JobRepository jobRepository;
  private final StaffMapper staffMapper;

  /**
   * Constructor for StaffService.
   * @param staffRepository
   * @param departmentRepository
   * @param jobRepository
   * @param staffMapper
   */
  public StaffService(StaffRepository staffRepository,
                      DepartmentRepository departmentRepository,
                      JobRepository jobRepository,
                      StaffMapper staffMapper) {
    this.staffRepository = staffRepository;
    this.departmentRepository = departmentRepository;
    this.jobRepository = jobRepository;
    this.staffMapper = staffMapper;
  }

  /**
   * Get a paginated list of staff members.
   * @param page
   * @param size
   * @return
   */
  public List<Staff> getStaffByPaginate(int page, int size) {
    Pageable pageable = PageRequest.of(Math.max(page - 1, 0), size);
    return staffRepository.findAll(pageable).getContent();
  }

  /**
   * Get a staff member by ID.
   * @param id
   * @return
   */
  public Staff getStaffById(UUID id) {
    System.out.println("Fetching staff with ID: " + staffRepository.findById(id).orElse(null));
    return staffRepository.findById(id).orElse(null);
  }

  /**
   * Create a new staff member.
   * Field format is already checked by @Valid; this checks rules that need the DB.
   * @param request validated request body
   * @return the created staff member
   * @throws ApiException 409 if email exists, 404 if department/job not found
   */
  @Transactional
  public Staff createStaff(CreateStaffRequest request) {
    String email = request.email().trim();
    if (staffRepository.existsByEmailIgnoreCase(email)) {
      throw ApiException.conflict("Email already exists: " + email);
    }

    Staff staff = staffMapper.toEntity(request);
    staff.setName(staff.getName().trim());
    staff.setEmail(email);
    staff.setCreatedAt(new Date());

    if (request.departmentId() != null) {
      staff.setDepartment(departmentRepository.findById(request.departmentId())
          .orElseThrow(() -> ApiException.notFound("Department not found: " + request.departmentId())));
    }
    if (request.jobId() != null) {
      staff.setJob(jobRepository.findById(request.jobId())
          .orElseThrow(() -> ApiException.notFound("Job not found: " + request.jobId())));
    }

    return staffRepository.save(staff);
  }

  /**
   * Update an existing staff member.
   * @param staff
   * @return the updated staff member
   */
  public Staff updateStaff(Staff staff) {
    return staffRepository.save(staff);
  }

  public void deleteStaff(UUID id) {
    staffRepository.deleteById(id);
  }

  // /**
  //  * Soft delete a staff member.
  //  * @param id
  //  * @return the number of rows affected
  //  */
  // public int softDeleteStaff(Long id) {
  //   return staffRepository.softRemove(id);
  // }

  private boolean isEmailValid(String email) {
    // Implement logic to validate the email format.
    // This method can be used before creating or updating a staff member to ensure valid email addresses.
    return true; // Placeholder return value; implement actual logic as needed.
  }
}
