package com.payrollcheck.repository;

import com.payrollcheck.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Company entity operations.
 * Provides CRUD operations and custom queries for company management.
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    /**
     * Finds a company by its EIN (Employer Identification Number).
     *
     * @param ein the company's EIN
     * @return Optional containing the company if found
     */
    Optional<Company> findByEin(String ein);

    /**
     * Finds all active companies.
     *
     * @return list of active companies
     */
    List<Company> findByIsActiveTrue();

    /**
     * Finds companies by name containing the search term (case-insensitive).
     *
     * @param name the search term
     * @return list of matching companies
     */
    List<Company> findByNameContainingIgnoreCase(String name);

    /**
     * Checks if a company exists with the given EIN.
     *
     * @param ein the EIN to check
     * @return true if exists
     */
    boolean existsByEin(String ein);

    /**
     * Finds companies by state.
     *
     * @param state the state code
     * @return list of companies in the state
     */
    List<Company> findByState(String state);

    /**
     * Gets the count of active employees for a company.
     *
     * @param companyId the company ID
     * @return count of active employees
     */
    @Query("SELECT COUNT(e) FROM Employee e WHERE e.company.id = :companyId AND e.isActive = true")
    Long countActiveEmployees(Long companyId);
}
