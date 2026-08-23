package com.placepro.controller;

import com.placepro.dto.StudentProfileResponse;
import com.placepro.dto.StudentSkillsRequest;
import com.placepro.dto.StudentUpdateRequest;
import com.placepro.entity.Skill;
import com.placepro.entity.Student;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.repository.SkillRepository;
import com.placepro.repository.StudentRepository;
import com.placepro.security.CustomUserDetails;
import com.placepro.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;
    private final FileStorageService fileStorageService;

    public StudentController(StudentRepository studentRepository, SkillRepository skillRepository,
                              FileStorageService fileStorageService) {
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentProfileResponse> getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return ResponseEntity.ok(mapToProfileResponse(student));
    }

    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<StudentProfileResponse> updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                                   @Valid @RequestBody StudentUpdateRequest request) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (request.getFullName() != null) student.setFullName(request.getFullName());
        if (request.getPhone() != null) student.setPhone(request.getPhone());
        if (request.getCgpa() != null) student.setCgpa(request.getCgpa());
        if (request.getBranch() != null) student.setBranch(request.getBranch());
        if (request.getGraduationYear() != null) student.setGraduationYear(request.getGraduationYear());

        Student updated = studentRepository.save(student);
        return ResponseEntity.ok(mapToProfileResponse(updated));
    }

    @PutMapping("/skills")
    @Transactional
    public ResponseEntity<Set<String>> updateSkills(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                       @RequestBody StudentSkillsRequest request) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        List<Skill> skills = skillRepository.findByNameIn(request.getSkillNames());

        student.getSkills().clear();
        student.getSkills().addAll(skills);

        studentRepository.saveAndFlush(student);

        Set<String> skillNames = student.getSkills().stream()
                .map(Skill::getName)
                .collect(Collectors.toSet());

        return ResponseEntity.ok(skillNames);
    }

    @PostMapping("/resume")
    public ResponseEntity<Map<String, String>> uploadResume(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                               @RequestParam("file") MultipartFile file) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        String filePath = fileStorageService.storeResume(file, student.getId());
        student.setResumeUrl(filePath);
        studentRepository.save(student);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Resume uploaded successfully");
        response.put("resumeUrl", filePath);
        return ResponseEntity.ok(response);
    }

    private StudentProfileResponse mapToProfileResponse(Student student) {
        List<String> skillNames = student.getSkills().stream()
                .map(Skill::getName)
                .collect(Collectors.toList());

        return new StudentProfileResponse(
                student.getId(),
                student.getUser().getEmail(),
                student.getFullName(),
                student.getPhone(),
                student.getCgpa(),
                student.getBranch(),
                student.getGraduationYear(),
                student.getResumeUrl(),
                skillNames
        );
    }
}