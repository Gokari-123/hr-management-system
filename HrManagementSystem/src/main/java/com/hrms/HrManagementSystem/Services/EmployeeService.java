package com.hrms.HrManagementSystem.Services;

import com.hrms.HrManagementSystem.Dto.Request.EmployeeRequest;
import com.hrms.HrManagementSystem.Dto.Response.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);
    EmployeeResponse getEmployeeById(Long id);
    EmployeeResponse getEmployeeByUserId(Long userId);
    Page<EmployeeResponse> getAllEmployees(Pageable pageable);
    Page<EmployeeResponse> searchEmployees(String keyword, Pageable pageable);
    List<EmployeeResponse> getEmployeesByDepartment(String department);
    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);
    void deactivateEmployee(Long id);
    List<String> getAllDepartments();
}
