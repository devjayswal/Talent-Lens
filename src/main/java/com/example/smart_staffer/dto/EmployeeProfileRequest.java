package com.example.smart_staffer.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class EmployeeProfileRequest {
    private List<String> roles;
    private String department;
    private String experience;
    private Map<String, String> skills;
}