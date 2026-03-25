package com.leavemanagement.service;

import com.leavemanagement.dto.CreateEmployeeRequest;
import com.leavemanagement.exception.BadRequestException;
import com.leavemanagement.exception.ResourceNotFoundException;
import com.leavemanagement.model.Employee;
import com.leavemanagement.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Transactional
    public Employee addEmployee(CreateEmployeeRequest req) {
        employeeRepository.findByEmail(req.email()).ifPresent(e -> {
            throw new BadRequestException("Email already exists: " + req.email());
        });
        Employee e = new Employee();
        e.setName(req.name());
        e.setEmail(req.email());
        e.setDepartment(req.department());
        e.setJoiningDate(req.joiningDate());
        e.setLeaveBalance(20); // default
        return employeeRepository.save(e);
    }

    @Transactional(readOnly = true)
    public int getLeaveBalance(Long employeeId) {
        Employee e = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: id=" + employeeId));
        return e.getLeaveBalance();
    }
}
