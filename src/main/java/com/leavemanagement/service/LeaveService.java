package com.leavemanagement.service;

import com.leavemanagement.dto.ApproveLeaveRequest;
import com.leavemanagement.dto.ApplyLeaveRequest;
import com.leavemanagement.exception.BadRequestException;
import com.leavemanagement.exception.ResourceNotFoundException;
import com.leavemanagement.model.Employee;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.repository.EmployeeRepository;
import com.leavemanagement.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {
private LeaveRequest leaveRequest;

@Autowired
    private  final EmployeeRepository employeeRepository;
    @Autowired
    private  final LeaveRequestRepository leaveRequestRepository;

    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequestRepository.findByStatus(LeaveRequest.Status.PENDING);
    }

    @Transactional
    public LeaveRequest applyLeave(ApplyLeaveRequest req) {
        Employee employee = employeeRepository.findById(req.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: id=" + req.employeeId()));

        LocalDate start = req.startDate();
        LocalDate end = req.endDate();
        validateDates(employee, start, end);

        int days = daysInclusive(start, end);
        if (days > employee.getLeaveBalance()) {
            throw new BadRequestException("Insufficient leave balance. Requested: " + days + ", Available: " + employee.getLeaveBalance());
        }

        long overlaps = leaveRequestRepository.countOverlaps(
                employee.getId(),
                List.of(LeaveRequest.Status.PENDING, LeaveRequest.Status.APPROVED),
                start, end
        );
        if (overlaps > 0) {
            throw new BadRequestException("Overlapping leave request exists for the given dates");
        }

        LeaveRequest lr = new LeaveRequest();
        lr.setEmployee(employee);
        lr.setStartDate(start);
        lr.setEndDate(end);
        lr.setStatus(LeaveRequest.Status.PENDING);
        return leaveRequestRepository.save(lr);
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    @Transactional
    public LeaveRequest approveOrReject(Long leaveId, ApproveLeaveRequest req) {
        LeaveRequest lr = leaveRequestRepository.findById(leaveId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found: id=" + leaveId));
        if (lr.getStatus() != LeaveRequest.Status.PENDING) {
            throw new BadRequestException("Only PENDING leave requests can be processed");
        }
        Employee employee = lr.getEmployee();
        int days = daysInclusive(lr.getStartDate(), lr.getEndDate());

        if (Boolean.TRUE.equals(req.approve())) {
            if (days > employee.getLeaveBalance()) {
                throw new BadRequestException("Insufficient leave balance to approve. Needed: " + days + ", Available: " + employee.getLeaveBalance());
            }
            long overlaps = leaveRequestRepository.countOverlapsExcludingId(
                    employee.getId(), lr.getId(),
                    List.of(LeaveRequest.Status.PENDING, LeaveRequest.Status.APPROVED),
                    lr.getStartDate(), lr.getEndDate()
            );
            if (overlaps > 0) {
                throw new BadRequestException("Overlapping leave request exists; cannot approve");
            }
            lr.setStatus(LeaveRequest.Status.APPROVED);
            employee.setLeaveBalance(employee.getLeaveBalance() - days);
            employeeRepository.save(employee);
        } else {
            lr.setStatus(LeaveRequest.Status.REJECTED);
        }
        return leaveRequestRepository.save(lr);
    }

    private void validateDates(Employee employee, LocalDate start, LocalDate end) {
        if (start == null || end == null) {
            throw new BadRequestException("Start date and end date are required");
        }
        if (end.isBefore(start)) {
            throw new BadRequestException("Invalid date range: end date cannot be before start date");
        }
        if (start.isBefore(employee.getJoiningDate())) {
            throw new BadRequestException("Cannot apply leave before joining date: " + employee.getJoiningDate());
        }
    }

    private int daysInclusive(LocalDate start, LocalDate end) {
        long diff = ChronoUnit.DAYS.between(start, end) + 1; // inclusive
        if (diff <= 0) {
            throw new BadRequestException("Invalid date range; number of days must be positive");
        }
        return Math.toIntExact(diff);
    }
}
