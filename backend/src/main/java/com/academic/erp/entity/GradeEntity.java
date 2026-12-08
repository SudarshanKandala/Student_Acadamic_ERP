package com.academic.erp.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "grades")
public class GradeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enrollment_id", nullable = false, unique = true)
    private EnrollmentEntity enrollment;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal marks;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "graded_by_faculty_id", nullable = false)
    private FacultyEntity gradedBy;

    @Column(name = "graded_at", nullable = false)
    private Instant gradedAt;

    @Version
    private Long version;

    protected GradeEntity() { }

    public GradeEntity(EnrollmentEntity enrollment, BigDecimal marks, FacultyEntity gradedBy) {
        this.enrollment = enrollment;
        this.marks = marks;
        this.gradedBy = gradedBy;
        this.gradedAt = Instant.now();
    }

    public void update(BigDecimal newMarks, FacultyEntity faculty) {
        this.marks = newMarks;
        this.gradedBy = faculty;
        this.gradedAt = Instant.now();
    }

    public Long getId() { return id; }
    public EnrollmentEntity getEnrollment() { return enrollment; }
    public BigDecimal getMarks() { return marks; }
    public FacultyEntity getGradedBy() { return gradedBy; }
    public Instant getGradedAt() { return gradedAt; }
    public Long getVersion() { return version; }
}
