package com.academic.erp.service;

import com.academic.erp.dto.CourseSummaryResponse;
import com.academic.erp.dto.GradeEntryRequest;
import com.academic.erp.dto.GradeSaveResponse;
import com.academic.erp.dto.StudentGradeResponse;
import com.academic.erp.entity.CourseEntity;
import com.academic.erp.entity.EnrollmentEntity;
import com.academic.erp.entity.FacultyEntity;
import com.academic.erp.entity.GradeEntity;
import com.academic.erp.entity.StudentEntity;
import com.academic.erp.exception.ApiException;
import com.academic.erp.repository.CourseRepository;
import com.academic.erp.repository.EnrollmentRepository;
import com.academic.erp.repository.FacultyRepository;
import com.academic.erp.repository.GradeRepository;
import com.academic.erp.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FacultyGradingService {
    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;

    public FacultyGradingService(
        FacultyRepository facultyRepository,
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        StudentRepository studentRepository,
        GradeRepository gradeRepository
    ) {
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryResponse> getCoursesForFaculty(String employeeId) {
        FacultyEntity faculty = getFaculty(employeeId);
        return courseRepository.findDistinctByFaculties_IdOrderByCourseCodeAsc(faculty.getId())
            .stream()
            .map(this::toCourseResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentGradeResponse> getStudentsForCourse(Long courseId, String employeeId) {
        FacultyEntity faculty = getFaculty(employeeId);
        requireCourseOwnership(courseId, faculty.getId());

        List<EnrollmentEntity> enrollments = enrollmentRepository.findAllByCourse_IdOrderByStudent_RollNumberAsc(courseId);
        return toStudentResponses(enrollments);
    }

    @Transactional
    public GradeSaveResponse gradeOne(Long courseId, Long studentId, BigDecimal marks, String employeeId) {
        FacultyEntity faculty = getFaculty(employeeId);
        requireCourseOwnership(courseId, faculty.getId());
        EnrollmentEntity enrollment = getEnrollmentOrThrow(courseId, studentId);

        GradeEntity grade = gradeRepository.findByEnrollment_Id(enrollment.getId())
            .map(existing -> {
                existing.update(normalizeMarks(marks), faculty);
                return existing;
            })
            .orElseGet(() -> new GradeEntity(enrollment, normalizeMarks(marks), faculty));

        GradeEntity saved = gradeRepository.save(grade);
        return new GradeSaveResponse(
            "Grade saved successfully",
            1,
            List.of(toStudentResponse(enrollment, saved))
        );
    }

    @Transactional
    public GradeSaveResponse gradeGroup(Long courseId, List<GradeEntryRequest> gradeEntries, String employeeId) {
        FacultyEntity faculty = getFaculty(employeeId);
        requireCourseOwnership(courseId, faculty.getId());

        if (gradeEntries == null || gradeEntries.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Select at least one student to grade");
        }
        if (gradeEntries.size() > 200) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A single group update cannot contain more than 200 students");
        }

        // Validate the entire selection before writing anything. This prevents partial group updates.
        Set<Long> selectedIds = new HashSet<>();
        for (GradeEntryRequest entry : gradeEntries) {
            if (entry == null || entry.studentId() == null || entry.marks() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Every group entry must contain a student ID and marks");
            }
            if (!selectedIds.add(entry.studentId())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "The same student cannot appear more than once in a group update");
            }
            validateMarks(entry.marks());
        }

        List<EnrollmentEntity> enrollments = new ArrayList<>(gradeEntries.size());
        for (GradeEntryRequest entry : gradeEntries) {
            enrollments.add(getEnrollmentOrThrow(courseId, entry.studentId()));
        }
        Map<Long, EnrollmentEntity> enrollmentByStudentId = enrollments.stream()
            .collect(Collectors.toMap(enrollment -> enrollment.getStudent().getId(), Function.identity()));

        List<GradeEntity> gradesToSave = new ArrayList<>(gradeEntries.size());
        for (GradeEntryRequest entry : gradeEntries) {
            EnrollmentEntity enrollment = enrollmentByStudentId.get(entry.studentId());
            GradeEntity grade = gradeRepository.findByEnrollment_Id(enrollment.getId())
                .map(existing -> {
                    existing.update(normalizeMarks(entry.marks()), faculty);
                    return existing;
                })
                .orElseGet(() -> new GradeEntity(enrollment, normalizeMarks(entry.marks()), faculty));
            gradesToSave.add(grade);
        }

        List<GradeEntity> savedGrades = gradeRepository.saveAll(gradesToSave);
        List<StudentGradeResponse> results = savedGrades.stream()
            .map(grade -> toStudentResponse(grade.getEnrollment(), grade))
            .toList();

        return new GradeSaveResponse("Grades saved successfully", savedGrades.size(), results);
    }

    private FacultyEntity getFaculty(String employeeId) {
        return facultyRepository.findByEmployeeIdIgnoreCase(employeeId)
            .filter(FacultyEntity::isActive)
            .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Active faculty account required"));
    }

    private void requireCourseOwnership(Long courseId, Long facultyId) {
        if (courseId == null || !courseRepository.existsByIdAndFaculties_Id(courseId, facultyId)) {
            // Avoid revealing whether an unrelated faculty member's course exists.
            throw new ApiException(HttpStatus.NOT_FOUND, "Course not found for the logged-in faculty member");
        }
    }

    private EnrollmentEntity getEnrollmentOrThrow(Long courseId, Long studentId) {
        return enrollmentRepository.findByCourse_IdAndStudent_Id(courseId, studentId)
            .orElseGet(() -> {
                if (!studentRepository.existsById(studentId)) {
                    throw new ApiException(HttpStatus.NOT_FOUND, "Student not found");
                }
                throw new ApiException(HttpStatus.CONFLICT, "Student is not enrolled in the selected course");
            });
    }

    private BigDecimal normalizeMarks(BigDecimal marks) {
        validateMarks(marks);
        return marks.setScale(2);
    }

    private void validateMarks(BigDecimal marks) {
        if (marks == null) throw new ApiException(HttpStatus.BAD_REQUEST, "Marks are required");
        if (marks.compareTo(BigDecimal.ZERO) < 0 || marks.compareTo(new BigDecimal("100.00")) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Marks must be between 0 and 100");
        }
        if (Math.max(0, marks.stripTrailingZeros().scale()) > 2) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Marks can have at most two decimal places");
        }
    }

    private List<StudentGradeResponse> toStudentResponses(List<EnrollmentEntity> enrollments) {
        return enrollments.stream()
            .map(enrollment -> {
                GradeEntity grade = gradeRepository.findByEnrollment_Id(enrollment.getId()).orElse(null);
                return toStudentResponse(enrollment, grade);
            })
            .toList();
    }

    private StudentGradeResponse toStudentResponse(EnrollmentEntity enrollment, GradeEntity grade) {
        StudentEntity student = enrollment.getStudent();
        return new StudentGradeResponse(
            student.getId(),
            student.getRollNumber(),
            student.getFullName(),
            student.getEmail(),
            grade == null ? null : grade.getMarks(),
            grade == null ? null : grade.getGradedAt(),
            grade == null ? null : grade.getGradedBy().getEmployeeId(),
            grade == null ? null : grade.getGradedBy().getFullName()
        );
    }

    private CourseSummaryResponse toCourseResponse(CourseEntity course) {
        return new CourseSummaryResponse(
            course.getId(),
            course.getCourseCode(),
            course.getTitle(),
            course.getCredits(),
            course.getSpecialization(),
            course.getRoomNumber()
        );
    }
}
