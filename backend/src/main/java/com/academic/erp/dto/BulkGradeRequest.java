package com.academic.erp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record BulkGradeRequest(
    @NotEmpty(message = "At least one student grade is required")
    @Size(max = 200, message = "A single group update cannot contain more than 200 students")
    List<@Valid GradeEntryRequest> grades
) { }
