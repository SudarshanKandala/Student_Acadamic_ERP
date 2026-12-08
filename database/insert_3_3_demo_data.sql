-- Academic ERP / Use Case 3.3 - optional demo data for a fresh MySQL database.
-- Replace the Admin email in application environment variables, not in this seed file.
-- The faculty account below is the provided Normal User email.
SET FOREIGN_KEY_CHECKS = 0;

INSERT INTO employees (id, employee_id, first_name, last_name, email, password_hash, active) VALUES
(1, 'FAC1001', 'Dr. Ananya', 'Rao', 'myselfsudarshan123@gmail.com', '$2a$12$JohipBP9pkbuPy7aK0WYSOJzqeP7F0NUQWvg3J7ftIJEUjnNUk67W', TRUE),
(2, 'FAC1002', 'Prof. Rahul', 'Mehta', 'rahul.mehta@university.edu', '$2a$12$JohipBP9pkbuPy7aK0WYSOJzqeP7F0NUQWvg3J7ftIJEUjnNUk67W', TRUE)
ON DUPLICATE KEY UPDATE first_name = VALUES(first_name), last_name = VALUES(last_name), email = VALUES(email), active = VALUES(active);

INSERT INTO courses (id, course_code, title, credits, specialization, room_number) VALUES
(1, 'CSE301', 'Distributed Systems', 4, 'Systems', 'CS-204'),
(2, 'CSE302', 'Advanced Database Systems', 3, 'Data Engineering', 'CS-105'),
(3, 'CSE303', 'Advanced Operating Systems', 4, 'Systems', 'CS-208'),
(4, 'CSE401', 'Machine Learning', 4, 'Artificial Intelligence', 'AI-301'),
(5, 'CSE402', 'Computer Networks', 3, 'Systems', 'CS-110')
ON DUPLICATE KEY UPDATE title = VALUES(title), credits = VALUES(credits);

INSERT INTO students (id, roll_number, first_name, last_name, email) VALUES
(1, 'IMT23CSE001', 'Aarav', 'Sharma', 'aarav.sharma@student.edu'),
(2, 'IMT23CSE002', 'Diya', 'Patel', 'diya.patel@student.edu'),
(3, 'IMT23CSE003', 'Ishaan', 'Verma', 'ishaan.verma@student.edu'),
(4, 'IMT23CSE004', 'Meera', 'Nair', 'meera.nair@student.edu'),
(5, 'IMT23CSE005', 'Kabir', 'Reddy', 'kabir.reddy@student.edu'),
(6, 'IMT23CSE006', 'Sana', 'Khan', 'sana.khan@student.edu'),
(7, 'IMT23CSE007', 'Vihaan', 'Iyer', 'vihaan.iyer@student.edu'),
(8, 'IMT23CSE008', 'Anaya', 'Gupta', 'anaya.gupta@student.edu')
ON DUPLICATE KEY UPDATE first_name = VALUES(first_name), last_name = VALUES(last_name), email = VALUES(email);

INSERT IGNORE INTO faculty_courses (course_id, faculty_id) VALUES (1,1),(2,1),(3,1),(4,2),(5,2),(2,2);

INSERT IGNORE INTO student_courses (id, course_id, student_id) VALUES
(1, 1, 1),
(2, 2, 1),
(3, 3, 1),
(4, 5, 1),
(5, 1, 2),
(6, 2, 2),
(7, 3, 2),
(8, 1, 3),
(9, 2, 3),
(10, 3, 3),
(11, 4, 3),
(12, 5, 3),
(13, 1, 4),
(14, 2, 4),
(15, 3, 4),
(16, 4, 4),
(17, 1, 5),
(18, 2, 5),
(19, 3, 5),
(20, 4, 5),
(21, 5, 5),
(22, 1, 6),
(23, 2, 6),
(24, 3, 6),
(25, 4, 6),
(26, 1, 7),
(27, 2, 7),
(28, 4, 7),
(29, 5, 7),
(30, 1, 8),
(31, 2, 8),
(32, 4, 8);

INSERT IGNORE INTO grades (id, enrollment_id, marks, graded_by_faculty_id, graded_at, version) VALUES
(1, 1, 88.50, 1, CURRENT_TIMESTAMP(6), 0);

SET FOREIGN_KEY_CHECKS = 1;
