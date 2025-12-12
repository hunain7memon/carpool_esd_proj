package com.example.carpoolapis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RideRequest {
    private Integer carId;
    private String toFast;
    private String routes;
    private BigDecimal fare;
    private Integer availableSeats;
    private String classTime;  // Format: "HH:mm" e.g., "09:00"
    private String leavingTime; // Format: "HH:mm" e.g., "08:30"
}