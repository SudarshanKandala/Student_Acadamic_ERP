package com.academic.erp.dto;

public record CourseSummaryResponse(
    Long id,
    String courseCode,
    String title,
    Integer credits,
    String specialization,
    String roomNumber
) { }
