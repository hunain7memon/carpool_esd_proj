package com.example.carpoolapis.service;

import com.example.carpoolapis.models.RideHistory;
import com.example.carpoolapis.repository.RideHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RideHistoryService {
    
    @Autowired
    private RideHistoryRepository rideHistoryRepository;
    
    @Transactional
    public RideHistory createHistoryForOfferedRide(Integer rideId, Integer driverId) {
        // When driver offers a ride, create history with driver as both driver and passenger
        // (or you can use a different logic based on your requirements)
        RideHistory history = RideHistory.builder()
                .rideId(rideId)
                .driverId(driverId)
                .passengerId(driverId)  // Driver is also listed as passenger for "OFFERED" status
                .requestId(null)
                .rideDate(LocalDateTime.now())
                .status("OFFERED")
                .build();
        
        return rideHistoryRepository.save(history);
    }
    
    @Transactional
    public RideHistory createHistoryForRequest(Integer rideId, Integer driverId, Integer passengerId, Integer requestId) {
        RideHistory history = RideHistory.builder()
                .rideId(rideId)
                .driverId(driverId)
                .passengerId(passengerId)
                .requestId(requestId)
                .rideDate(LocalDateTime.now())
                .status("REQUESTED")
                .build();
        
        return rideHistoryRepository.save(history);
    }
    
    @Transactional
    public RideHistory createHistoryForAcceptedRide(Integer rideId, Integer driverId, Integer passengerId, Integer requestId) {
        RideHistory history = RideHistory.builder()
                .rideId(rideId)
                .driverId(driverId)
                .passengerId(passengerId)
                .requestId(requestId)
                .rideDate(LocalDateTime.now())
                .status("ACCEPTED")
                .build();
        
        return rideHistoryRepository.save(history);
    }
    
    @Transactional
    public RideHistory createHistoryForCompletedRide(Integer rideId, Integer driverId, Integer passengerId, Integer requestId) {
        RideHistory history = RideHistory.builder()
                .rideId(rideId)
                .driverId(driverId)
                .passengerId(passengerId)
                .requestId(requestId)
                .rideDate(LocalDateTime.now())
                .status("COMPLETED")
                .build();
        
        return rideHistoryRepository.save(history);
    }
    
    @Transactional
    public RideHistory createHistoryForCancelledRide(Integer rideId, Integer driverId, Integer passengerId, Integer requestId) {
        RideHistory history = RideHistory.builder()
                .rideId(rideId)
                .driverId(driverId)
                .passengerId(passengerId)
                .requestId(requestId)
                .rideDate(LocalDateTime.now())
                .status("CANCELLED")
                .build();
        
        return rideHistoryRepository.save(history);
    }
    
    public List<RideHistory> getDriverHistory(Integer driverId) {
        return rideHistoryRepository.findByDriverId(driverId);
    }
    
    public List<RideHistory> getPassengerHistory(Integer passengerId) {
        return rideHistoryRepository.findByPassengerId(passengerId);
    }
    
    public List<RideHistory> getAllUserHistory(Integer userId) {
        return rideHistoryRepository.findAllByUserId(userId);
    }
    
    public List<RideHistory> getRideHistory(Integer rideId) {
        return rideHistoryRepository.findByRideId(rideId);
    }
    
    public long getDriverRideCount(Integer driverId) {
        return rideHistoryRepository.countByDriverId(driverId);
    }
    
    public long getPassengerRideCount(Integer passengerId) {
        return rideHistoryRepository.countByPassengerId(passengerId);
    }
}