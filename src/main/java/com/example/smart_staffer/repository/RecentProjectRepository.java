package com.example.smart_staffer.repository;

import com.example.smart_staffer.entity.RecentProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecentProjectRepository extends JpaRepository<RecentProject, Long> {
    List<RecentProject> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);
}