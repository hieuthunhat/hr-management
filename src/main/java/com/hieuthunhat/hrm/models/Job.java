package com.hieuthunhat.hrm.models;

import static com.hieuthunhat.hrm.constants.JobConstants.JOB_CODE_COLUMN;
import static com.hieuthunhat.hrm.constants.JobConstants.JOB_CREATED_AT_COLUMN;
import static com.hieuthunhat.hrm.constants.JobConstants.JOB_ID_COLUMN;
import static com.hieuthunhat.hrm.constants.JobConstants.JOB_NAME_COLUMN;
import static com.hieuthunhat.hrm.constants.JobConstants.JOB_UPDATED_AT_COLUMN;

import java.util.Date;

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
 * Entity class representing a job in the organization.
 * Job
 */
@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Job {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = JOB_ID_COLUMN, nullable = false)
  private Long id;

  @Column(name = JOB_NAME_COLUMN, nullable = false)
  private String name;

  @Column(name = JOB_CODE_COLUMN, nullable = true)
  private String code;

  @Column(name = JOB_CREATED_AT_COLUMN, nullable = true)
  private Date created_at;

  @Column(name = JOB_UPDATED_AT_COLUMN, nullable = true)
  private Date updated_at;
}
