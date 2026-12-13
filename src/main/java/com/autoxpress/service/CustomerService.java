package com.autoxpress.service;

import com.autoxpress.entity.Customer;
import com.autoxpress.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business service for managing AutoXpress customers via Hibernate/JPA.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /** Returns all customers ordered from newest to oldest for the directory table. */
    @Transactional(readOnly = true)
    public List<Customer> getAllCustomersNewestFirst() {
        return customerRepository.findAllByOrderByIdDesc();
    }

    /** Returns all customers alphabetically for dropdown selection. */
    @Transactional(readOnly = true)
    public List<Customer> getAllCustomersAlphabetical() {
        return customerRepository.findAllByOrderByFullNameAsc();
    }

    /** Persists a new customer record. */
    @Transactional
    public Customer addCustomer(String fullName, String type, String phone) {
        String normalizedPhone = (phone == null || phone.isBlank()) ? null : phone.trim();
        Customer customer = new Customer(fullName.trim(), type, normalizedPhone);
        return customerRepository.save(customer);
    }
}
