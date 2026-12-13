package com.autoxpress.service;

import com.autoxpress.entity.Customer;
import com.autoxpress.entity.Product;
import com.autoxpress.entity.Sale;
import com.autoxpress.repository.CustomerRepository;
import com.autoxpress.repository.ProductRepository;
import com.autoxpress.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Transactional business service for recording sales and fetching invoice details.
 *
 * <p>Uses Spring's {@link Transactional} boundary and pessimistic row locking so
 * stock validation, sale persistence, and stock deduction execute atomically.</p>
 */
@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    public SaleService(SaleRepository saleRepository,
                       ProductRepository productRepository,
                       CustomerRepository customerRepository) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    /** Returns all sales with eagerly loaded product and customer details. */
    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {
        return saleRepository.findAllWithDetails();
    }

    /** Loads a single sale with full customer and product details for invoice display. */
    @Transactional(readOnly = true)
    public Sale getSaleForInvoice(Long saleId) {
        return saleRepository.findByIdWithDetails(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale record #" + saleId + " could not be found."));
    }

    /**
     * Records a new product sale and deducts inventory inside a single database transaction.
     *
     * @param productId   ID of the product being sold
     * @param customerId  optional customer ID ({@code null} or {@code <= 0} for walk-in guest)
     * @param quantity    number of units sold (must be positive)
     * @param paymentType payment method label (e.g., Cash, Mobile Money, Credit)
     * @param amountPaid  amount paid at time of sale
     * @return the persisted {@link Sale} including its generated ID
     */
    @Transactional
    public Sale recordSale(Long productId, Long customerId, int quantity,
                           String paymentType, BigDecimal amountPaid) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        // Lock the product row during the transaction to prevent concurrent overselling
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new IllegalArgumentException("Selected product was not found."));

        if (quantity > product.getStock()) {
            throw new IllegalStateException(
                    "Insufficient stock available. Current stock: " + product.getStock());
        }

        Customer customer = null;
        if (customerId != null && customerId > 0) {
            customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected customer was not found."));
        }

        BigDecimal totalAmount = product.getResalePrice().multiply(BigDecimal.valueOf(quantity));

        Sale sale = new Sale();
        sale.setProduct(product);
        sale.setCustomer(customer);
        sale.setQuantity(quantity);
        sale.setTotalAmount(totalAmount);
        sale.setPaymentType(paymentType);
        sale.setAmountPaid(amountPaid);

        // Deduct stock on the managed Hibernate entity (flushed automatically on commit)
        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        return saleRepository.save(sale);
    }
}
