package com.payrollcheck.controller;

import com.payrollcheck.dto.PayrollItemDTO;
import com.payrollcheck.dto.UpdatePayrollItemRequest;
import com.payrollcheck.model.PayrollItem;
import com.payrollcheck.service.PayrollService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for payroll item operations.
 */
@RestController
@RequestMapping("/api/payroll-items")
@RequiredArgsConstructor
@Tag(name = "Payroll Items", description = "APIs for managing individual payroll items")
public class PayrollItemController {

    private final PayrollService payrollService;
    private final ModelMapper modelMapper;

    @PutMapping("/{itemId}")
    @Operation(summary = "Update payroll item", description = "Updates a payroll item with custom hours, bonuses, or deductions")
    public ResponseEntity<PayrollItemDTO> updatePayrollItem(
        @PathVariable Long itemId,
        @Valid @RequestBody UpdatePayrollItemRequest request
    ) {
        PayrollItem updatedItem = payrollService.updatePayrollItem(
            itemId,
            request.getRegularHours(),
            request.getOvertimeHours(),
            request.getBonus(),
            request.getCommission(),
            request.getHealthInsurance(),
            request.getRetirement401k(),
            request.getOtherDeductions()
        );

        return ResponseEntity.ok(modelMapper.map(updatedItem, PayrollItemDTO.class));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Get payroll items by employee", description = "Retrieves all payroll items for an employee")
    public ResponseEntity<List<PayrollItemDTO>> getPayrollItemsByEmployee(@PathVariable Long employeeId) {
        List<PayrollItem> items = payrollService.getPayrollItemsByEmployee(employeeId);
        List<PayrollItemDTO> itemDTOs = items.stream()
            .map(item -> modelMapper.map(item, PayrollItemDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(itemDTOs);
    }
}
