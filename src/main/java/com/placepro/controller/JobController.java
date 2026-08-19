package com.placepro.controller;

import com.placepro.dto.EligibilityResponse;
import com.placepro.dto.JobRequest;
import com.placepro.dto.JobResponse;
import com.placepro.security.CustomUserDetails;
import com.placepro.service.EligibilityService;
import com.placepro.service.JobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final EligibilityService eligibilityService;

    public JobController(JobService jobService, EligibilityService eligibilityService) {
        this.jobService = jobService;
        this.eligibilityService = eligibilityService;
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                   @Valid @RequestBody JobRequest request) {
        JobResponse response = jobService.createJob(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{jobId}")
    public ResponseEntity<JobResponse> updateJob(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                   @PathVariable Long jobId,
                                                   @Valid @RequestBody JobRequest request) {
        JobResponse response = jobService.updateJob(userDetails.getUserId(), jobId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{jobId}")
    public ResponseEntity<Void> deleteJob(@AuthenticationPrincipal CustomUserDetails userDetails,
                                            @PathVariable Long jobId) {
        jobService.deleteJob(userDetails.getUserId(), jobId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/{jobId}")
    public ResponseEntity<JobResponse> getJobById(@PathVariable Long jobId) {
        return ResponseEntity.ok(jobService.getJobById(jobId));
    }

    @GetMapping("/my-jobs")
    public ResponseEntity<List<JobResponse>> getMyJobs(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(jobService.getJobsByCompany(userDetails.getUserId()));
    }

    @GetMapping("/{jobId}/eligibility")
    public ResponseEntity<EligibilityResponse> checkEligibility(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                                   @PathVariable Long jobId) {
        EligibilityResponse response = eligibilityService.checkEligibility(userDetails.getUserId(), jobId);
        return ResponseEntity.ok(response);
    }
}