package com.academic.erp.controller;

import com.academic.erp.dto.AdminSummaryResponse;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.EnrollmentRepository;
import com.academic.erp.repository.FacultyRepository;
import com.academic.erp.repository.GradeRepository;
import com.academic.erp.repository.StudentRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;

    public AdminController(
        FacultyRepository facultyRepository,
        CourseRepository courseRepository,
        StudentRepository studentRepository,
        EnrollmentRepository enrollmentRepository,
        GradeRepository gradeRepository
    ) {
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gradeRepository = gradeRepository;
    }

    /** Read-only oversight for the grading module; only the Admin role can call this endpoint. */
    @GetMapping("/summary")
    public AdminSummaryResponse summary() {
        return new AdminSummaryResponse(
            facultyRepository.count(),
            courseRepository.count(),
            studentRepository.count(),
            enrollmentRepository.count(),
            gradeRepository.count()
        );
    }
}
