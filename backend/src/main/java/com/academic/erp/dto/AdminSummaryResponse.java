package com.academic.erp.dto;

public record AdminSummaryResponse(
    long facultyCount,
    long courseCount,
    long studentCount,
    long enrollmentCount,
    long gradedEnrollmentCount
) { }
