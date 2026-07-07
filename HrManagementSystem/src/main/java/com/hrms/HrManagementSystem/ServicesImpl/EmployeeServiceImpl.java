package com.hrms.HrManagementSystem.ServicesImpl;


import com.hrms.HrManagementSystem.Dto.Request.EmployeeRequest;
import com.hrms.HrManagementSystem.Dto.Response.EmployeeResponse;
import com.hrms.HrManagementSystem.Entity.Employee;
import com.hrms.HrManagementSystem.Entity.Role;
import com.hrms.HrManagementSystem.Entity.User;
import com.hrms.HrManagementSystem.Exception.BadRequestException;
import com.hrms.HrManagementSystem.Exception.ResourceNotFoundException;
import com.hrms.HrManagementSystem.Repository.EmployeeRepository;
import com.hrms.HrManagementSystem.Repository.RoleRepository;
import com.hrms.HrManagementSystem.Repository.UserRepository;
import com.hrms.HrManagementSystem.Services.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use: " + request.getEmail());
        }
        if (userRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BadRequestException("Employee ID already in use: " + request.getEmployeeId());
        }

        // Create User account
        Role employeeRole = roleRepository.findByName(Role.RoleName.ROLE_EMPLOYEE)
                .orElseThrow(() -> new BadRequestException("Default role not found"));

        Set<Role> roles = new HashSet<>();
        roles.add(employeeRole);

        User user = User.builder()
                .email(request.getEmail())
                .employeeId(request.getEmployeeId())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .isActive(true)
                .build();
        user = userRepository.save(user);

        // Build Employee profile
        Employee.EmployeeBuilder builder = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .dateOfBirth(request.getDateOfBirth())
                .hireDate(request.getHireDate())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .baseSalary(request.getBaseSalary())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .emergencyContactName(request.getEmergencyContactName())
                .emergencyContactPhone(request.getEmergencyContactPhone())
                .user(user);

        if (request.getEmploymentStatus() != null) {
            builder.employmentStatus(request.getEmploymentStatus());
        }

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager", request.getManagerId()));
            builder.manager(manager);
        }

        Employee employee = employeeRepository.save(builder.build());
        return toResponse(employee, request.getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        return toResponse(employee, employee.getUser() != null ? employee.getUser().getEmail() : null);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeByUserId(Long userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found for user: " + userId));
        return toResponse(employee, employee.getUser().getEmail());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(e -> toResponse(e, e.getUser() != null ? e.getUser().getEmail() : null));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> searchEmployees(String keyword, Pageable pageable) {
        return employeeRepository.searchEmployees(keyword, pageable)
                .map(e -> toResponse(e, e.getUser() != null ? e.getUser().getEmail() : null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department).stream()
                .map(e -> toResponse(e, e.getUser() != null ? e.getUser().getEmail() : null))
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setPhoneNumber(request.getPhoneNumber());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setBaseSalary(request.getBaseSalary());
        employee.setAddress(request.getAddress());
        employee.setCity(request.getCity());
        employee.setState(request.getState());
        employee.setCountry(request.getCountry());
        employee.setEmergencyContactName(request.getEmergencyContactName());
        employee.setEmergencyContactPhone(request.getEmergencyContactPhone());

        if (request.getEmploymentStatus() != null) {
            employee.setEmploymentStatus(request.getEmploymentStatus());
        }

        employee = employeeRepository.save(employee);
        return toResponse(employee, employee.getUser() != null ? employee.getUser().getEmail() : null);
    }

    @Override
    public void deactivateEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
        employee.setEmploymentStatus(Employee.EmploymentStatus.INACTIVE);
        if (employee.getUser() != null) {
            employee.getUser().setIsActive(false);
        }
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllDepartments() {
        return employeeRepository.findAllActiveDepartments();
    }

    private EmployeeResponse toResponse(Employee e, String email) {
        return EmployeeResponse.builder()
                .id(e.getId())
                .employeeId(e.getUser() != null ? e.getUser().getEmployeeId() : null)
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(email)
                .phoneNumber(e.getPhoneNumber())
                .dateOfBirth(e.getDateOfBirth())
                .hireDate(e.getHireDate())
                .department(e.getDepartment())
                .designation(e.getDesignation())
                .baseSalary(e.getBaseSalary())
                .employmentStatus(e.getEmploymentStatus())
                .profilePictureUrl(e.getProfilePictureUrl())
                .address(e.getAddress())
                .city(e.getCity())
                .state(e.getState())
                .country(e.getCountry())
                .emergencyContactName(e.getEmergencyContactName())
                .emergencyContactPhone(e.getEmergencyContactPhone())
                .managerId(e.getManager() != null ? e.getManager().getId() : null)
                .managerName(e.getManager() != null ?
                        e.getManager().getFirstName() + " " + e.getManager().getLastName() : null)
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
