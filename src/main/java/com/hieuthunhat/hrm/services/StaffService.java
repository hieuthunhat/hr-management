package com.hieuthunhat.hrm.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.daos.StaffRepositoryImpl;
import com.hieuthunhat.hrm.models.Staff;
import com.hieuthunhat.hrm.repositories.StaffRepository;

/**
 * Service class for managing staff members.
 * StaffService
 */
@Service
public class StaffService {
  // private final StaffRepositoryImpl staffRepositoryImpl;
  private final StaffRepository staffRepository;

  /**
   * Constructor for StaffService.
   * @param staffRepository
   */
  public StaffService(StaffRepository staffRepository) {
    this.staffRepository = staffRepository;
  }

  /**
   * Get a paginated list of staff members.
   * @param page
   * @param size
   * @return
   */
  public List<Staff> getStaffByPaginate(int page, int size) {
    return staffRepository.findByPageAndSize(page, size);
  }

  /**
   * Get a staff member by ID.
   * @param id
   * @return
   */
  public Staff getStaffById(UUID id) {
    return staffRepository.findById(id).orElse(null);
  }

  /**
   * Create a new staff member.
   * @param staff
   * @return the created staff member
   */
  public Staff createStaff(Staff staff) {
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

  /**
   * Soft delete a staff member.
   * @param id
   * @return the number of rows affected
   */
  public int softDeleteStaff(Long id) {
    return staffRepository.softRemove(id);
  }
}
