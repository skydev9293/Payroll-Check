package com.payrollcheck;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for the Payroll Check System.
 * This is a comprehensive payroll management system similar to Gusto,
 * providing features for employee management, payroll processing,
 * tax calculations, and payment history tracking.
 *
 * @author Payroll Check Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class PayrollCheckApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayrollCheckApplication.class, args);
    }
}
