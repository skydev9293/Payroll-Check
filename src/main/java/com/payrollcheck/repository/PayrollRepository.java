package com.payrollcheck.repository;

import com.payrollcheck.model.Payroll;
import com.payrollcheck.model.enums.PayrollStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Payroll entity operations.
 * Provides CRUD operations and custom queries for payroll management.
 */
@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    /**
     * Finds all payrolls for a company.
     *
     * @param companyId the company ID
     * @return list of payrolls
     */
    List<Payroll> findByCompanyIdOrderByPayDateDesc(Long companyId);

    /**
     * Finds payrolls by status.
     *
     * @param companyId the company ID
     * @param status the payroll status
     * @return list of payrolls
     */
    List<Payroll> findByCompanyIdAndStatus(Long companyId, PayrollStatus status);

    /**
     * Finds payrolls within a date range.
     *
     * @param companyId the company ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of payrolls
     */
    @Query("SELECT p FROM Payroll p WHERE p.company.id = :companyId AND p.payDate BETWEEN :startDate AND :endDate ORDER BY p.payDate DESC")
    List<Payroll> findByPayDateRange(
        @Param("companyId") Long companyId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Finds the most recent payroll for a company.
     *
     * @param companyId the company ID
     * @return Optional containing the most recent payroll
     */
    @Query("SELECT p FROM Payroll p WHERE p.company.id = :companyId ORDER BY p.payDate DESC LIMIT 1")
    Optional<Payroll> findMostRecentPayroll(@Param("companyId") Long companyId);

    /**
     * Finds payrolls for a specific year.
     *
     * @param companyId the company ID
     * @param year the year
     * @return list of payrolls
     */
    @Query("SELECT p FROM Payroll p WHERE p.company.id = :companyId AND YEAR(p.payDate) = :year ORDER BY p.payDate DESC")
    List<Payroll> findByYear(@Param("companyId") Long companyId, @Param("year") int year);

    /**
     * Checks if a payroll exists for the given period.
     *
     * @param companyId the company ID
     * @param periodStartDate the period start date
     * @param periodEndDate the period end date
     * @return true if exists
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END FROM Payroll p " +
           "WHERE p.company.id = :companyId AND p.periodStartDate = :periodStartDate AND p.periodEndDate = :periodEndDate")
    boolean existsByPeriod(
        @Param("companyId") Long companyId,
        @Param("periodStartDate") LocalDate periodStartDate,
        @Param("periodEndDate") LocalDate periodEndDate
    );

    /**
     * Finds all pending or draft payrolls.
     *
     * @param companyId the company ID
     * @return list of pending payrolls
     */
    @Query("SELECT p FROM Payroll p WHERE p.company.id = :companyId AND p.status IN ('DRAFT', 'PENDING') ORDER BY p.payDate")
    List<Payroll> findPendingPayrolls(@Param("companyId") Long companyId);
}
