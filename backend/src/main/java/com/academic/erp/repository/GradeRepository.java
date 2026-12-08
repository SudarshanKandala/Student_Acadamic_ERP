package com.academic.erp.repository;

import com.academic.erp.entity.GradeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GradeRepository extends JpaRepository<GradeEntity, Long> {
    Optional<GradeEntity> findByEnrollment_Id(Long enrollmentId);
}
