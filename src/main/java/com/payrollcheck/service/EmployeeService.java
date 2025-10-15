package com.payrollcheck.service;

import com.payrollcheck.exception.DuplicateResourceException;
import com.payrollcheck.exception.ResourceNotFoundException;
import com.payrollcheck.model.Company;
import com.payrollcheck.model.Employee;
import com.payrollcheck.model.enums.EmploymentType;
import com.payrollcheck.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service class for managing employee operations.
 * Provides business logic for employee CRUD operations and queries.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CompanyService companyService;

    /**
     * Creates a new employee.
     *
     * @param companyId the company ID
     * @param employee the employee to create
     * @return the created employee
     * @throws ResourceNotFoundException if company not found
     * @throws DuplicateResourceException if employee with same SSN or email exists
     */
    public Employee createEmployee(Long companyId, Employee employee) {
        log.info("Creating new employee: {} for company ID: {}", employee.getFullName(), companyId);

        Company company = companyService.getCompanyById(companyId);

        if (employeeRepository.existsBySsn(employee.getSsn())) {
            throw new DuplicateResourceException("Employee with SSN already exists");
        }

        if (employeeRepository.existsByEmail(employee.getEmail())) {
            throw new DuplicateResourceException("Employee with email already exists");
        }

        employee.setCompany(company);
        Employee savedEmployee = employeeRepository.save(employee);

        log.info("Created employee with ID: {}", savedEmployee.getId());
        return savedEmployee;
    }

    /**
     * Retrieves an employee by ID.
     *
     * @param id the employee ID
     * @return the employee
     * @throws ResourceNotFoundException if employee not found
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeById(Long id) {
        log.debug("Fetching employee with ID: {}", id);
        return employeeRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }

    /**
     * Retrieves an employee by SSN.
     *
     * @param ssn the employee SSN
     * @return the employee
     * @throws ResourceNotFoundException if employee not found
     */
    @Transactional(readOnly = true)
    public Employee getEmployeeBySsn(String ssn) {
        log.debug("Fetching employee with SSN: {}", ssn);
        return employeeRepository.findBySsn(ssn)
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found with SSN: " + ssn));
    }

    /**
     * Retrieves all employees for a company.
     *
     * @param companyId the company ID
     * @return list of employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByCompany(Long companyId) {
        log.debug("Fetching all employees for company ID: {}", companyId);
        return employeeRepository.findByCompanyId(companyId);
    }

    /**
     * Retrieves all active employees for a company.
     *
     * @param companyId the company ID
     * @return list of active employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getActiveEmployeesByCompany(Long companyId) {
        log.debug("Fetching active employees for company ID: {}", companyId);
        return employeeRepository.findActiveEmployeesByCompanyId(companyId);
    }

    /**
     * Retrieves employees by employment type.
     *
     * @param companyId the company ID
     * @param employmentType the employment type
     * @return list of employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByType(Long companyId, EmploymentType employmentType) {
        log.debug("Fetching employees by type: {} for company ID: {}", employmentType, companyId);
        return employeeRepository.findByCompanyIdAndEmploymentType(companyId, employmentType);
    }

    /**
     * Retrieves employees by department.
     *
     * @param companyId the company ID
     * @param department the department name
     * @return list of employees
     */
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByDepartment(Long companyId, String department) {
        log.debug("Fetching employees in department: {} for company ID: {}", department, companyId);
        return employeeRepository.findByCompanyIdAndDepartment(companyId, department);
    }

    /**
     * Searches employees by name.
     *
     * @param companyId the company ID
     * @param searchTerm the search term
     * @return list of matching employees
     */
    @Transactional(readOnly = true)
    public List<Employee> searchEmployeesByName(Long companyId, String searchTerm) {
        log.debug("Searching employees by name: {} for company ID: {}", searchTerm, companyId);
        return employeeRepository.searchByName(companyId, searchTerm);
    }

    /**
     * Updates an employee.
     *
     * @param id the employee ID
     * @param updatedEmployee the updated employee data
     * @return the updated employee
     * @throws ResourceNotFoundException if employee not found
     */
    public Employee updateEmployee(Long id, Employee updatedEmployee) {
        log.info("Updating employee with ID: {}", id);

        Employee existingEmployee = getEmployeeById(id);

        // Update personal information
        existingEmployee.setFirstName(updatedEmployee.getFirstName());
        existingEmployee.setLastName(updatedEmployee.getLastName());
        existingEmployee.setEmail(updatedEmployee.getEmail());
        existingEmployee.setPhone(updatedEmployee.getPhone());
        existingEmployee.setAddress(updatedEmployee.getAddress());
        existingEmployee.setCity(updatedEmployee.getCity());
        existingEmployee.setState(updatedEmployee.getState());
        existingEmployee.setZipCode(updatedEmployee.getZipCode());

        // Update employment information
        existingEmployee.setJobTitle(updatedEmployee.getJobTitle());
        existingEmployee.setDepartment(updatedEmployee.getDepartment());
        existingEmployee.setEmploymentType(updatedEmployee.getEmploymentType());
        existingEmployee.setPayFrequency(updatedEmployee.getPayFrequency());
        existingEmployee.setSalary(updatedEmployee.getSalary());
        existingEmployee.setHourlyRate(updatedEmployee.getHourlyRate());

        // Update tax withholding
        existingEmployee.setFederalAllowances(updatedEmployee.getFederalAllowances());
        existingEmployee.setStateAllowances(updatedEmployee.getStateAllowances());
        existingEmployee.setAdditionalFederalWithholding(updatedEmployee.getAdditionalFederalWithholding());
        existingEmployee.setAdditionalStateWithholding(updatedEmployee.getAdditionalStateWithholding());

        Employee savedEmployee = employeeRepository.save(existingEmployee);
        log.info("Updated employee with ID: {}", savedEmployee.getId());
        return savedEmployee;
    }

    /**
     * Terminates an employee.
     *
     * @param id the employee ID
     * @param terminationDate the termination date
     * @throws ResourceNotFoundException if employee not found
     */
    public void terminateEmployee(Long id, LocalDate terminationDate) {
        log.info("Terminating employee with ID: {} on {}", id, terminationDate);

        Employee employee = getEmployeeById(id);
        employee.setTerminationDate(terminationDate);
        employee.setIsActive(false);
        employeeRepository.save(employee);

        log.info("Terminated employee with ID: {}", id);
    }

    /**
     * Reactivates a terminated employee.
     *
     * @param id the employee ID
     * @throws ResourceNotFoundException if employee not found
     */
    public void reactivateEmployee(Long id) {
        log.info("Reactivating employee with ID: {}", id);

        Employee employee = getEmployeeById(id);
        employee.setTerminationDate(null);
        employee.setIsActive(true);
        employeeRepository.save(employee);

        log.info("Reactivated employee with ID: {}", id);
    }

    /**
     * Deletes an employee.
     * Note: This is a hard delete. Consider using termination instead.
     *
     * @param id the employee ID
     * @throws ResourceNotFoundException if employee not found
     */
    public void deleteEmployee(Long id) {
        log.warn("Deleting employee with ID: {}", id);

        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with ID: " + id);
        }

        employeeRepository.deleteById(id);
        log.warn("Deleted employee with ID: {}", id);
    }
}
