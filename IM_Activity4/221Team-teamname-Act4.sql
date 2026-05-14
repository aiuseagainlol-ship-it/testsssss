-- ============================================================================
-- Facility/Equipment Borrowing System - Database Schema
-- Compatible with MySQL 8.0+ and MariaDB 10.2+
-- All tables use InnoDB storage engine
-- ============================================================================

DROP DATABASE IF EXISTS equipments;
CREATE DATABASE equipments CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE equipments;

-- ============================================================================
-- TABLE: USERS
-- ============================================================================
CREATE TABLE USERS (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20),
    role ENUM('CUSTODIAN', 'BORROWER', 'ADMIN', 'FACULTY') NOT NULL,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_username_length CHECK (CHAR_LENGTH(username) >= 3),
    CONSTRAINT chk_email_format CHECK (email LIKE '%@%.%')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: STUDENTS
-- ============================================================================
CREATE TABLE STUDENTS (
    student_id INT PRIMARY KEY,
    user_id INT NOT NULL UNIQUE,
    student_number VARCHAR(20) NOT NULL UNIQUE,
    course VARCHAR(50),
    year_level INT,
    FOREIGN KEY (user_id) REFERENCES USERS(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_year_level CHECK (year_level BETWEEN 1 AND 4)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: CATEGORIES
-- ============================================================================
CREATE TABLE CATEGORIES (
    category_id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: EQUIPMENT
-- ============================================================================
CREATE TABLE EQUIPMENT (
    equipment_id INT PRIMARY KEY AUTO_INCREMENT,
    barcode VARCHAR(50) NOT NULL UNIQUE,
    equipment_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    description TEXT,
    status ENUM('AVAILABLE', 'CHECKED_OUT', 'MAINTENANCE', 'RETIRED') DEFAULT 'AVAILABLE',
    purchase_date DATE,
    value DECIMAL(10, 2),
    location VARCHAR(100),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES CATEGORIES(category_id) ON DELETE RESTRICT,
    CONSTRAINT chk_value CHECK (value > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: LABORATORY_CLASSES
-- ============================================================================
CREATE TABLE LABORATORY_CLASSES (
    class_id INT PRIMARY KEY AUTO_INCREMENT,
    class_code VARCHAR(20) NOT NULL UNIQUE,
    class_name VARCHAR(100) NOT NULL,
    instructor_id INT,
    semester VARCHAR(10),
    academic_year VARCHAR(10),
    time_slot VARCHAR(50),
    room_location VARCHAR(50),
    FOREIGN KEY (instructor_id) REFERENCES USERS(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: CLASS_ENROLLMENT
-- ============================================================================
CREATE TABLE CLASS_ENROLLMENT (
    enrollment_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    class_id INT NOT NULL,
    enrollment_date DATE,
    FOREIGN KEY (student_id) REFERENCES STUDENTS(student_id) ON DELETE CASCADE,
    FOREIGN KEY (class_id) REFERENCES LABORATORY_CLASSES(class_id) ON DELETE CASCADE,
    UNIQUE KEY unique_enrollment (student_id, class_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: EVENTS
-- ============================================================================
CREATE TABLE EVENTS (
    event_id INT PRIMARY KEY AUTO_INCREMENT,
    event_name VARCHAR(100) NOT NULL,
    event_type ENUM('TRAINING', 'RECRUITMENT', 'CERTIFICATION_EXAM', 'MEETING', 'LECTURE', 'OTHER') NOT NULL,
    organizer_id INT NOT NULL,
    event_date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    location VARCHAR(100),
    description TEXT,
    approval_status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    approved_by INT,
    approval_date DATETIME,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organizer_id) REFERENCES USERS(user_id) ON DELETE CASCADE,
    FOREIGN KEY (approved_by) REFERENCES USERS(user_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: BORROW_RECORDS
-- ============================================================================
CREATE TABLE BORROW_RECORDS (
    borrow_id INT PRIMARY KEY AUTO_INCREMENT,
    borrower_id INT NOT NULL,
    custodian_id INT NOT NULL,
    class_id INT,
    event_id INT,
    borrow_type ENUM('CLASS_ACTIVITY', 'NON_CLASS_ACTIVITY') NOT NULL,
    borrow_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    expected_return_date DATE NOT NULL,
    actual_return_date DATETIME,
    return_status ENUM('ACTIVE', 'RETURNED', 'OVERDUE') DEFAULT 'ACTIVE',
    notes TEXT,
    FOREIGN KEY (borrower_id) REFERENCES USERS(user_id) ON DELETE CASCADE,
    FOREIGN KEY (custodian_id) REFERENCES USERS(user_id) ON DELETE RESTRICT,
    FOREIGN KEY (class_id) REFERENCES LABORATORY_CLASSES(class_id) ON DELETE SET NULL,
    FOREIGN KEY (event_id) REFERENCES EVENTS(event_id) ON DELETE SET NULL,
    CONSTRAINT chk_expected_return CHECK (expected_return_date >= CURDATE())
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- TABLE: BORROW_DETAILS
-- ============================================================================
CREATE TABLE BORROW_DETAILS (
    detail_id INT PRIMARY KEY AUTO_INCREMENT,
    borrow_id INT NOT NULL,
    equipment_id INT NOT NULL,
    quantity INT DEFAULT 1,
    condition_on_checkout ENUM('GOOD', 'FAIR', 'DAMAGED') DEFAULT 'GOOD',
    condition_on_return ENUM('GOOD', 'FAIR', 'DAMAGED', 'NOT_RETURNED') DEFAULT 'NOT_RETURNED',
    damage_notes TEXT,
    FOREIGN KEY (borrow_id) REFERENCES BORROW_RECORDS(borrow_id) ON DELETE CASCADE,
    FOREIGN KEY (equipment_id) REFERENCES EQUIPMENT(equipment_id) ON DELETE RESTRICT,
    CONSTRAINT chk_quantity CHECK (quantity > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================================
-- INDEXES
-- ============================================================================
CREATE INDEX idx_users_role ON USERS(role);
CREATE INDEX idx_users_status ON USERS(status);
CREATE INDEX idx_equipment_barcode ON EQUIPMENT(barcode);
CREATE INDEX idx_equipment_status ON EQUIPMENT(status);
CREATE INDEX idx_borrow_borrower ON BORROW_RECORDS(borrower_id);
CREATE INDEX idx_borrow_custodian ON BORROW_RECORDS(custodian_id);
CREATE INDEX idx_borrow_status ON BORROW_RECORDS(return_status);
CREATE INDEX idx_borrow_dates ON BORROW_RECORDS(borrow_date, actual_return_date);
CREATE INDEX idx_class_enrollment_student ON CLASS_ENROLLMENT(student_id);
CREATE INDEX idx_events_date ON EVENTS(event_date);

-- ============================================================================
-- SAMPLE DATA (Same as your original - unchanged)
-- ============================================================================
-- [Your INSERT statements for CATEGORIES, USERS, STUDENTS, etc. go here]
-- [Keep all your original INSERT statements exactly as they are]

-- ============================================================================
-- STORED PROCEDURE: sp_checkout_equipment
-- ============================================================================
DELIMITER $$

CREATE PROCEDURE sp_checkout_equipment(
    IN p_borrower_id INT,
    IN p_custodian_id INT,
    IN p_borrow_type VARCHAR(20),
    IN p_class_id INT,
    IN p_event_id INT,
    IN p_expected_return_date DATE,
    IN p_notes TEXT,
    IN p_equipment_id INT,
    IN p_quantity INT,
    IN p_condition_on_checkout VARCHAR(10),
    OUT p_borrow_id INT
)
BEGIN
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    INSERT INTO BORROW_RECORDS(borrower_id, custodian_id, class_id, event_id,
                               borrow_type, expected_return_date, notes)
    VALUES(p_borrower_id, p_custodian_id, p_class_id, p_event_id,
           p_borrow_type, p_expected_return_date, p_notes);

    SET p_borrow_id = LAST_INSERT_ID();

    INSERT INTO BORROW_DETAILS(borrow_id, equipment_id, quantity,
                               condition_on_checkout, condition_on_return, damage_notes)
    VALUES(p_borrow_id, p_equipment_id, p_quantity, p_condition_on_checkout, 'NOT_RETURNED', NULL);

    UPDATE EQUIPMENT SET status = 'CHECKED_OUT' WHERE equipment_id = p_equipment_id;

    COMMIT;
END$$

DELIMITER ;

-- ============================================================================
-- STORED FUNCTION: fn_equipment_status_count
-- ============================================================================
DELIMITER $$

CREATE FUNCTION fn_equipment_status_count(p_status VARCHAR(20))
RETURNS INT
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_count INT;
    SELECT COUNT(*) INTO v_count FROM EQUIPMENT WHERE status = p_status;
    RETURN v_count;
END$$

DELIMITER ;