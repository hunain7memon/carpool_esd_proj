package com.example.carpoolapis.service;

import com.example.carpoolapis.models.LoginSession;
import com.example.carpoolapis.repository.LoginSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LoginSessionService {

    @Autowired
    private LoginSessionRepository loginSessionRepository;

    /**
     * Create a new login session
     */
    @Transactional
    public LoginSession createSession(Integer userId) {
        // Check if user already has an active session
        Optional<LoginSession> existingSession = loginSessionRepository.findByUserIdAndStatus(userId, "ACTIVE");
        
        if (existingSession.isPresent()) {
            // End the previous session first
            endSession(existingSession.get().getSessionId());
        }

        LoginSession session = LoginSession.builder()
                .userId(userId)
                .loginTime(LocalDateTime.now())
                .status("ACTIVE")
                .build();

        return loginSessionRepository.save(session);
    }

    /**
     * End a login session (logout)
     */
    @Transactional
    public LoginSession endSession(Integer sessionId) {
        Optional<LoginSession> sessionOptional = loginSessionRepository.findById(sessionId);
        
        if (sessionOptional.isPresent()) {
            LoginSession session = sessionOptional.get();
            session.setLogoutTime(LocalDateTime.now());
            session.setStatus("INACTIVE");
            return loginSessionRepository.save(session);
        }
        
        throw new RuntimeException("Session not found");
    }

    /**
     * End session by user ID
     */
    @Transactional
    public void endSessionByUserId(Integer userId) {
        Optional<LoginSession> activeSession = loginSessionRepository.findByUserIdAndStatus(userId, "ACTIVE");
        
        if (activeSession.isPresent()) {
            LoginSession session = activeSession.get();
            session.setLogoutTime(LocalDateTime.now());
            session.setStatus("INACTIVE");
            loginSessionRepository.save(session);
        }
    }

    /**
     * Get active session for user
     */
    public Optional<LoginSession> getActiveSession(Integer userId) {
        return loginSessionRepository.findByUserIdAndStatus(userId, "ACTIVE");
    }

    /**
     * Get all sessions for a user
     */
    public List<LoginSession> getUserSessions(Integer userId) {
        return loginSessionRepository.findByUserIdOrderByLoginTimeDesc(userId);
    }

    /**
     * Check if user has active session
     */
    public boolean hasActiveSession(Integer userId) {
        return loginSessionRepository.existsByUserIdAndStatus(userId, "ACTIVE");
    }

    /**
     * Get all active sessions
     */
    public List<LoginSession> getAllActiveSessions() {
        return loginSessionRepository.findByStatus("ACTIVE");
    }
}