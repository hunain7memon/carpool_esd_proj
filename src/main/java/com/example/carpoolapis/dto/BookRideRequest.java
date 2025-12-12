package com.example.carpoolapis.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookRideRequest {
    private Integer rideId;
    private String pickupLocation;
    private String dropLocation;
}