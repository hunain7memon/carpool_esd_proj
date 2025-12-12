package com.example.carpoolapis.controller;

import com.example.carpoolapis.models.LoginSession;
import com.example.carpoolapis.service.LoginSessionService;
import com.example.carpoolapis.dto.LoginRequest;
import com.example.carpoolapis.dto.LoginResponse;
import com.example.carpoolapis.dto.RegisterRequest;
import com.example.carpoolapis.models.User;
import com.example.carpoolapis.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {
    
    @Autowired
    private AuthService authService;

    @Autowired
    private LoginSessionService loginSessionService;
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response = authService.login(loginRequest);
            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new LoginResponse(false, "An error occurred: " + e.getMessage(), 
                            null, null, null, null, null, null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "No token provided"));
        }
        
        String token = authHeader.substring(7);
        
        try {
            // Use authService to extract email, then get userId
            String email = authService.extractEmailFromToken(token);
            Optional<User> userOptional = authService.getUserByEmail(email);
            
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "User not found"));
            }
            
            Integer userId = userOptional.get().getUserId();
            
            // End the active session
            boolean success = authService.logout(userId, null);
            
            Map<String, Object> response = new HashMap<>();
            if (success) {
                response.put("success", true);
                response.put("message", "Logged out successfully");
                response.put("userId", userId);
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "No active session found");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "Logout failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest registerRequest) {
        try {
            User registeredUser = authService.register(registerRequest);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "User registered successfully");
            response.put("userId", registeredUser.getUserId());
            response.put("nuId", registeredUser.getNuId());
            response.put("name", registeredUser.getName());
            response.put("email", registeredUser.getEmail());
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("message", "An error occurred: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "No token provided"));
        }
        
        String token = authHeader.substring(7);
        
        try {
            String email = authService.extractEmailFromToken(token);
            Optional<User> userOptional = authService.getUserByEmail(email);
            
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("userId", user.getUserId());
                response.put("nuId", user.getNuId());
                response.put("name", user.getName());
                response.put("email", user.getEmail());
                response.put("phoneNumber", user.getPhoneNumber());
                response.put("hasActiveSession", authService.hasActiveSession(user.getUserId()));
                
                return ResponseEntity.ok(response);
            }
            
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Invalid token"));
        }
    }

    @GetMapping("/sessions/{userId}")
    public ResponseEntity<?> getUserSessions(@PathVariable Integer userId) {
        try {
            List<LoginSession> sessions = loginSessionService.getUserSessions(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("userId", userId);
            response.put("sessions", sessions);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching sessions: " + e.getMessage()));
        }
    }

    @GetMapping("/sessions/active/{userId}")
    public ResponseEntity<?> getActiveSession(@PathVariable Integer userId) {
        try {
            Optional<LoginSession> activeSession = loginSessionService.getActiveSession(userId);
            
            Map<String, Object> response = new HashMap<>();
            if (activeSession.isPresent()) {
                response.put("success", true);
                response.put("hasActiveSession", true);
                response.put("session", activeSession.get());
            } else {
                response.put("success", true);
                response.put("hasActiveSession", false);
                response.put("message", "No active session found");
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching active session: " + e.getMessage()));
        }
    }

    @GetMapping("/user/email/{email}")
    public ResponseEntity<?> getUserByEmail(@PathVariable String email) {
        return authService.getUserByEmail(email)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/user/nuid/{nuId}")
    public ResponseEntity<?> getUserByNuId(@PathVariable String nuId) {
        return authService.getUserByNuId(nuId)
                .map(user -> ResponseEntity.ok(user))
                .orElse(ResponseEntity.notFound().build());
    }
}