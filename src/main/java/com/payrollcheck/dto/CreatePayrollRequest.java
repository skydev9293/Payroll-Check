package com.payrollcheck.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request object for creating a new payroll.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePayrollRequest {

    @NotNull(message = "Period start date is required")
    private LocalDate periodStartDate;

    @NotNull(message = "Period end date is required")
    private LocalDate periodEndDate;

    @NotNull(message = "Pay date is required")
    private LocalDate payDate;

    private String notes;
}
