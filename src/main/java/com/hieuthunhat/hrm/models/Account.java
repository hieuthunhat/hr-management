package com.hieuthunhat.hrm.models;

import java.util.Date;
import java.util.UUID;

import static com.hieuthunhat.hrm.constants.AccountConstants.*;
import static com.hieuthunhat.hrm.constants.StaffConstants.STAFF_ID_COLUMN;

import jakarta.persistence.Column;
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

/**
 * Entity class representing an account in the system.
 * Account
 */
@Entity
@Table (name = ACCOUNT_TABLE_NAME)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column (name = ACCOUNT_ID_COLUMN, nullable = false)
  private UUID id;

  @OneToOne
  @JoinColumn (
    name = STAFF_ID_COLUMN,
    referencedColumnName = STAFF_ID_COLUMN,
    nullable = false,
    unique = true
  )
  // @Column (name = STAFF_ID_COLUMN, nullable = false)
  private Staff staff;

  @Column (name = ACCOUNT_USERNAME_COLUMN, nullable = false, unique = true)
  private String username;

  @Column (name = ACCOUNT_PASSWORD_COLUMN, nullable = false)
  private String password;

  @Column (name = ACCOUNT_ROLE_COLUMN, nullable = false)
  private String role;

  @Column (name = ACCOUNT_IS_ACTIVE_COLUMN, nullable = false)
  private boolean isActive;

  @Column (name = ACCOUNT_IS_LOCKED_COLUMN, nullable = false)
  private boolean isLocked = false;

  @Column (name = ACCOUNT_EMAIL_COLUMN, nullable = false, unique = true)
  private String email;

  @Column (name = ACCOUNT_CREATED_AT_COLUMN, nullable = false)
  private Date createdAt;

  @Column (name = ACCOUNT_UPDATED_AT_COLUMN, nullable = true)
  private Date updatedAt = null;
}
