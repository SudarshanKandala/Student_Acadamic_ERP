package com.academic.erp.repository;

import com.academic.erp.entity.StudentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<StudentEntity, Long> {
    Optional<StudentEntity> findByRollNumberIgnoreCase(String rollNumber);
}
