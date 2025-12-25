CREATE DATABASE StudentManagementDB;
GO
USE StudentManagementDB;
GO



-- =============================================
-- Database Schema (DDL) for Student Management System
-- Database: StudentManagementDB
-- SQL Server Version
-- =============================================
-- =============================================
-- Table: Students
-- =============================================
CREATE TABLE dbo.Students (
    student_id INT PRIMARY KEY,
    first_name NVARCHAR(50) NOT NULL,
    last_name NVARCHAR(50) NOT NULL,
    email NVARCHAR(100) NOT NULL UNIQUE,
    national_id NVARCHAR(20) NOT NULL UNIQUE,
    level INT NOT NULL CHECK (level >= 1 AND level <= 4)
);

-- =============================================
-- Table: Teachers
-- =============================================

CREATE TABLE dbo.Teachers (
    teacher_id INT PRIMARY KEY,
    first_name NVARCHAR(50) NOT NULL,
    last_name NVARCHAR(50) NOT NULL,
    email NVARCHAR(100) NOT NULL UNIQUE,
    national_id NVARCHAR(20) NOT NULL UNIQUE,
    specialization NVARCHAR(100) NOT NULL
);
 INSERT into Teachers(first_name,last_name)
 VALUES
 ('emad','ahmed');
 update dbo.Teachers 
 set fir
-- =============================================
-- Table: Courses
-- =============================================
CREATE TABLE dbo.Courses (
    course_id INT PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    credits INT NOT NULL CHECK (credits >= 1 AND credits <= 6),
    teacher_id INT NULL,
    FOREIGN KEY (teacher_id) REFERENCES dbo.Teachers(teacher_id) ON DELETE SET NULL
);


-- =============================================
-- Table: Enrollment
-- =============================================
CREATE TABLE dbo.Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (student_id) REFERENCES dbo.Students(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES dbo.Courses(course_id) ON DELETE CASCADE,
    UNIQUE(student_id, course_id) -- Prevent duplicate enrollments
);

-- =============================================
-- Table: UserAccount
-- =============================================
CREATE TABLE dbo.UserAccount (
    username NVARCHAR(50) PRIMARY KEY,
    password_hash NVARCHAR(255) NOT NULL,
    role NVARCHAR(20) NOT NULL CHECK (role IN ('Admin', 'User', 'Teacher', 'Student')),
    owner_name NVARCHAR(100) NOT NULL
);

-- =============================================
-- Indexes for better performance
-- =============================================
CREATE INDEX idx_students_email ON dbo.Students(email);
CREATE INDEX idx_students_national_id ON dbo.Students(national_id);
CREATE INDEX idx_teachers_email ON dbo.Teachers(email);
CREATE INDEX idx_courses_teacher ON dbo.Courses(teacher_id);
CREATE INDEX idx_enrollment_student ON dbo.Enrollment(student_id);
CREATE INDEX idx_enrollment_course ON dbo.Enrollment(course_id);
CREATE INDEX idx_enrollment_date ON dbo.Enrollment(enrollment_date);


-- =============================================
-- Sample Data (DML) for Student Management System
-- Database: StudentManagementDB
-- SQL Server Version
-- =============================================

-- =============================================
-- Insert Sample Teachers
-- =============================================
INSERT INTO dbo.Teachers (teacher_id, first_name, last_name, email, national_id, specialization) VALUES
(1, N'Ahmed', N'Mohamed', N'ahmed.mohamed@school.edu', N'12345678901234', N'Computer Science'),
(2, N'Fatima', N'Ali', N'fatima.ali@school.edu', N'23456789012345', N'Mathematics'),
(3, N'Omar', N'Hassan', N'omar.hassan@school.edu', N'34567890123456', N'Physics'),
(4, N'Sara', N'Ibrahim', N'sara.ibrahim@school.edu', N'45678901234567', N'English Literature'),
(5, N'Khalid', N'Youssef', N'khalid.youssef@school.edu', N'56789012345678', N'Chemistry');

-- =============================================
-- Insert Sample Students
-- =============================================
INSERT INTO dbo.Students (student_id, first_name, last_name, email, national_id, level)
VALUES
(1, N'Mohamed', N'Ahmed', N'mohamed.ahmed@student.school.edu', N'11111111111111', 1),
(2, N'Aisha', N'Mahmoud', N'aisha.mahmoud@student.school.edu', N'22222222222222', 1),
(3, N'Youssef', N'Omar', N'youssef.omar@student.school.edu', N'33333333333333', 2),
(4, N'Layla', N'Hassan', N'layla.hassan@student.school.edu', N'44444444444444', 2),
(5, N'Amr', N'Ibrahim', N'amr.ibrahim@student.school.edu', N'55555555555555', 3),
(6, N'Nour', N'Khalid', N'nour.khalid@student.school.edu', N'66666666666666', 3),
(7, N'Hassan', N'Youssef', N'hassan.youssef@student.school.edu', N'77777777777777', 4),
(8, N'Mariam', N'Amr', N'mariam.amr@student.school.edu', N'88888888888888', 4);

-- =============================================
-- Insert Sample Courses
-- =============================================
INSERT INTO dbo.Courses (course_id, name, credits, teacher_id)
VALUES
(1, N'Introduction to Programming', 3, 1),
(2, N'Data Structures', 4, 1),
(3, N'Calculus I', 3, 2),
(4, N'Linear Algebra', 3, 2),
(5, N'Physics Fundamentals', 4, 3),
(6, N'Modern Physics', 3, 3),
(7, N'English Composition', 2, 4),
(8, N'World Literature', 3, 4),
(9, N'Organic Chemistry', 4, 5),
(10, N'Biochemistry', 3, 5);

-- =============================================
-- Insert Sample Enrollments
-- =============================================
INSERT INTO dbo.Enrollment (enrollment_id, student_id, course_id, enrollment_date)
VALUES
(1, 1, 1, '2024-09-01'),
(2, 1, 3, '2024-09-01'),
(3, 1, 7, '2024-09-01'),
(4, 2, 1, '2024-09-01'),
(5, 2, 3, '2024-09-01'),
(6, 2, 5, '2024-09-01'),
(7, 3, 2, '2024-09-01'),
(8, 3, 4, '2024-09-01'),
(9, 3, 6, '2024-09-01'),
(10, 4, 2, '2024-09-01'),
(11, 4, 4, '2024-09-01'),
(12, 4, 8, '2024-09-01'),
(13, 5, 2, '2024-09-01'),
(14, 5, 6, '2024-09-01'),
(15, 5, 9, '2024-09-01'),
(16, 6, 2, '2024-09-01'),
(17, 6, 6, '2024-09-01'),
(18, 6, 10, '2024-09-01'),
(19, 7, 2, '2024-09-01'),
(20, 7, 6, '2024-09-01'),
(21, 7, 9, '2024-09-01'),
(22, 8, 2, '2024-09-01'),
(23, 8, 8, '2024-09-01'),
(24, 8, 10, '2024-09-01');

-- =============================================
-- Insert Sample User Accounts
-- Note: Passwords are hashed using hashCode()
-- Default password for all accounts: "admin123"
-- Password hash: Integer.toString("admin123".hashCode()) = "-969161597"
-- =============================================
INSERT INTO dbo.UserAccount (username, password_hash, role, owner_name) 
VALUES
(N'admin', N'-969161597', N'Admin', N'System Administrator'),
(N'teacher1', N'-969161597', N'Teacher', N'Ahmed Mohamed'),
(N'teacher2', N'-969161597', N'Teacher', N'Fatima Ali'),
(N'student1', N'-969161597', N'Student', N'Mohamed Ahmed'),
(N'student2', N'-969161597', N'Student', N'Aisha Mahmoud');

-- =============================================
-- Verification Queries
-- =============================================
-- Uncomment to verify data:
-- SELECT COUNT(*) as teacher_count FROM dbo.Teachers;
-- SELECT COUNT(*) as student_count FROM dbo.Students;
-- SELECT COUNT(*) as course_count FROM dbo.Courses;
-- SELECT COUNT(*) as enrollment_count FROM dbo.Enrollment;
-- SELECT COUNT(*) as user_count FROM dbo.UserAccount;

