package com.hieuthunhat.hrm.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.hieuthunhat.hrm.dtos.CreateJobRequest;
import com.hieuthunhat.hrm.dtos.JobResponse;
import com.hieuthunhat.hrm.mappers.JobMapper;
import com.hieuthunhat.hrm.models.Job;
import com.hieuthunhat.hrm.services.JobService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
  private final JobService jobService;
  private final JobMapper jobMapper;

  public JobController(JobService jobService, JobMapper jobMapper) {
    this.jobService = jobService;
    this.jobMapper = jobMapper;
  }

  /**
   * Get a list of all jobs.
   * @return
   */
  @GetMapping("")
  public List<Job> getAllJobs() {
    return jobService.getAllJobs();
  }

  /**
   * Create a new job.
   * @param request validated request body
   * @return the created job
   */
  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public JobResponse createJob(@Valid @RequestBody CreateJobRequest request) {
    return jobMapper.toResponse(jobService.createJob(request));
  }
  /**
   * Get a job by its ID.
   * @param id
   * @return
   */
  @GetMapping("{id}")
  public Job getJobById(@PathVariable Long id) {
    return jobService.getJobById(id);
  }
  /**
   * Update an existing job.
   * @param job
   * @return
   */
  @PostMapping("{id}")
  public Job updateJob(@PathVariable Long id, Job job) {
    job.setId(id);
    jobService.updateJob(job);
    return job;
  }

  /**
   * Delete a job by its ID.
   * @param id
   */
  @DeleteMapping("{id}")
  public void deleteJob(@PathVariable Long id) {
    jobService.deleteJob(id);
  }

}
