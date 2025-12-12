package com.example.carpoolapis.service;

import com.example.carpoolapis.models.DriverProfile;
import com.example.carpoolapis.models.RideDetail;
import com.example.carpoolapis.models.Vehicle;
import com.example.carpoolapis.repository.DriverProfileRepository;
import com.example.carpoolapis.repository.RideDetailRepository;
import com.example.carpoolapis.dto.RideRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class RideService {
    
    @Autowired
    private RideDetailRepository rideDetailRepository;
    
    @Autowired
    private VehicleService vehicleService;
    
    @Autowired
    private DriverProfileRepository driverProfileRepository;
    
    @Autowired
    private RideHistoryService rideHistoryService;  // Add this
    
    @Transactional
    public RideDetail offerRide(Integer userId, RideRequest request) {
        // Verify user owns the vehicle
        if (!vehicleService.userOwnsVehicle(userId, request.getCarId())) {
            throw new RuntimeException("You don't own this vehicle");
        }
        
        // Verify vehicle is active
        Optional<Vehicle> vehicleOptional = vehicleService.getVehicleById(request.getCarId());
        if (vehicleOptional.isEmpty() || !vehicleOptional.get().getIsActive()) {
            throw new RuntimeException("Vehicle not found or inactive");
        }
        
        Vehicle vehicle = vehicleOptional.get();
        
        // Verify available seats don't exceed vehicle capacity
        if (request.getAvailableSeats() > vehicle.getCapacity()) {
            throw new RuntimeException("Available seats cannot exceed vehicle capacity (" + vehicle.getCapacity() + ")");
        }
        
        // Parse time strings
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime classTime = LocalTime.parse(request.getClassTime(), formatter);
        LocalTime leavingTime = LocalTime.parse(request.getLeavingTime(), formatter);
        
        // Create ride
        RideDetail ride = RideDetail.builder()
                .userId(userId)
                .carId(request.getCarId())
                .toFast(request.getToFast())
                .routes(request.getRoutes())
                .fare(request.getFare())
                .availableSeats(request.getAvailableSeats())
                .classTime(classTime)
                .leavingTime(leavingTime)
                .build();
        
        RideDetail savedRide = rideDetailRepository.save(ride);
        
        // Create DriverProfile entry
        DriverProfile driverProfile = DriverProfile.builder()
                .rideId(savedRide.getRideId())
                .driverId(userId)
                .build();
        
        driverProfileRepository.save(driverProfile);
        
        // ✅ AUTO-CREATE HISTORY FOR OFFERED RIDE
        rideHistoryService.createHistoryForOfferedRide(savedRide.getRideId(), userId);
        
        return savedRide;
    }
    
    // ... rest of the methods remain the same
    
    public List<RideDetail> getUserRides(Integer userId) {
        return rideDetailRepository.findByUserId(userId);
    }
    
    public List<RideDetail> getAvailableRides() {
        return rideDetailRepository.findByAvailableSeatsGreaterThan(0);
    }
    
    public List<RideDetail> searchRidesByDestination(String destination) {
        return rideDetailRepository.findByRoutesContainingIgnoreCase(destination);
    }
    
    public Optional<RideDetail> getRideById(Integer rideId) {
        return rideDetailRepository.findById(rideId);
    }
    
    @Transactional
    public RideDetail updateRide(Integer userId, Integer rideId, RideRequest request) {
        Optional<RideDetail> rideOptional = rideDetailRepository.findByRideIdAndUserId(rideId, userId);
        
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found or you don't have permission");
        }
        
        RideDetail ride = rideOptional.get();
        
        // Verify user still owns the vehicle if changing it
        if (!ride.getCarId().equals(request.getCarId()) 
                && !vehicleService.userOwnsVehicle(userId, request.getCarId())) {
            throw new RuntimeException("You don't own this vehicle");
        }
        
        // Parse time strings
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime classTime = LocalTime.parse(request.getClassTime(), formatter);
        LocalTime leavingTime = LocalTime.parse(request.getLeavingTime(), formatter);
        
        ride.setCarId(request.getCarId());
        ride.setToFast(request.getToFast());
        ride.setRoutes(request.getRoutes());
        ride.setFare(request.getFare());
        ride.setAvailableSeats(request.getAvailableSeats());
        ride.setClassTime(classTime);
        ride.setLeavingTime(leavingTime);
        
        return rideDetailRepository.save(ride);
    }
    
    @Transactional
    public void deleteRide(Integer userId, Integer rideId) {
        Optional<RideDetail> rideOptional = rideDetailRepository.findByRideIdAndUserId(rideId, userId);
        
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found or you don't have permission");
        }
        
        rideDetailRepository.delete(rideOptional.get());
    }
    
    public Optional<DriverProfile> getDriverForRide(Integer rideId) {
        return driverProfileRepository.findByRideId(rideId);
    }
    
    public List<DriverProfile> getDriverRides(Integer driverId) {
        return driverProfileRepository.findByDriverId(driverId);
    }
    
    public boolean isDriver(Integer userId) {
        return driverProfileRepository.existsByDriverId(userId);
    }
    
    public long getTotalRidesByDriver(Integer driverId) {
        return driverProfileRepository.countByDriverId(driverId);
    }
}