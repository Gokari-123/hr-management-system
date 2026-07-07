package com.hrms.HrManagementSystem.Services;

import com.hrms.HrManagementSystem.Dto.Request.LeaveRequestDto;
import com.hrms.HrManagementSystem.Entity.LeaveRequest;

import java.util.List;

public interface LeaveService {
    LeaveRequest applyLeave(Long employeeId, LeaveRequestDto dto);
    LeaveRequest approveLeave(Long leaveId, Long approverId, String remarks);
    LeaveRequest rejectLeave(Long leaveId, Long approverId, String remarks);
    LeaveRequest cancelLeave(Long leaveId, Long employeeId);
    List<LeaveRequest> getLeavesByEmployee(Long employeeId);
    List<LeaveRequest> getPendingLeaves();
}