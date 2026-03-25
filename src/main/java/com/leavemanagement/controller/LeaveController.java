package com.leavemanagement.controller;

import com.leavemanagement.dto.ApplyLeaveRequest;
import com.leavemanagement.dto.ApproveLeaveRequest;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/leave")
@RequiredArgsConstructor
public class LeaveController {

    @Autowired
    private  final LeaveService leaveService;

    @PostMapping("/apply")
    public ResponseEntity<LeaveRequest> applyLeave(@Valid @RequestBody ApplyLeaveRequest request) {
        LeaveRequest leaveRequest = leaveService.applyLeave(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(leaveRequest);
    }

    @PutMapping("/approve/{leaveId}")
    public ResponseEntity<LeaveRequest> approveOrRejectLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody ApproveLeaveRequest request) {
        LeaveRequest updated = leaveService.approveOrReject(leaveId, request);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/all")
    public ResponseEntity<List<LeaveRequest>> getAllLeaveRequests() {
        return ResponseEntity.ok(leaveService.getAllLeaveRequests());
    }
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveRequest>> getPendingLeaveRequests() {
        return ResponseEntity.ok(leaveService.getPendingLeaveRequests());
    }

}
