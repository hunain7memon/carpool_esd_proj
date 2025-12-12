package com.example.carpoolapis.controller;

import com.example.carpoolapis.models.RideDetail;
import com.example.carpoolapis.service.RideHistoryService;
import com.example.carpoolapis.service.RideService;
import com.example.carpoolapis.config.JwtUtil;
import com.example.carpoolapis.dto.RideRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ride")
@CrossOrigin(origins = "*")
public class RideController {
    
    @Autowired
    private RideService rideService;

    @Autowired
    private RideHistoryService rideHistoryService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/offer")
    public ResponseEntity<?> offerRide(@RequestBody RideRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideDetail ride = rideService.offerRide(userId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Ride offered successfully");
            response.put("ride", ride);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/my-rides")
    public ResponseEntity<?> getMyRides(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<RideDetail> rides = rideService.getUserRides(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rides", rides);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableRides() {
        try {
            List<RideDetail> rides = rideService.getAvailableRides();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rides", rides);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<?> searchRides(@RequestParam String destination) {
        try {
            List<RideDetail> rides = rideService.searchRidesByDestination(destination);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("rides", rides);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/{rideId}")
    public ResponseEntity<?> getRideById(@PathVariable Integer rideId) {
        try {
            return rideService.getRideById(rideId)
                    .map(ride -> ResponseEntity.ok(Map.of("success", true, "ride", ride)))
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("success", false, "message", "Ride not found")));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{rideId}")
    public ResponseEntity<?> updateRide(@PathVariable Integer rideId, 
                                       @RequestBody RideRequest request, 
                                       HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            RideDetail ride = rideService.updateRide(userId, rideId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Ride updated successfully");
            response.put("ride", ride);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{rideId}")
    public ResponseEntity<?> deleteRide(@PathVariable Integer rideId, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            rideService.deleteRide(userId, rideId);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "Ride deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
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

    // Add this to existing RideController

    @GetMapping("/history")
    public ResponseEntity<?> getMyRideHistory(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<com.example.carpoolapis.models.RideHistory> history = rideHistoryService.getAllUserHistory(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("totalRides", history.size());
            response.put("history", history);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }

    @GetMapping("/history/driver")
    public ResponseEntity<?> getMyDriverHistory(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<com.example.carpoolapis.models.RideHistory> history = rideHistoryService.getDriverHistory(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("totalRidesOffered", history.size());
            response.put("history", history);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }

    @GetMapping("/history/passenger")
    public ResponseEntity<?> getMyPassengerHistory(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<com.example.carpoolapis.models.RideHistory> history = rideHistoryService.getPassengerHistory(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("totalRidesTaken", history.size());
            response.put("history", history);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
}