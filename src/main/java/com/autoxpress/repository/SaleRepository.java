package com.autoxpress.repository;

import com.autoxpress.entity.Sale;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Sale} transactions and sales analytics queries.
 */
public interface SaleRepository extends JpaRepository<Sale, Long> {

    /**
     * Fetches all sales eagerly with their associated {@code customer} and {@code product}
     * in a single query to avoid N+1 lazy-loading queries in the UI.
     */
    @Query("SELECT s FROM Sale s LEFT JOIN FETCH s.customer JOIN FETCH s.product ORDER BY s.saleDate DESC, s.id DESC")
    List<Sale> findAllWithDetails();

    /**
     * Fetches a single sale with its customer and product details for invoice generation.
     */
    @Query("SELECT s FROM Sale s LEFT JOIN FETCH s.customer JOIN FETCH s.product WHERE s.id = :id")
    Optional<Sale> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT COALESCE(SUM(s.totalAmount), 0) FROM Sale s")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COALESCE(SUM(s.amountPaid), 0) FROM Sale s")
    BigDecimal sumAmountPaid();

    @Query("SELECT COALESCE(SUM(CASE WHEN s.totalAmount > s.amountPaid THEN (s.totalAmount - s.amountPaid) ELSE 0 END), 0) FROM Sale s")
    BigDecimal sumCreditDue();

    @Query("SELECT COALESCE(SUM(s.quantity * (p.resalePrice - p.costPrice)), 0) FROM Sale s JOIN s.product p")
    BigDecimal sumEstimatedProfit();

    /** Returns rows of [paymentType, transactionCount, totalBilled, totalPaid]. */
    @Query("SELECT s.paymentType, COUNT(s), COALESCE(SUM(s.totalAmount), 0), COALESCE(SUM(s.amountPaid), 0) "
            + "FROM Sale s GROUP BY s.paymentType ORDER BY COALESCE(SUM(s.totalAmount), 0) DESC")
    List<Object[]> findPaymentMethodBreakdown();

    /** Returns rows of [productName, totalUnitsSold, totalRevenue, remainingStock]. */
    @Query("SELECT p.name, SUM(s.quantity), SUM(s.totalAmount), p.stock "
            + "FROM Sale s JOIN s.product p GROUP BY p.id, p.name, p.stock ORDER BY SUM(s.quantity) DESC")
    List<Object[]> findTopSellingProducts(Pageable pageable);
}
