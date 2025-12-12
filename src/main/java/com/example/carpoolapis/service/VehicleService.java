package com.example.carpoolapis.service;

import com.example.carpoolapis.models.Vehicle;
import com.example.carpoolapis.repository.VehicleRepository;
import com.example.carpoolapis.dto.VehicleRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VehicleService {
    
    @Autowired
    private VehicleRepository vehicleRepository;
    
    @Transactional
    public Vehicle registerVehicle(Integer userId, VehicleRequest request) {
        // Check if license plate already exists
        if (vehicleRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new RuntimeException("Vehicle with this license plate already exists");
        }
        
        Vehicle vehicle = Vehicle.builder()
                .userId(userId)
                .make(request.getMake())
                .model(request.getModel())
                .year(request.getYear())
                .licensePlate(request.getLicensePlate())
                .color(request.getColor())
                .capacity(request.getCapacity())
                .registrationNumber(request.getRegistrationNumber())
                .insuranceNumber(request.getInsuranceNumber())
                .vehicleType(request.getVehicleType())
                .createdDate(LocalDateTime.now())
                .isActive(true)
                .build();
        
        return vehicleRepository.save(vehicle);
    }
    
    public List<Vehicle> getUserVehicles(Integer userId) {
        return vehicleRepository.findByUserId(userId);
    }
    
    public List<Vehicle> getUserActiveVehicles(Integer userId) {
        return vehicleRepository.findByUserIdAndIsActive(userId, true);
    }
    
    public Optional<Vehicle> getVehicleById(Integer vehicleId) {
        return vehicleRepository.findById(vehicleId);
    }
    
    @Transactional
    public Vehicle updateVehicle(Integer userId, Integer vehicleId, VehicleRequest request) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findByVehicleIdAndUserId(vehicleId, userId);
        
        if (vehicleOptional.isEmpty()) {
            throw new RuntimeException("Vehicle not found or you don't have permission");
        }
        
        Vehicle vehicle = vehicleOptional.get();
        
        // Check if changing license plate to one that already exists
        if (!vehicle.getLicensePlate().equals(request.getLicensePlate()) 
                && vehicleRepository.existsByLicensePlate(request.getLicensePlate())) {
            throw new RuntimeException("Vehicle with this license plate already exists");
        }
        
        vehicle.setMake(request.getMake());
        vehicle.setModel(request.getModel());
        vehicle.setYear(request.getYear());
        vehicle.setLicensePlate(request.getLicensePlate());
        vehicle.setColor(request.getColor());
        vehicle.setCapacity(request.getCapacity());
        vehicle.setRegistrationNumber(request.getRegistrationNumber());
        vehicle.setInsuranceNumber(request.getInsuranceNumber());
        vehicle.setVehicleType(request.getVehicleType());
        
        return vehicleRepository.save(vehicle);
    }
    
    @Transactional
    public void deactivateVehicle(Integer userId, Integer vehicleId) {
        Optional<Vehicle> vehicleOptional = vehicleRepository.findByVehicleIdAndUserId(vehicleId, userId);
        
        if (vehicleOptional.isEmpty()) {
            throw new RuntimeException("Vehicle not found or you don't have permission");
        }
        
        Vehicle vehicle = vehicleOptional.get();
        vehicle.setIsActive(false);
        vehicleRepository.save(vehicle);
    }
    
    public boolean userOwnsVehicle(Integer userId, Integer vehicleId) {
        return vehicleRepository.findByVehicleIdAndUserId(vehicleId, userId).isPresent();
    }
}