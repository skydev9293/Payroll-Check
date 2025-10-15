package com.payrollcheck.model;

import com.payrollcheck.model.enums.EmploymentType;
import com.payrollcheck.model.enums.PayFrequency;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an employee in the payroll system.
 * Contains personal information, compensation details, and tax withholding information.
 */
@Entity
@Table(name = "employees", indexes = {
    @Index(name = "idx_employee_ssn", columnList = "ssn"),
    @Index(name = "idx_employee_email", columnList = "email")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @NotBlank(message = "First name is required")
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(name = "last_name", nullable = false)
    private String lastName;

    @NotBlank(message = "SSN is required")
    @Pattern(regexp = "\\d{3}-\\d{2}-\\d{4}", message = "SSN must be in format XXX-XX-XXXX")
    @Column(unique = true, nullable = false)
    private String ssn; // Social Security Number

    @Email(message = "Invalid email format")
    @Column(unique = true, nullable = false)
    private String email;

    @Pattern(regexp = "\\d{10}", message = "Phone must be 10 digits")
    private String phone;

    @NotBlank(message = "Address is required")
    private String address;

    private String city;

    private String state;

    @Pattern(regexp = "\\d{5}(-\\d{4})?", message = "Invalid zip code format")
    private String zipCode;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @NotNull(message = "Hire date is required")
    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "employment_type", nullable = false)
    @Builder.Default
    private EmploymentType employmentType = EmploymentType.FULL_TIME;

    @NotBlank(message = "Job title is required")
    @Column(name = "job_title")
    private String jobTitle;

    @NotBlank(message = "Department is required")
    private String department;

    @Enumerated(EnumType.STRING)
    @Column(name = "pay_frequency", nullable = false)
    @Builder.Default
    private PayFrequency payFrequency = PayFrequency.BI_WEEKLY;

    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Salary must be greater than 0")
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal salary;

    @DecimalMin(value = "0.0", message = "Hourly rate cannot be negative")
    @Column(name = "hourly_rate", precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    // Tax withholding information
    @Min(value = 0, message = "Federal allowances cannot be negative")
    @Column(name = "federal_allowances")
    @Builder.Default
    private Integer federalAllowances = 0;

    @Min(value = 0, message = "State allowances cannot be negative")
    @Column(name = "state_allowances")
    @Builder.Default
    private Integer stateAllowances = 0;

    @DecimalMin(value = "0.0", message = "Additional federal withholding cannot be negative")
    @Column(name = "additional_federal_withholding", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal additionalFederalWithholding = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Additional state withholding cannot be negative")
    @Column(name = "additional_state_withholding", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal additionalStateWithholding = BigDecimal.ZERO;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL)
    @Builder.Default
    private List<PayrollItem> payrollItems = new ArrayList<>();

    /**
     * Gets the employee's full name.
     *
     * @return concatenated first and last name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Checks if the employee is currently employed.
     *
     * @return true if active and not terminated
     */
    public boolean isCurrentlyEmployed() {
        return isActive && terminationDate == null;
    }
}
