-- PROGRESSVIEW 3D ULTIMATE — MySQL Compatible Relational Schema Reference
-- Mirrors the on-device Room SQLite schema for PHP + MySQL desktop/web deployments.

CREATE DATABASE IF NOT EXISTS progressview_3d CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE progressview_3d;

CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    email VARCHAR(128) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    salt VARCHAR(32) NOT NULL,
    role ENUM('ADMIN','TEACHER','STUDENT') NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    linked_entity_id INT DEFAULT NULL,
    is_active TINYINT(1) DEFAULT 1,
    last_login_at BIGINT DEFAULT 0
);

CREATE TABLE departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(16) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    hod_name VARCHAR(120) NOT NULL,
    total_seats INT DEFAULT 60,
    established_year INT DEFAULT 2010
);

CREATE TABLE teachers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    teacher_code VARCHAR(24) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(128) NOT NULL UNIQUE,
    phone VARCHAR(24),
    department_id INT NOT NULL,
    designation VARCHAR(80),
    office_room VARCHAR(40),
    experience_years INT DEFAULT 1,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT
);

CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    register_no VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    dob VARCHAR(16),
    gender VARCHAR(16),
    department_id INT NOT NULL,
    semester INT NOT NULL,
    section VARCHAR(8) DEFAULT 'A',
    email VARCHAR(128) NOT NULL UNIQUE,
    phone VARCHAR(24),
    address TEXT,
    admission_year INT NOT NULL,
    academic_status VARCHAR(32) DEFAULT 'Active',
    placement_status VARCHAR(32) DEFAULT 'Eligible',
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE RESTRICT
);

CREATE TABLE subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(24) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    department_id INT NOT NULL,
    semester INT NOT NULL,
    credits INT DEFAULT 4,
    teacher_id INT NOT NULL,
    max_marks INT DEFAULT 100,
    internal_max_marks INT DEFAULT 25,
    min_attendance_pct INT DEFAULT 75,
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE attendance_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    date VARCHAR(16) NOT NULL,
    period INT NOT NULL,
    status ENUM('PRESENT','ABSENT','LATE') NOT NULL,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE marks_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    internal_1 INT DEFAULT 0,
    internal_2 INT DEFAULT 0,
    model_exam INT DEFAULT 0,
    university_exam INT DEFAULT 0,
    assignment INT DEFAULT 0,
    practical INT DEFAULT 0,
    project INT DEFAULT 0,
    updated_at BIGINT DEFAULT 0,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (subject_id) REFERENCES subjects(id) ON DELETE CASCADE
);

CREATE TABLE timetable_entries (
    id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    semester INT NOT NULL,
    section VARCHAR(8) NOT NULL,
    day_of_week VARCHAR(16) NOT NULL,
    period INT NOT NULL,
    start_time VARCHAR(16) NOT NULL,
    end_time VARCHAR(16) NOT NULL,
    subject_id INT NOT NULL,
    teacher_id INT NOT NULL,
    room VARCHAR(32),
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (subject_id) REFERENCES subjects(id),
    FOREIGN KEY (teacher_id) REFERENCES teachers(id)
);

CREATE TABLE placements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(120) NOT NULL,
    role_title VARCHAR(120) NOT NULL,
    package_lpa VARCHAR(32),
    min_pct_required INT DEFAULT 60,
    min_attendance_required INT DEFAULT 75,
    drive_date VARCHAR(24),
    location VARCHAR(80),
    description TEXT,
    interview_date VARCHAR(24)
);

CREATE TABLE achievements (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    title VARCHAR(120) NOT NULL,
    category VARCHAR(48),
    description TEXT,
    badge_type VARCHAR(32),
    earned_date VARCHAR(24),
    points INT DEFAULT 10,
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
);

CREATE TABLE notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(140) NOT NULL,
    message TEXT NOT NULL,
    target_role ENUM('ALL','ADMIN','TEACHER','STUDENT') DEFAULT 'ALL',
    priority ENUM('NORMAL','IMPORTANT','URGENT') DEFAULT 'NORMAL',
    category VARCHAR(48),
    timestamp BIGINT NOT NULL,
    is_read TINYINT(1) DEFAULT 0
);

CREATE TABLE audit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    actor_name VARCHAR(120) NOT NULL,
    actor_role VARCHAR(24) NOT NULL,
    action VARCHAR(80) NOT NULL,
    target_entity VARCHAR(120),
    details TEXT,
    timestamp BIGINT NOT NULL
);
