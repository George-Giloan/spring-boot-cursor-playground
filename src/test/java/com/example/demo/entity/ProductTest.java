package com.example.demo.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Product Entity Tests")
class ProductTest {

    private Validator validator;
    private Product product;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        
        product = new Product();
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("99.99"));
        product.setStockQuantity(10);
        product.setCategory("Electronics");
    }

    @Test
    @DisplayName("Should create valid product with all required fields")
    void shouldCreateValidProduct() {
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertTrue(violations.isEmpty(), "Product should be valid with all required fields");
    }

    @Test
    @DisplayName("Should fail validation when name is blank")
    void shouldFailValidationWhenNameIsBlank() {
        product.setName("");
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("name") && 
                          v.getMessage().contains("required")));
    }

    @Test
    @DisplayName("Should fail validation when name is null")
    void shouldFailValidationWhenNameIsNull() {
        product.setName(null);
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("name") && 
                          v.getMessage().contains("required")));
    }

    @Test
    @DisplayName("Should fail validation when name is too short")
    void shouldFailValidationWhenNameIsTooShort() {
        product.setName("A");
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Should fail validation when name is too long")
    void shouldFailValidationWhenNameIsTooLong() {
        product.setName("A".repeat(101));
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("name")));
    }

    @Test
    @DisplayName("Should fail validation when price is null")
    void shouldFailValidationWhenPriceIsNull() {
        product.setPrice(null);
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("price") && 
                          v.getMessage().contains("required")));
    }

    @Test
    @DisplayName("Should fail validation when price is zero or negative")
    void shouldFailValidationWhenPriceIsZeroOrNegative() {
        product.setPrice(BigDecimal.ZERO);
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("price")));
    }

    @Test
    @DisplayName("Should pass validation when description is within limit")
    void shouldPassValidationWhenDescriptionIsWithinLimit() {
        product.setDescription("A".repeat(500));
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("Should fail validation when description exceeds limit")
    void shouldFailValidationWhenDescriptionExceedsLimit() {
        product.setDescription("A".repeat(501));
        Set<ConstraintViolation<Product>> violations = validator.validate(product);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("description")));
    }

    @Test
    @DisplayName("Should set timestamps in constructor")
    void shouldSetTimestampsInConstructor() {
        Product newProduct = new Product();
        
        assertNotNull(newProduct.getCreatedAt());
        assertNotNull(newProduct.getUpdatedAt());
        assertTrue(newProduct.getCreatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
        assertTrue(newProduct.getUpdatedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    @DisplayName("Should set timestamps in parameterized constructor")
    void shouldSetTimestampsInParameterizedConstructor() {
        Product newProduct = new Product("Test", "Description", new BigDecimal("50.00"), 5, "Category");
        
        assertNotNull(newProduct.getCreatedAt());
        assertNotNull(newProduct.getUpdatedAt());
        assertEquals("Test", newProduct.getName());
        assertEquals("Description", newProduct.getDescription());
        assertEquals(new BigDecimal("50.00"), newProduct.getPrice());
        assertEquals(Integer.valueOf(5), newProduct.getStockQuantity());
        assertEquals("Category", newProduct.getCategory());
    }

    @Test
    @DisplayName("Should update timestamp in preUpdate")
    void shouldUpdateTimestampInPreUpdate() throws InterruptedException {
        LocalDateTime originalUpdatedAt = product.getUpdatedAt();
        
        Thread.sleep(10); // Ensure time difference
        product.preUpdate();
        
        assertTrue(product.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    @DisplayName("Should handle getters and setters correctly")
    void shouldHandleGettersAndSettersCorrectly() {
        Long id = 1L;
        String name = "Updated Product";
        String description = "Updated Description";
        BigDecimal price = new BigDecimal("199.99");
        Integer stockQuantity = 20;
        String category = "Books";
        
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStockQuantity(stockQuantity);
        product.setCategory(category);
        
        assertEquals(id, product.getId());
        assertEquals(name, product.getName());
        assertEquals(description, product.getDescription());
        assertEquals(price, product.getPrice());
        assertEquals(stockQuantity, product.getStockQuantity());
        assertEquals(category, product.getCategory());
    }
}
