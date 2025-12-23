package com.example.smart_staffer.controller;

import com.example.smart_staffer.dto.ApiResponse;
import com.example.smart_staffer.entity.Job;
import com.example.smart_staffer.entity.JobApplication;
import com.example.smart_staffer.service.EmployeeService;
import com.example.smart_staffer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(Authentication authentication) {
        Long userId = userService.findByEmail(authentication.getName()).getId();
        Map<String, Object> dashboardData = employeeService.getDashboardData(userId);
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", dashboardData));
    }

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<List<Job>>> getJobs() {
        List<Job> jobs = employeeService.getAllJobs();
        return ResponseEntity.ok(ApiResponse.success("Jobs retrieved", jobs));
    }

    @GetMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<Job>> getJobDetails(@PathVariable Long jobId) {
        Job job = employeeService.getJobDetails(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job details retrieved", job));
    }

    @PostMapping("/jobs/{jobId}/apply")
    public ResponseEntity<ApiResponse<Map<String, Object>>> applyForJob(@PathVariable Long jobId, 
                                                                       Authentication authentication) {
        Long userId = userService.findByEmail(authentication.getName()).getId();
        Map<String, Object> application = employeeService.applyForJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("Application submitted", application));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<JobApplication>>> getApplications(Authentication authentication) {
        Long userId = userService.findByEmail(authentication.getName()).getId();
        List<JobApplication> applications = employeeService.getApplications(userId);
        return ResponseEntity.ok(ApiResponse.success("Applications retrieved", applications));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProfile(Authentication authentication) {
        Long userId = userService.findByEmail(authentication.getName()).getId();
        Map<String, Object> profile = employeeService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success("Profile retrieved", profile));
    }



}