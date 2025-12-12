package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.LocationFilter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LocationFilterRepository extends JpaRepository<LocationFilter, Integer> {
    
    List<LocationFilter> findByUserId(Integer userId);
    
    Optional<LocationFilter> findByFilterIdAndUserId(Integer filterId, Integer userId);
}