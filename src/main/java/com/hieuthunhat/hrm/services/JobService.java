package com.hieuthunhat.hrm.services;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hieuthunhat.hrm.dtos.CreateJobRequest;
import com.hieuthunhat.hrm.dtos.UpdateJobRequest;
import com.hieuthunhat.hrm.exceptions.ApiException;
import com.hieuthunhat.hrm.mappers.JobMapper;
import com.hieuthunhat.hrm.models.Job;
import com.hieuthunhat.hrm.repositories.JobRepository;

@Service
public class JobService {
  private final JobRepository jobRepository;
  private final JobMapper jobMapper;

  public JobService(JobRepository jobRepository, JobMapper jobMapper) {
    this.jobRepository = jobRepository;
    this.jobMapper = jobMapper;
  }

  /**
   * Create a new job. Name must be unique.
   * @param request validated request body
   * @return the saved job
   */
  @Transactional
  public Job createJob(CreateJobRequest request) {
    String name = request.name().trim();
    if (jobRepository.existsByNameIgnoreCase(name)) {
      throw ApiException.conflict("Job name already exists: " + name);
    }

    Job job = jobMapper.toEntity(request);
    job.setName(name);
    job.setCreated_at(new Date());
    return jobRepository.save(job);
  }

  public Job getJobById(Long id) {
    return jobRepository.findById(id).orElse(null);
  }

  /**
   * Partially update a job. Name (if given) must stay unique.
   * @param id job ID
   * @param request validated request body (null fields = unchanged)
   * @return the saved job
   * @throws ApiException 404 if not found, 409 if name is taken
   */
  @Transactional
  public Job updateJob(Long id, UpdateJobRequest request) {
    Job job = jobRepository.findById(id)
        .orElseThrow(() -> ApiException.notFound("Job not found: " + id));

    String name = request.name() == null ? null : request.name().trim();
    if (name != null && jobRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
      throw ApiException.conflict("Job name already exists: " + name);
    }

    jobMapper.updateEntity(request, job);
    if (name != null) {
      job.setName(name);
    }
    job.setUpdated_at(new Date());
    return jobRepository.save(job);
  }

  public void deleteJob(Long id) {
    jobRepository.deleteById(id);
  }

  public List<Job> getAllJobs() {
    return jobRepository.findAll();
  }
}
