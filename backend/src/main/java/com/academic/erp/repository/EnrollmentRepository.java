package com.academic.erp.repository;

import com.academic.erp.entity.EnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, Long> {
    List<EnrollmentEntity> findAllByCourse_IdOrderByStudent_RollNumberAsc(Long courseId);
    Optional<EnrollmentEntity> findByCourse_IdAndStudent_Id(Long courseId, Long studentId);
}
