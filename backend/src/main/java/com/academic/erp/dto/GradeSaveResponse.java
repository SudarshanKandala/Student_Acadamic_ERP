package com.academic.erp.dto;

import java.util.List;

public record GradeSaveResponse(
    String message,
    int updatedCount,
    List<StudentGradeResponse> grades
) { }
