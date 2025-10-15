package com.payrollcheck.controller;

import com.payrollcheck.dto.*;
import com.payrollcheck.model.Payroll;
import com.payrollcheck.model.PayrollItem;
import com.payrollcheck.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for payroll operations.
 */
@RestController
@RequestMapping("/api/companies/{companyId}/payrolls")
@RequiredArgsConstructor
@Tag(name = "Payroll Management", description = "APIs for managing payrolls and payroll processing")
public class PayrollController {

    private final PayrollService payrollService;
    private final ModelMapper modelMapper;

    @PostMapping
    @Operation(summary = "Create a new payroll", description = "Creates a new payroll for a company")
    public ResponseEntity<PayrollDTO> createPayroll(
        @PathVariable Long companyId,
        @Valid @RequestBody CreatePayrollRequest request
    ) {
        Payroll payroll = payrollService.createPayroll(
            companyId,
            request.getPeriodStartDate(),
            request.getPeriodEndDate(),
            request.getPayDate()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(modelMapper.map(payroll, PayrollDTO.class));
    }

    @PostMapping("/{payrollId}/generate-items")
    @Operation(summary = "Generate payroll items", description = "Generates payroll items for all active employees")
    public ResponseEntity<PayrollDTO> generatePayrollItems(
        @PathVariable Long companyId,
        @PathVariable Long payrollId
    ) {
        Payroll payroll = payrollService.generatePayrollItems(payrollId);
        return ResponseEntity.ok(convertToDTO(payroll));
    }

    @GetMapping("/{payrollId}")
    @Operation(summary = "Get payroll by ID", description = "Retrieves a payroll by ID")
    public ResponseEntity<PayrollDTO> getPayrollById(@PathVariable Long payrollId) {
        Payroll payroll = payrollService.getPayrollById(payrollId);
        return ResponseEntity.ok(convertToDTO(payroll));
    }

    @GetMapping
    @Operation(summary = "Get all payrolls", description = "Retrieves all payrolls for a company")
    public ResponseEntity<List<PayrollDTO>> getPayrollsByCompany(@PathVariable Long companyId) {
        List<Payroll> payrolls = payrollService.getPayrollsByCompany(companyId);
        List<PayrollDTO> payrollDTOs = payrolls.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(payrollDTOs);
    }

    @GetMapping("/date-range")
    @Operation(summary = "Get payrolls by date range", description = "Retrieves payrolls within a date range")
    public ResponseEntity<List<PayrollDTO>> getPayrollsByDateRange(
        @PathVariable Long companyId,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<Payroll> payrolls = payrollService.getPayrollsByDateRange(companyId, startDate, endDate);
        List<PayrollDTO> payrollDTOs = payrolls.stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        return ResponseEntity.ok(payrollDTOs);
    }

    @PostMapping("/{payrollId}/process")
    @Operation(summary = "Process payroll", description = "Processes a payroll, making it ready for payment")
    public ResponseEntity<PayrollDTO> processPayroll(
        @PathVariable Long payrollId,
        @RequestParam String processedBy
    ) {
        Payroll payroll = payrollService.processPayroll(payrollId, processedBy);
        return ResponseEntity.ok(convertToDTO(payroll));
    }

    @DeleteMapping("/{payrollId}")
    @Operation(summary = "Delete payroll", description = "Deletes a draft payroll")
    public ResponseEntity<Void> deletePayroll(@PathVariable Long payrollId) {
        payrollService.deletePayroll(payrollId);
        return ResponseEntity.noContent().build();
    }

    /**
     * Converts Payroll entity to DTO with all payroll items.
     */
    private PayrollDTO convertToDTO(Payroll payroll) {
        PayrollDTO dto = modelMapper.map(payroll, PayrollDTO.class);

        List<PayrollItemDTO> itemDTOs = payroll.getPayrollItems().stream()
            .map(item -> modelMapper.map(item, PayrollItemDTO.class))
            .collect(Collectors.toList());

        dto.setPayrollItems(itemDTOs);
        return dto;
    }
}
