package com.payrollcheck.config;

import com.payrollcheck.dto.*;
import com.payrollcheck.model.*;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for ModelMapper bean.
 * Provides DTO to Entity mapping functionality.
 */
@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration()
            .setMatchingStrategy(MatchingStrategies.STRICT)
            .setSkipNullEnabled(true);

        configureCompanyMapping(modelMapper);
        configureEmployeeMapping(modelMapper);
        configurePayrollMapping(modelMapper);
        configurePayrollItemMapping(modelMapper);

        return modelMapper;
    }

    private void configureCompanyMapping(ModelMapper modelMapper) {
        modelMapper.createTypeMap(Company.class, CompanyDTO.class);
        modelMapper.createTypeMap(CompanyDTO.class, Company.class)
            .addMappings(mapper -> {
                mapper.skip(Company::setId);
                mapper.skip(Company::setEmployees);
                mapper.skip(Company::setPayrolls);
            });
    }

    private void configureEmployeeMapping(ModelMapper modelMapper) {
        modelMapper.createTypeMap(Employee.class, EmployeeDTO.class);
        modelMapper.createTypeMap(EmployeeDTO.class, Employee.class)
            .addMappings(mapper -> {
                mapper.skip(Employee::setId);
                mapper.skip(Employee::setCompany);
                mapper.skip(Employee::setPayrollItems);
            });
    }

    private void configurePayrollMapping(ModelMapper modelMapper) {
        modelMapper.createTypeMap(Payroll.class, PayrollDTO.class)
            .addMappings(mapper -> mapper.map(src -> src.getCompany().getId(), PayrollDTO::setCompanyId));

        modelMapper.createTypeMap(PayrollDTO.class, Payroll.class)
            .addMappings(mapper -> {
                mapper.skip(Payroll::setId);
                mapper.skip(Payroll::setCompany);
                mapper.skip(Payroll::setPayrollItems);
            });
    }

    private void configurePayrollItemMapping(ModelMapper modelMapper) {
        modelMapper.createTypeMap(PayrollItem.class, PayrollItemDTO.class)
            .addMappings(mapper -> {
                mapper.map(src -> src.getPayroll().getId(), PayrollItemDTO::setPayrollId);
                mapper.map(src -> src.getEmployee().getId(), PayrollItemDTO::setEmployeeId);
                mapper.map(src -> src.getEmployee().getFullName(), PayrollItemDTO::setEmployeeName);
            });

        modelMapper.createTypeMap(PayrollItemDTO.class, PayrollItem.class)
            .addMappings(mapper -> {
                mapper.skip(PayrollItem::setId);
                mapper.skip(PayrollItem::setPayroll);
                mapper.skip(PayrollItem::setEmployee);
            });
    }
}
