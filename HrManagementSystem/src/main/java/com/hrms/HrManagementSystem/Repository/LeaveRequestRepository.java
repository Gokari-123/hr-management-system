package com.hrms.HrManagementSystem.Repository;

import com.hrms.HrManagementSystem.Entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeId(Long employeeId);

    List<LeaveRequest> findByStatus(LeaveRequest.LeaveStatus status);

    List<LeaveRequest> findByEmployeeIdAndStatus(Long employeeId, LeaveRequest.LeaveStatus status);

    @Query("SELECT SUM(lr.totalDays) FROM LeaveRequest lr WHERE lr.employee.id = :empId " +
            "AND lr.leaveType = :type AND lr.status = 'APPROVED'")
    Integer getTotalApprovedLeavesByType(@Param("empId") Long empId,
                                         @Param("type") LeaveRequest.LeaveType type);
}
