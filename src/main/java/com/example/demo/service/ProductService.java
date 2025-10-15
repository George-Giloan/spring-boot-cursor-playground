package com.example.demo.service;

import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repository.ProductRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductService {
    
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    @Autowired
    public ProductService(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }
    
    // Create a new product
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }
    
    // Create a product for a specific user
    public Product createProductForUser(Long userId, Product product) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        product.setUser(user);
        return productRepository.save(product);
    }
    
    // Get all products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    
    // Get all products with their users
    @Transactional(readOnly = true)
    public List<Product> getAllProductsWithUsers() {
        return productRepository.findAllWithUsers();
    }
    
    // Get product by ID
    @Transactional(readOnly = true)
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }
    
    // Get product by ID with user details
    @Transactional(readOnly = true)
    public Optional<Product> getProductByIdWithUser(Long id) {
        return productRepository.findByIdWithUser(id);
    }
    
    // Update product
    public Product updateProduct(Long id, Product updatedProduct) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setName(updatedProduct.getName());
                    product.setDescription(updatedProduct.getDescription());
                    product.setPrice(updatedProduct.getPrice());
                    product.setStockQuantity(updatedProduct.getStockQuantity());
                    product.setCategory(updatedProduct.getCategory());
                    product.preUpdate(); // Update the updatedAt timestamp
                    
                    return productRepository.save(product);
                })
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
    
    // Delete product
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }
    
    // Search products by name
    @Transactional(readOnly = true)
    public List<Product> searchProductsByName(String name) {
        return productRepository.findByNameContainingIgnoreCase(name);
    }
    
    // Search products by name or description
    @Transactional(readOnly = true)
    public List<Product> searchProductsByNameOrDescription(String keyword) {
        return productRepository.searchByNameOrDescription(keyword);
    }
    
    // Get products by category
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }
    
    // Get products by price range
    @Transactional(readOnly = true)
    public List<Product> getProductsByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice);
    }
    
    // Get products with low stock
    @Transactional(readOnly = true)
    public List<Product> getProductsWithLowStock(Integer quantity) {
        return productRepository.findByStockQuantityLessThan(quantity);
    }
    
    // Get products by user
    @Transactional(readOnly = true)
    public List<Product> getProductsByUser(Long userId) {
        return productRepository.findByUserId(userId);
    }
    
    // Get products by user and category
    @Transactional(readOnly = true)
    public List<Product> getProductsByUserAndCategory(Long userId, String category) {
        return productRepository.findByUserIdAndCategory(userId, category);
    }
    
    // Update product stock
    public Product updateProductStock(Long id, Integer newStockQuantity) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setStockQuantity(newStockQuantity);
                    product.preUpdate();
                    return productRepository.save(product);
                })
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
    
    // Reduce product stock (for purchases)
    public Product reduceProductStock(Long id, Integer quantityToReduce) {
        return productRepository.findById(id)
                .map(product -> {
                    if (product.getStockQuantity() < quantityToReduce) {
                        throw new RuntimeException("Insufficient stock. Available: " + product.getStockQuantity() + ", Requested: " + quantityToReduce);
                    }
                    product.setStockQuantity(product.getStockQuantity() - quantityToReduce);
                    product.preUpdate();
                    return productRepository.save(product);
                })
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }
}
