package com.academic.erp.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class StudentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roll_number", nullable = false, unique = true, length = 32)
    private String rollNumber;

    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;

    @Column(nullable = false, unique = true, length = 180)
    private String email;

    protected StudentEntity() { }

    public StudentEntity(String rollNumber, String fullName, String email) {
        this.rollNumber = rollNumber;
        String normalized = fullName == null ? "" : fullName.trim();
        String[] parts = normalized.split("\\s+", 2);
        this.firstName = parts.length == 0 ? "" : parts[0];
        this.lastName = parts.length > 1 ? parts[1] : "";
        this.email = email;
    }

    public Long getId() { return id; }
    public String getRollNumber() { return rollNumber; }
    public String getFullName() { return (firstName + " " + lastName).trim(); }
    public String getEmail() { return email; }
}
