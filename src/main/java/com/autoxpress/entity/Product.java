package com.autoxpress.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Hibernate JPA entity mapped to the {@code products} table in {@code autoxpress_db}.
 *
 * <p>Represents a tire or spare part stocked by AutoXpress Uganda Limited, including its
 * condition category ({@code New} / {@code Used}), type ({@code Tire} / {@code Spare Part}),
 * pricing in UGX, and available stock count.</p>
 */
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 50)
    private String origin;

    @Column(name = "cost_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "resale_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal resalePrice;

    @Column(nullable = false)
    private Integer stock = 0;

    /** Default constructor required by JPA/Hibernate. */
    public Product() {
    }

    /** Convenience constructor for creating a new product record. */
    public Product(String name, String category, String type, String origin,
                   BigDecimal costPrice, BigDecimal resalePrice, Integer stock) {
        this.name = name;
        this.category = category;
        this.type = type;
        this.origin = origin;
        this.costPrice = costPrice;
        this.resalePrice = resalePrice;
        this.stock = stock != null ? stock : 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }

    public BigDecimal getResalePrice() { return resalePrice; }
    public void setResalePrice(BigDecimal resalePrice) { this.resalePrice = resalePrice; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
}
