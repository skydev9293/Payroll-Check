package com.payrollcheck.repository;

import com.payrollcheck.model.PayrollItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for PayrollItem entity operations.
 * Provides CRUD operations and custom queries for payroll item management.
 */
@Repository
public interface PayrollItemRepository extends JpaRepository<PayrollItem, Long> {

    /**
     * Finds all payroll items for a specific payroll.
     *
     * @param payrollId the payroll ID
     * @return list of payroll items
     */
    List<PayrollItem> findByPayrollId(Long payrollId);

    /**
     * Finds all payroll items for an employee.
     *
     * @param employeeId the employee ID
     * @return list of payroll items
     */
    List<PayrollItem> findByEmployeeIdOrderByPayrollPayDateDesc(Long employeeId);

    /**
     * Finds a specific payroll item for an employee in a payroll.
     *
     * @param payrollId the payroll ID
     * @param employeeId the employee ID
     * @return Optional containing the payroll item
     */
    Optional<PayrollItem> findByPayrollIdAndEmployeeId(Long payrollId, Long employeeId);

    /**
     * Finds payroll items for an employee within a date range.
     *
     * @param employeeId the employee ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of payroll items
     */
    @Query("SELECT pi FROM PayrollItem pi WHERE pi.employee.id = :employeeId AND " +
           "pi.payroll.payDate BETWEEN :startDate AND :endDate ORDER BY pi.payroll.payDate DESC")
    List<PayrollItem> findByEmployeeAndDateRange(
        @Param("employeeId") Long employeeId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Calculates year-to-date gross pay for an employee.
     *
     * @param employeeId the employee ID
     * @param year the year
     * @return total gross pay
     */
    @Query("SELECT COALESCE(SUM(pi.grossPay), 0) FROM PayrollItem pi WHERE pi.employee.id = :employeeId AND " +
           "YEAR(pi.payroll.payDate) = :year AND pi.payroll.status = 'PROCESSED'")
    BigDecimal calculateYearToDateGross(@Param("employeeId") Long employeeId, @Param("year") int year);

    /**
     * Calculates year-to-date taxes for an employee.
     *
     * @param employeeId the employee ID
     * @param year the year
     * @return total taxes withheld
     */
    @Query("SELECT COALESCE(SUM(pi.federalIncomeTax + pi.stateIncomeTax + pi.socialSecurityTax + pi.medicareTax), 0) " +
           "FROM PayrollItem pi WHERE pi.employee.id = :employeeId AND " +
           "YEAR(pi.payroll.payDate) = :year AND pi.payroll.status = 'PROCESSED'")
    BigDecimal calculateYearToDateTax(@Param("employeeId") Long employeeId, @Param("year") int year);

    /**
     * Calculates year-to-date Social Security wages for an employee.
     * Used to determine if the wage base limit has been reached.
     *
     * @param employeeId the employee ID
     * @param year the year
     * @return total Social Security wages
     */
    @Query("SELECT COALESCE(SUM(pi.grossPay), 0) FROM PayrollItem pi WHERE pi.employee.id = :employeeId AND " +
           "YEAR(pi.payroll.payDate) = :year AND pi.payroll.status IN ('PROCESSED', 'COMPLETED')")
    BigDecimal calculateYearToDateSocialSecurityWages(@Param("employeeId") Long employeeId, @Param("year") int year);

    /**
     * Gets payroll items for an employee in a specific year.
     *
     * @param employeeId the employee ID
     * @param year the year
     * @return list of payroll items
     */
    @Query("SELECT pi FROM PayrollItem pi WHERE pi.employee.id = :employeeId AND " +
           "YEAR(pi.payroll.payDate) = :year ORDER BY pi.payroll.payDate")
    List<PayrollItem> findByEmployeeAndYear(@Param("employeeId") Long employeeId, @Param("year") int year);
}
