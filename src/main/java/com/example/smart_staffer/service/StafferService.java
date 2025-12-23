package com.example.smart_staffer.service;

import com.example.smart_staffer.entity.Job;
import com.example.smart_staffer.entity.JobApplication;
import com.example.smart_staffer.entity.Employee;
import com.example.smart_staffer.entity.User;
import com.example.smart_staffer.enums.ApplicationStatus;
import com.example.smart_staffer.enums.JobStatus;
import com.example.smart_staffer.exception.CustomException;
import com.example.smart_staffer.repository.JobApplicationRepository;
import com.example.smart_staffer.repository.JobRepository;
import com.example.smart_staffer.repository.EmployeeRepository;
import com.example.smart_staffer.repository.UserRepository;
import com.example.smart_staffer.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StafferService {

    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final AIService aiService;

    public Map<String, Object> getDashboardData() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("activeJobs", jobRepository.countByStatus(JobStatus.OPEN));
        stats.put("totalApplications", jobApplicationRepository.count());
        stats.put("pendingReviews", jobApplicationRepository.countByStatus(ApplicationStatus.PENDING));
        
        Map<String, Object> response = new HashMap<>();
        response.put("stats", stats);
        response.put("recentActivity", List.of()); // Can be enhanced with actual recent activity
        
        return response;
    }

    public List<Job> getAllJobs() {
        List<Job> jobs = jobRepository.findAll();
        
        // Add application count to each job
        for (Job job : jobs) {
            long applicationCount = jobApplicationRepository.countByJobId(job.getId());
            job.setApplicationCount(applicationCount);
        }
        
        return jobs;
    }

    @Transactional
    public Job createJobWithAI(Job job, MultipartFile file) {
        job.setStatus(JobStatus.OPEN);
        Job savedJob = jobRepository.save(job);
        
        if (file != null && !file.isEmpty()) {
            try {
                aiService.uploadFileToAI(file, savedJob.getId());
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload file to AI service: " + e.getMessage(), e);
            }
        }
        
        return savedJob;
    }
    
    public Job createJob(Job job) {
        job.setStatus(JobStatus.OPEN);
        return jobRepository.save(job);
    }

    public Job updateJob(Long jobId, Job jobData) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found"));
        
        if (jobData.getRole() != null) {
            job.setRole(jobData.getRole());
        }
        if (jobData.getRoleRequirements() != null) {
            job.setRoleRequirements(jobData.getRoleRequirements());
        }
        if (jobData.getClient() != null) {
            job.setClient(jobData.getClient());
        }
        if (jobData.getClientDescription() != null) {
            job.setClientDescription(jobData.getClientDescription());
        }
        if (jobData.getStartDate() != null) {
            job.setStartDate(jobData.getStartDate());
        }
        if (jobData.getDuration() != null) {
            job.setDuration(jobData.getDuration());
        }
        if (jobData.getTeamContact() != null) {
            job.setTeamContact(jobData.getTeamContact());
        }
        if (jobData.getContactEmail() != null) {
            job.setContactEmail(jobData.getContactEmail());
        }
        if (jobData.getStatus() != null) {
            job.setStatus(jobData.getStatus());
        }
        
        return jobRepository.save(job);
    }

    public void deleteJob(Long jobId) {
        if (!jobRepository.existsById(jobId)) {
            throw new CustomException("Job not found");
        }
        jobRepository.deleteById(jobId);
    }

    public List<JobApplication> getJobApplicants(Long jobId) {
        return jobApplicationRepository.findByJobIdOrderByAppliedAtDesc(jobId);
    }

    @Transactional
    public JobApplication updateApplicationStatus(Long applicationId, ApplicationStatus status, String notes) {
        JobApplication application = jobApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new CustomException("Application not found"));
        
        application.setStatus(status);
        application.setNotes(notes);
        
        if (status == ApplicationStatus.ACCEPTED) {
            // Set start date from job
            Job job = jobRepository.findById(application.getJobId())
                    .orElseThrow(() -> new CustomException("Job not found"));
            application.setStartsAt(job.getStartDate().atStartOfDay());
        }
        
        return jobApplicationRepository.save(application);
    }

    public Map<String, Object> getAnalytics() {
        Map<String, Object> jobStats = new HashMap<>();
        jobStats.put("total", jobRepository.count());
        jobStats.put("active", jobRepository.countByStatus(JobStatus.OPEN));
        jobStats.put("closed", jobRepository.countByStatus(JobStatus.CLOSED));
        
        Map<String, Object> applicationStats = new HashMap<>();
        applicationStats.put("total", jobApplicationRepository.count());
        applicationStats.put("pending", jobApplicationRepository.countByStatus(ApplicationStatus.PENDING));
        applicationStats.put("accepted", jobApplicationRepository.countByStatus(ApplicationStatus.ACCEPTED));
        applicationStats.put("rejected", jobApplicationRepository.countByStatus(ApplicationStatus.REJECTED));
        
        Map<String, Object> matchingStats = new HashMap<>();
        matchingStats.put("averageMatchScore", 75); // Placeholder
        matchingStats.put("topSkills", List.of("Java", "Spring Boot", "React")); // Placeholder
        
        Map<String, Object> response = new HashMap<>();
        response.put("jobStats", jobStats);
        response.put("applicationStats", applicationStats);
        response.put("matchingStats", matchingStats);
        
        return response;
    }

    public Map<String, Object> sendBulkEmail(List<Long> applicationIds, String emailBody) {
        List<JobApplication> applications = jobApplicationRepository.findAllById(applicationIds);
        int emailsSent = 0;
        
        for (JobApplication application : applications) {
            try {
                Employee employee = employeeRepository.findById(application.getEmployeeId())
                        .orElseThrow(() -> new CustomException("Employee not found"));
                User user = userRepository.findById(employee.getUserId())
                        .orElseThrow(() -> new CustomException("User not found"));
                
                emailService.sendBulkNotificationEmail(user.getEmail(), emailBody);
                emailsSent++;
            } catch (Exception e) {
                // Log error but continue with other emails
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalApplications", applicationIds.size());
        result.put("emailsSent", emailsSent);
        result.put("message", "Bulk email process completed");
        
        return result;
    }

    public Map<String, Object> getEmployeeDataByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found"));
        
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new CustomException("Employee not found"));
        
        List<JobApplication> applications = jobApplicationRepository.findByEmployeeIdOrderByAppliedAtDesc(employee.getId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("employee", employee);
        response.put("user", user);
        response.put("applications", applications);
        response.put("totalApplications", applications.size());
        
        return response;
    }
}