CREATE DATABASE IF NOT EXISTS placement_db;
USE placement_db;

CREATE TABLE IF NOT EXISTS students (
    student_id INT AUTO_INCREMENT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS student_semester_marks (
    student_id INT NOT NULL,
    semester_no INT NOT NULL,
    percentage INT NOT NULL,
    PRIMARY KEY (student_id, semester_no),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    CHECK (semester_no BETWEEN 1 AND 6),
    CHECK (percentage BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS student_skills (
    student_id INT NOT NULL,
    skill_name VARCHAR(50) NOT NULL,
    PRIMARY KEY (student_id, skill_name),
    FOREIGN KEY (student_id) REFERENCES students(student_id)
);

CREATE TABLE IF NOT EXISTS jobs (
    job_id INT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(100) NOT NULL,
    job_title VARCHAR(100) NOT NULL,
    min_percentage DECIMAL(5,2) NOT NULL,
    CHECK (min_percentage BETWEEN 0 AND 100)
);

CREATE TABLE IF NOT EXISTS job_applications (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    job_id INT NOT NULL,
    application_status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    UNIQUE (student_id, job_id),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (job_id) REFERENCES jobs(job_id),
    CHECK (application_status IN ('PENDING', 'SELECTED', 'REJECTED'))
);
