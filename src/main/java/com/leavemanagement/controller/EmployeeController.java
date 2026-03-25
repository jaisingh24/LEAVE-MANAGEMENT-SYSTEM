package com.leavemanagement.controller;

import com.leavemanagement.dto.BalanceResponse;
import com.leavemanagement.dto.CreateEmployeeRequest;
import com.leavemanagement.model.Employee;
import com.leavemanagement.model.LeaveRequest;
import com.leavemanagement.service.EmployeeService;
import com.leavemanagement.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private  final EmployeeService employeeService;


    @PostMapping
    public ResponseEntity<Employee> addEmployee(@Valid @RequestBody CreateEmployeeRequest request) {
        Employee saved = employeeService.addEmployee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}/balance")
    public BalanceResponse getBalance(@PathVariable Long id) {
        int balance = employeeService.getLeaveBalance(id);
        return new BalanceResponse(id, balance);
    }


}
