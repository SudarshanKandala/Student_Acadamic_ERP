-- Academic ERP / Use Case 3.3 - base tables (MySQL 8.0+).
-- This is the focused subset only: faculty, courses, students, enrolments and grades.
-- Foreign keys and check constraints are added by alter_3_3_constraints.sql.

CREATE TABLE IF NOT EXISTS employees (
    id BIGINT NOT NULL AUTO_INCREMENT,
    employee_id VARCHAR(32) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    email VARCHAR(180) NOT NULL,
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt hash; local demo login only',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employees_employee_id (employee_id),
    UNIQUE KEY uk_employees_email (email)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_code VARCHAR(24) NOT NULL,
    title VARCHAR(160) NOT NULL,
    credits INT NOT NULL,
    specialization VARCHAR(100) NULL,
    room_number VARCHAR(40) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_courses_course_code (course_code)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    roll_number VARCHAR(32) NOT NULL,
    first_name VARCHAR(60) NOT NULL,
    last_name VARCHAR(60) NOT NULL,
    email VARCHAR(180) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_students_roll_number (roll_number),
    UNIQUE KEY uk_students_email (email)
) ENGINE=InnoDB;

-- Many-to-many relation: one faculty may teach many courses; a course may be co-taught.
CREATE TABLE IF NOT EXISTS faculty_courses (
    course_id BIGINT NOT NULL,
    faculty_id BIGINT NOT NULL,
    PRIMARY KEY (course_id, faculty_id)
) ENGINE=InnoDB;

-- Student_Courses in the supplied ERD: one row means one student is enrolled in one course.
CREATE TABLE IF NOT EXISTS student_courses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_courses_course_student (course_id, student_id)
) ENGINE=InnoDB;

-- Each enrolment has zero or one current grade. A grade references its enrolment.
CREATE TABLE IF NOT EXISTS grades (
    id BIGINT NOT NULL AUTO_INCREMENT,
    enrollment_id BIGINT NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    graded_by_faculty_id BIGINT NOT NULL,
    graded_at TIMESTAMP(6) NOT NULL,
    version BIGINT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_grades_enrollment (enrollment_id)
) ENGINE=InnoDB;
