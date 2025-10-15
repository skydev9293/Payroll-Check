package com.payrollcheck.config;

import com.payrollcheck.model.*;
import com.payrollcheck.model.enums.EmploymentType;
import com.payrollcheck.model.enums.PayFrequency;
import com.payrollcheck.repository.CompanyRepository;
import com.payrollcheck.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data initializer for populating sample data in development mode.
 * This is only active when the 'dev' profile is NOT set to prevent
 * accidental data initialization in production.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final CompanyRepository companyRepository;
    private final EmployeeRepository employeeRepository;

    @Bean
    @Profile("!prod") // Run on all profiles except production
    public CommandLineRunner initData() {
        return args -> {
            log.info("Initializing sample data...");

            // Create sample companies
            Company acmeCorp = Company.builder()
                .name("Acme Corporation")
                .ein("12-3456789")
                .address("123 Main Street")
                .city("San Francisco")
                .state("CA")
                .zipCode("94105")
                .email("hr@acme.com")
                .phone("4155551234")
                .isActive(true)
                .build();

            Company techStart = Company.builder()
                .name("TechStart Inc")
                .ein("98-7654321")
                .address("456 Tech Avenue")
                .city("New York")
                .state("NY")
                .zipCode("10001")
                .email("payroll@techstart.com")
                .phone("2125555678")
                .isActive(true)
                .build();

            companyRepository.save(acmeCorp);
            companyRepository.save(techStart);

            log.info("Created 2 sample companies");

            // Create sample employees for Acme Corporation
            Employee employee1 = Employee.builder()
                .company(acmeCorp)
                .firstName("John")
                .lastName("Doe")
                .ssn("123-45-6789")
                .email("john.doe@acme.com")
                .phone("4155555678")
                .address("456 Oak Avenue")
                .city("San Francisco")
                .state("CA")
                .zipCode("94102")
                .dateOfBirth(LocalDate.of(1990, 5, 15))
                .hireDate(LocalDate.of(2024, 1, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .jobTitle("Software Engineer")
                .department("Engineering")
                .payFrequency(PayFrequency.BI_WEEKLY)
                .salary(new BigDecimal("120000"))
                .federalAllowances(2)
                .stateAllowances(2)
                .additionalFederalWithholding(BigDecimal.ZERO)
                .additionalStateWithholding(BigDecimal.ZERO)
                .isActive(true)
                .build();

            Employee employee2 = Employee.builder()
                .company(acmeCorp)
                .firstName("Jane")
                .lastName("Smith")
                .ssn("234-56-7890")
                .email("jane.smith@acme.com")
                .phone("4155556789")
                .address("789 Pine Street")
                .city("San Francisco")
                .state("CA")
                .zipCode("94103")
                .dateOfBirth(LocalDate.of(1988, 8, 22))
                .hireDate(LocalDate.of(2023, 6, 15))
                .employmentType(EmploymentType.FULL_TIME)
                .jobTitle("Senior Product Manager")
                .department("Product")
                .payFrequency(PayFrequency.BI_WEEKLY)
                .salary(new BigDecimal("145000"))
                .federalAllowances(1)
                .stateAllowances(1)
                .additionalFederalWithholding(new BigDecimal("100"))
                .additionalStateWithholding(new BigDecimal("50"))
                .isActive(true)
                .build();

            Employee employee3 = Employee.builder()
                .company(acmeCorp)
                .firstName("Mike")
                .lastName("Johnson")
                .ssn("345-67-8901")
                .email("mike.johnson@acme.com")
                .phone("4155557890")
                .address("321 Elm Drive")
                .city("Oakland")
                .state("CA")
                .zipCode("94601")
                .dateOfBirth(LocalDate.of(1995, 3, 10))
                .hireDate(LocalDate.of(2024, 3, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .jobTitle("Marketing Specialist")
                .department("Marketing")
                .payFrequency(PayFrequency.BI_WEEKLY)
                .salary(new BigDecimal("75000"))
                .hourlyRate(new BigDecimal("36.06"))
                .federalAllowances(0)
                .stateAllowances(0)
                .additionalFederalWithholding(BigDecimal.ZERO)
                .additionalStateWithholding(BigDecimal.ZERO)
                .isActive(true)
                .build();

            Employee employee4 = Employee.builder()
                .company(techStart)
                .firstName("Sarah")
                .lastName("Williams")
                .ssn("456-78-9012")
                .email("sarah.williams@techstart.com")
                .phone("2125556789")
                .address("654 Broadway")
                .city("New York")
                .state("NY")
                .zipCode("10012")
                .dateOfBirth(LocalDate.of(1992, 11, 5))
                .hireDate(LocalDate.of(2023, 9, 1))
                .employmentType(EmploymentType.FULL_TIME)
                .jobTitle("Data Scientist")
                .department("Engineering")
                .payFrequency(PayFrequency.BI_WEEKLY)
                .salary(new BigDecimal("135000"))
                .federalAllowances(3)
                .stateAllowances(2)
                .additionalFederalWithholding(BigDecimal.ZERO)
                .additionalStateWithholding(BigDecimal.ZERO)
                .isActive(true)
                .build();

            employeeRepository.save(employee1);
            employeeRepository.save(employee2);
            employeeRepository.save(employee3);
            employeeRepository.save(employee4);

            log.info("Created 4 sample employees");
            log.info("Sample data initialization complete!");
            log.info("Access the API at: http://localhost:8080");
            log.info("Swagger UI: http://localhost:8080/swagger-ui.html");
            log.info("H2 Console: http://localhost:8080/h2-console");
            log.info("Default credentials - Username: admin, Password: admin123");
        };
    }
}
