package com.example.demo.repository;

import com.example.demo.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Find products by name containing (case insensitive)
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Find products by category
    List<Product> findByCategory(String category);
    
    // Find products by price range
    List<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);
    
    // Find products with low stock (less than specified quantity)
    List<Product> findByStockQuantityLessThan(Integer quantity);
    
    // Find products by user
    List<Product> findByUserId(Long userId);
    
    // Find products by user and category
    List<Product> findByUserIdAndCategory(Long userId, String category);
    
    // Custom query to find products with user details
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.user WHERE p.id = :productId")
    Optional<Product> findByIdWithUser(@Param("productId") Long productId);
    
    // Find all products with their users
    @Query("SELECT p FROM Product p LEFT JOIN FETCH p.user")
    List<Product> findAllWithUsers();
    
    // Search products by name or description
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByNameOrDescription(@Param("keyword") String keyword);
    
    // Find top products by price
    @Query("SELECT p FROM Product p ORDER BY p.price DESC")
    List<Product> findTopByPriceOrderByPriceDesc(@Param("limit") int limit);
}
