package com.payrollcheck.service;

import com.payrollcheck.model.Employee;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service for calculating payroll taxes.
 * Implements federal income tax, FICA (Social Security and Medicare),
 * and state income tax calculations.
 *
 * Tax calculations are based on 2024 tax rates and brackets.
 */
@Service
@Slf4j
public class TaxCalculationService {

    @Value("${payroll.tax.fica.social-security-rate:0.062}")
    private double socialSecurityRate;

    @Value("${payroll.tax.fica.social-security-wage-base:160200}")
    private double socialSecurityWageBase;

    @Value("${payroll.tax.fica.medicare-rate:0.0145}")
    private double medicareRate;

    @Value("${payroll.tax.fica.additional-medicare-rate:0.009}")
    private double additionalMedicareRate;

    @Value("${payroll.tax.fica.additional-medicare-threshold:200000}")
    private double additionalMedicareThreshold;

    @Value("${payroll.tax.state.default-rate:0.05}")
    private double defaultStateRate;

    /**
     * Calculates federal income tax withholding using the percentage method.
     * Based on 2024 federal tax brackets for single filers.
     *
     * @param grossPay the gross pay for the period
     * @param employee the employee
     * @param periodsPerYear number of pay periods per year
     * @return federal income tax amount
     */
    public BigDecimal calculateFederalIncomeTax(BigDecimal grossPay, Employee employee, int periodsPerYear) {
        log.debug("Calculating federal income tax for employee: {}, gross pay: {}", employee.getId(), grossPay);

        // Calculate annual gross pay
        BigDecimal annualGrossPay = grossPay.multiply(BigDecimal.valueOf(periodsPerYear));

        // Standard deduction for 2024 (single filer)
        BigDecimal standardDeduction = BigDecimal.valueOf(13850);

        // Calculate taxable income
        BigDecimal taxableIncome = annualGrossPay.subtract(standardDeduction);
        if (taxableIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        // Apply federal tax brackets (2024 - single filer)
        BigDecimal annualTax = calculateProgressiveTax(taxableIncome);

        // Adjust for allowances (each allowance reduces annual tax by approximately $4,700)
        BigDecimal allowanceReduction = BigDecimal.valueOf(employee.getFederalAllowances())
            .multiply(BigDecimal.valueOf(4700))
            .multiply(BigDecimal.valueOf(0.12)); // Assuming 12% marginal rate for allowances

        annualTax = annualTax.subtract(allowanceReduction);
        if (annualTax.compareTo(BigDecimal.ZERO) < 0) {
            annualTax = BigDecimal.ZERO;
        }

        // Convert to per-period tax
        BigDecimal periodTax = annualTax.divide(BigDecimal.valueOf(periodsPerYear), 2, RoundingMode.HALF_UP);

        // Add additional withholding if specified
        periodTax = periodTax.add(employee.getAdditionalFederalWithholding());

        log.debug("Calculated federal income tax: {}", periodTax);
        return periodTax.max(BigDecimal.ZERO);
    }

    /**
     * Calculates tax using progressive tax brackets.
     *
     * @param taxableIncome the taxable income
     * @return calculated tax amount
     */
    private BigDecimal calculateProgressiveTax(BigDecimal taxableIncome) {
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal remainingIncome = taxableIncome;

        // 2024 Federal tax brackets (single filer)
        TaxBracket[] brackets = {
            new TaxBracket(0, 11000, 0.10),
            new TaxBracket(11000, 44725, 0.12),
            new TaxBracket(44725, 95375, 0.22),
            new TaxBracket(95375, 182100, 0.24),
            new TaxBracket(182100, 231250, 0.32),
            new TaxBracket(231250, 578125, 0.35),
            new TaxBracket(578125, Double.MAX_VALUE, 0.37)
        };

        for (TaxBracket bracket : brackets) {
            if (remainingIncome.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            BigDecimal bracketMin = BigDecimal.valueOf(bracket.min);
            BigDecimal bracketMax = BigDecimal.valueOf(bracket.max);
            BigDecimal bracketSize = bracketMax.subtract(bracketMin);

            BigDecimal taxableInBracket = remainingIncome.min(bracketSize);
            BigDecimal bracketTax = taxableInBracket.multiply(BigDecimal.valueOf(bracket.rate));

            tax = tax.add(bracketTax);
            remainingIncome = remainingIncome.subtract(taxableInBracket);
        }

        return tax.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates Social Security tax (OASDI).
     * Applies the wage base limit.
     *
     * @param grossPay the gross pay for the period
     * @param yearToDateGross the year-to-date gross pay before this period
     * @return Social Security tax amount
     */
    public BigDecimal calculateSocialSecurityTax(BigDecimal grossPay, BigDecimal yearToDateGross) {
        log.debug("Calculating Social Security tax for gross pay: {}, YTD: {}", grossPay, yearToDateGross);

        BigDecimal wageBase = BigDecimal.valueOf(socialSecurityWageBase);
        BigDecimal newYtdGross = yearToDateGross.add(grossPay);

        // Check if already exceeded wage base
        if (yearToDateGross.compareTo(wageBase) >= 0) {
            log.debug("Social Security wage base already exceeded");
            return BigDecimal.ZERO;
        }

        // Calculate taxable amount for this period
        BigDecimal taxableAmount;
        if (newYtdGross.compareTo(wageBase) > 0) {
            // Partial taxation - only tax up to the wage base
            taxableAmount = wageBase.subtract(yearToDateGross);
        } else {
            taxableAmount = grossPay;
        }

        BigDecimal tax = taxableAmount.multiply(BigDecimal.valueOf(socialSecurityRate))
            .setScale(2, RoundingMode.HALF_UP);

        log.debug("Calculated Social Security tax: {}", tax);
        return tax;
    }

    /**
     * Calculates Medicare tax.
     * Includes additional Medicare tax for high earners.
     *
     * @param grossPay the gross pay for the period
     * @param yearToDateGross the year-to-date gross pay before this period
     * @return Medicare tax amount
     */
    public BigDecimal calculateMedicareTax(BigDecimal grossPay, BigDecimal yearToDateGross) {
        log.debug("Calculating Medicare tax for gross pay: {}, YTD: {}", grossPay, yearToDateGross);

        // Regular Medicare tax (no wage base limit)
        BigDecimal regularMedicareTax = grossPay.multiply(BigDecimal.valueOf(medicareRate));

        // Additional Medicare tax for high earners
        BigDecimal additionalMedicareTax = BigDecimal.ZERO;
        BigDecimal threshold = BigDecimal.valueOf(additionalMedicareThreshold);
        BigDecimal newYtdGross = yearToDateGross.add(grossPay);

        if (newYtdGross.compareTo(threshold) > 0) {
            BigDecimal taxableAmount;
            if (yearToDateGross.compareTo(threshold) >= 0) {
                // Already over threshold, tax entire amount
                taxableAmount = grossPay;
            } else {
                // Crossed threshold this period, tax only the excess
                taxableAmount = newYtdGross.subtract(threshold);
            }
            additionalMedicareTax = taxableAmount.multiply(BigDecimal.valueOf(additionalMedicareRate));
        }

        BigDecimal totalMedicareTax = regularMedicareTax.add(additionalMedicareTax)
            .setScale(2, RoundingMode.HALF_UP);

        log.debug("Calculated Medicare tax: {} (regular: {}, additional: {})",
            totalMedicareTax, regularMedicareTax, additionalMedicareTax);
        return totalMedicareTax;
    }

    /**
     * Calculates state income tax.
     * Uses a simplified flat rate model. Can be enhanced for state-specific brackets.
     *
     * @param grossPay the gross pay for the period
     * @param employee the employee
     * @param state the state code
     * @return state income tax amount
     */
    public BigDecimal calculateStateIncomeTax(BigDecimal grossPay, Employee employee, String state) {
        log.debug("Calculating state income tax for state: {}, gross pay: {}", state, grossPay);

        // Get state-specific rate (simplified - using default rate)
        // In a real system, this would look up state-specific rates and brackets
        double stateRate = getStateRate(state);

        BigDecimal tax = grossPay.multiply(BigDecimal.valueOf(stateRate));

        // Apply state allowances (simplified calculation)
        BigDecimal allowanceReduction = BigDecimal.valueOf(employee.getStateAllowances())
            .multiply(BigDecimal.valueOf(100)); // $100 per allowance per period

        tax = tax.subtract(allowanceReduction);

        // Add additional state withholding
        tax = tax.add(employee.getAdditionalStateWithholding());

        BigDecimal finalTax = tax.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        log.debug("Calculated state income tax: {}", finalTax);
        return finalTax;
    }

    /**
     * Gets the tax rate for a specific state.
     * This is a simplified implementation using a default rate.
     * In a production system, this would use a comprehensive state tax table.
     *
     * @param state the state code
     * @return the state tax rate
     */
    private double getStateRate(String state) {
        // Simplified state tax rates - in reality, each state has its own brackets
        return switch (state.toUpperCase()) {
            case "CA" -> 0.093; // California
            case "NY" -> 0.065; // New York
            case "TX", "FL", "WA", "NV" -> 0.0; // No state income tax
            case "PA" -> 0.0307; // Pennsylvania
            case "MA" -> 0.05; // Massachusetts
            default -> defaultStateRate;
        };
    }

    /**
     * Helper class to represent a tax bracket.
     */
    private static class TaxBracket {
        final double min;
        final double max;
        final double rate;

        TaxBracket(double min, double max, double rate) {
            this.min = min;
            this.max = max;
            this.rate = rate;
        }
    }
}
