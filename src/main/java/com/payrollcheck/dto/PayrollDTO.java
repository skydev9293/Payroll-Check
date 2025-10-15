package com.payrollcheck.dto;

import com.payrollcheck.model.enums.PayrollStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Data Transfer Object for Payroll entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollDTO {

    private Long id;

    private Long companyId;

    @NotNull(message = "Period start date is required")
    private LocalDate periodStartDate;

    @NotNull(message = "Period end date is required")
    private LocalDate periodEndDate;

    @NotNull(message = "Pay date is required")
    private LocalDate payDate;

    private PayrollStatus status;

    private BigDecimal totalGrossPay;

    private BigDecimal totalNetPay;

    private BigDecimal totalTaxes;

    private BigDecimal totalDeductions;

    private LocalDate processedDate;

    private String processedBy;

    private String notes;

    private List<PayrollItemDTO> payrollItems;
}
