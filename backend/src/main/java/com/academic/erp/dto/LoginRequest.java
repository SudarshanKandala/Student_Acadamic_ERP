package com.academic.erp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "Employee ID is required")
    @Size(max = 32, message = "Employee ID is too long")
    String employeeId,

    @NotBlank(message = "Password is required")
    @Size(max = 72, message = "Password is too long")
    String password
) { }
