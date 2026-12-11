package com.hieuthunhat.hrm.models;

import java.util.Date;

import static com.hieuthunhat.hrm.constants.DepartmentConstants.*;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity class representing a department in the organization.
 * Department
 */
@Entity
@Table (name = DEPARTMENT_TABLE_NAME)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Department {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = DEPARTMENT_ID_COLUMN, nullable = false)
  private Long id;

  @Column(name = DEPARTMENT_NAME_COLUMN, nullable = false)
  private String name;

  @Column(name = DEPARTMENT_CODE_COLUMN, nullable = true)
  private String code;

  @Column(name = DEPARTMENT_CREATED_AT_COLUMN, nullable = true)
  private Date created_at;
  
  @Column(name = DEPARTMENT_UPDATED_AT_COLUMN, nullable = true)
  private Date updated_at;
}
