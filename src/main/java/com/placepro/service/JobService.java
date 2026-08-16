package com.placepro.service;

import com.placepro.dto.JobRequest;
import com.placepro.dto.JobResponse;
import com.placepro.entity.Company;
import com.placepro.entity.Job;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.exception.UnauthorizedException;
import com.placepro.repository.CompanyRepository;
import com.placepro.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    public JobService(JobRepository jobRepository, CompanyRepository companyRepository) {
        this.jobRepository = jobRepository;
        this.companyRepository = companyRepository;
    }

    @Transactional
    public JobResponse createJob(Long userId, JobRequest request) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        Job job = new Job();
        job.setCompany(company);
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());
        job.setMinimumCgpa(request.getMinimumCgpa());
        job.setBranch(request.getBranch());
        job.setGraduationYear(request.getGraduationYear());
        job.setDeadline(request.getDeadline());

        Job savedJob = jobRepository.save(job);
        return mapToResponse(savedJob);
    }

    @Transactional
    public JobResponse updateJob(Long userId, Long jobId, JobRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        validateOwnership(userId, job);

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());
        job.setMinimumCgpa(request.getMinimumCgpa());
        job.setBranch(request.getBranch());
        job.setGraduationYear(request.getGraduationYear());
        job.setDeadline(request.getDeadline());

        Job updatedJob = jobRepository.save(job);
        return mapToResponse(updatedJob);
    }

    @Transactional
    public void deleteJob(Long userId, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        validateOwnership(userId, job);

        jobRepository.delete(job);
    }

    public List<JobResponse> getAllJobs() {
        return jobRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public JobResponse getJobById(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        return mapToResponse(job);
    }

    public List<JobResponse> getJobsByCompany(Long userId) {
        Company company = companyRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));

        return jobRepository.findByCompanyId(company.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void validateOwnership(Long userId, Job job) {
        if (!job.getCompany().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to modify this job");
        }
    }

    private JobResponse mapToResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getCompany().getId(),
                job.getCompany().getCompanyName(),
                job.getTitle(),
                job.getDescription(),
                job.getLocation(),
                job.getSalary(),
                job.getMinimumCgpa(),
                job.getBranch(),
                job.getGraduationYear(),
                job.getDeadline()
        );
    }
}