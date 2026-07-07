package com.hrms.HrManagementSystem.Repository;

import com.hrms.HrManagementSystem.Entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeId(Long employeeId);

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
            Long employeeId, LocalDate start, LocalDate end);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.employee.id = :empId " +
            "AND a.status = 'PRESENT' AND a.attendanceDate BETWEEN :start AND :end")
    Long countPresentDays(@Param("empId") Long empId,
                          @Param("start") LocalDate start, @Param("end") LocalDate end);
}
