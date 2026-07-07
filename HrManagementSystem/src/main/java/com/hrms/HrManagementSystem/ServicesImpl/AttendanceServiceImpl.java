package com.hrms.HrManagementSystem.ServicesImpl;

import com.hrms.HrManagementSystem.Entity.Attendance;
import com.hrms.HrManagementSystem.Entity.Employee;
import com.hrms.HrManagementSystem.Exception.BadRequestException;
import com.hrms.HrManagementSystem.Exception.ResourceNotFoundException;
import com.hrms.HrManagementSystem.Repository.AttendanceRepository;
import com.hrms.HrManagementSystem.Repository.EmployeeRepository;
import com.hrms.HrManagementSystem.Services.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    @Autowired private AttendanceRepository attendanceRepository;
    @Autowired private EmployeeRepository employeeRepository;

    @Override
    public Attendance checkIn(Long employeeId) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        LocalDate today = LocalDate.now();
        Optional<Attendance> existing = attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, today);

        if (existing.isPresent() && existing.get().getCheckInTime() != null) {
            throw new BadRequestException("Already checked in today");
        }

        Attendance attendance = existing.orElse(Attendance.builder()
                .employee(employee)
                .attendanceDate(today)
                .status(Attendance.AttendanceStatus.PRESENT)
                .build());

        attendance.setCheckInTime(LocalTime.now());
        return attendanceRepository.save(attendance);
    }

    @Override
    public Attendance checkOut(Long employeeId) {
        LocalDate today = LocalDate.now();
        Attendance attendance = attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, today)
                .orElseThrow(() -> new BadRequestException("No check-in record found for today"));

        if (attendance.getCheckInTime() == null) {
            throw new BadRequestException("Must check in before checking out");
        }
        if (attendance.getCheckOutTime() != null) {
            throw new BadRequestException("Already checked out today");
        }

        attendance.setCheckOutTime(LocalTime.now());
        double hours = attendance.getCheckInTime().until(attendance.getCheckOutTime(),
                java.time.temporal.ChronoUnit.MINUTES) / 60.0;
        attendance.setWorkHours(Math.round(hours * 100.0) / 100.0);

        return attendanceRepository.save(attendance);
    }

    @Override
    public Attendance markAttendance(Long employeeId, LocalDate date,
                                     Attendance.AttendanceStatus status, String remarks) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, date)
                .orElse(Attendance.builder()
                        .employee(employee)
                        .attendanceDate(date)
                        .build());

        attendance.setStatus(status);
        attendance.setRemarks(remarks);
        return attendanceRepository.save(attendance);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Attendance> getAttendanceByEmployeeAndDateRange(Long employeeId,
                                                                LocalDate start, LocalDate end) {
        return attendanceRepository.findByEmployeeIdAndAttendanceDateBetween(employeeId, start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public Long countPresentDays(Long employeeId, LocalDate start, LocalDate end) {
        return attendanceRepository.countPresentDays(employeeId, start, end);
    }
}
