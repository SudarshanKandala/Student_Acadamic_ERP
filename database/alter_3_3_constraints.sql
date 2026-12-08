-- Academic ERP / Use Case 3.3 - relational constraints (run once after create_3_3_tables.sql).
-- MySQL 8.0.16+ enforces CHECK constraints.

ALTER TABLE employees
    ADD CONSTRAINT ck_employees_employee_id_nonempty CHECK (CHAR_LENGTH(TRIM(employee_id)) > 0),
    ADD CONSTRAINT ck_employees_email_nonempty CHECK (CHAR_LENGTH(TRIM(email)) > 0);

ALTER TABLE courses
    ADD CONSTRAINT ck_courses_credits_positive CHECK (credits > 0);

ALTER TABLE faculty_courses
    ADD CONSTRAINT fk_faculty_courses_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_faculty_courses_faculty FOREIGN KEY (faculty_id) REFERENCES employees(id) ON DELETE CASCADE;

ALTER TABLE student_courses
    ADD CONSTRAINT fk_student_courses_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE RESTRICT,
    ADD CONSTRAINT fk_student_courses_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE RESTRICT;

ALTER TABLE grades
    ADD CONSTRAINT fk_grades_enrollment FOREIGN KEY (enrollment_id) REFERENCES student_courses(id) ON DELETE CASCADE,
    ADD CONSTRAINT fk_grades_faculty FOREIGN KEY (graded_by_faculty_id) REFERENCES employees(id) ON DELETE RESTRICT,
    ADD CONSTRAINT ck_grades_marks_range CHECK (marks >= 0.00 AND marks <= 100.00);

CREATE INDEX idx_student_courses_course ON student_courses(course_id);
CREATE INDEX idx_student_courses_student ON student_courses(student_id);
CREATE INDEX idx_grades_graded_by ON grades(graded_by_faculty_id);
