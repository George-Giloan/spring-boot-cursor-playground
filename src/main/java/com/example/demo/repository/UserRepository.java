package com.example.demo.repository;

import com.example.demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Find user by username
    Optional<User> findByUsername(String username);
    
    // Find user by email
    Optional<User> findByEmail(String email);
    
    // Check if username exists
    boolean existsByUsername(String username);
    
    // Check if email exists
    boolean existsByEmail(String email);
    
    // Find users by first name containing (case insensitive)
    List<User> findByFirstNameContainingIgnoreCase(String firstName);
    
    // Find users by last name containing (case insensitive)
    List<User> findByLastNameContainingIgnoreCase(String lastName);
    
    // Custom query to find users with products
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.products WHERE u.id = :userId")
    Optional<User> findByIdWithProducts(@Param("userId") Long userId);
    
    // Find all users with their products
    @Query("SELECT DISTINCT u FROM User u LEFT JOIN FETCH u.products")
    List<User> findAllWithProducts();
}
