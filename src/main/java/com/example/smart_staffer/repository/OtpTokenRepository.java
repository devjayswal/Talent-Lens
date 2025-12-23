package com.example.smart_staffer.repository;

import com.example.smart_staffer.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findByEmailAndTokenAndIsUsedFalseAndExpiresAtAfter(
            String email, String token, LocalDateTime currentTime);
    void deleteByEmailAndExpiresAtBefore(String email, LocalDateTime currentTime);
}