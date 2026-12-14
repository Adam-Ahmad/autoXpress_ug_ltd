package com.autoxpress.service;

import com.autoxpress.entity.Product;
import com.autoxpress.repository.ProductRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

//Business service for managing product inventory via Hibernate/JPA.
@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

//    Returns all products ordered from newest to oldest.
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAllByOrderByIdDesc();
    }

//   Returns only products with available stock ({@code stock > 0}).
    @Transactional(readOnly = true)
    public List<Product> getInStockProducts() {
        return productRepository.findByStockGreaterThanOrderByNameAsc(0);
    }

//     Registers and persists a new product record.
    @Transactional
    public Product addProduct(String name, String category, String type, String origin,
                              BigDecimal costPrice, BigDecimal resalePrice, int stock) {
        Product product = new Product(name, category, type, origin, costPrice, resalePrice, stock);
        return productRepository.save(product);
    }

//    Updates the stock quantity of an existing product inside a transaction.
    @Transactional
    public Product updateStock(Long productId, int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found with ID: " + productId));
        product.setStock(newStock);
        return productRepository.save(product);
    }
}
