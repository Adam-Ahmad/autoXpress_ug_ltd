package com.autoxpress.repository;

import com.autoxpress.entity.ClinicJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

/**
 * Spring Data JPA repository for {@link ClinicJob} records and workshop metrics.
 */
public interface ClinicJobRepository extends JpaRepository<ClinicJob, Long> {

    /** Returns all Car Clinic jobs ordered newest first. */
    List<ClinicJob> findAllByOrderByJobDateDescIdDesc();

    @Query("SELECT COALESCE(SUM(c.cost), 0) FROM ClinicJob c")
    BigDecimal sumTotalRevenue();

    @Query("SELECT COUNT(c) FROM ClinicJob c WHERE c.status IN ('Pending', 'In Progress')")
    long countActiveJobs();

    /** Returns rows of [status, jobCount, totalCost]. */
    @Query("SELECT COALESCE(c.status, 'Pending'), COUNT(c), COALESCE(SUM(c.cost), 0) "
            + "FROM ClinicJob c GROUP BY COALESCE(c.status, 'Pending') ORDER BY COUNT(c) DESC")
    List<Object[]> findStatusBreakdown();
}
