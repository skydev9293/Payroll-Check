package com.payrollcheck.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object for PayrollItem entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollItemDTO {

    private Long id;

    private Long payrollId;

    private Long employeeId;

    private String employeeName;

    private BigDecimal grossPay;

    @DecimalMin(value = "0.0", message = "Regular hours cannot be negative")
    private BigDecimal regularHours;

    @DecimalMin(value = "0.0", message = "Overtime hours cannot be negative")
    private BigDecimal overtimeHours;

    @DecimalMin(value = "0.0", message = "Bonus cannot be negative")
    private BigDecimal bonus;

    @DecimalMin(value = "0.0", message = "Commission cannot be negative")
    private BigDecimal commission;

    private BigDecimal federalIncomeTax;

    private BigDecimal stateIncomeTax;

    private BigDecimal socialSecurityTax;

    private BigDecimal medicareTax;

    private BigDecimal healthInsurance;

    private BigDecimal retirement401k;

    private BigDecimal otherDeductions;

    private BigDecimal netPay;

    private BigDecimal yearToDateGross;

    private BigDecimal yearToDateTax;

    private String notes;
}
