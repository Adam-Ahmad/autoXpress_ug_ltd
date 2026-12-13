package com.autoxpress.service;

import com.autoxpress.entity.Product;
import com.autoxpress.repository.ClinicJobRepository;
import com.autoxpress.repository.CustomerRepository;
import com.autoxpress.repository.ProductRepository;
import com.autoxpress.repository.SaleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Business service that aggregates company-wide metrics across sales, inventory,
 * customers, and Car Clinic jobs using Hibernate/JPA queries.
 */
@Service
public class ReportService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final ClinicJobRepository clinicJobRepository;

    public ReportService(SaleRepository saleRepository,
                         ProductRepository productRepository,
                         CustomerRepository customerRepository,
                         ClinicJobRepository clinicJobRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.clinicJobRepository = clinicJobRepository;
    }

    /** Builds a complete snapshot of company performance inside a read-only transaction. */
    @Transactional(readOnly = true)
    public CompanyReportData generateCompanyReport() {
        long salesCount = saleRepository.count();
        BigDecimal totalRevenue = saleRepository.sumTotalRevenue();
        BigDecimal amountPaid = saleRepository.sumAmountPaid();
        BigDecimal creditDue = saleRepository.sumCreditDue();
        BigDecimal estimatedProfit = saleRepository.sumEstimatedProfit();

        long totalJobs = clinicJobRepository.count();
        BigDecimal clinicRevenue = clinicJobRepository.sumTotalRevenue();
        long activeJobs = clinicJobRepository.countActiveJobs();

        long productCount = productRepository.count();
        long totalUnitsInStock = productRepository.sumTotalStockUnits();
        BigDecimal inventoryStockValue = productRepository.sumInventoryCostValue();
        long customerCount = customerRepository.count();

        List<PaymentSummary> paymentBreakdown = new ArrayList<>();
        for (Object[] row : saleRepository.findPaymentMethodBreakdown()) {
            paymentBreakdown.add(new PaymentSummary(
                    String.valueOf(row[0]),
                    ((Number) row[1]).longValue(),
                    toBigDecimal(row[2]),
                    toBigDecimal(row[3])
            ));
        }

        List<TopProductSummary> topProducts = new ArrayList<>();
        for (Object[] row : saleRepository.findTopSellingProducts(PageRequest.of(0, 10))) {
            topProducts.add(new TopProductSummary(
                    String.valueOf(row[0]),
                    ((Number) row[1]).longValue(),
                    toBigDecimal(row[2]),
                    ((Number) row[3]).intValue()
            ));
        }

        List<ClinicStatusSummary> clinicBreakdown = new ArrayList<>();
        for (Object[] row : clinicJobRepository.findStatusBreakdown()) {
            clinicBreakdown.add(new ClinicStatusSummary(
                    String.valueOf(row[0]),
                    ((Number) row[1]).longValue(),
                    toBigDecimal(row[2])
            ));
        }

        List<Product> lowStockProducts = productRepository.findByStockLessThanEqualOrderByStockAscNameAsc(5);

        return new CompanyReportData(
                salesCount, totalRevenue, amountPaid, creditDue, estimatedProfit,
                totalJobs, clinicRevenue, activeJobs,
                productCount, totalUnitsInStock, inventoryStockValue, customerCount,
                paymentBreakdown, topProducts, clinicBreakdown, lowStockProducts
        );
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value instanceof BigDecimal bd) return bd;
        if (value instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        return BigDecimal.ZERO;
    }

    /** Immutable snapshot of all company KPIs and breakdown lists. */
    public record CompanyReportData(
            long salesCount,
            BigDecimal totalSalesRevenue,
            BigDecimal totalAmountPaid,
            BigDecimal totalCreditDue,
            BigDecimal estimatedProfit,
            long totalClinicJobs,
            BigDecimal totalClinicRevenue,
            long activeClinicJobs,
            long productCount,
            long totalUnitsInStock,
            BigDecimal inventoryStockValue,
            long customerCount,
            List<PaymentSummary> paymentBreakdown,
            List<TopProductSummary> topProducts,
            List<ClinicStatusSummary> clinicBreakdown,
            List<Product> lowStockProducts
    ) {}

    public record PaymentSummary(String paymentType, long salesCount, BigDecimal billed, BigDecimal paid) {}

    public record TopProductSummary(String productName, long unitsSold, BigDecimal revenue, int stockLeft) {}

    public record ClinicStatusSummary(String status, long jobCount, BigDecimal totalCost) {}
}
