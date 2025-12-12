package com.example.carpoolapis.models;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "ridedetail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideDetail {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ride_id")
    private Integer rideId;
    
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Column(name = "car_id", nullable = false)
    private Integer carId;
    
    @Column(name = "to_fast", nullable = false)
    private String toFast;
    
    @Column(name = "routes", nullable = false)
    private String routes;
    
    @Column(name = "fare", nullable = false, precision = 10, scale = 2)
    private BigDecimal fare;
    
    @Column(name = "available_seats", nullable = false)
    private Integer availableSeats;
    
    @Column(name = "class_time", nullable = false)
    private LocalTime classTime;
    
    @Column(name = "leaving_time", nullable = false)
    private LocalTime leavingTime;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", insertable = false, updatable = false)
    private Vehicle vehicle;
}