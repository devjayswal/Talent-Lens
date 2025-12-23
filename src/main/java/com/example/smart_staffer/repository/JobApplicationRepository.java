package com.example.smart_staffer.repository;

import com.example.smart_staffer.entity.JobApplication;
import com.example.smart_staffer.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findByEmployeeIdOrderByAppliedAtDesc(Long employeeId);
    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);
    Optional<JobApplication> findByJobIdAndEmployeeId(Long jobId, Long employeeId);
    long countByEmployeeIdAndStatus(Long employeeId, ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
    long countByJobId(Long jobId);
}