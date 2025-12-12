package com.example.carpoolapis.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "driverprofile")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriverProfile {
    
    @Id
    @Column(name = "ride_id")
    private Integer rideId;  // Use ride_id as primary key in JPA
    
    @Column(name = "driver_id", nullable = false)
    private Integer driverId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", insertable = false, updatable = false)
    private User driver;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_id", insertable = false, updatable = false)
    private RideDetail ride;
}