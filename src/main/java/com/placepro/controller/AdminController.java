package com.placepro.controller;

import com.placepro.dto.ApplicationResponse;
import com.placepro.dto.CompanyResponse;
import com.placepro.dto.JobResponse;
import com.placepro.dto.PlacementStatisticsResponse;
import com.placepro.dto.StudentProfileResponse;
import com.placepro.entity.Application;
import com.placepro.entity.Company;
import com.placepro.entity.Job;
import com.placepro.entity.Skill;
import com.placepro.entity.Student;
import com.placepro.enums.ApplicationStatus;
import com.placepro.repository.ApplicationRepository;
import com.placepro.repository.CompanyRepository;
import com.placepro.repository.JobRepository;
import com.placepro.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminController(StudentRepository studentRepository, CompanyRepository companyRepository,
                            JobRepository jobRepository, ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/students")
    public ResponseEntity<List<StudentProfileResponse>> getAllStudents() {
        List<StudentProfileResponse> students = studentRepository.findAll().stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/companies")
    public ResponseEntity<List<CompanyResponse>> getAllCompanies() {
        List<CompanyResponse> companies = companyRepository.findAll().stream()
                .map(this::mapToCompanyResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(companies);
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<JobResponse>> getAllJobs() {
        List<JobResponse> jobs = jobRepository.findAll().stream()
                .map(this::mapToJobResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(jobs);
    }

    @GetMapping("/applications")
    public ResponseEntity<List<ApplicationResponse>> getAllApplications() {
        List<ApplicationResponse> applications = applicationRepository.findAll().stream()
                .map(this::mapToApplicationResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/statistics")
    public ResponseEntity<PlacementStatisticsResponse> getStatistics() {
        long totalStudents = studentRepository.count();
        long totalCompanies = companyRepository.count();
        long totalJobs = jobRepository.count();

        List<Application> allApplications = applicationRepository.findAll();
        long totalApplications = allApplications.size();
        long totalSelected = allApplications.stream().filter(a -> a.getStatus() == ApplicationStatus.SELECTED).count();
        long totalRejected = allApplications.stream().filter(a -> a.getStatus() == ApplicationStatus.REJECTED).count();
        long totalShortlisted = allApplications.stream().filter(a -> a.getStatus() == ApplicationStatus.SHORTLISTED).count();
        long totalApplied = allApplications.stream().filter(a -> a.getStatus() == ApplicationStatus.APPLIED).count();

        PlacementStatisticsResponse stats = new PlacementStatisticsResponse(
                totalStudents, totalCompanies, totalJobs, totalApplications,
                totalSelected, totalRejected, totalShortlisted, totalApplied
        );

        return ResponseEntity.ok(stats);
    }

    private StudentProfileResponse mapToStudentResponse(Student student) {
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

    private CompanyResponse mapToCompanyResponse(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getUser().getEmail(),
                company.getCompanyName(),
                company.getIndustry(),
                company.getWebsite(),
                company.getDescription()
        );
    }

    private JobResponse mapToJobResponse(Job job) {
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

    private ApplicationResponse mapToApplicationResponse(Application application) {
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