CREATE DATABASE IF NOT EXISTS java_lab;
USE java_lab;

CREATE TABLE IF NOT EXISTS Student (
    id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    course VARCHAR(100) NOT NULL,
    marks DOUBLE NOT NULL
);

CREATE TABLE IF NOT EXISTS Accounts (
    id INT PRIMARY KEY,
    holder VARCHAR(100) NOT NULL,
    balance DECIMAL(12, 2) NOT NULL
);

INSERT INTO Student (id, name, course, marks) VALUES
    (1, 'Aarav Sharma', 'BCA', 87.50),
    (2, 'Diya Verma', 'BCA', 92.00),
    (3, 'Kabir Singh', 'Java', 76.25)
ON DUPLICATE KEY UPDATE
    name = VALUES(name), course = VALUES(course), marks = VALUES(marks);

INSERT INTO Accounts (id, holder, balance) VALUES
    (1001, 'Aarav', 5000.00),
    (1002, 'Ishita', 3000.00)
ON DUPLICATE KEY UPDATE
    holder = VALUES(holder);
