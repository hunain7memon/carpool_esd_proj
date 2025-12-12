package com.example.carpoolapis.service;

import com.example.carpoolapis.models.LoginSession;
import com.example.carpoolapis.config.JwtUtil;
import com.example.carpoolapis.dto.LoginRequest;
import com.example.carpoolapis.dto.LoginResponse;
import com.example.carpoolapis.dto.RegisterRequest;
import com.example.carpoolapis.models.User;
import com.example.carpoolapis.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private LoginSessionService loginSessionService;
    
    @Transactional
    public LoginResponse login(LoginRequest loginRequest) {
        Optional<User> userOptional = userRepository.findByEmail(loginRequest.getEmail());
        
        if (userOptional.isEmpty()) {
            return new LoginResponse(false, "User not found", null, null, null, null, null, null);
        }
        
        User user = userOptional.get();
        
        // Verify password using BCrypt
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            return new LoginResponse(false, "Invalid credentials", null, null, null, null, null, null);
        }

        // Create login session
        LoginSession session = loginSessionService.createSession(user.getUserId());

        // Generate JWT Token (include session ID in claims if needed)
        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getNuId());
        
        return new LoginResponse(
            true, 
            "Login successful", 
            user.getUserId(), 
            user.getNuId(),
            user.getName(),
            user.getEmail(),
            token,
            session.getSessionId()
        );
    }

    @Transactional
    public boolean logout(Integer userId, Integer sessionId) {
        try {
            if (sessionId != null) {
                loginSessionService.endSession(sessionId);
            } else {
                loginSessionService.endSessionByUserId(userId);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public User register(RegisterRequest registerRequest) {
        // Check if email already exists
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        // Check if NU ID already exists
        if (userRepository.existsByNuId(registerRequest.getNuId())) {
            throw new RuntimeException("NU ID already exists");
        }
        
        // Create new user
        User user = new User();
        user.setNuId(registerRequest.getNuId());
        user.setName(registerRequest.getName());
        user.setPhoneNumber(registerRequest.getPhoneNumber());
        user.setEmail(registerRequest.getEmail());
        
        // Hash password using BCrypt
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        
        return userRepository.save(user);
    }
    
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Optional<User> getUserByNuId(String nuId) {
        return userRepository.findByNuId(nuId);
    }

    public boolean validateToken(String token, String email) {
        return jwtUtil.validateToken(token, email);
    }

    public String extractEmailFromToken(String token) {
        return jwtUtil.extractEmail(token);
    }

    public boolean hasActiveSession(Integer userId) {
        return loginSessionService.hasActiveSession(userId);
    }
}