package com.hrms.HrManagementSystem.Dto.Response;

import com.hrms.HrManagementSystem.Entity.Employee;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private LocalDate hireDate;
    private String department;
    private String designation;
    private BigDecimal baseSalary;
    private Employee.EmploymentStatus employmentStatus;
    private String profilePictureUrl;
    private String address;
    private String city;
    private String state;
    private String country;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String managerName;
    private Long managerId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}