package com.payrollcheck.controller;

import com.payrollcheck.dto.EmployeeDTO;
import com.payrollcheck.model.Employee;
import com.payrollcheck.model.enums.EmploymentType;
import com.payrollcheck.service.EmployeeService;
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
 * REST controller for employee management operations.
 */
@RestController
@RequestMapping("/api/companies/{companyId}/employees")
@RequiredArgsConstructor
@Tag(name = "Employee Management", description = "APIs for managing employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final ModelMapper modelMapper;

    @PostMapping
    @Operation(summary = "Create a new employee", description = "Creates a new employee for a company")
    public ResponseEntity<EmployeeDTO> createEmployee(
        @PathVariable Long companyId,
        @Valid @RequestBody EmployeeDTO employeeDTO
    ) {
        Employee employee = modelMapper.map(employeeDTO, Employee.class);
        Employee savedEmployee = employeeService.createEmployee(companyId, employee);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(modelMapper.map(savedEmployee, EmployeeDTO.class));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get employee by ID", description = "Retrieves an employee by ID")
    public ResponseEntity<EmployeeDTO> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(modelMapper.map(employee, EmployeeDTO.class));
    }

    @GetMapping
    @Operation(summary = "Get all employees", description = "Retrieves all employees for a company")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByCompany(@PathVariable Long companyId) {
        List<Employee> employees = employeeService.getEmployeesByCompany(companyId);
        List<EmployeeDTO> employeeDTOs = employees.stream()
            .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(employeeDTOs);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active employees", description = "Retrieves all active employees for a company")
    public ResponseEntity<List<EmployeeDTO>> getActiveEmployees(@PathVariable Long companyId) {
        List<Employee> employees = employeeService.getActiveEmployeesByCompany(companyId);
        List<EmployeeDTO> employeeDTOs = employees.stream()
            .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(employeeDTOs);
    }

    @GetMapping("/type/{employmentType}")
    @Operation(summary = "Get employees by type", description = "Retrieves employees by employment type")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByType(
        @PathVariable Long companyId,
        @PathVariable EmploymentType employmentType
    ) {
        List<Employee> employees = employeeService.getEmployeesByType(companyId, employmentType);
        List<EmployeeDTO> employeeDTOs = employees.stream()
            .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(employeeDTOs);
    }

    @GetMapping("/department/{department}")
    @Operation(summary = "Get employees by department", description = "Retrieves employees by department")
    public ResponseEntity<List<EmployeeDTO>> getEmployeesByDepartment(
        @PathVariable Long companyId,
        @PathVariable String department
    ) {
        List<Employee> employees = employeeService.getEmployeesByDepartment(companyId, department);
        List<EmployeeDTO> employeeDTOs = employees.stream()
            .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(employeeDTOs);
    }

    @GetMapping("/search")
    @Operation(summary = "Search employees by name", description = "Searches employees by first or last name")
    public ResponseEntity<List<EmployeeDTO>> searchEmployees(
        @PathVariable Long companyId,
        @RequestParam String name
    ) {
        List<Employee> employees = employeeService.searchEmployeesByName(companyId, name);
        List<EmployeeDTO> employeeDTOs = employees.stream()
            .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(employeeDTOs);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update employee", description = "Updates an existing employee")
    public ResponseEntity<EmployeeDTO> updateEmployee(
        @PathVariable Long id,
        @Valid @RequestBody EmployeeDTO employeeDTO
    ) {
        Employee employee = modelMapper.map(employeeDTO, Employee.class);
        Employee updatedEmployee = employeeService.updateEmployee(id, employee);
        return ResponseEntity.ok(modelMapper.map(updatedEmployee, EmployeeDTO.class));
    }

    @PatchMapping("/{id}/terminate")
    @Operation(summary = "Terminate employee", description = "Terminates an employee")
    public ResponseEntity<Void> terminateEmployee(
        @PathVariable Long id,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate terminationDate
    ) {
        employeeService.terminateEmployee(id, terminationDate);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reactivate")
    @Operation(summary = "Reactivate employee", description = "Reactivates a terminated employee")
    public ResponseEntity<Void> reactivateEmployee(@PathVariable Long id) {
        employeeService.reactivateEmployee(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete employee", description = "Deletes an employee (use terminate instead)")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }
}
