package com.example.smart_staffer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {

    private final RestTemplate restTemplate;
    
    @Value("${ai.endpoint.url}")
    private String aiEndpointUrl;

    public void uploadFileToAI(MultipartFile file, Long jobId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            });
            body.add("id", jobId);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(aiEndpointUrl, requestEntity, String.class);

            if (response.getStatusCode() != HttpStatus.OK) {
                throw new RuntimeException("AI service returned non-200 status: " + response.getStatusCode());
            }

            log.info("File uploaded to AI service successfully for job ID: {}", jobId);
        } catch (IOException e) {
            log.error("Failed to read file for AI upload", e);
            throw new RuntimeException("Failed to process file for AI upload", e);
        } catch (Exception e) {
            log.error("Failed to upload file to AI service", e);
            throw new RuntimeException("Failed to upload file to AI service", e);
        }
    }
}