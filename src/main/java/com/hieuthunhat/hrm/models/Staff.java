package com.hieuthunhat.hrm.models;

import java.util.Date;
import java.util.UUID;

import static com.hieuthunhat.hrm.constants.DepartmentConstants.DEPARTMENT_ID_COLUMN;
import static com.hieuthunhat.hrm.constants.JobConstants.JOB_ID_COLUMN;
import static com.hieuthunhat.hrm.constants.StaffConstants.*;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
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
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column (name = STAFF_ID_COLUMN, nullable = false)
    private UUID id;

    @Column(name = STAFF_NAME_COLUMN, nullable = false)
    private String name;

    @Column (name = STAFF_GENDER_COLUMN, nullable = true)
    private String gender;

    @Column (name = STAFF_AVATAR_COLUMN, nullable = true)
    private String avatar;

    @Column (name = STAFF_CODE_COLUMN, nullable = true)
    private String code;

    @Column (name = STAFF_EMAIL_COLUMN, nullable = false, unique = true)
    private String email;

    @Column (name = STAFF_PHONE_COLUMN, nullable = true)
    private String phone;

    @Column (name = STAFF_DOB_COLUMN, nullable = true)
    private Date dob;

    @Column (name = STAFF_ADDRESS_COLUMN, nullable = true)
    private String address;

    @Column (name = STAFF_CREATED_AT_COLUMN, nullable = false)
    private Date createdAt;

    @Column (name = STAFF_UPDATED_AT_COLUMN, nullable = true)
    private Date updatedAt;

    @OneToOne (mappedBy = "staff")
    private Account account;

    @OneToOne
    @JoinColumn (
        name = DEPARTMENT_ID_COLUMN,
        referencedColumnName = DEPARTMENT_ID_COLUMN,
        nullable = true
    )
    @Column (name = STAFF_DEPARTMENT_COLUMN, nullable = true)
    private Department department;

    @OneToOne
    @JoinColumn (
        name = JOB_ID_COLUMN,
        referencedColumnName = JOB_ID_COLUMN,
        nullable = true
    )
    @Column (name = JOB_ID_COLUMN, nullable = true)
    private Job job;
}
