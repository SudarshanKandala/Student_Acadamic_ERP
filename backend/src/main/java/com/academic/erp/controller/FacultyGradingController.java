package com.academic.erp.controller;

import com.academic.erp.dto.BulkGradeRequest;
import com.academic.erp.dto.CourseSummaryResponse;
import com.academic.erp.dto.GradeRequest;
import com.academic.erp.dto.GradeSaveResponse;
import com.academic.erp.dto.StudentGradeResponse;
import com.academic.erp.exception.ApiException;
import com.academic.erp.security.ApplicationUserPrincipal;
import com.academic.erp.service.FacultyGradingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@Validated
public class FacultyGradingController {
    private final FacultyGradingService gradingService;

    public FacultyGradingController(FacultyGradingService gradingService) {
        this.gradingService = gradingService;
    }

    @GetMapping("/courses")
    public List<CourseSummaryResponse> courses(Authentication authentication) {
        return gradingService.getCoursesForFaculty(requireFaculty(authentication).username());
    }

    @GetMapping("/courses/{courseId}/students")
    public List<StudentGradeResponse> students(
        @PathVariable @Positive(message = "Course ID must be positive") Long courseId,
        Authentication authentication
    ) {
        return gradingService.getStudentsForCourse(courseId, requireFaculty(authentication).username());
    }

    @PutMapping("/courses/{courseId}/students/{studentId}/grade")
    public GradeSaveResponse gradeOne(
        @PathVariable @Positive(message = "Course ID must be positive") Long courseId,
        @PathVariable @Positive(message = "Student ID must be positive") Long studentId,
        @Valid @RequestBody GradeRequest request,
        Authentication authentication
    ) {
        return gradingService.gradeOne(
            courseId, studentId, request.marks(), requireFaculty(authentication).username()
        );
    }

    @PutMapping("/courses/{courseId}/grades/bulk")
    public GradeSaveResponse gradeGroup(
        @PathVariable @Positive(message = "Course ID must be positive") Long courseId,
        @Valid @RequestBody BulkGradeRequest request,
        Authentication authentication
    ) {
        return gradingService.gradeGroup(
            courseId, request.grades(), requireFaculty(authentication).username()
        );
    }

    private ApplicationUserPrincipal requireFaculty(Authentication authentication) {
        if (authentication == null
            || !authentication.isAuthenticated()
            || !(authentication.getPrincipal() instanceof ApplicationUserPrincipal principal)
            || !"NORMAL_USER".equals(principal.role())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "A valid faculty bearer token is required");
        }
        return principal;
    }
}
