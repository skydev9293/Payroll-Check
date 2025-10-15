package com.payrollcheck.model.enums;

/**
 * Enumeration of payment frequency options.
 */
public enum PayFrequency {
    /**
     * Weekly payment (52 pay periods per year)
     */
    WEEKLY(52),

    /**
     * Bi-weekly payment (26 pay periods per year)
     */
    BI_WEEKLY(26),

    /**
     * Semi-monthly payment (24 pay periods per year)
     */
    SEMI_MONTHLY(24),

    /**
     * Monthly payment (12 pay periods per year)
     */
    MONTHLY(12);

    private final int periodsPerYear;

    PayFrequency(int periodsPerYear) {
        this.periodsPerYear = periodsPerYear;
    }

    /**
     * Gets the number of pay periods per year for this frequency.
     *
     * @return number of pay periods
     */
    public int getPeriodsPerYear() {
        return periodsPerYear;
    }
}
