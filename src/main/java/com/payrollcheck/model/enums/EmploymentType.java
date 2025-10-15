package com.payrollcheck.model.enums;

/**
 * Enumeration of employee employment types.
 */
public enum EmploymentType {
    /**
     * Full-time employee (typically 40 hours per week)
     */
    FULL_TIME,

    /**
     * Part-time employee (typically less than 40 hours per week)
     */
    PART_TIME,

    /**
     * Independent contractor (1099 status)
     */
    CONTRACTOR,

    /**
     * Temporary or seasonal employee
     */
    TEMPORARY,

    /**
     * Intern or trainee
     */
    INTERN
}
