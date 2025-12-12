package com.example.carpoolapis.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "locationfilter")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationFilter {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "filter_id")
    private Integer filterId;
    
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Column(name = "pickup_location")
    private String pickupLocation;
    
    @Column(name = "drop_location")
    private String dropLocation;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
}