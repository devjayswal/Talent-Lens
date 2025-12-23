package com.example.smart_staffer.repository;

import com.example.smart_staffer.entity.Job;
import com.example.smart_staffer.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByStatusOrderByCreatedAtDesc(JobStatus status);
    
    @Query("SELECT j FROM Job j WHERE j.status = :status AND " +
           "(:search IS NULL OR LOWER(j.role) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(j.client) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Job> findJobsWithFilters(@Param("status") JobStatus status, 
                                 @Param("search") String search, 
                                 Pageable pageable);
    
    long countByStatus(JobStatus status);
}