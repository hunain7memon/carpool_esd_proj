package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.RideHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RideHistoryRepository extends JpaRepository<RideHistory, Integer> {
    // Find all history for a specific ride
    List<RideHistory> findByRideId(Integer rideId);
    
    // Find all rides offered by a driver
    List<RideHistory> findByDriverId(Integer driverId);
    
    // Find all rides taken by a passenger
    List<RideHistory> findByPassengerId(Integer passengerId);
    
    // Find history by status
    List<RideHistory> findByStatus(String status);
    
    // Find driver's ride history by status
    List<RideHistory> findByDriverIdAndStatus(Integer driverId, String status);
    
    // Find passenger's ride history by status
    List<RideHistory> findByPassengerIdAndStatus(Integer passengerId, String status);
    
    // Find rides where user was either driver or passenger
    @Query("SELECT h FROM RideHistory h WHERE h.driverId = :userId OR h.passengerId = :userId")
    List<RideHistory> findAllByUserId(@Param("userId") Integer userId);
    
    // Count rides offered by driver
    long countByDriverId(Integer driverId);
    
    // Count rides taken by passenger
    long countByPassengerId(Integer passengerId);
    
    // Check if history exists for a request
    boolean existsByRequestId(Integer requestId);
}

