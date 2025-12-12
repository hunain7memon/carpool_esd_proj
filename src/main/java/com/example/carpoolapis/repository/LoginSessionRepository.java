package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.LoginSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LoginSessionRepository extends JpaRepository<LoginSession, Integer> {
    
    // Find active session for a user
    Optional<LoginSession> findByUserIdAndStatus(Integer userId, String status);
    
    // Find all sessions for a user
    List<LoginSession> findByUserIdOrderByLoginTimeDesc(Integer userId);
    
    // Find all active sessions
    List<LoginSession> findByStatus(String status);
    
    // Check if user has active session
    boolean existsByUserIdAndStatus(Integer userId, String status);
}