package com.academic.erp.repository;

import com.academic.erp.entity.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<CourseEntity, Long> {
    List<CourseEntity> findDistinctByFaculties_IdOrderByCourseCodeAsc(Long facultyId);
    boolean existsByIdAndFaculties_Id(Long courseId, Long facultyId);
    Optional<CourseEntity> findByCourseCodeIgnoreCase(String courseCode);
}
