package com.payrollcheck.model.enums;

/**
 * Enumeration of payroll processing statuses.
 */
public enum PayrollStatus {
    /**
     * Payroll is being prepared and can be edited
     */
    DRAFT,

    /**
     * Payroll is ready for review before processing
     */
    PENDING,

    /**
     * Payroll is currently being processed
     */
    PROCESSING,

    /**
     * Payroll has been processed and payments initiated
     */
    PROCESSED,

    /**
     * Payroll payments have been completed
     */
    COMPLETED,

    /**
     * Payroll was cancelled before processing
     */
    CANCELLED,

    /**
     * Payroll processing failed
     */
    FAILED
}
