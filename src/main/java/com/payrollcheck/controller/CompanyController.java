package com.payrollcheck.controller;

import com.payrollcheck.dto.CompanyDTO;
import com.payrollcheck.model.Company;
import com.payrollcheck.service.CompanyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for company management operations.
 */
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "Company Management", description = "APIs for managing companies")
public class CompanyController {

    private final CompanyService companyService;
    private final ModelMapper modelMapper;

    @PostMapping
    @Operation(summary = "Create a new company", description = "Creates a new company in the system")
    public ResponseEntity<CompanyDTO> createCompany(@Valid @RequestBody CompanyDTO companyDTO) {
        Company company = modelMapper.map(companyDTO, Company.class);
        Company savedCompany = companyService.createCompany(company);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(modelMapper.map(savedCompany, CompanyDTO.class));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get company by ID", description = "Retrieves a company by its ID")
    public ResponseEntity<CompanyDTO> getCompanyById(@PathVariable Long id) {
        Company company = companyService.getCompanyById(id);
        return ResponseEntity.ok(modelMapper.map(company, CompanyDTO.class));
    }

    @GetMapping("/ein/{ein}")
    @Operation(summary = "Get company by EIN", description = "Retrieves a company by its EIN")
    public ResponseEntity<CompanyDTO> getCompanyByEin(@PathVariable String ein) {
        Company company = companyService.getCompanyByEin(ein);
        return ResponseEntity.ok(modelMapper.map(company, CompanyDTO.class));
    }

    @GetMapping
    @Operation(summary = "Get all companies", description = "Retrieves all companies")
    public ResponseEntity<List<CompanyDTO>> getAllCompanies() {
        List<Company> companies = companyService.getAllCompanies();
        List<CompanyDTO> companyDTOs = companies.stream()
            .map(company -> modelMapper.map(company, CompanyDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(companyDTOs);
    }

    @GetMapping("/active")
    @Operation(summary = "Get active companies", description = "Retrieves all active companies")
    public ResponseEntity<List<CompanyDTO>> getActiveCompanies() {
        List<Company> companies = companyService.getActiveCompanies();
        List<CompanyDTO> companyDTOs = companies.stream()
            .map(company -> modelMapper.map(company, CompanyDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(companyDTOs);
    }

    @GetMapping("/search")
    @Operation(summary = "Search companies by name", description = "Searches for companies by name")
    public ResponseEntity<List<CompanyDTO>> searchCompanies(@RequestParam String name) {
        List<Company> companies = companyService.searchCompaniesByName(name);
        List<CompanyDTO> companyDTOs = companies.stream()
            .map(company -> modelMapper.map(company, CompanyDTO.class))
            .collect(Collectors.toList());
        return ResponseEntity.ok(companyDTOs);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update company", description = "Updates an existing company")
    public ResponseEntity<CompanyDTO> updateCompany(
        @PathVariable Long id,
        @Valid @RequestBody CompanyDTO companyDTO
    ) {
        Company company = modelMapper.map(companyDTO, Company.class);
        Company updatedCompany = companyService.updateCompany(id, company);
        return ResponseEntity.ok(modelMapper.map(updatedCompany, CompanyDTO.class));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Deactivate company", description = "Deactivates a company")
    public ResponseEntity<Void> deactivateCompany(@PathVariable Long id) {
        companyService.deactivateCompany(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Activate company", description = "Activates a company")
    public ResponseEntity<Void> activateCompany(@PathVariable Long id) {
        companyService.activateCompany(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete company", description = "Deletes a company (use deactivate instead)")
    public ResponseEntity<Void> deleteCompany(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/employee-count")
    @Operation(summary = "Get active employee count", description = "Gets the count of active employees for a company")
    public ResponseEntity<Long> getActiveEmployeeCount(@PathVariable Long id) {
        Long count = companyService.getActiveEmployeeCount(id);
        return ResponseEntity.ok(count);
    }
}
