package com.hrms.HrManagementSystem.ServicesImpl;

import com.hrms.HrManagementSystem.Entity.Payroll;

import java.time.LocalDate;
import java.util.List;

public interface PayrollService {
    Payroll generatePayroll(Long employeeId, LocalDate periodStart, LocalDate periodEnd);
    Payroll processPayroll(Long payrollId);
    Payroll markAsPaid(Long payrollId, String paymentMethod);
    List<Payroll> getPayrollsByEmployee(Long employeeId);
    List<Payroll> getPendingPayrolls();
}
