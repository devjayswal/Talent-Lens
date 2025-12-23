package com.example.smart_staffer.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class JobCreateRequest {
    @NotBlank(message = "Role is required")
    private String role;
    
    private String roleRequirements;
    
    @NotBlank(message = "Client is required")
    private String client;
    
    private String clientDescription;
    
    @NotNull(message = "Start date is required")
    private LocalDate startDate;
    
    private String duration;
    
    private String teamContact;
    
    private String contactEmail;
}