package com.example.carpoolapis.repository;

import com.example.carpoolapis.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    Optional<User> findByNuId(String nuId);
    boolean existsByEmail(String email);
    boolean existsByNuId(String nuId);
}