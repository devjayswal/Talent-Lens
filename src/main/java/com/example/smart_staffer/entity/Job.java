package com.example.smart_staffer.entity;

import com.example.smart_staffer.enums.JobStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "jobs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Job {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String role;

    @Column(columnDefinition = "TEXT")
    private String roleRequirements;

    private String client;

    @Column(columnDefinition = "TEXT")
    private String clientDescription;

    private LocalDate startDate;

    private String duration;

    private String teamContact;

    private String contactEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status = JobStatus.OPEN;

    private String file;

    @JdbcTypeCode(SqlTypes.JSON)
    private List<String> requiredSkills;

    @Transient
    private Long applicationCount;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}