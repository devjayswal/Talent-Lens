package com.example.smart_staffer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendOtpEmail(String to, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AI Staffing Hub - Email Verification");
            message.setText("Your verification code is: " + otp + "\n\nThis code will expire in 5 minutes.");
            
            mailSender.send(message);
            log.info("OTP email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send OTP email to: {}", to, e);
            throw new RuntimeException("Failed to send email");
        }
    }

    public void sendPasswordResetEmail(String to, String otp) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AI Staffing Hub - Password Reset");
            message.setText("Your password reset code is: " + otp + "\n\nThis code will expire in 5 minutes.");
            
            mailSender.send(message);
            log.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
            throw new RuntimeException("Failed to send email");
        }
    }

    public void sendBulkNotificationEmail(String to, String emailBody) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("AI Staffing Hub - Notification");
            message.setText(emailBody);
            
            mailSender.send(message);
            log.info("Bulk notification email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send bulk notification email to: {}", to, e);
            throw new RuntimeException("Failed to send email");
        }
    }
}