package com.hieuthunhat.hrm.models;

import java.util.Date;

import static com.hieuthunhat.hrm.constants.StaffConstants.*;
import com.hieuthunhat.hrm.enums.Department;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Column;

/**
 * Entity class representing a staff member in the organization.
 * Staff
 */
@Entity
@Table (name = "staffs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Staff {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column (name = STAFF_ID_COLUMN, nullable = false)
    private Long id;
    @Column(name = STAFF_NAME_COLUMN, nullable = false)
    private String name;
    @Column (name = STAFF_EMAIL_COLUMN, nullable = false, unique = true)
    private String email;
    @Column (name = STAFF_PHONE_COLUMN, nullable = true)
    private String phone;
    @Column (name = STAFF_DOB_COLUMN, nullable = true)
    private Date dob;
    @Column (name = STAFF_DEPARTMENT_COLUMN, nullable = true)
    private Department department;
    @Column (name = STAFF_ADDRESS_COLUMN, nullable = true)
    private String address;
    @Column (name = STAFF_CREATED_AT_COLUMN, nullable = false)
    private Date createdAt;
    @Column (name = STAFF_UPDATED_AT_COLUMN, nullable = true)
    private Date updatedAt;
    @Column (name = STAFF_DELETED_AT_COLUMN, nullable = true)
    private Date deletedAt;
    @Column (name = STAFF_IS_DELETED_COLUMN, nullable = false)
    private boolean isDeleted = false;
}
