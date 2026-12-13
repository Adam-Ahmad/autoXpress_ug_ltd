package com.autoxpress.repository;

import com.autoxpress.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Customer} records.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /** Returns all customers ordered from newest to oldest. */
    List<Customer> findAllByOrderByIdDesc();

    /** Returns all customers sorted alphabetically by full name. */
    List<Customer> findAllByOrderByFullNameAsc();
}
