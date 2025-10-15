# Payroll Check System - Project Structure

## Overview

This document provides a comprehensive overview of the Payroll Check System architecture and components.

## System Architecture

```
┌─────────────────────────────────────────────────────────┐
│                   Presentation Layer                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   Company    │  │   Employee   │  │   Payroll    │  │
│  │  Controller  │  │  Controller  │  │  Controller  │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                    Service Layer                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   Company    │  │   Employee   │  │   Payroll    │  │
│  │   Service    │  │   Service    │  │   Service    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│                    ┌──────────────┐                      │
│                    │     Tax      │                      │
│                    │ Calculation  │                      │
│                    │   Service    │                      │
│                    └──────────────┘                      │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                 Repository Layer (JPA)                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │   Company    │  │   Employee   │  │   Payroll    │  │
│  │  Repository  │  │  Repository  │  │  Repository  │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│                    Database Layer                        │
│           H2 (Development) / PostgreSQL (Production)     │
└─────────────────────────────────────────────────────────┘
```

## Directory Structure

```
Payroll-Check/
│
├── src/
│   ├── main/
│   │   ├── java/com/payrollcheck/
│   │   │   │
│   │   │   ├── PayrollCheckApplication.java     # Main application entry point
│   │   │   │
│   │   │   ├── config/                          # Configuration classes
│   │   │   │   ├── DataInitializer.java         # Sample data loader
│   │   │   │   ├── ModelMapperConfig.java       # DTO mapping configuration
│   │   │   │   ├── OpenApiConfig.java           # Swagger/OpenAPI configuration
│   │   │   │   └── SecurityConfig.java          # Security configuration
│   │   │   │
│   │   │   ├── controller/                      # REST API Controllers
│   │   │   │   ├── CompanyController.java       # Company endpoints
│   │   │   │   ├── EmployeeController.java      # Employee endpoints
│   │   │   │   ├── PayrollController.java       # Payroll endpoints
│   │   │   │   └── PayrollItemController.java   # Payroll item endpoints
│   │   │   │
│   │   │   ├── dto/                             # Data Transfer Objects
│   │   │   │   ├── CompanyDTO.java
│   │   │   │   ├── EmployeeDTO.java
│   │   │   │   ├── PayrollDTO.java
│   │   │   │   ├── PayrollItemDTO.java
│   │   │   │   ├── CreatePayrollRequest.java
│   │   │   │   └── UpdatePayrollItemRequest.java
│   │   │   │
│   │   │   ├── exception/                       # Exception handling
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── DuplicateResourceException.java
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   └── ValidationErrorResponse.java
│   │   │   │
│   │   │   ├── model/                           # Domain entities
│   │   │   │   ├── BaseEntity.java              # Base entity with audit fields
│   │   │   │   ├── Company.java                 # Company entity
│   │   │   │   ├── Employee.java                # Employee entity
│   │   │   │   ├── Payroll.java                 # Payroll entity
│   │   │   │   ├── PayrollItem.java             # PayrollItem entity
│   │   │   │   └── enums/
│   │   │   │       ├── EmploymentType.java
│   │   │   │       ├── PayFrequency.java
│   │   │   │       └── PayrollStatus.java
│   │   │   │
│   │   │   ├── repository/                      # Data access layer
│   │   │   │   ├── CompanyRepository.java
│   │   │   │   ├── EmployeeRepository.java
│   │   │   │   ├── PayrollRepository.java
│   │   │   │   └── PayrollItemRepository.java
│   │   │   │
│   │   │   └── service/                         # Business logic
│   │   │       ├── CompanyService.java
│   │   │       ├── EmployeeService.java
│   │   │       ├── PayrollService.java
│   │   │       └── TaxCalculationService.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml                  # Main configuration
│   │       └── application-prod.yml             # Production configuration
│   │
│   └── test/
│       └── java/                                # Test classes (to be implemented)
│
├── pom.xml                                      # Maven dependencies
├── README.md                                    # Main documentation
├── QUICKSTART.md                                # Quick start guide
├── PROJECT_STRUCTURE.md                         # This file
└── .gitignore                                   # Git ignore rules
```

## Core Components

### 1. Domain Models (Entities)

#### Company
- Represents a business entity using the payroll system
- **Key Fields**: name, EIN, address, contact info
- **Relationships**: One-to-Many with Employee and Payroll

#### Employee
- Represents a person employed by a company
- **Key Fields**: personal info, SSN, compensation, tax withholding
- **Relationships**: Many-to-One with Company, One-to-Many with PayrollItem

#### Payroll
- Represents a payroll run for a specific pay period
- **Key Fields**: period dates, pay date, status, totals
- **Relationships**: Many-to-One with Company, One-to-Many with PayrollItem

#### PayrollItem
- Represents an individual employee's payment in a payroll run
- **Key Fields**: gross pay, taxes, deductions, net pay, YTD totals
- **Relationships**: Many-to-One with Payroll and Employee

### 2. Services

#### CompanyService
- CRUD operations for companies
- Company search and filtering
- Active/inactive status management

#### EmployeeService
- Employee lifecycle management (hire, update, terminate)
- Employee queries by various criteria
- Department and employment type filtering

#### PayrollService
- Payroll creation and management
- Payroll item generation
- Payroll processing workflow
- Year-to-date calculations

#### TaxCalculationService
- Federal income tax calculation (2024 brackets)
- FICA tax calculation (Social Security and Medicare)
- State income tax calculation
- Wage base limit tracking

### 3. Repositories

All repositories extend `JpaRepository` and provide:
- Standard CRUD operations
- Custom query methods
- Complex queries using @Query annotations
- Optimized data access patterns

### 4. Controllers (REST API)

#### CompanyController
- `POST /api/companies` - Create company
- `GET /api/companies/{id}` - Get company
- `PUT /api/companies/{id}` - Update company
- `PATCH /api/companies/{id}/activate` - Activate
- `DELETE /api/companies/{id}` - Delete

#### EmployeeController
- `POST /api/companies/{companyId}/employees` - Create employee
- `GET /api/companies/{companyId}/employees` - List employees
- `PUT /api/companies/{companyId}/employees/{id}` - Update employee
- `PATCH /api/companies/{companyId}/employees/{id}/terminate` - Terminate

#### PayrollController
- `POST /api/companies/{companyId}/payrolls` - Create payroll
- `POST /api/companies/{companyId}/payrolls/{id}/generate-items` - Generate items
- `POST /api/companies/{companyId}/payrolls/{id}/process` - Process payroll
- `GET /api/companies/{companyId}/payrolls` - List payrolls

#### PayrollItemController
- `PUT /api/payroll-items/{id}` - Update item
- `GET /api/payroll-items/employee/{employeeId}` - Get by employee

### 5. Configuration

#### SecurityConfig
- Basic authentication setup
- CORS configuration
- Public endpoints for Swagger and H2 console

#### ModelMapperConfig
- DTO to Entity mapping
- Entity to DTO mapping
- Custom mapping rules

#### OpenApiConfig
- Swagger/OpenAPI documentation
- API metadata
- Security scheme configuration

#### DataInitializer
- Sample data creation for development
- Pre-populates companies and employees
- Only runs in non-production profiles

## Database Schema

### Core Tables

```sql
companies
├── id (PK)
├── name
├── ein (UNIQUE)
├── address, city, state, zip_code
├── email, phone
├── is_active
└── created_at, updated_at, version

employees
├── id (PK)
├── company_id (FK)
├── first_name, last_name
├── ssn (UNIQUE)
├── email (UNIQUE)
├── phone, address, city, state, zip_code
├── date_of_birth, hire_date, termination_date
├── employment_type, job_title, department
├── pay_frequency, salary, hourly_rate
├── federal_allowances, state_allowances
├── additional_federal_withholding, additional_state_withholding
├── is_active
└── created_at, updated_at, version

payrolls
├── id (PK)
├── company_id (FK)
├── period_start_date, period_end_date, pay_date
├── status
├── total_gross_pay, total_net_pay, total_taxes, total_deductions
├── processed_date, processed_by
├── notes
└── created_at, updated_at, version

payroll_items
├── id (PK)
├── payroll_id (FK)
├── employee_id (FK)
├── gross_pay, regular_hours, overtime_hours, bonus, commission
├── federal_income_tax, state_income_tax
├── social_security_tax, medicare_tax
├── health_insurance, retirement_401k, other_deductions
├── net_pay
├── year_to_date_gross, year_to_date_tax
├── notes
└── created_at, updated_at, version
```

## Key Features

### Tax Calculation Engine
- Progressive federal tax brackets
- Social Security wage base limit tracking
- Medicare and Additional Medicare tax
- State-specific tax rates
- Year-to-date accumulation

### Payroll Processing Workflow
1. **DRAFT** - Payroll created, editable
2. **PENDING** - Ready for review
3. **PROCESSING** - Being processed
4. **PROCESSED** - Completed
5. **COMPLETED** - Payments made
6. **CANCELLED** - Cancelled before processing
7. **FAILED** - Processing failed

### Validation & Error Handling
- Bean Validation (JSR 380)
- Custom business rule validation
- Global exception handler
- Structured error responses

### API Documentation
- OpenAPI 3.0 specification
- Interactive Swagger UI
- Request/response examples
- Authentication documentation

## Technology Highlights

- **Spring Boot 3.2.0** - Latest stable release
- **Java 17** - Modern Java features
- **JPA/Hibernate** - ORM and data persistence
- **H2/PostgreSQL** - Flexible database support
- **Lombok** - Reduced boilerplate
- **ModelMapper** - DTO conversion
- **Spring Security** - Authentication
- **SpringDoc OpenAPI** - API documentation

## Statistics

- **37 Java source files**
- **4 Controllers** (REST endpoints)
- **4 Services** (Business logic)
- **4 Repositories** (Data access)
- **7 Domain entities**
- **6 DTOs** (Data transfer)
- **3 Enumerations**
- **4 Configuration classes**
- **6 Exception classes**

## Design Patterns Used

1. **Repository Pattern** - Data access abstraction
2. **Service Layer Pattern** - Business logic separation
3. **DTO Pattern** - Data transfer between layers
4. **Builder Pattern** - Complex object construction
5. **Dependency Injection** - Loose coupling
6. **Strategy Pattern** - Tax calculation strategies

## Best Practices Implemented

- Clear separation of concerns (MVC architecture)
- Comprehensive input validation
- Proper error handling and logging
- RESTful API design
- Transaction management
- Audit trail (created_at, updated_at)
- Optimistic locking (version field)
- Bidirectional relationship management
- Query optimization with indexes

---

**Version**: 1.0.0
**Last Updated**: 2024
