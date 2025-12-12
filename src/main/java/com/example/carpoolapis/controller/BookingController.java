package com.example.carpoolapis.controller;

import com.example.carpoolapis.models.LocationFilter;
import com.example.carpoolapis.models.RideRequest;
import com.example.carpoolapis.service.LocationFilterService;
import com.example.carpoolapis.service.RideRequestService;
import com.example.carpoolapis.config.JwtUtil;
import com.example.carpoolapis.dto.BookRideRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/booking")
@CrossOrigin(origins = "*")
public class BookingController {
    
    @Autowired
    private RideRequestService rideRequestService;
    
    @Autowired
    private LocationFilterService locationFilterService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    // Book a ride
    @PostMapping("/book")
    public ResponseEntity<?> bookRide(@RequestBody BookRideRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideRequest rideRequest = rideRequestService.bookRide(userId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Ride request sent successfully");
            response.put("request", rideRequest);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Get my ride requests (as passenger)
    @GetMapping("/my-requests")
    public ResponseEntity<?> getMyRequests(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<RideRequest> requests = rideRequestService.getMyRequests(userId);
            
            return ResponseEntity.ok(Map.of("success", true, "requests", requests));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Get requests for my rides (as driver)
    @GetMapping("/requests-for-my-rides")
    public ResponseEntity<?> getRequestsForMyRides(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<RideRequest> requests = rideRequestService.getRequestsForMyRides(userId);
            
            return ResponseEntity.ok(Map.of("success", true, "requests", requests));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Get pending requests (as driver)
    @GetMapping("/pending-requests")
    public ResponseEntity<?> getPendingRequests(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<RideRequest> requests = rideRequestService.getPendingRequestsForDriver(userId);
            
            return ResponseEntity.ok(Map.of("success", true, "requests", requests));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Accept ride request (as driver)
    @PatchMapping("/accept/{requestId}")
    public ResponseEntity<?> acceptRequest(@PathVariable Integer requestId, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideRequest rideRequest = rideRequestService.acceptRequest(userId, requestId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Request accepted successfully",
                "request", rideRequest
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Reject ride request (as driver)
    @PatchMapping("/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(@PathVariable Integer requestId, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideRequest rideRequest = rideRequestService.rejectRequest(userId, requestId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Request rejected",
                "request", rideRequest
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Cancel ride request (as passenger)
    @PatchMapping("/cancel/{requestId}")
    public ResponseEntity<?> cancelRequest(@PathVariable Integer requestId, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideRequest rideRequest = rideRequestService.cancelRequest(userId, requestId);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Request cancelled successfully",
                "request", rideRequest
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    // Get my location filters
    @GetMapping("/location-filters")
    public ResponseEntity<?> getMyLocationFilters(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<LocationFilter> filters = locationFilterService.getUserLocationFilters(userId);
            
            return ResponseEntity.ok(Map.of("success", true, "filters", filters));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    private Integer extractUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                return jwtUtil.extractUserId(token);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}