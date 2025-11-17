-- College Event and News Portal Database
-- MySQL Database Schema

CREATE DATABASE IF NOT EXISTS college_portal;
USE college_portal;

-- Users table
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(15),
    role ENUM('student', 'faculty', 'admin') NOT NULL,
    department VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('active', 'inactive') DEFAULT 'active'
);

-- Events table
CREATE TABLE events (
    event_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    event_date DATE NOT NULL,
    event_time TIME,
    venue VARCHAR(100),
    category VARCHAR(50),
    department VARCHAR(50),
    organizer_id INT,
    max_participants INT,
    current_participants INT DEFAULT 0,
    status ENUM('upcoming', 'ongoing', 'completed', 'cancelled') DEFAULT 'upcoming',
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(user_id),
    FOREIGN KEY (organizer_id) REFERENCES users(user_id)
);

-- News table
CREATE TABLE news (
    news_id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    department VARCHAR(50),
    priority ENUM('low', 'medium', 'high') DEFAULT 'medium',
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('active', 'archived') DEFAULT 'active',
    FOREIGN KEY (created_by) REFERENCES users(user_id)
);

-- Event Registrations table
CREATE TABLE event_registrations (
    registration_id INT PRIMARY KEY AUTO_INCREMENT,
    event_id INT,
    user_id INT,
    registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status ENUM('registered', 'attended', 'cancelled') DEFAULT 'registered',
    FOREIGN KEY (event_id) REFERENCES events(event_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY unique_registration (event_id, user_id)
);

-- Notifications table
CREATE TABLE notifications (
    notification_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    message TEXT NOT NULL,
    type VARCHAR(50),
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, email, full_name, role) VALUES
('admin', 'admin123', 'admin@college.edu', 'System Administrator', 'admin');

-- Insert sample faculty
INSERT INTO users (username, password, email, full_name, phone, role, department) VALUES
('faculty1', 'faculty123', 'faculty1@college.edu', 'Dr. John Smith', '9876543210', 'faculty', 'Computer Science'),
('faculty2', 'faculty123', 'faculty2@college.edu', 'Dr. Sarah Johnson', '9876543211', 'faculty', 'Electronics');

-- Insert sample students
INSERT INTO users (username, password, email, full_name, phone, role, department) VALUES
('student1', 'student123', 'student1@college.edu', 'Rahul Kumar', '9876543220', 'student', 'Computer Science'),
('student2', 'student123', 'student2@college.edu', 'Priya Sharma', '9876543221', 'student', 'Electronics');

-- Insert sample events
INSERT INTO events (title, description, event_date, event_time, venue, category, department, max_participants, created_by, organizer_id) VALUES
('Tech Symposium 2025', 'Annual technical symposium featuring workshops and competitions', '2025-11-15', '09:00:00', 'Main Auditorium', 'Technical', 'Computer Science', 200, 2, 2),
('Cultural Fest', 'Inter-department cultural festival', '2025-11-20', '10:00:00', 'Open Ground', 'Cultural', 'All Departments', 500, 2, 2),
('Workshop on AI', 'Hands-on workshop on Artificial Intelligence', '2025-11-05', '14:00:00', 'Lab 101', 'Workshop', 'Computer Science', 50, 2, 2);

-- Insert sample news
INSERT INTO news (title, content, category, department, priority, created_by) VALUES
('Semester Results Announced', 'The results for the previous semester have been published. Students can check their results on the portal.', 'Academic', 'All Departments', 'high', 1),
('Library Extended Hours', 'Library will remain open till 10 PM during exam period.', 'General', 'All Departments', 'medium', 1),
('Placement Drive Schedule', 'Major IT companies will be visiting campus for placements next month.', 'Placement', 'All Departments', 'high', 1);
