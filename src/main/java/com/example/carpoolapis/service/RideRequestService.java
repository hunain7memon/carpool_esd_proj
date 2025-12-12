package com.example.carpoolapis.service;

import com.example.carpoolapis.models.LocationFilter;
import com.example.carpoolapis.models.RideDetail;
import com.example.carpoolapis.models.RideRequest;
import com.example.carpoolapis.repository.RideDetailRepository;
import com.example.carpoolapis.repository.RideRequestRepository;
import com.example.carpoolapis.dto.BookRideRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RideRequestService {
    
    @Autowired
    private RideRequestRepository rideRequestRepository;
    
    @Autowired
    private RideDetailRepository rideDetailRepository;
    
    @Autowired
    private LocationFilterService locationFilterService;
    
    @Autowired
    private RideHistoryService rideHistoryService;  // Add this
    
    @Transactional
    public RideRequest bookRide(Integer requesterId, BookRideRequest request) {
        // Check if ride exists
        Optional<RideDetail> rideOptional = rideDetailRepository.findById(request.getRideId());
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }
        
        RideDetail ride = rideOptional.get();
        
        // Check if user is trying to book their own ride
        if (ride.getUserId().equals(requesterId)) {
            throw new RuntimeException("You cannot book your own ride");
        }
        
        // Check if ride has available seats
        if (ride.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available for this ride");
        }
        
        // Check if user already requested this ride
        if (rideRequestRepository.existsByRideIdAndRequesterId(request.getRideId(), requesterId)) {
            throw new RuntimeException("You have already requested this ride");
        }
        
        // Create location filter for this booking
        LocationFilter savedLocation = locationFilterService.createLocationFilter(
            requesterId, 
            new com.example.carpoolapis.dto.LocationFilterRequest(
                request.getPickupLocation(), 
                request.getDropLocation()
            )
        );
        
        // Create ride request
        RideRequest rideRequest = RideRequest.builder()
                .rideId(request.getRideId())
                .driverId(ride.getUserId())
                .requesterId(requesterId)
                .locationId(savedLocation.getFilterId())
                .status("PENDING")
                .build();
        
        RideRequest savedRequest = rideRequestRepository.save(rideRequest);
        
        // ✅ CREATE HISTORY FOR REQUESTED RIDE
        rideHistoryService.createHistoryForRequest(
            request.getRideId(), 
            ride.getUserId(), 
            requesterId, 
            savedRequest.getRequestId()
        );
        
        return savedRequest;
    }
    
    @Transactional
    public RideRequest acceptRequest(Integer driverId, Integer requestId) {
        Optional<RideRequest> requestOptional = rideRequestRepository.findByRequestIdAndDriverId(requestId, driverId);
        
        if (requestOptional.isEmpty()) {
            throw new RuntimeException("Request not found or you don't have permission");
        }
        
        RideRequest rideRequest = requestOptional.get();
        
        if (!rideRequest.getStatus().equals("PENDING")) {
            throw new RuntimeException("Request has already been " + rideRequest.getStatus().toLowerCase());
        }
        
        // Check if ride still has available seats
        Optional<RideDetail> rideOptional = rideDetailRepository.findById(rideRequest.getRideId());
        if (rideOptional.isEmpty()) {
            throw new RuntimeException("Ride not found");
        }
        
        RideDetail ride = rideOptional.get();
        if (ride.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }
        
        // Update request status
        rideRequest.setStatus("ACCEPTED");
        
        // Decrease available seats
        ride.setAvailableSeats(ride.getAvailableSeats() - 1);
        rideDetailRepository.save(ride);
        
        RideRequest savedRequest = rideRequestRepository.save(rideRequest);
        
        // ✅ CREATE HISTORY FOR ACCEPTED RIDE
        rideHistoryService.createHistoryForAcceptedRide(
            rideRequest.getRideId(), 
            driverId, 
            rideRequest.getRequesterId(), 
            requestId
        );
        
        return savedRequest;
    }
    
    @Transactional
    public RideRequest rejectRequest(Integer driverId, Integer requestId) {
        Optional<RideRequest> requestOptional = rideRequestRepository.findByRequestIdAndDriverId(requestId, driverId);
        
        if (requestOptional.isEmpty()) {
            throw new RuntimeException("Request not found or you don't have permission");
        }
        
        RideRequest rideRequest = requestOptional.get();
        
        if (!rideRequest.getStatus().equals("PENDING")) {
            throw new RuntimeException("Request has already been " + rideRequest.getStatus().toLowerCase());
        }
        
        rideRequest.setStatus("REJECTED");
        
        return rideRequestRepository.save(rideRequest);
    }
    
    @Transactional
    public RideRequest cancelRequest(Integer requesterId, Integer requestId) {
        Optional<RideRequest> requestOptional = rideRequestRepository.findByRequestIdAndRequesterId(requestId, requesterId);
        
        if (requestOptional.isEmpty()) {
            throw new RuntimeException("Request not found or you don't have permission");
        }
        
        RideRequest rideRequest = requestOptional.get();
        
        if (rideRequest.getStatus().equals("ACCEPTED")) {
            // If request was accepted, restore the seat
            Optional<RideDetail> rideOptional = rideDetailRepository.findById(rideRequest.getRideId());
            if (rideOptional.isPresent()) {
                RideDetail ride = rideOptional.get();
                ride.setAvailableSeats(ride.getAvailableSeats() + 1);
                rideDetailRepository.save(ride);
            }
        }
        
        rideRequest.setStatus("CANCELLED");
        
        RideRequest savedRequest = rideRequestRepository.save(rideRequest);
        
        // ✅ CREATE HISTORY FOR CANCELLED RIDE
        rideHistoryService.createHistoryForCancelledRide(
            rideRequest.getRideId(), 
            rideRequest.getDriverId(), 
            requesterId, 
            requestId
        );
        
        return savedRequest;
    }
    
    public List<RideRequest> getMyRequests(Integer requesterId) {
        return rideRequestRepository.findByRequesterId(requesterId);
    }
    
    public List<RideRequest> getRequestsForMyRides(Integer driverId) {
        return rideRequestRepository.findByDriverId(driverId);
    }
    
    public List<RideRequest> getPendingRequestsForDriver(Integer driverId) {
        return rideRequestRepository.findByDriverIdAndStatus(driverId, "PENDING");
    }
    
    public List<RideRequest> getRequestsForRide(Integer rideId) {
        return rideRequestRepository.findByRideId(rideId);
    }
}