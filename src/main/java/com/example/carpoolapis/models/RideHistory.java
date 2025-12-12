package com.example.carpoolapis.models;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RideHistory")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Integer historyId;
    
    @Column(name = "ride_id", nullable = false)
    private Integer rideId;
    
    @Column(name = "driver_id", nullable = false)
    private Integer driverId;
    
    @Column(name = "passenger_id", nullable = false)
    private Integer passengerId;
    
    @Column(name = "request_id")
    private Integer requestId;
    
    @Column(name = "ride_date")
    private LocalDateTime rideDate;
    
    @Column(name = "status", length = 50)
    private String status;  // OFFERED, REQUESTED, ACCEPTED, COMPLETED, CANCELLED
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_id", insertable = false, updatable = false)
    private RideDetail ride;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", insertable = false, updatable = false)
    private User driver;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", insertable = false, updatable = false)
    private User passenger;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", insertable = false, updatable = false)
    private RideRequest rideRequest;
}