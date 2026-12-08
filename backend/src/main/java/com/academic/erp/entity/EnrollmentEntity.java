package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "student_courses",
    uniqueConstraints = @UniqueConstraint(name = "uk_enrollment_course_student", columnNames = {"course_id", "student_id"})
)
public class EnrollmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private CourseEntity course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentEntity student;

    protected EnrollmentEntity() { }

    public EnrollmentEntity(CourseEntity course, StudentEntity student) {
        this.course = course;
        this.student = student;
    }

    public Long getId() { return id; }
    public CourseEntity getCourse() { return course; }
    public StudentEntity getStudent() { return student; }
}
