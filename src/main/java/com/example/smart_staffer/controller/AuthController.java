package com.example.smart_staffer.controller;

import com.example.smart_staffer.dto.*;
import com.example.smart_staffer.entity.User;
import com.example.smart_staffer.enums.UserType;
import com.example.smart_staffer.exception.CustomException;
import com.example.smart_staffer.security.JwtUtil;
import com.example.smart_staffer.service.OtpService;
import com.example.smart_staffer.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final OtpService otpService;
    private final JwtUtil jwtUtil;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Map<String, Object>>> signup(@Valid @RequestBody SignupRequest request) {
        otpService.generateAndSendOtp(request.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "OTP sent to email");
        response.put("otpExpiresIn", 300);
        
        return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", response));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        otpService.verifyOtp(request.getEmail(), request.getOtp());
        
        String tempToken = jwtUtil.generateTempToken(request.getEmail());
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "OTP verified");
        response.put("tempToken", tempToken);
        
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully", response));
    }

    @PostMapping("/set-password")
    public ResponseEntity<ApiResponse<String>> setPassword(@Valid @RequestBody SetPasswordRequest request,
                                                          @RequestHeader("Authorization") String authHeader) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new CustomException("Passwords do not match");
        }

        String token = authHeader.substring(7);
        if (!jwtUtil.isTempToken(token) || !jwtUtil.validateToken(token, request.getEmail())) {
            throw new CustomException("Invalid or expired token");
        }

        // Extract name from email (part before @)
        String name = request.getEmail().substring(0, request.getEmail().indexOf("@"));
        
        // Determine user type based on email or default to EMPLOYEE
        UserType userType = UserType.EMPLOYEE;
        
        userService.createUser(request.getEmail(), request.getPassword(), name, userType);
        
        return ResponseEntity.ok(ApiResponse.success("Account created successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequest request) {
        if (!userService.validatePassword(request.getEmail(), request.getPassword())) {
            throw new CustomException("Invalid credentials");
        }

        User user = userService.findByEmail(request.getEmail());
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserType().name());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("name", user.getName());
        userInfo.put("email", user.getEmail());
        userInfo.put("userType", user.getUserType());

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", userInfo);
        response.put("expiresIn", 86400);

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        if (email == null || email.trim().isEmpty()) {
            throw new CustomException("Email is required");
        }

        // Verify user exists
        userService.findByEmail(email);
        otpService.generateAndSendPasswordResetOtp(email);

        return ResponseEntity.ok(ApiResponse.success("Password reset OTP sent"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String otp = request.get("otp");
        String newPassword = request.get("newPassword");

        if (email == null || otp == null || newPassword == null) {
            throw new CustomException("Email, OTP, and new password are required");
        }

        otpService.verifyOtp(email, otp);
        userService.updatePassword(email, newPassword);

        return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
    }
}