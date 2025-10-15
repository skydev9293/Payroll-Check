package com.payrollcheck.repository;

import com.payrollcheck.model.Employee;
import com.payrollcheck.model.enums.EmploymentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Employee entity operations.
 * Provides CRUD operations and custom queries for employee management.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * Finds an employee by SSN.
     *
     * @param ssn the employee's SSN
     * @return Optional containing the employee if found
     */
    Optional<Employee> findBySsn(String ssn);

    /**
     * Finds an employee by email.
     *
     * @param email the employee's email
     * @return Optional containing the employee if found
     */
    Optional<Employee> findByEmail(String email);

    /**
     * Finds all employees for a company.
     *
     * @param companyId the company ID
     * @return list of employees
     */
    List<Employee> findByCompanyId(Long companyId);

    /**
     * Finds all active employees for a company.
     *
     * @param companyId the company ID
     * @return list of active employees
     */
    @Query("SELECT e FROM Employee e WHERE e.company.id = :companyId AND e.isActive = true AND e.terminationDate IS NULL")
    List<Employee> findActiveEmployeesByCompanyId(@Param("companyId") Long companyId);

    /**
     * Finds employees by employment type.
     *
     * @param companyId the company ID
     * @param employmentType the employment type
     * @return list of employees
     */
    List<Employee> findByCompanyIdAndEmploymentType(Long companyId, EmploymentType employmentType);

    /**
     * Finds employees by department.
     *
     * @param companyId the company ID
     * @param department the department name
     * @return list of employees
     */
    List<Employee> findByCompanyIdAndDepartment(Long companyId, String department);

    /**
     * Finds employees hired within a date range.
     *
     * @param companyId the company ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of employees
     */
    @Query("SELECT e FROM Employee e WHERE e.company.id = :companyId AND e.hireDate BETWEEN :startDate AND :endDate")
    List<Employee> findByHireDateRange(
        @Param("companyId") Long companyId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );

    /**
     * Checks if an employee exists with the given SSN.
     *
     * @param ssn the SSN to check
     * @return true if exists
     */
    boolean existsBySsn(String ssn);

    /**
     * Checks if an employee exists with the given email.
     *
     * @param email the email to check
     * @return true if exists
     */
    boolean existsByEmail(String email);

    /**
     * Searches employees by name (first or last name).
     *
     * @param companyId the company ID
     * @param searchTerm the search term
     * @return list of matching employees
     */
    @Query("SELECT e FROM Employee e WHERE e.company.id = :companyId AND " +
           "(LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<Employee> searchByName(@Param("companyId") Long companyId, @Param("searchTerm") String searchTerm);
}
