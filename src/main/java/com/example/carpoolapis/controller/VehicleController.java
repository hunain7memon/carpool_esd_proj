package com.example.carpoolapis.controller;

import com.example.carpoolapis.models.Vehicle;
import com.example.carpoolapis.service.VehicleService;
import com.example.carpoolapis.config.JwtUtil;
import com.example.carpoolapis.dto.VehicleRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vehicle")
@CrossOrigin(origins = "*")
public class VehicleController {
    
    @Autowired
    private VehicleService vehicleService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerVehicle(@RequestBody VehicleRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            Vehicle vehicle = vehicleService.registerVehicle(userId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vehicle registered successfully");
            response.put("vehicle", vehicle);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/my-vehicles")
    public ResponseEntity<?> getMyVehicles(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<Vehicle> vehicles = vehicleService.getUserVehicles(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("vehicles", vehicles);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/my-vehicles/active")
    public ResponseEntity<?> getMyActiveVehicles(HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            List<Vehicle> vehicles = vehicleService.getUserActiveVehicles(userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("vehicles", vehicles);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{vehicleId}")
    public ResponseEntity<?> updateVehicle(@PathVariable Integer vehicleId, 
                                          @RequestBody VehicleRequest request, 
                                          HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            Vehicle vehicle = vehicleService.updateVehicle(userId, vehicleId, request);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Vehicle updated successfully");
            response.put("vehicle", vehicle);
            
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "An error occurred: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/{vehicleId}")
    public ResponseEntity<?> deactivateVehicle(@PathVariable Integer vehicleId, HttpServletRequest httpRequest) {
        try {
            Integer userId = extractUserIdFromToken(httpRequest);
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid token"));
            }
            
            vehicleService.deactivateVehicle(userId, vehicleId);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "Vehicle deactivated successfully"));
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
}