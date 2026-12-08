package com.academic.erp.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/** Faculty is represented by an employee row in the supplied Academic ERP ERD. */
@Entity
@Table(name = "employees")
public class FacultyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false, unique = true, length = 32)
    private String employeeId;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToMany(mappedBy = "faculties", fetch = FetchType.LAZY)
    private Set<CourseEntity> courses = new HashSet<>();

    protected FacultyEntity() { }

    public FacultyEntity(String employeeId, String fullName, String email, String passwordHash) {
        this.employeeId = employeeId;
        setFullName(fullName);
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public void setFullName(String fullName) {
        String normalized = fullName == null ? "" : fullName.trim();
        String[] parts = normalized.split("\\s+", 2);
        this.firstName = parts.length == 0 ? "" : parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
    }

    public void updateEmail(String email) { this.email = email; }
    public Long getId() { return id; }
    public String getEmployeeId() { return employeeId; }
    public String getFullName() { return (firstName + " " + lastName).trim(); }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return active; }
    public Set<CourseEntity> getCourses() { return courses; }
}
