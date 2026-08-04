-- ========================================
-- MySQL Database Initialization Script
-- ========================================

-- Create database (if not exists)
CREATE DATABASE IF NOT EXISTS springdb;

-- Use the database
USE springdb;

-- Create articles table (if not exists)
CREATE TABLE IF NOT EXISTS articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(500) NOT NULL,
    category VARCHAR(100) NOT NULL,
    date VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create users table (if not exists)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample articles
INSERT INTO articles (title, description, category, date) VALUES
('Next.js 14 Released', 'The latest version of Next.js brings improved performance and new features.', 'Framework', '2024-01-15'),
('React Server Components', 'Learn how to build faster applications with React Server Components.', 'React', '2024-01-10'),
('Tailwind CSS Tips', 'Master utility-first CSS with these advanced Tailwind CSS techniques.', 'Styling', '2024-01-05'),
('TypeScript Best Practices', 'Write safer and more maintainable code with TypeScript best practices.', 'TypeScript', '2023-12-28'),
('Spring Boot Integration', 'Successfully connected Next.js frontend with Spring Boot backend API.', 'Full Stack', '2024-01-20'),
('MySQL Database Setup', 'Learn how to configure MySQL database with Spring Boot application.', 'Database', '2024-01-22'),
('RESTful API Design', 'Best practices for designing RESTful APIs that scale.', 'Backend', '2024-01-18'),
('React Hooks Deep Dive', 'Understanding useState, useEffect, and custom hooks in React.', 'React', '2024-01-12'),
('Docker for Developers', 'Containerize your applications with Docker for easy deployment.', 'DevOps', '2024-01-08'),
('GraphQL vs REST', 'Comparing GraphQL and REST APIs: When to use each approach.', 'API', '2024-01-06');

-- Insert sample users
INSERT INTO users (name, email, phone) VALUES
('John Doe', 'john.doe@example.com', '+1-555-0101'),
('Jane Smith', 'jane.smith@example.com', '+1-555-0102'),
('Mike Johnson', 'mike.johnson@example.com', '+1-555-0103'),
('Sarah Williams', 'sarah.williams@example.com', '+1-555-0104'),
('David Brown', 'david.brown@example.com', '+1-555-0105'),
('Emma Davis', 'emma.davis@example.com', '+1-555-0106'),
('Chris Wilson', 'chris.wilson@example.com', '+1-555-0107'),
('Lisa Anderson', 'lisa.anderson@example.com', '+1-555-0108');

-- Display confirmation
SELECT 'Database initialized successfully!' AS status;
SELECT COUNT(*) AS total_articles FROM articles;
SELECT COUNT(*) AS total_users FROM users;
