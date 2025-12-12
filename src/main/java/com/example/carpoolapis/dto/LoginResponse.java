package com.example.carpoolapis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private boolean success;
    private String message;
    private Integer userId;
    private String nuId;
    private String name;
    private String email;
    private String token;
    private String tokenType = "Bearer";
    private Integer sessionId;  // Add session ID

    public LoginResponse(boolean success, String message, Integer userId, String nuId, String name, String email, String token, Integer sessionId) {
        this.success = success;
        this.message = message;
        this.userId = userId;
        this.nuId = nuId;
        this.name = name;
        this.email = email;
        this.token = token;
        this.tokenType = "Bearer";
        this.sessionId = sessionId;
    }
}