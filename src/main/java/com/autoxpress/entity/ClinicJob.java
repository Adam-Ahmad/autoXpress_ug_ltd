package com.autoxpress.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Hibernate JPA entity mapped to the {@code clinic_jobs} table in {@code autoxpress_db}.
 *
 * <p>Tracks vehicle service jobs registered at the AutoXpress Car Clinic, including
 * registration plate, service description, estimated cost, workflow status, and timestamp.</p>
 */
@Entity
@Table(name = "clinic_jobs")
public class ClinicJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vehicle_no", nullable = false, length = 20)
    private String vehicleNo;

    @Column(name = "service_type", nullable = false, length = 50)
    private String serviceType;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cost;

    @Column(length = 20)
    private String status = "Pending";

    @Column(name = "job_date")
    private LocalDateTime jobDate;

    /** Default constructor required by JPA/Hibernate. */
    public ClinicJob() {
    }

    /** Convenience constructor for registering a new Car Clinic service job. */
    public ClinicJob(String vehicleNo, String serviceType, BigDecimal cost) {
        this.vehicleNo = vehicleNo;
        this.serviceType = serviceType;
        this.cost = cost;
        this.status = "Pending";
    }

    /** Ensures default status and registration timestamp are populated on insert. */
    @PrePersist
    protected void onCreate() {
        if (status == null || status.isBlank()) {
            status = "Pending";
        }
        if (jobDate == null) {
            jobDate = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVehicleNo() { return vehicleNo; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getJobDate() { return jobDate; }
    public void setJobDate(LocalDateTime jobDate) { this.jobDate = jobDate; }
}
