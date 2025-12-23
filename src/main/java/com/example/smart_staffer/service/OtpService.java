package com.example.smart_staffer.service;

import com.example.smart_staffer.entity.OtpToken;
import com.example.smart_staffer.exception.CustomException;
import com.example.smart_staffer.repository.OtpTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final EmailService emailService;

    @Value("${app.otp.expiration}")
    private Long otpExpiration;

    @Value("${app.otp.length}")
    private Integer otpLength;

    @Transactional
    public void generateAndSendOtp(String email) {
        // Clean up expired tokens
        otpTokenRepository.deleteByEmailAndExpiresAtBefore(email, LocalDateTime.now());

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(otpExpiration / 1000);

        OtpToken otpToken = new OtpToken();
        otpToken.setEmail(email);
        otpToken.setToken(otp);
        otpToken.setExpiresAt(expiresAt);
        otpToken.setIsUsed(false);

        otpTokenRepository.save(otpToken);
        emailService.sendOtpEmail(email, otp);
    }

    @Transactional
    public void generateAndSendPasswordResetOtp(String email) {
        // Clean up expired tokens
        otpTokenRepository.deleteByEmailAndExpiresAtBefore(email, LocalDateTime.now());

        String otp = generateOtp();
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(otpExpiration / 1000);

        OtpToken otpToken = new OtpToken();
        otpToken.setEmail(email);
        otpToken.setToken(otp);
        otpToken.setExpiresAt(expiresAt);
        otpToken.setIsUsed(false);

        otpTokenRepository.save(otpToken);
        emailService.sendPasswordResetEmail(email, otp);
    }

    @Transactional
    public boolean verifyOtp(String email, String otp) {
        OtpToken otpToken = otpTokenRepository
                .findByEmailAndTokenAndIsUsedFalseAndExpiresAtAfter(email, otp, LocalDateTime.now())
                .orElseThrow(() -> new CustomException("Invalid or expired OTP"));

        otpToken.setIsUsed(true);
        otpTokenRepository.save(otpToken);
        return true;
    }

    private String generateOtp() {
        SecureRandom random = new SecureRandom();
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        return otp.toString();
    }
}