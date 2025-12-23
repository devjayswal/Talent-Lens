package com.example.smart_staffer.controller;

import com.example.smart_staffer.dto.ApiResponse;
import com.example.smart_staffer.entity.User;
import com.example.smart_staffer.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout() {
        // In a stateless JWT setup, logout is handled client-side by removing the token
        return ResponseEntity.ok(ApiResponse.success("Logged out successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCurrentUser(Authentication authentication) {
        User user = userService.findByEmail(authentication.getName());
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("name", user.getName());
        userInfo.put("email", user.getEmail());
        userInfo.put("userType", user.getUserType());
        
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", userInfo));
    }
}