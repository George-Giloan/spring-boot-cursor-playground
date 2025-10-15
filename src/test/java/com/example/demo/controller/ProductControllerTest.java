package com.example.demo.controller;

import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    private Product product;
    private User user;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(productController).build();
        objectMapper = new ObjectMapper();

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
    void shouldCreateProductSuccessfully() throws Exception {
        // Given
        when(productService.createProduct(any(Product.class))).thenReturn(product);

        // When & Then
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"))
                .andExpect(jsonPath("$.price").value(99.99));

        verify(productService).createProduct(any(Product.class));
    }

    @Test
    @DisplayName("Should create product for user successfully")
    void shouldCreateProductForUserSuccessfully() throws Exception {
        // Given
        when(productService.createProductForUser(eq(1L), any(Product.class))).thenReturn(product);

        // When & Then
        mockMvc.perform(post("/api/products/user/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).createProductForUser(eq(1L), any(Product.class));
    }

    @Test
    @DisplayName("Should return bad request when creating product for non-existent user")
    void shouldReturnBadRequestWhenCreatingProductForNonExistentUser() throws Exception {
        // Given
        when(productService.createProductForUser(eq(1L), any(Product.class)))
                .thenThrow(new RuntimeException("User not found with id: 1"));

        // When & Then
        mockMvc.perform(post("/api/products/user/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("User not found with id: 1"));

        verify(productService).createProductForUser(eq(1L), any(Product.class));
    }

    @Test
    @DisplayName("Should get all products successfully")
    void shouldGetAllProductsSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getAllProducts()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).getAllProducts();
    }

    @Test
    @DisplayName("Should get all products with users when requested")
    void shouldGetAllProductsWithUsersWhenRequested() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getAllProductsWithUsers()).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products?withUsers=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1L));

        verify(productService).getAllProductsWithUsers();
    }

    @Test
    @DisplayName("Should get product by id successfully")
    void shouldGetProductByIdSuccessfully() throws Exception {
        // Given
        when(productService.getProductById(1L)).thenReturn(Optional.of(product));

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).getProductById(1L);
    }

    @Test
    @DisplayName("Should return not found when product does not exist")
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        // Given
        when(productService.getProductById(1L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found with id: 1"));

        verify(productService).getProductById(1L);
    }

    @Test
    @DisplayName("Should update product successfully")
    void shouldUpdateProductSuccessfully() throws Exception {
        // Given
        when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(product);

        // When & Then
        mockMvc.perform(put("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).updateProduct(eq(1L), any(Product.class));
    }

    @Test
    @DisplayName("Should return bad request when updating non-existent product")
    void shouldReturnBadRequestWhenUpdatingNonExistentProduct() throws Exception {
        // Given
        when(productService.updateProduct(eq(1L), any(Product.class)))
                .thenThrow(new RuntimeException("Product not found with id: 1"));

        // When & Then
        mockMvc.perform(put("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(product)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Product not found with id: 1"));

        verify(productService).updateProduct(eq(1L), any(Product.class));
    }

    @Test
    @DisplayName("Should delete product successfully")
    void shouldDeleteProductSuccessfully() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Product deleted successfully"));

        verify(productService).deleteProduct(1L);
    }

    @Test
    @DisplayName("Should return not found when deleting non-existent product")
    void shouldReturnNotFoundWhenDeletingNonExistentProduct() throws Exception {
        // Given
        doThrow(new RuntimeException("Product not found with id: 1"))
                .when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Product not found with id: 1"));

        verify(productService).deleteProduct(1L);
    }

    @Test
    @DisplayName("Should search products by name successfully")
    void shouldSearchProductsByNameSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.searchProductsByName("Test")).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/search/name?name=Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).searchProductsByName("Test");
    }

    @Test
    @DisplayName("Should search products by keyword successfully")
    void shouldSearchProductsByKeywordSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.searchProductsByNameOrDescription("keyword")).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/search?keyword=keyword"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).searchProductsByNameOrDescription("keyword");
    }

    @Test
    @DisplayName("Should get products by category successfully")
    void shouldGetProductsByCategorySuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getProductsByCategory("Electronics")).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/category/Electronics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].category").value("Electronics"));

        verify(productService).getProductsByCategory("Electronics");
    }

    @Test
    @DisplayName("Should get products by price range successfully")
    void shouldGetProductsByPriceRangeSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getProductsByPriceRange(any(BigDecimal.class), any(BigDecimal.class)))
                .thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/price-range?minPrice=50&maxPrice=150"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).getProductsByPriceRange(any(BigDecimal.class), any(BigDecimal.class));
    }

    @Test
    @DisplayName("Should get products with low stock successfully")
    void shouldGetProductsWithLowStockSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getProductsWithLowStock(15)).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/low-stock?quantity=15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).getProductsWithLowStock(15);
    }

    @Test
    @DisplayName("Should get products by user successfully")
    void shouldGetProductsByUserSuccessfully() throws Exception {
        // Given
        List<Product> products = Arrays.asList(product);
        when(productService.getProductsByUser(1L)).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Test Product"));

        verify(productService).getProductsByUser(1L);
    }

    @Test
    @DisplayName("Should update product stock successfully")
    void shouldUpdateProductStockSuccessfully() throws Exception {
        // Given
        when(productService.updateProductStock(1L, 25)).thenReturn(product);

        // When & Then
        mockMvc.perform(put("/api/products/1/stock?stockQuantity=25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).updateProductStock(1L, 25);
    }

    @Test
    @DisplayName("Should reduce product stock successfully")
    void shouldReduceProductStockSuccessfully() throws Exception {
        // Given
        when(productService.reduceProductStock(1L, 5)).thenReturn(product);

        // When & Then
        mockMvc.perform(put("/api/products/1/reduce-stock?quantity=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Test Product"));

        verify(productService).reduceProductStock(1L, 5);
    }
}
