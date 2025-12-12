package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Integer> {
    
    List<Vehicle> findByUserId(Integer userId);
    
    List<Vehicle> findByUserIdAndIsActive(Integer userId, Boolean isActive);
    
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    
    boolean existsByLicensePlate(String licensePlate);
    
    Optional<Vehicle> findByVehicleIdAndUserId(Integer vehicleId, Integer userId);
}