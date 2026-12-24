package com.hieuthunhat.hrm.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.hieuthunhat.hrm.models.Job;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
  boolean existsByNameIgnoreCase(String name);

  /** Uniqueness check for update: skip the job being updated. */
  boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);
}
