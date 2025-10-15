package com.payrollcheck.service;

import com.payrollcheck.exception.ResourceNotFoundException;
import com.payrollcheck.exception.DuplicateResourceException;
import com.payrollcheck.model.Company;
import com.payrollcheck.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing company operations.
 * Provides business logic for company CRUD operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CompanyService {

    private final CompanyRepository companyRepository;

    /**
     * Creates a new company.
     *
     * @param company the company to create
     * @return the created company
     * @throws DuplicateResourceException if a company with the same EIN already exists
     */
    public Company createCompany(Company company) {
        log.info("Creating new company: {}", company.getName());

        if (companyRepository.existsByEin(company.getEin())) {
            throw new DuplicateResourceException("Company with EIN " + company.getEin() + " already exists");
        }

        Company savedCompany = companyRepository.save(company);
        log.info("Created company with ID: {}", savedCompany.getId());
        return savedCompany;
    }

    /**
     * Retrieves a company by ID.
     *
     * @param id the company ID
     * @return the company
     * @throws ResourceNotFoundException if company not found
     */
    @Transactional(readOnly = true)
    public Company getCompanyById(Long id) {
        log.debug("Fetching company with ID: {}", id);
        return companyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));
    }

    /**
     * Retrieves a company by EIN.
     *
     * @param ein the company EIN
     * @return the company
     * @throws ResourceNotFoundException if company not found
     */
    @Transactional(readOnly = true)
    public Company getCompanyByEin(String ein) {
        log.debug("Fetching company with EIN: {}", ein);
        return companyRepository.findByEin(ein)
            .orElseThrow(() -> new ResourceNotFoundException("Company not found with EIN: " + ein));
    }

    /**
     * Retrieves all companies.
     *
     * @return list of all companies
     */
    @Transactional(readOnly = true)
    public List<Company> getAllCompanies() {
        log.debug("Fetching all companies");
        return companyRepository.findAll();
    }

    /**
     * Retrieves all active companies.
     *
     * @return list of active companies
     */
    @Transactional(readOnly = true)
    public List<Company> getActiveCompanies() {
        log.debug("Fetching active companies");
        return companyRepository.findByIsActiveTrue();
    }

    /**
     * Searches for companies by name.
     *
     * @param name the search term
     * @return list of matching companies
     */
    @Transactional(readOnly = true)
    public List<Company> searchCompaniesByName(String name) {
        log.debug("Searching companies by name: {}", name);
        return companyRepository.findByNameContainingIgnoreCase(name);
    }

    /**
     * Updates a company.
     *
     * @param id the company ID
     * @param updatedCompany the updated company data
     * @return the updated company
     * @throws ResourceNotFoundException if company not found
     */
    public Company updateCompany(Long id, Company updatedCompany) {
        log.info("Updating company with ID: {}", id);

        Company existingCompany = getCompanyById(id);

        // Update fields
        existingCompany.setName(updatedCompany.getName());
        existingCompany.setAddress(updatedCompany.getAddress());
        existingCompany.setCity(updatedCompany.getCity());
        existingCompany.setState(updatedCompany.getState());
        existingCompany.setZipCode(updatedCompany.getZipCode());
        existingCompany.setEmail(updatedCompany.getEmail());
        existingCompany.setPhone(updatedCompany.getPhone());

        Company savedCompany = companyRepository.save(existingCompany);
        log.info("Updated company with ID: {}", savedCompany.getId());
        return savedCompany;
    }

    /**
     * Deactivates a company.
     *
     * @param id the company ID
     * @throws ResourceNotFoundException if company not found
     */
    public void deactivateCompany(Long id) {
        log.info("Deactivating company with ID: {}", id);

        Company company = getCompanyById(id);
        company.setIsActive(false);
        companyRepository.save(company);

        log.info("Deactivated company with ID: {}", id);
    }

    /**
     * Activates a company.
     *
     * @param id the company ID
     * @throws ResourceNotFoundException if company not found
     */
    public void activateCompany(Long id) {
        log.info("Activating company with ID: {}", id);

        Company company = getCompanyById(id);
        company.setIsActive(true);
        companyRepository.save(company);

        log.info("Activated company with ID: {}", id);
    }

    /**
     * Deletes a company.
     * Note: This is a hard delete. Consider using deactivation instead.
     *
     * @param id the company ID
     * @throws ResourceNotFoundException if company not found
     */
    public void deleteCompany(Long id) {
        log.warn("Deleting company with ID: {}", id);

        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company not found with ID: " + id);
        }

        companyRepository.deleteById(id);
        log.warn("Deleted company with ID: {}", id);
    }

    /**
     * Gets the count of active employees for a company.
     *
     * @param id the company ID
     * @return the count of active employees
     */
    @Transactional(readOnly = true)
    public Long getActiveEmployeeCount(Long id) {
        log.debug("Getting active employee count for company ID: {}", id);
        return companyRepository.countActiveEmployees(id);
    }
}
