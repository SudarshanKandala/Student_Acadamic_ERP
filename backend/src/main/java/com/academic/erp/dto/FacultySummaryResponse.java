package com.academic.erp.dto;

public record FacultySummaryResponse(
    Long id,
    String employeeId,
    String fullName,
    String email,
    String role
) { }
