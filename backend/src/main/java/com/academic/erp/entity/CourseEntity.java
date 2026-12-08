package com.academic.erp.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
public class CourseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 24)
    private String courseCode;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false)
    private Integer credits;

    @Column(length = 100)
    private String specialization;

    @Column(name = "room_number", length = 40)
    private String roomNumber;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "faculty_courses",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "faculty_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"course_id", "faculty_id"})
    )
    private Set<FacultyEntity> faculties = new HashSet<>();

    protected CourseEntity() { }

    public CourseEntity(String courseCode, String title, Integer credits, String specialization, String roomNumber) {
        this.courseCode = courseCode;
        this.title = title;
        this.credits = credits;
        this.specialization = specialization;
        this.roomNumber = roomNumber;
    }

    public void addFaculty(FacultyEntity faculty) { this.faculties.add(faculty); }
    public Long getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public String getTitle() { return title; }
    public Integer getCredits() { return credits; }
    public String getSpecialization() { return specialization; }
    public String getRoomNumber() { return roomNumber; }
    public Set<FacultyEntity> getFaculties() { return faculties; }
}
