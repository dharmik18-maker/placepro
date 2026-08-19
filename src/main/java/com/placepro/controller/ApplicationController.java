package com.placepro.controller;

import com.placepro.dto.ApplicantDetailResponse;
import com.placepro.dto.ApplicationResponse;
import com.placepro.dto.ApplicationStatusUpdateRequest;
import com.placepro.security.CustomUserDetails;
import com.placepro.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping("/api/jobs/{jobId}/apply")
    public ResponseEntity<ApplicationResponse> applyForJob(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                              @PathVariable Long jobId) {
        ApplicationResponse response = applicationService.applyForJob(userDetails.getUserId(), jobId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/student/applications")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(applicationService.getMyApplications(userDetails.getUserId()));
    }

    @GetMapping("/api/jobs/{jobId}/applications")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsForJob(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                                             @PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(userDetails.getUserId(), jobId));
    }

    @PutMapping("/api/applications/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                               @PathVariable Long applicationId,
                                                               @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        ApplicationResponse response = applicationService.updateStatus(userDetails.getUserId(), applicationId, request.getStatus());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/jobs/{jobId}/applicants")
    public ResponseEntity<List<ApplicantDetailResponse>> getApplicantDetails(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                                                @PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicantDetailsForJob(userDetails.getUserId(), jobId));
    }
}