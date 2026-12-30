USE wtn_student_db;
INSERT INTO students (student_name, department, email) VALUES
('Aarav Sharma', 'CSE', 'aarav@wtn.edu'),
('Priya Nair', 'ECE', 'priya@wtn.edu'),
('Sneha Reddy', 'CSE', 'sneha@wtn.edu');

USE wtn_course_db;
INSERT INTO courses (code, title, credits, faculty) VALUES
('CS401', 'Spring Boot & Microservices', 4, 'Dr. K. Rao'),
('CS402', 'React & Angular Full Stack', 4, 'Prof. S. Menon'),
('CS403', 'Apache Kafka & Event-Driven Design', 3, 'Dr. R. Iyer');

USE wtn_marks_db;
INSERT INTO marks (student_id, course_id, score, grade) VALUES
(1, 1, 91.5, 'A+'), (2, 2, 88.0, 'A'), (3, 1, 95.0, 'A+');
