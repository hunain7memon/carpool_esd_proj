package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverProfileRepository extends JpaRepository<DriverProfile, Integer> {
    
    // Find all rides by a specific driver
    List<DriverProfile> findByDriverId(Integer driverId);
    
    // Find driver for a specific ride
    Optional<DriverProfile> findByRideId(Integer rideId);
    
    // Check if user is a driver
    boolean existsByDriverId(Integer driverId);
    
    // Count total rides offered by driver
    long countByDriverId(Integer driverId);
}