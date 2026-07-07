package com.hrms.HrManagementSystem.ServicesImpl;

import com.hrms.HrManagementSystem.Dto.Request.LeaveRequestDto;
import com.hrms.HrManagementSystem.Entity.Employee;
import com.hrms.HrManagementSystem.Entity.LeaveRequest;
import com.hrms.HrManagementSystem.Exception.BadRequestException;
import com.hrms.HrManagementSystem.Exception.ResourceNotFoundException;
import com.hrms.HrManagementSystem.Repository.EmployeeRepository;
import com.hrms.HrManagementSystem.Repository.LeaveRequestRepository;
import com.hrms.HrManagementSystem.Services.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class LeaveServiceImpl implements LeaveService {

    @Autowired private LeaveRequestRepository leaveRequestRepository;
    @Autowired private EmployeeRepository employeeRepository;

    @Override
    public LeaveRequest applyLeave(Long employeeId, LeaveRequestDto dto) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        if (dto.getEndDate().isBefore(dto.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        int totalDays = (int) ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;

        LeaveRequest leave = LeaveRequest.builder()
                .employee(employee)
                .leaveType(dto.getLeaveType())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .totalDays(totalDays)
                .reason(dto.getReason())
                .status(LeaveRequest.LeaveStatus.PENDING)
                .build();

        return leaveRequestRepository.save(leave);
    }

    @Override
    public LeaveRequest approveLeave(Long leaveId, Long approverId, String remarks) {
        LeaveRequest leave = getLeaveOrThrow(leaveId);
        Employee approver = employeeRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", approverId));

        if (leave.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending leaves can be approved");
        }

        leave.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        leave.setApprovedBy(approver);
        leave.setApprovalRemarks(remarks);
        return leaveRequestRepository.save(leave);
    }

    @Override
    public LeaveRequest rejectLeave(Long leaveId, Long approverId, String remarks) {
        LeaveRequest leave = getLeaveOrThrow(leaveId);
        Employee approver = employeeRepository.findById(approverId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", approverId));

        if (leave.getStatus() != LeaveRequest.LeaveStatus.PENDING) {
            throw new BadRequestException("Only pending leaves can be rejected");
        }

        leave.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        leave.setApprovedBy(approver);
        leave.setApprovalRemarks(remarks);
        return leaveRequestRepository.save(leave);
    }

    @Override
    public LeaveRequest cancelLeave(Long leaveId, Long employeeId) {
        LeaveRequest leave = getLeaveOrThrow(leaveId);

        if (!leave.getEmployee().getId().equals(employeeId)) {
            throw new BadRequestException("You can only cancel your own leave requests");
        }
        if (leave.getStatus() == LeaveRequest.LeaveStatus.APPROVED) {
            throw new BadRequestException("Approved leaves cannot be cancelled directly");
        }

        leave.setStatus(LeaveRequest.LeaveStatus.CANCELLED);
        return leaveRequestRepository.save(leave);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> getLeavesByEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequest> getPendingLeaves() {
        return leaveRequestRepository.findByStatus(LeaveRequest.LeaveStatus.PENDING);
    }

    private LeaveRequest getLeaveOrThrow(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", id));
    }
}
