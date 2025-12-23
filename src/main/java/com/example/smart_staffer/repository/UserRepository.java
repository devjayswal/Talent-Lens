package com.example.smart_staffer.repository;

import com.example.smart_staffer.entity.User;
import com.example.smart_staffer.enums.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByEmailAndUserType(String email, UserType userType);
}