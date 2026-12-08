package com.academic.erp.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record StudentGradeResponse(
    Long studentId,
    String rollNumber,
    String fullName,
    String email,
    BigDecimal marks,
    Instant gradedAt,
    String gradedByEmployeeId,
    String gradedByName
) { }
