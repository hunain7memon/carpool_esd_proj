package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.RideDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RideDetailRepository extends JpaRepository<RideDetail, Integer> {
    
    List<RideDetail> findByUserId(Integer userId);
    
    List<RideDetail> findByCarId(Integer carId);
    
    Optional<RideDetail> findByRideIdAndUserId(Integer rideId, Integer userId);
    
    List<RideDetail> findByRoutesContainingIgnoreCase(String route);
    
    List<RideDetail> findByAvailableSeatsGreaterThan(Integer seats);
}