CREATE DATABASE IF NOT EXISTS uas_nmp;
USE uas_nmp;

-- 1. Tabel Users
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    current_balance DOUBLE DEFAULT 0,
    next_payday_date DATE NULL
);

-- 2. Tabel Transaksi
CREATE TABLE transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    type ENUM('Income', 'Expense') NOT NULL,
    amount DOUBLE NOT NULL,
    transaction_date DATE NOT NULL,
    is_recurring TINYINT(1) DEFAULT 0,
    is_split_bill TINYINT(1) DEFAULT 0,
    friend_phone VARCHAR(30) DEFAULT '',
    split_amount DOUBLE DEFAULT 0,
    receipt_photo TEXT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 3. Tabel Budget
CREATE TABLE budgets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    limit_amount DOUBLE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 4. Tabel Goals
CREATE TABLE goals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    target_amount DOUBLE NOT NULL,
    current_amount DOUBLE DEFAULT 0,
    image_url TEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Data Dummy

INSERT INTO users (username, password, full_name, current_balance, next_payday_date) VALUES
('albert', '123456', 'Albert', 1500000, '2026-12-01');

INSERT INTO transactions (user_id, title, category, type, amount, transaction_date, is_recurring, is_split_bill, friend_phone, split_amount, receipt_photo) VALUES
(1, 'Uang Kiriman Bulanan', 'Salary', 'Income', 2000000, '2026-11-01', 1, 0, '', 0, NULL),
(1, 'Makan Bareng Kelompok', 'Food & Dining', 'Expense', 120000, '2026-11-18', 0, 1, '6281234567890', 60000, NULL),
(1, 'Bensin Motor', 'Transport', 'Expense', 35000, '2026-11-19', 0, 0, '', 0, NULL),
(1, 'Langganan Spotify Student', 'Entertainment', 'Expense', 27500, '2026-11-15', 1, 0, '', 0, NULL);

INSERT INTO budgets (user_id, category, limit_amount) VALUES
(1, 'Food & Dining', 800000),
(1, 'Transport', 300000),
(1, 'Shopping', 400000),
(1, 'Entertainment', 200000);

INSERT INTO goals (user_id, title, target_amount, current_amount, image_url) VALUES
(1, 'Upgrade SSD Laptop', 1200000, 650000, 'https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?w=400'),
(1, 'Liburan Akhir Semester', 2500000, 1000000, 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400');