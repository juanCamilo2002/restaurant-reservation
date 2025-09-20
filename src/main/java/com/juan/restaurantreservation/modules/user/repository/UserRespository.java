package com.juan.restaurantreservation.modules.user.repository;

import com.juan.restaurantreservation.modules.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRespository extends JpaRepository<User, UUID> {

    // find user by email
    Optional<User> findByEmail(String email);

    // Validate if email exists
    boolean existsByEmail(String email);

    // find user by phone
    Optional<User> findByPhone(String phone);
}
