package com.hrms.HrManagementSystem.Repository;

import com.hrms.HrManagementSystem.Entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    List<Payroll> findByEmployeeId(Long employeeId);

    List<Payroll> findByStatus(Payroll.PayrollStatus status);

    Optional<Payroll> findByEmployeeIdAndPayPeriodStartAndPayPeriodEnd(
            Long employeeId, LocalDate start, LocalDate end);
}
