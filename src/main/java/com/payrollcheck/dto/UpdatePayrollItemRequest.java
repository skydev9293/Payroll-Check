package com.payrollcheck.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request object for updating a payroll item.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePayrollItemRequest {

    @DecimalMin(value = "0.0", message = "Regular hours cannot be negative")
    private BigDecimal regularHours;

    @DecimalMin(value = "0.0", message = "Overtime hours cannot be negative")
    private BigDecimal overtimeHours;

    @DecimalMin(value = "0.0", message = "Bonus cannot be negative")
    private BigDecimal bonus;

    @DecimalMin(value = "0.0", message = "Commission cannot be negative")
    private BigDecimal commission;

    @DecimalMin(value = "0.0", message = "Health insurance cannot be negative")
    private BigDecimal healthInsurance;

    @DecimalMin(value = "0.0", message = "401k contribution cannot be negative")
    private BigDecimal retirement401k;

    @DecimalMin(value = "0.0", message = "Other deductions cannot be negative")
    private BigDecimal otherDeductions;

    private String notes;
}
