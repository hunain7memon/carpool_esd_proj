package com.example.carpoolapis.service;

import com.example.carpoolapis.models.LocationFilter;
import com.example.carpoolapis.repository.LocationFilterRepository;
import com.example.carpoolapis.dto.LocationFilterRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class LocationFilterService {
    
    @Autowired
    private LocationFilterRepository locationFilterRepository;
    
    @Transactional
    public LocationFilter createLocationFilter(Integer userId, LocationFilterRequest request) {
        LocationFilter locationFilter = LocationFilter.builder()
                .userId(userId)
                .pickupLocation(request.getPickupLocation())
                .dropLocation(request.getDropLocation())
                .build();
        
        return locationFilterRepository.save(locationFilter);
    }
    
    public List<LocationFilter> getUserLocationFilters(Integer userId) {
        return locationFilterRepository.findByUserId(userId);
    }
    
    public Optional<LocationFilter> getLocationFilterById(Integer filterId) {
        return locationFilterRepository.findById(filterId);
    }
    
    @Transactional
    public LocationFilter updateLocationFilter(Integer userId, Integer filterId, LocationFilterRequest request) {
        Optional<LocationFilter> filterOptional = locationFilterRepository.findByFilterIdAndUserId(filterId, userId);
        
        if (filterOptional.isEmpty()) {
            throw new RuntimeException("Location filter not found or you don't have permission");
        }
        
        LocationFilter filter = filterOptional.get();
        filter.setPickupLocation(request.getPickupLocation());
        filter.setDropLocation(request.getDropLocation());
        
        return locationFilterRepository.save(filter);
    }
    
    @Transactional
    public void deleteLocationFilter(Integer userId, Integer filterId) {
        Optional<LocationFilter> filterOptional = locationFilterRepository.findByFilterIdAndUserId(filterId, userId);
        
        if (filterOptional.isEmpty()) {
            throw new RuntimeException("Location filter not found or you don't have permission");
        }
        
        locationFilterRepository.delete(filterOptional.get());
    }
}