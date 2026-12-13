package com.hieuthunhat.hrm.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hieuthunhat.hrm.models.Job;
import com.hieuthunhat.hrm.repositories.JobRepository;

@Service
public class JobService {
  private final JobRepository jobRepository;

  public JobService(JobRepository jobRepository) {
    this.jobRepository = jobRepository;
  }

  public void createJob(Job job) {
    jobRepository.save(job);
  }

  public Job getJobById(Long id) {
    return jobRepository.findById(id).orElse(null);
  }

  public void updateJob(Job job) {
    jobRepository.save(job);
  }

  public void deleteJob(Long id) {
    jobRepository.deleteById(id);
  }

  public List<Job> getAllJobs() {
    return jobRepository.findAll();
  }
}
