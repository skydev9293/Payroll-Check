package com.payrollcheck.model;

import com.payrollcheck.model.enums.PayrollStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a payroll run for a company.
 * A payroll contains multiple payroll items (one per employee).
 */
@Entity
@Table(name = "payrolls", indexes = {
    @Index(name = "idx_payroll_period", columnList = "periodStartDate, periodEndDate"),
    @Index(name = "idx_payroll_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payroll extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @NotNull(message = "Period start date is required")
    @Column(name = "period_start_date", nullable = false)
    private LocalDate periodStartDate;

    @NotNull(message = "Period end date is required")
    @Column(name = "period_end_date", nullable = false)
    private LocalDate periodEndDate;

    @NotNull(message = "Pay date is required")
    @Column(name = "pay_date", nullable = false)
    private LocalDate payDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private PayrollStatus status = PayrollStatus.DRAFT;

    @Column(name = "total_gross_pay", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalGrossPay = BigDecimal.ZERO;

    @Column(name = "total_net_pay", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalNetPay = BigDecimal.ZERO;

    @Column(name = "total_taxes", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalTaxes = BigDecimal.ZERO;

    @Column(name = "total_deductions", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalDeductions = BigDecimal.ZERO;

    @Column(name = "processed_date")
    private LocalDate processedDate;

    @Column(name = "processed_by")
    private String processedBy;

    @OneToMany(mappedBy = "payroll", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PayrollItem> payrollItems = new ArrayList<>();

    @Column(length = 1000)
    private String notes;

    /**
     * Helper method to add a payroll item to this payroll.
     * Maintains bidirectional relationship.
     *
     * @param item the payroll item to add
     */
    public void addPayrollItem(PayrollItem item) {
        payrollItems.add(item);
        item.setPayroll(this);
    }

    /**
     * Calculates and updates the payroll totals based on all payroll items.
     */
    public void calculateTotals() {
        totalGrossPay = payrollItems.stream()
            .map(PayrollItem::getGrossPay)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalNetPay = payrollItems.stream()
            .map(PayrollItem::getNetPay)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalTaxes = payrollItems.stream()
            .map(PayrollItem::getTotalTax)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        totalDeductions = payrollItems.stream()
            .map(PayrollItem::getTotalDeductions)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Checks if the payroll can be processed.
     *
     * @return true if status is DRAFT or PENDING
     */
    public boolean canBeProcessed() {
        return status == PayrollStatus.DRAFT || status == PayrollStatus.PENDING;
    }
}
