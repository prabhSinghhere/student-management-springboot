-- ==============================================================
-- Student Management System - MySQL 8.0 Schema & Sample Data
-- Optional: Hibernate ddl-auto=update creates tables automatically,
-- or run this script in MySQL Workbench to load sample data.
-- ==============================================================

CREATE DATABASE IF NOT EXISTS student_management_db;
USE student_management_db;

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    duration_months INT NOT NULL
);

CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    roll_number VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20),
    marks INT NOT NULL CHECK (marks >= 0 AND marks <= 100),
    course_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_students_course FOREIGN KEY (course_id) REFERENCES courses(id)
);

-- Sample Courses
INSERT IGNORE INTO courses (code, name, duration_months) VALUES
('BCA', 'Bachelor of Computer Applications', 36),
('MCA', 'Master of Computer Applications', 24),
('BTECH-CS', 'B.Tech Computer Science', 48);

-- Sample Students
INSERT IGNORE INTO students (roll_number, name, email, phone, marks, course_id, created_at, updated_at)
SELECT 'BCA-101', 'Rahul Verma', 'rahul@example.com', '9876543210', 86, id, NOW(), NOW() FROM courses WHERE code = 'BCA';

INSERT IGNORE INTO students (roll_number, name, email, phone, marks, course_id, created_at, updated_at)
SELECT 'BCA-102', 'Simran Kaur', 'simran@example.com', '9876501234', 92, id, NOW(), NOW() FROM courses WHERE code = 'BCA';

INSERT IGNORE INTO students (roll_number, name, email, phone, marks, course_id, created_at, updated_at)
SELECT 'MCA-201', 'Amanpreet Singh', 'aman@example.com', '9812345678', 78, id, NOW(), NOW() FROM courses WHERE code = 'MCA';

INSERT IGNORE INTO students (roll_number, name, email, phone, marks, course_id, created_at, updated_at)
SELECT 'BTECH-301', 'Neha Sharma', 'neha@example.com', '9898989898', 69, id, NOW(), NOW() FROM courses WHERE code = 'BTECH-CS';

-- Quick Verification JOIN query
SELECT s.roll_number, s.name, s.marks, c.code AS course_code, c.name AS course_name
FROM students s
INNER JOIN courses c ON s.course_id = c.id
ORDER BY s.marks DESC;
