package com.hrms.HrManagementSystem.Dto.Request;

import com.hrms.HrManagementSystem.Entity.Employee;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class EmployeeRequest {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email is required")
    private String email;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    private String phoneNumber;
    private LocalDate dateOfBirth;

    @NotNull(message = "Hire date is required")
    private LocalDate hireDate;

    @NotBlank(message = "Department is required")
    private String department;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotNull(message = "Base salary is required")
    @Positive(message = "Salary must be positive")
    private BigDecimal baseSalary;

    private String address;
    private String city;
    private String state;
    private String country;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private Long managerId;

    private Employee.EmploymentStatus employmentStatus;

    // Initial password for the user account
    @NotBlank(message = "Initial password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}