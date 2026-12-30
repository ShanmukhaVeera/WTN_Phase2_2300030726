-- Exercise 3: GenAI-Generated & Verified SQL Queries
USE studentdb;

-- 1. Department-wise student count and average marks
SELECT department, COUNT(*) AS total_students, ROUND(AVG(marks), 2) AS avg_marks
FROM students
GROUP BY department
ORDER BY avg_marks DESC;

-- 2. Top 3 highest scoring students
SELECT student_id, student_name, department, marks
FROM students
ORDER BY marks DESC
LIMIT 3;

-- 3. Students scoring above overall average (subquery)
SELECT student_name, department, marks
FROM students
WHERE marks > (SELECT AVG(marks) FROM students);

-- 4. Pass/Fail classification report
SELECT student_name, marks,
       CASE WHEN marks >= 40 THEN 'PASS' ELSE 'FAIL' END AS result
FROM students;
