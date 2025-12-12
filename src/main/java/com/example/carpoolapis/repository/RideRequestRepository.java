package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.RideRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RideRequestRepository extends JpaRepository<RideRequest, Integer> {
    
    // Find all requests by requester (passenger)
    List<RideRequest> findByRequesterId(Integer requesterId);
    
    // Find all requests for a specific ride
    List<RideRequest> findByRideId(Integer rideId);
    
    // Find all requests received by driver
    List<RideRequest> findByDriverId(Integer driverId);
    
    // Find requests by status
    List<RideRequest> findByStatus(String status);
    
    // Find specific request by requester
    Optional<RideRequest> findByRequestIdAndRequesterId(Integer requestId, Integer requesterId);
    
    // Find specific request by driver
    Optional<RideRequest> findByRequestIdAndDriverId(Integer requestId, Integer driverId);
    
    // Check if user already requested this ride
    boolean existsByRideIdAndRequesterId(Integer rideId, Integer requesterId);
    
    // Find requests by driver and status
    List<RideRequest> findByDriverIdAndStatus(Integer driverId, String status);
    
    // Find requests by requester and status
    List<RideRequest> findByRequesterIdAndStatus(Integer requesterId, String status);
}