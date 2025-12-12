package com.example.carpoolapis.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "riderequest")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RideRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "request_id")
    private Integer requestId;
    
    @Column(name = "ride_id", nullable = false)
    private Integer rideId;
    
    @Column(name = "driver_id", nullable = false)
    private Integer driverId;
    
    @Column(name = "requester_id", nullable = false)
    private Integer requesterId;
    
    @Column(name = "location_id", nullable = false)
    private Integer locationId;
    
    @Column(name = "status", nullable = false, length = 50)
    private String status;  // PENDING, ACCEPTED, REJECTED, CANCELLED
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_id", insertable = false, updatable = false)
    private RideDetail ride;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", insertable = false, updatable = false)
    private User driver;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", insertable = false, updatable = false)
    private User requester;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", insertable = false, updatable = false)
    private LocationFilter locationFilter;
}