-- SkillConnect PostgreSQL Seed Data
-- Enables pgcrypto so passwords can be stored as valid BCrypt hashes compatible with Spring Security.
-- Note: auth-service and course-service also automatically seed these defaults on first startup if tables are empty.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (name, email, password, role)
VALUES
    ('Platform Admin', 'admin@skillconnect.com', crypt('Admin@123', gen_salt('bf', 10)), 'ADMIN'),
    ('Aarav Sharma', 'student@skillconnect.com', crypt('Student@123', gen_salt('bf', 10)), 'STUDENT')
ON CONFLICT (email) DO NOTHING;

INSERT INTO courses (title, category, description, duration, trainer, fee)
SELECT * FROM (VALUES
    (
        'Spring Boot Microservices Mastery',
        'Backend',
        'Build production-ready REST APIs and microservices using Spring Boot 3, Spring Data JPA, Spring Cloud Gateway, and JWT security.',
        '8 Weeks',
        'Priya Nair',
        4999.00
    ),
    (
        'Modern React & TypeScript',
        'Frontend',
        'Master React components, hooks, React Router, form validation, state management, and REST API integration.',
        '6 Weeks',
        'Rohan Verma',
        3999.00
    ),
    (
        'PostgreSQL Database Engineering',
        'Database',
        'Learn relational schema design, indexing, transactions, query optimization, and JPA integration with PostgreSQL.',
        '4 Weeks',
        'Ananya Iyer',
        2999.00
    ),
    (
        'Full-Stack Java Capstone Workshop',
        'Full Stack',
        'End-to-end architecture combining React frontend, Spring Boot microservices, automated testing with JUnit/Mockito, and deployment.',
        '10 Weeks',
        'Vikram Kulkarni',
        5999.00
    ),
    (
        'Cloud Fundamentals & DevOps',
        'Cloud',
        'Understand containerization, CI/CD pipelines, environment configuration, and cloud deployment best practices.',
        '5 Weeks',
        'Meera Krishnan',
        3499.00
    )
) AS v(title, category, description, duration, trainer, fee)
WHERE NOT EXISTS (SELECT 1 FROM courses LIMIT 1);
