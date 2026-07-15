-- ============================================================
-- SECUREBANK COLLEGE PROJECT
-- ONLINE BANKING MANAGEMENT SYSTEM
-- DATABASE SETUP
-- ============================================================


CREATE DATABASE IF NOT EXISTS college_banking_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;


USE college_banking_db;


-- ============================================================
-- 1. USERS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS users (

    user_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    full_name VARCHAR(100) NOT NULL,

    email VARCHAR(120) NOT NULL UNIQUE,

    phone VARCHAR(15) NOT NULL UNIQUE,

    password_hash VARCHAR(255) NOT NULL,

    requested_account_type ENUM(
        'SAVINGS',
        'CURRENT'
    ) NOT NULL DEFAULT 'SAVINGS',

    role ENUM(
        'ADMIN',
        'CUSTOMER'
    ) NOT NULL DEFAULT 'CUSTOMER',

    status ENUM(
        'PENDING',
        'ACTIVE',
        'REJECTED',
        'BLOCKED'
    ) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_users_email (email),

    INDEX idx_users_status (status)
);


-- ============================================================
-- 2. ACCOUNTS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS accounts (

    account_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT NOT NULL UNIQUE,

    account_number VARCHAR(20) NOT NULL UNIQUE,

    account_type ENUM(
        'SAVINGS',
        'CURRENT'
    ) NOT NULL DEFAULT 'SAVINGS',

    balance DECIMAL(15, 2)
        NOT NULL
        DEFAULT 0.00,

    account_status ENUM(
        'ACTIVE',
        'BLOCKED',
        'CLOSED'
    ) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_accounts_user

        FOREIGN KEY (user_id)

        REFERENCES users(user_id),

    CONSTRAINT chk_non_negative_balance

        CHECK (balance >= 0),

    INDEX idx_account_number (account_number),

    INDEX idx_account_status (account_status)
);


-- ============================================================
-- 3. TRANSACTIONS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS transactions (

    transaction_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    reference_number VARCHAR(40) NOT NULL UNIQUE,

    from_account_id BIGINT NULL,

    to_account_id BIGINT NULL,

    transaction_type ENUM(
        'DEPOSIT',
        'WITHDRAWAL',
        'TRANSFER'
    ) NOT NULL,

    amount DECIMAL(15, 2) NOT NULL,

    transaction_status ENUM(
        'SUCCESS',
        'FAILED'
    ) NOT NULL DEFAULT 'SUCCESS',

    description VARCHAR(255),

    created_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transaction_sender

        FOREIGN KEY (from_account_id)

        REFERENCES accounts(account_id),

    CONSTRAINT fk_transaction_receiver

        FOREIGN KEY (to_account_id)

        REFERENCES accounts(account_id),

    CONSTRAINT chk_positive_transaction_amount

        CHECK (amount > 0),

    INDEX idx_transaction_reference (
        reference_number
    ),

    INDEX idx_transaction_sender (
        from_account_id
    ),

    INDEX idx_transaction_receiver (
        to_account_id
    ),

    INDEX idx_transaction_date (
        created_at
    )
);


-- ============================================================
-- 4. LOGIN LOGS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS login_logs (

    log_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    user_id BIGINT NULL,

    attempted_email VARCHAR(120),

    login_status ENUM(
        'SUCCESS',
        'FAILED'
    ) NOT NULL,

    failure_reason VARCHAR(255),

    login_time TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_login_logs_user

        FOREIGN KEY (user_id)

        REFERENCES users(user_id)

        ON DELETE SET NULL,

    INDEX idx_login_email (
        attempted_email
    ),

    INDEX idx_login_time (
        login_time
    )
);


-- ============================================================
-- 5. AUDIT LOGS TABLE
-- ============================================================

CREATE TABLE IF NOT EXISTS audit_logs (

    audit_id BIGINT PRIMARY KEY AUTO_INCREMENT,

    actor_user_id BIGINT NULL,

    action VARCHAR(100) NOT NULL,

    details VARCHAR(500),

    created_at TIMESTAMP
        NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_audit_actor

        FOREIGN KEY (actor_user_id)

        REFERENCES users(user_id)

        ON DELETE SET NULL,

    INDEX idx_audit_action (
        action
    ),

    INDEX idx_audit_date (
        created_at
    )
);


-- ============================================================
-- APPLICATION DATABASE USER
-- ============================================================

-- For security, create the local MySQL application user manually.
-- Do not store database usernames or passwords in this repository.
-- Update src/main/resources/db.properties with local credentials.

SELECT DATABASE() AS selected_database;


SHOW TABLES;

