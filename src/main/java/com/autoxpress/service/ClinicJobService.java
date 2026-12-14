package com.autoxpress.service;

import com.autoxpress.entity.ClinicJob;
import com.autoxpress.repository.ClinicJobRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

//Business service for managing Car Clinic service jobs via Hibernate/JPA.
@Service
public class ClinicJobService {

    private final ClinicJobRepository clinicJobRepository;

    public ClinicJobService(ClinicJobRepository clinicJobRepository) {
        this.clinicJobRepository = clinicJobRepository;
    }

//    Returns all service jobs ordered newest first.
    @Transactional(readOnly = true)
    public List<ClinicJob> getAllJobs() {
        return clinicJobRepository.findAllByOrderByJobDateDescIdDesc();
    }

//    Registers a new Car Clinic service job with default {@code Pending} status.
    @Transactional
    public ClinicJob registerJob(String vehicleNo, String serviceType, BigDecimal cost) {
        ClinicJob job = new ClinicJob(vehicleNo.trim().toUpperCase(), serviceType.trim(), cost);
        return clinicJobRepository.save(job);
    }

//    Updates the workflow status of an existing Car Clinic job.
    @Transactional
    public ClinicJob updateStatus(Long jobId, String newStatus) {
        ClinicJob job = clinicJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Clinic job not found with ID: " + jobId));
        job.setStatus(newStatus);
        return clinicJobRepository.save(job);
    }
}
