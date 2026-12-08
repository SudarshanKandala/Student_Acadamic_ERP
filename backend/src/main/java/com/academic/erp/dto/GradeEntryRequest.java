package com.academic.erp.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record GradeEntryRequest(
    @NotNull(message = "Student ID is required")
    @Positive(message = "Student ID must be a positive number")
    Long studentId,

    @NotNull(message = "Marks are required")
    @DecimalMin(value = "0.00", message = "Marks cannot be less than 0")
    @DecimalMax(value = "100.00", message = "Marks cannot be greater than 100")
    @Digits(integer = 3, fraction = 2, message = "Marks can have at most two decimal places")
    BigDecimal marks
) { }
