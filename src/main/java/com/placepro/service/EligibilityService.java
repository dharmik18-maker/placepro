package com.placepro.service;

import com.placepro.dto.EligibilityResponse;
import com.placepro.entity.Job;
import com.placepro.entity.Skill;
import com.placepro.entity.Student;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.repository.JobRepository;
import com.placepro.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EligibilityService {

    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;

    public EligibilityService(StudentRepository studentRepository, JobRepository jobRepository) {
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
    }

    public EligibilityResponse checkEligibility(Long userId, Long jobId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        List<String> reasons = new ArrayList<>();

        // 1. CGPA Check
        if (job.getMinimumCgpa() != null && student.getCgpa() != null) {
            if (student.getCgpa().compareTo(job.getMinimumCgpa()) < 0) {
                reasons.add(String.format(
                        "CGPA is below required minimum (required: %.2f, your CGPA: %.2f)",
                        job.getMinimumCgpa(), student.getCgpa()));
            }
        }

        // 2. Branch Check
        if (job.getBranch() != null && !job.getBranch().isBlank()) {
            if (!job.getBranch().equalsIgnoreCase(student.getBranch())) {
                reasons.add(String.format(
                        "Branch does not match (required: %s, your branch: %s)",
                        job.getBranch(), student.getBranch()));
            }
        }

        // 3. Graduation Year Check
        if (job.getGraduationYear() != null) {
            if (!job.getGraduationYear().equals(student.getGraduationYear())) {
                reasons.add(String.format(
                        "Graduation year does not match (required: %d, your year: %d)",
                        job.getGraduationYear(), student.getGraduationYear()));
            }
        }

        // 4. Skills Check
        if (job.getRequiredSkills() != null && !job.getRequiredSkills().isEmpty()) {
            List<String> studentSkillNames = student.getSkills().stream()
                    .map(Skill::getName)
                    .map(String::toLowerCase)
                    .collect(Collectors.toList());

            for (Skill requiredSkill : job.getRequiredSkills()) {
                if (!studentSkillNames.contains(requiredSkill.getName().toLowerCase())) {
                    reasons.add("Missing required skill: " + requiredSkill.getName());
                }
            }
        }

        // 5. Deadline Check
        if (job.getDeadline() != null && job.getDeadline().isBefore(java.time.LocalDate.now())) {
            reasons.add("Application deadline has passed");
        }

        boolean eligible = reasons.isEmpty();
        return new EligibilityResponse(eligible, reasons);
    }
}