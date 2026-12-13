package com.autoxpress.repository;

import com.autoxpress.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Product} persistence and inventory queries.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Returns all products ordered from newest to oldest. */
    List<Product> findAllByOrderByIdDesc();

    /** Returns in-stock products alphabetically for the sales dropdown. */
    List<Product> findByStockGreaterThanOrderByNameAsc(int minStock);

    /** Returns low-stock products ordered from lowest stock first. */
    List<Product> findByStockLessThanEqualOrderByStockAscNameAsc(int maxStock);

    /**
     * Loads a product with a database write lock inside a transaction so concurrent
     * sales cannot oversell remaining stock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Product p WHERE p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

    /** Returns the sum of all units currently in inventory. */
    @Query("SELECT COALESCE(SUM(p.stock), 0) FROM Product p")
    long sumTotalStockUnits();

    /** Returns total inventory valuation based on cost price * stock. */
    @Query("SELECT COALESCE(SUM(p.costPrice * p.stock), 0) FROM Product p")
    BigDecimal sumInventoryCostValue();
}
