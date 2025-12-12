package com.example.carpoolapis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleRequest {
    private String make;
    private String model;
    private Integer year;
    private String licensePlate;
    private String color;
    private Integer capacity;
    private String registrationNumber;
    private String insuranceNumber;
    private String vehicleType;
}