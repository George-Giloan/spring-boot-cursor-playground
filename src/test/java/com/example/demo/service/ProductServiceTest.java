package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setFirstName("John");
        user.setLastName("Doe");

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Test Description");
        product.setPrice(new BigDecimal("99.99"));
        product.setStockQuantity(10);
        product.setCategory("Electronics");
        product.setUser(user);
    }

    @Test
    @DisplayName("Should create product successfully")
    void shouldCreateProductSuccessfully() {
        // Given
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.createProduct(product);

        // Then
        assertNotNull(result);
        assertEquals(product.getId(), result.getId());
        assertEquals(product.getName(), result.getName());
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should create product for user successfully")
    void shouldCreateProductForUserSuccessfully() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.createProductForUser(1L, product);

        // Then
        assertNotNull(result);
        assertEquals(user, result.getUser());
        verify(userRepository).findById(1L);
        verify(productRepository).save(product);
    }

    @Test
    @DisplayName("Should throw exception when user not found for product creation")
    void shouldThrowExceptionWhenUserNotFoundForProductCreation() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.createProductForUser(1L, product));
        
        assertEquals("User not found with id: 1", exception.getMessage());
        verify(userRepository).findById(1L);
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should get all products successfully")
    void shouldGetAllProductsSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findAll()).thenReturn(products);

        // When
        List<Product> result = productService.getAllProducts();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findAll();
    }

    @Test
    @DisplayName("Should get all products with users successfully")
    void shouldGetAllProductsWithUsersSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findAllWithUsers()).thenReturn(products);

        // When
        List<Product> result = productService.getAllProductsWithUsers();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findAllWithUsers();
    }

    @Test
    @DisplayName("Should get product by id successfully")
    void shouldGetProductByIdSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When
        Optional<Product> result = productService.getProductById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(product, result.get());
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("Should return empty when product not found by id")
    void shouldReturnEmptyWhenProductNotFoundById() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When
        Optional<Product> result = productService.getProductById(1L);

        // Then
        assertFalse(result.isPresent());
        verify(productRepository).findById(1L);
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() {
        // Given
        Product updatedProduct = new Product();
        updatedProduct.setName("Updated Product");
        updatedProduct.setDescription("Updated Description");
        updatedProduct.setPrice(new BigDecimal("199.99"));
        updatedProduct.setStockQuantity(20);
        updatedProduct.setCategory("Books");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.updateProduct(1L, updatedProduct);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent product")
    void shouldThrowExceptionWhenUpdatingNonExistentProduct() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.updateProduct(1L, product));
        
        assertEquals("Product not found with id: 1", exception.getMessage());
        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() {
        // Given
        when(productRepository.existsById(1L)).thenReturn(true);

        // When
        productService.deleteProduct(1L);

        // Then
        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception when deleting non-existent product")
    void shouldThrowExceptionWhenDeletingNonExistentProduct() {
        // Given
        when(productRepository.existsById(1L)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.deleteProduct(1L));
        
        assertEquals("Product not found with id: 1", exception.getMessage());
        verify(productRepository).existsById(1L);
        verify(productRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("Should search products by name successfully")
    void shouldSearchProductsByNameSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByNameContainingIgnoreCase("Test")).thenReturn(products);

        // When
        List<Product> result = productService.searchProductsByName("Test");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByNameContainingIgnoreCase("Test");
    }

    @Test
    @DisplayName("Should search products by name or description successfully")
    void shouldSearchProductsByNameOrDescriptionSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.searchByNameOrDescription("keyword")).thenReturn(products);

        // When
        List<Product> result = productService.searchProductsByNameOrDescription("keyword");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).searchByNameOrDescription("keyword");
    }

    @Test
    @DisplayName("Should get products by category successfully")
    void shouldGetProductsByCategorySuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByCategory("Electronics")).thenReturn(products);

        // When
        List<Product> result = productService.getProductsByCategory("Electronics");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByCategory("Electronics");
    }

    @Test
    @DisplayName("Should get products by price range successfully")
    void shouldGetProductsByPriceRangeSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        BigDecimal minPrice = new BigDecimal("50.00");
        BigDecimal maxPrice = new BigDecimal("150.00");
        when(productRepository.findByPriceBetween(minPrice, maxPrice)).thenReturn(products);

        // When
        List<Product> result = productService.getProductsByPriceRange(minPrice, maxPrice);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByPriceBetween(minPrice, maxPrice);
    }

    @Test
    @DisplayName("Should get products with low stock successfully")
    void shouldGetProductsWithLowStockSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByStockQuantityLessThan(15)).thenReturn(products);

        // When
        List<Product> result = productService.getProductsWithLowStock(15);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByStockQuantityLessThan(15);
    }

    @Test
    @DisplayName("Should get products by user successfully")
    void shouldGetProductsByUserSuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByUserId(1L)).thenReturn(products);

        // When
        List<Product> result = productService.getProductsByUser(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByUserId(1L);
    }

    @Test
    @DisplayName("Should get products by user and category successfully")
    void shouldGetProductsByUserAndCategorySuccessfully() {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productRepository.findByUserIdAndCategory(1L, "Electronics")).thenReturn(products);

        // When
        List<Product> result = productService.getProductsByUserAndCategory(1L, "Electronics");

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(product, result.get(0));
        verify(productRepository).findByUserIdAndCategory(1L, "Electronics");
    }

    @Test
    @DisplayName("Should update product stock successfully")
    void shouldUpdateProductStockSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.updateProductStock(1L, 25);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should reduce product stock successfully")
    void shouldReduceProductStockSuccessfully() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.reduceProductStock(1L, 5);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(1L);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when reducing stock exceeds available")
    void shouldThrowExceptionWhenReducingStockExceedsAvailable() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.reduceProductStock(1L, 15));
        
        assertEquals("Insufficient stock. Available: 10, Requested: 15", exception.getMessage());
        verify(productRepository).findById(1L);
        verify(productRepository, never()).save(any());
    }
}
