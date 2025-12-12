package com.example.carpoolapis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String nuId;
    private String name;
    private String phoneNumber;
    private String email;
    private String password;
}