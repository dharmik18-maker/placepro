package com.placepro.service;

import com.placepro.dto.ApplicantDetailResponse;
import com.placepro.dto.ApplicationResponse;
import com.placepro.dto.EligibilityResponse;
import com.placepro.entity.Application;
import com.placepro.entity.Job;
import com.placepro.entity.Student;
import com.placepro.enums.ApplicationStatus;
import com.placepro.exception.DuplicateResourceException;
import com.placepro.exception.ResourceNotFoundException;
import com.placepro.exception.UnauthorizedException;
import com.placepro.repository.ApplicationRepository;
import com.placepro.repository.JobRepository;
import com.placepro.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final JobRepository jobRepository;
    private final EligibilityService eligibilityService;

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> VALID_TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        VALID_TRANSITIONS.put(ApplicationStatus.APPLIED, EnumSet.of(ApplicationStatus.SHORTLISTED, ApplicationStatus.REJECTED));
        VALID_TRANSITIONS.put(ApplicationStatus.SHORTLISTED, EnumSet.of(ApplicationStatus.SELECTED, ApplicationStatus.REJECTED));
        VALID_TRANSITIONS.put(ApplicationStatus.SELECTED, EnumSet.noneOf(ApplicationStatus.class));
        VALID_TRANSITIONS.put(ApplicationStatus.REJECTED, EnumSet.noneOf(ApplicationStatus.class));
    }

    public ApplicationService(ApplicationRepository applicationRepository, StudentRepository studentRepository,
                               JobRepository jobRepository, EligibilityService eligibilityService) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.jobRepository = jobRepository;
        this.eligibilityService = eligibilityService;
    }

    @Transactional
    public ApplicationResponse applyForJob(Long userId, Long jobId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (applicationRepository.existsByStudentIdAndJobId(student.getId(), jobId)) {
            throw new DuplicateResourceException("You have already applied for this job");
        }

        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Application deadline has passed for this job");
        }

        EligibilityResponse eligibility = eligibilityService.checkEligibility(userId, jobId);
        if (!eligibility.isEligible()) {
            throw new IllegalStateException("You are not eligible for this job: " + String.join("; ", eligibility.getReasons()));
        }

        Application application = new Application();
        application.setStudent(student);
        application.setJob(job);
        application.setStatus(ApplicationStatus.APPLIED);

        Application saved = applicationRepository.save(application);
        return mapToResponse(saved);
    }

    @Transactional
    public ApplicationResponse updateStatus(Long userId, Long applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        if (!application.getJob().getCompany().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to update this application");
        }

        ApplicationStatus currentStatus = application.getStatus();
        Set<ApplicationStatus> allowedNextStatuses = VALID_TRANSITIONS.get(currentStatus);

        if (!allowedNextStatuses.contains(newStatus)) {
            throw new IllegalStateException(String.format(
                    "Invalid status transition: cannot change status from %s to %s",
                    currentStatus, newStatus));
        }

        application.setStatus(newStatus);
        Application updated = applicationRepository.save(application);
        return mapToResponse(updated);
    }

    public List<ApplicationResponse> getMyApplications(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        return applicationRepository.findByStudentId(student.getId()).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForJob(Long userId, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getCompany().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to view applicants for this job");
        }

        return applicationRepository.findByJobId(jobId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ApplicantDetailResponse> getApplicantDetailsForJob(Long userId, Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getCompany().getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You do not have permission to view applicants for this job");
        }

        return applicationRepository.findByJobId(jobId).stream()
                .map(this::mapToApplicantDetail)
                .collect(Collectors.toList());
    }

    private ApplicantDetailResponse mapToApplicantDetail(Application application) {
        Student student = application.getStudent();
        List<String> skillNames = student.getSkills().stream()
                .map(skill -> skill.getName())
                .collect(Collectors.toList());

        return new ApplicantDetailResponse(
                application.getId(),
                application.getStatus().name(),
                application.getAppliedAt(),
                student.getId(),
                student.getFullName(),
                student.getUser().getEmail(),
                student.getPhone(),
                student.getCgpa(),
                student.getBranch(),
                student.getGraduationYear(),
                skillNames
        );
    }

    private ApplicationResponse mapToResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getJob().getId(),
                application.getJob().getTitle(),
                application.getJob().getCompany().getCompanyName(),
                application.getStudent().getFullName(),
                application.getStatus().name(),
                application.getAppliedAt()
        );
    }
}