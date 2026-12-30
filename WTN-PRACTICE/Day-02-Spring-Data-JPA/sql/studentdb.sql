CREATE DATABASE IF NOT EXISTS studentdb;
USE studentdb;

CREATE TABLE IF NOT EXISTS students (
    student_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    marks DOUBLE NOT NULL
);

INSERT INTO students (student_name, department, email, marks) VALUES
('Aarav Sharma', 'CSE', 'aarav.sharma@wtn.edu', 89.5),
('Priya Nair', 'ECE', 'priya.nair@wtn.edu', 92.0),
('Rohan Verma', 'IT', 'rohan.verma@wtn.edu', 78.0),
('Sneha Reddy', 'CSE', 'sneha.reddy@wtn.edu', 95.5),
('Vikram Patel', 'MECH', 'vikram.patel@wtn.edu', 67.0);

-- Verification queries (Exercise 3)
SELECT * FROM students;
SELECT * FROM students WHERE department = 'CSE';
SELECT * FROM students WHERE student_name = 'Priya Nair';
SELECT * FROM students WHERE marks > 85;
