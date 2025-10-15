package com.payrollcheck.service;

import com.payrollcheck.exception.BusinessException;
import com.payrollcheck.exception.ResourceNotFoundException;
import com.payrollcheck.model.*;
import com.payrollcheck.model.enums.PayrollStatus;
import com.payrollcheck.repository.PayrollItemRepository;
import com.payrollcheck.repository.PayrollRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Service class for managing payroll operations.
 * Handles payroll creation, calculation, and processing.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final PayrollItemRepository payrollItemRepository;
    private final CompanyService companyService;
    private final EmployeeService employeeService;
    private final TaxCalculationService taxCalculationService;

    /**
     * Creates a new payroll for a company.
     *
     * @param companyId the company ID
     * @param periodStartDate the payroll period start date
     * @param periodEndDate the payroll period end date
     * @param payDate the payment date
     * @return the created payroll
     * @throws ResourceNotFoundException if company not found
     * @throws BusinessException if payroll already exists for this period
     */
    public Payroll createPayroll(Long companyId, LocalDate periodStartDate, LocalDate periodEndDate, LocalDate payDate) {
        log.info("Creating payroll for company ID: {} for period {} to {}", companyId, periodStartDate, periodEndDate);

        Company company = companyService.getCompanyById(companyId);

        // Validate dates
        if (periodEndDate.isBefore(periodStartDate)) {
            throw new BusinessException("Period end date cannot be before period start date");
        }

        if (payDate.isBefore(periodEndDate)) {
            throw new BusinessException("Pay date cannot be before period end date");
        }

        // Check if payroll already exists for this period
        if (payrollRepository.existsByPeriod(companyId, periodStartDate, periodEndDate)) {
            throw new BusinessException("Payroll already exists for this period");
        }

        Payroll payroll = Payroll.builder()
            .company(company)
            .periodStartDate(periodStartDate)
            .periodEndDate(periodEndDate)
            .payDate(payDate)
            .status(PayrollStatus.DRAFT)
            .build();

        Payroll savedPayroll = payrollRepository.save(payroll);
        log.info("Created payroll with ID: {}", savedPayroll.getId());
        return savedPayroll;
    }

    /**
     * Generates payroll items for all active employees in a payroll.
     *
     * @param payrollId the payroll ID
     * @return the updated payroll with items
     * @throws ResourceNotFoundException if payroll not found
     */
    public Payroll generatePayrollItems(Long payrollId) {
        log.info("Generating payroll items for payroll ID: {}", payrollId);

        Payroll payroll = getPayrollById(payrollId);

        if (payroll.getStatus() != PayrollStatus.DRAFT) {
            throw new BusinessException("Cannot generate items for payroll with status: " + payroll.getStatus());
        }

        List<Employee> activeEmployees = employeeService.getActiveEmployeesByCompany(payroll.getCompany().getId());

        for (Employee employee : activeEmployees) {
            createPayrollItemForEmployee(payroll, employee);
        }

        payroll.calculateTotals();
        Payroll savedPayroll = payrollRepository.save(payroll);

        log.info("Generated {} payroll items for payroll ID: {}", activeEmployees.size(), payrollId);
        return savedPayroll;
    }

    /**
     * Creates a payroll item for a specific employee.
     *
     * @param payroll the payroll
     * @param employee the employee
     * @return the created payroll item
     */
    private PayrollItem createPayrollItemForEmployee(Payroll payroll, Employee employee) {
        log.debug("Creating payroll item for employee ID: {} in payroll ID: {}", employee.getId(), payroll.getId());

        // Calculate gross pay based on salary and pay frequency
        BigDecimal grossPay = calculateGrossPay(employee);

        // Get year-to-date totals for tax calculations
        int currentYear = payroll.getPayDate().getYear();
        BigDecimal ytdGross = payrollItemRepository.calculateYearToDateGross(employee.getId(), currentYear);
        BigDecimal ytdTax = payrollItemRepository.calculateYearToDateTax(employee.getId(), currentYear);

        // Calculate taxes
        int periodsPerYear = employee.getPayFrequency().getPeriodsPerYear();
        BigDecimal federalTax = taxCalculationService.calculateFederalIncomeTax(grossPay, employee, periodsPerYear);
        BigDecimal stateTax = taxCalculationService.calculateStateIncomeTax(grossPay, employee, employee.getState());
        BigDecimal socialSecurityTax = taxCalculationService.calculateSocialSecurityTax(grossPay, ytdGross);
        BigDecimal medicareTax = taxCalculationService.calculateMedicareTax(grossPay, ytdGross);

        // Build payroll item
        PayrollItem item = PayrollItem.builder()
            .payroll(payroll)
            .employee(employee)
            .grossPay(grossPay)
            .federalIncomeTax(federalTax)
            .stateIncomeTax(stateTax)
            .socialSecurityTax(socialSecurityTax)
            .medicareTax(medicareTax)
            .yearToDateGross(ytdGross.add(grossPay))
            .yearToDateTax(ytdTax.add(federalTax).add(stateTax).add(socialSecurityTax).add(medicareTax))
            .build();

        // Calculate net pay
        item.calculateNetPay();

        payroll.addPayrollItem(item);

        log.debug("Created payroll item with gross pay: {}, net pay: {}", grossPay, item.getNetPay());
        return item;
    }

    /**
     * Calculates gross pay for an employee based on salary and pay frequency.
     *
     * @param employee the employee
     * @return the gross pay
     */
    private BigDecimal calculateGrossPay(Employee employee) {
        BigDecimal annualSalary = employee.getSalary();
        int periodsPerYear = employee.getPayFrequency().getPeriodsPerYear();

        return annualSalary.divide(BigDecimal.valueOf(periodsPerYear), 2, RoundingMode.HALF_UP);
    }

    /**
     * Updates a payroll item with custom hours, bonuses, or deductions.
     *
     * @param itemId the payroll item ID
     * @param regularHours regular hours worked
     * @param overtimeHours overtime hours worked
     * @param bonus bonus amount
     * @param commission commission amount
     * @param healthInsurance health insurance deduction
     * @param retirement401k 401k contribution
     * @param otherDeductions other deductions
     * @return the updated payroll item
     */
    public PayrollItem updatePayrollItem(
        Long itemId,
        BigDecimal regularHours,
        BigDecimal overtimeHours,
        BigDecimal bonus,
        BigDecimal commission,
        BigDecimal healthInsurance,
        BigDecimal retirement401k,
        BigDecimal otherDeductions
    ) {
        log.info("Updating payroll item ID: {}", itemId);

        PayrollItem item = payrollItemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll item not found with ID: " + itemId));

        if (item.getPayroll().getStatus() != PayrollStatus.DRAFT) {
            throw new BusinessException("Cannot update payroll item for non-draft payroll");
        }

        // Update hours and additional compensation
        if (regularHours != null) item.setRegularHours(regularHours);
        if (overtimeHours != null) item.setOvertimeHours(overtimeHours);
        if (bonus != null) item.setBonus(bonus);
        if (commission != null) item.setCommission(commission);

        // Recalculate gross pay if hours are provided and employee has hourly rate
        if (item.getEmployee().getHourlyRate() != null && (regularHours != null || overtimeHours != null)) {
            BigDecimal regularPay = item.getRegularHours().multiply(item.getEmployee().getHourlyRate());
            BigDecimal overtimePay = item.getOvertimeHours()
                .multiply(item.getEmployee().getHourlyRate())
                .multiply(BigDecimal.valueOf(1.5)); // 1.5x for overtime

            BigDecimal newGrossPay = regularPay.add(overtimePay).add(item.getBonus()).add(item.getCommission());
            item.setGrossPay(newGrossPay);

            // Recalculate taxes based on new gross pay
            recalculateTaxes(item);
        } else if (bonus != null || commission != null) {
            // Add bonus/commission to existing gross pay
            BigDecimal baseGross = calculateGrossPay(item.getEmployee());
            BigDecimal newGrossPay = baseGross.add(item.getBonus()).add(item.getCommission());
            item.setGrossPay(newGrossPay);

            // Recalculate taxes
            recalculateTaxes(item);
        }

        // Update deductions
        if (healthInsurance != null) item.setHealthInsurance(healthInsurance);
        if (retirement401k != null) item.setRetirement401k(retirement401k);
        if (otherDeductions != null) item.setOtherDeductions(otherDeductions);

        // Recalculate net pay
        item.calculateNetPay();

        PayrollItem savedItem = payrollItemRepository.save(item);

        // Update payroll totals
        item.getPayroll().calculateTotals();
        payrollRepository.save(item.getPayroll());

        log.info("Updated payroll item ID: {}", itemId);
        return savedItem;
    }

    /**
     * Recalculates taxes for a payroll item.
     *
     * @param item the payroll item
     */
    private void recalculateTaxes(PayrollItem item) {
        Employee employee = item.getEmployee();
        BigDecimal grossPay = item.getGrossPay();

        int currentYear = item.getPayroll().getPayDate().getYear();
        BigDecimal ytdGross = payrollItemRepository.calculateYearToDateGross(employee.getId(), currentYear);

        int periodsPerYear = employee.getPayFrequency().getPeriodsPerYear();

        item.setFederalIncomeTax(taxCalculationService.calculateFederalIncomeTax(grossPay, employee, periodsPerYear));
        item.setStateIncomeTax(taxCalculationService.calculateStateIncomeTax(grossPay, employee, employee.getState()));
        item.setSocialSecurityTax(taxCalculationService.calculateSocialSecurityTax(grossPay, ytdGross));
        item.setMedicareTax(taxCalculationService.calculateMedicareTax(grossPay, ytdGross));
    }

    /**
     * Processes a payroll, changing its status to PROCESSED.
     *
     * @param payrollId the payroll ID
     * @param processedBy the user processing the payroll
     * @return the processed payroll
     */
    public Payroll processPayroll(Long payrollId, String processedBy) {
        log.info("Processing payroll ID: {} by {}", payrollId, processedBy);

        Payroll payroll = getPayrollById(payrollId);

        if (!payroll.canBeProcessed()) {
            throw new BusinessException("Cannot process payroll with status: " + payroll.getStatus());
        }

        if (payroll.getPayrollItems().isEmpty()) {
            throw new BusinessException("Cannot process payroll with no items");
        }

        payroll.setStatus(PayrollStatus.PROCESSED);
        payroll.setProcessedDate(LocalDate.now());
        payroll.setProcessedBy(processedBy);

        Payroll savedPayroll = payrollRepository.save(payroll);
        log.info("Processed payroll ID: {}", payrollId);
        return savedPayroll;
    }

    /**
     * Retrieves a payroll by ID.
     *
     * @param id the payroll ID
     * @return the payroll
     * @throws ResourceNotFoundException if payroll not found
     */
    @Transactional(readOnly = true)
    public Payroll getPayrollById(Long id) {
        log.debug("Fetching payroll with ID: {}", id);
        return payrollRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Payroll not found with ID: " + id));
    }

    /**
     * Retrieves all payrolls for a company.
     *
     * @param companyId the company ID
     * @return list of payrolls
     */
    @Transactional(readOnly = true)
    public List<Payroll> getPayrollsByCompany(Long companyId) {
        log.debug("Fetching payrolls for company ID: {}", companyId);
        return payrollRepository.findByCompanyIdOrderByPayDateDesc(companyId);
    }

    /**
     * Retrieves payrolls by date range.
     *
     * @param companyId the company ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of payrolls
     */
    @Transactional(readOnly = true)
    public List<Payroll> getPayrollsByDateRange(Long companyId, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching payrolls for company ID: {} from {} to {}", companyId, startDate, endDate);
        return payrollRepository.findByPayDateRange(companyId, startDate, endDate);
    }

    /**
     * Retrieves payroll items for an employee.
     *
     * @param employeeId the employee ID
     * @return list of payroll items
     */
    @Transactional(readOnly = true)
    public List<PayrollItem> getPayrollItemsByEmployee(Long employeeId) {
        log.debug("Fetching payroll items for employee ID: {}", employeeId);
        return payrollItemRepository.findByEmployeeIdOrderByPayrollPayDateDesc(employeeId);
    }

    /**
     * Deletes a payroll if it's in DRAFT status.
     *
     * @param payrollId the payroll ID
     */
    public void deletePayroll(Long payrollId) {
        log.warn("Deleting payroll ID: {}", payrollId);

        Payroll payroll = getPayrollById(payrollId);

        if (payroll.getStatus() != PayrollStatus.DRAFT) {
            throw new BusinessException("Can only delete payrolls in DRAFT status");
        }

        payrollRepository.delete(payroll);
        log.warn("Deleted payroll ID: {}", payrollId);
    }
}
