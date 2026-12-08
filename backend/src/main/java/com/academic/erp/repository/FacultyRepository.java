package com.academic.erp.repository;

import com.academic.erp.entity.FacultyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<FacultyEntity, Long> {
    Optional<FacultyEntity> findByEmployeeIdIgnoreCase(String employeeId);
    Optional<FacultyEntity> findByEmailIgnoreCase(String email);
}
