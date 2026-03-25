package com.leavemanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateEmployeeRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String department,
        @NotNull LocalDate joiningDate
) {}
