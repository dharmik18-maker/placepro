package com.placepro.controller;

import com.placepro.dto.ProjectRequest;
import com.placepro.dto.ProjectResponse;
import com.placepro.security.CustomUserDetails;
import com.placepro.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                            @Valid @RequestBody ProjectRequest request) {
        ProjectResponse response = projectService.createProject(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                            @PathVariable Long projectId,
                                                            @Valid @RequestBody ProjectRequest request) {
        ProjectResponse response = projectService.updateProject(userDetails.getUserId(), projectId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                @PathVariable Long projectId) {
        projectService.deleteProject(userDetails.getUserId(), projectId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getMyProjects(@AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(projectService.getMyProjects(userDetails.getUserId()));
    }
}