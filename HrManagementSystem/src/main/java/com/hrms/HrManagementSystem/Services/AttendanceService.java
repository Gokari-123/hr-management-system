package com.hrms.HrManagementSystem.Services;

import com.hrms.HrManagementSystem.Entity.Attendance;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    Attendance checkIn(Long employeeId);
    Attendance checkOut(Long employeeId);
    Attendance markAttendance(Long employeeId, LocalDate date, Attendance.AttendanceStatus status, String remarks);
    List<Attendance> getAttendanceByEmployee(Long employeeId);
    List<Attendance> getAttendanceByEmployeeAndDateRange(Long employeeId, LocalDate start, LocalDate end);
    Long countPresentDays(Long employeeId, LocalDate start, LocalDate end);
}
