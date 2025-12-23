package com.example.smart_staffer.controller;

import com.example.smart_staffer.dto.ApiResponse;
import com.example.smart_staffer.service.S3Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class FileController {

    private final S3Service s3Service;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("File is required"));
        }

        String fileUrl = s3Service.uploadFile(file);
        Map<String, String> response = Map.of("fileUrl", fileUrl);
        
        return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", response));
    }
}