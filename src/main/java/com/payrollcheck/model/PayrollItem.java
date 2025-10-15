package com.payrollcheck.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

/**
 * Represents an individual employee's payment in a payroll run.
 * Contains gross pay, deductions, taxes, and net pay calculations.
 */
@Entity
@Table(name = "payroll_items", indexes = {
    @Index(name = "idx_payroll_item_payroll", columnList = "payroll_id"),
    @Index(name = "idx_payroll_item_employee", columnList = "employee_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayrollItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_id", nullable = false)
    private Payroll payroll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @NotNull(message = "Gross pay is required")
    @DecimalMin(value = "0.0", message = "Gross pay cannot be negative")
    @Column(name = "gross_pay", nullable = false, precision = 15, scale = 2)
    private BigDecimal grossPay;

    @DecimalMin(value = "0.0", message = "Regular hours cannot be negative")
    @Column(name = "regular_hours", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal regularHours = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Overtime hours cannot be negative")
    @Column(name = "overtime_hours", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal overtimeHours = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Bonus cannot be negative")
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal bonus = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "Commission cannot be negative")
    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal commission = BigDecimal.ZERO;

    // Tax withholdings
    @Column(name = "federal_income_tax", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal federalIncomeTax = BigDecimal.ZERO;

    @Column(name = "state_income_tax", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal stateIncomeTax = BigDecimal.ZERO;

    @Column(name = "social_security_tax", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal socialSecurityTax = BigDecimal.ZERO;

    @Column(name = "medicare_tax", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal medicareTax = BigDecimal.ZERO;

    // Other deductions
    @Column(name = "health_insurance", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal healthInsurance = BigDecimal.ZERO;

    @Column(name = "retirement_401k", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal retirement401k = BigDecimal.ZERO;

    @Column(name = "other_deductions", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal otherDeductions = BigDecimal.ZERO;

    @Column(name = "net_pay", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal netPay = BigDecimal.ZERO;

    @Column(name = "year_to_date_gross", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal yearToDateGross = BigDecimal.ZERO;

    @Column(name = "year_to_date_tax", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal yearToDateTax = BigDecimal.ZERO;

    @Column(length = 500)
    private String notes;

    /**
     * Calculates the total tax withholdings for this payroll item.
     *
     * @return sum of all tax withholdings
     */
    public BigDecimal getTotalTax() {
        return federalIncomeTax
            .add(stateIncomeTax)
            .add(socialSecurityTax)
            .add(medicareTax);
    }

    /**
     * Calculates the total deductions (excluding taxes) for this payroll item.
     *
     * @return sum of all non-tax deductions
     */
    public BigDecimal getTotalDeductions() {
        return healthInsurance
            .add(retirement401k)
            .add(otherDeductions);
    }

    /**
     * Calculates and sets the net pay based on gross pay, taxes, and deductions.
     */
    public void calculateNetPay() {
        this.netPay = grossPay
            .subtract(getTotalTax())
            .subtract(getTotalDeductions());
    }

    /**
     * Updates the year-to-date totals for this employee.
     */
    public void updateYearToDateTotals() {
        // This would typically aggregate from all payroll items for the employee in the current year
        // Implementation depends on whether we want to do this in the entity or service layer
    }
}
