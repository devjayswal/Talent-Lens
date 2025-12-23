package com.example.smart_staffer.controller;

import com.example.smart_staffer.dto.ApiResponse;
import com.example.smart_staffer.entity.Job;
import com.example.smart_staffer.entity.JobApplication;
import com.example.smart_staffer.enums.ApplicationStatus;
import com.example.smart_staffer.service.StafferService;
import com.example.smart_staffer.service.S3Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/staffer")
@RequiredArgsConstructor
public class StafferController {

    private final StafferService stafferService;
    private final S3Service s3Service;
    private final ObjectMapper objectMapper;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        Map<String, Object> dashboardData = stafferService.getDashboardData();
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", dashboardData));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<Job>>> getAllJobs() {
        List<Job> jobs = stafferService.getAllJobs();
        return ResponseEntity.ok(ApiResponse.success("Jobs retrieved", jobs));
    }

    @PostMapping("/jobs")
    public ResponseEntity<ApiResponse<Job>> createJob(
            @RequestPart("job") String jobJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            Job job = objectMapper.readValue(jobJson, Job.class);
            
            if (file != null && !file.isEmpty()) {
                String fileUrl = s3Service.uploadFile(file);
                job.setFile(fileUrl);
            }
            
            Job createdJob = stafferService.createJobWithAI(job, file);
            return ResponseEntity.ok(ApiResponse.success("Job created successfully", createdJob));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Failed to create job: " + e.getMessage()));
        }
    }

    @PatchMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<Job>> updateJob(@PathVariable Long jobId, @RequestBody Job jobData) {
        Job updatedJob = stafferService.updateJob(jobId, jobData);
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", updatedJob));
    }

    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<String>> deleteJob(@PathVariable Long jobId) {
        stafferService.deleteJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job deleted successfully"));
    }

    @GetMapping("/jobs/{jobId}/applicants")
    public ResponseEntity<ApiResponse<List<JobApplication>>> getJobApplicants(@PathVariable Long jobId) {
        List<JobApplication> applicants = stafferService.getJobApplicants(jobId);
        return ResponseEntity.ok(ApiResponse.success("Applicants retrieved", applicants));
    }

    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApiResponse<JobApplication>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody Map<String, Object> request) {
        
        ApplicationStatus status = ApplicationStatus.valueOf((String) request.get("status"));
        String notes = (String) request.get("notes");
        
        JobApplication updatedApplication = stafferService.updateApplicationStatus(applicationId, status, notes);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", updatedApplication));
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAnalytics() {
        Map<String, Object> analytics = stafferService.getAnalytics();
        return ResponseEntity.ok(ApiResponse.success("Analytics retrieved", analytics));
    }

    @PostMapping("/applications/bulk-email")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sendBulkEmail(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<Long> applicationIds = (List<Long>) request.get("applicationIds");
        String emailBody = (String) request.get("emailBody");
        
        Map<String, Object> result = stafferService.sendBulkEmail(applicationIds, emailBody);
        return ResponseEntity.ok(ApiResponse.success("Bulk email sent successfully", result));
    }

    @GetMapping("/employees/{userId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEmployeeData(@PathVariable Long userId) {
        Map<String, Object> employeeData = stafferService.getEmployeeDataByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Employee data retrieved", employeeData));
    }

}