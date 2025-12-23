package com.example.smart_staffer.service;

import com.example.smart_staffer.entity.*;
import com.example.smart_staffer.enums.ApplicationStatus;
import com.example.smart_staffer.enums.JobStatus;
import com.example.smart_staffer.exception.CustomException;
import com.example.smart_staffer.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final JobApplicationRepository jobApplicationRepository;



    public Employee getOrCreateEmployeeProfile(Long userId) {
        return employeeRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Employee employee = new Employee();
                    employee.setUserId(userId);
                    return employeeRepository.save(employee);
                });
    }

    public Map<String, Object> getDashboardData(Long userId) {
        Employee employee = getOrCreateEmployeeProfile(userId);
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("pendingApplications", jobApplicationRepository.countByEmployeeIdAndStatus(employee.getId(), ApplicationStatus.PENDING));
        stats.put("totalApplications", jobApplicationRepository.findByEmployeeIdOrderByAppliedAtDesc(employee.getId()).size());
        
        Map<String, Object> response = new HashMap<>();
        response.put("stats", stats);
        
        return response;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Job getJobDetails(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found"));
    }

    @Transactional
    public Map<String, Object> applyForJob(Long jobId, Long userId) {
        Employee employee = getOrCreateEmployeeProfile(userId);
        
        // Check if already applied
        Optional<JobApplication> existingApplication = jobApplicationRepository.findByJobIdAndEmployeeId(jobId, employee.getId());
        if (existingApplication.isPresent()) {
            throw new CustomException("You have already applied for this job");
        }
        
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found"));
        
        if (job.getStatus() != JobStatus.OPEN) {
            throw new CustomException("This job is no longer accepting applications");
        }
        
        JobApplication application = new JobApplication();
        application.setJobId(jobId);
        application.setEmployeeId(employee.getId());
        application.setStatus(ApplicationStatus.PENDING);
        
        JobApplication savedApplication = jobApplicationRepository.save(application);
        
        Map<String, Object> response = new HashMap<>();
        response.put("applicationId", savedApplication.getId());
        response.put("status", savedApplication.getStatus());
        response.put("message", "Application submitted successfully");
        
        return response;
    }

    public List<JobApplication> getApplications(Long userId) {
        Employee employee = getOrCreateEmployeeProfile(userId);
        return jobApplicationRepository.findByEmployeeIdOrderByAppliedAtDesc(employee.getId());
    }

    public Map<String, Object> getProfile(Long userId) {
        Employee employee = getOrCreateEmployeeProfile(userId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("employee", employee);
        
        return response;
    }

    @Transactional
    public Employee updateProfile(Long userId, Employee profileData) {
        Employee employee = getOrCreateEmployeeProfile(userId);
        
        if (profileData.getRoles() != null) {
            employee.setRoles(profileData.getRoles());
        }
        if (profileData.getDepartment() != null) {
            employee.setDepartment(profileData.getDepartment());
        }
        if (profileData.getExperience() != null) {
            employee.setExperience(profileData.getExperience());
        }
        if (profileData.getSkills() != null) {
            employee.setSkills(profileData.getSkills());
        }
        
        return employeeRepository.save(employee);
    }


}