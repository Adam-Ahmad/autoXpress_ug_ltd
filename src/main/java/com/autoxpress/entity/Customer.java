package com.autoxpress.entity;

import jakarta.persistence.*;

/**
 * Hibernate JPA entity mapped to the {@code customers} table in {@code autoxpress_db}.
 *
 * <p>Stores both individual motorists and corporate/organization accounts.</p>
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(length = 20)
    private String phone;

    /** Default constructor required by JPA/Hibernate. */
    public Customer() {
    }

    /** Convenience constructor for creating a new customer record. */
    public Customer(String fullName, String type, String phone) {
        this.fullName = fullName;
        this.type = type;
        this.phone = phone;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
