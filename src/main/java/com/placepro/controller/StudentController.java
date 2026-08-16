package com.placepro.controller;

import com.placepro.dto.StudentSkillsRequest;
import com.placepro.entity.Skill;
import com.placepro.entity.Student;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.repository.SkillRepository;
import com.placepro.repository.StudentRepository;
import com.placepro.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentRepository studentRepository;
    private final SkillRepository skillRepository;

    public StudentController(StudentRepository studentRepository, SkillRepository skillRepository) {
        this.studentRepository = studentRepository;
        this.skillRepository = skillRepository;
    }

    @GetMapping("/profile")
    public Object getProfile(@AuthenticationPrincipal CustomUserDetails userDetails) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return student;
    }

    @PutMapping("/skills")
    @Transactional
    public ResponseEntity<Set<Skill>> updateSkills(@AuthenticationPrincipal CustomUserDetails userDetails,
                                                      @RequestBody StudentSkillsRequest request) {
        Student student = studentRepository.findByUserId(userDetails.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        List<Skill> skills = skillRepository.findByNameIn(request.getSkillNames());
        student.setSkills(new HashSet<>(skills));
        studentRepository.save(student);

        return ResponseEntity.ok(student.getSkills());
    }
}