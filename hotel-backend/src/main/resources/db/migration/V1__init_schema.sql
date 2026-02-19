-- ============================================================
-- V1__init_schema.sql  —  Initial Hotel Management DB Schema
-- ============================================================

CREATE TABLE IF NOT EXISTS users (
    user_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    email        VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    phone        VARCHAR(20)  NOT NULL,
    role         ENUM('ADMIN','RECEPTIONIST','HOUSEKEEPING','GUEST') NOT NULL DEFAULT 'GUEST',
    is_active    BOOLEAN      NOT NULL DEFAULT TRUE,
    is_vip       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_role  (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS room_types (
    type_id      INT AUTO_INCREMENT PRIMARY KEY,
    type_name    VARCHAR(50)    NOT NULL UNIQUE,
    description  TEXT,
    base_price   DECIMAL(10,2)  NOT NULL,
    capacity     INT            NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS rooms (
    room_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_number      VARCHAR(10)   NOT NULL UNIQUE,
    floor            INT           NOT NULL,
    type_id          INT           NOT NULL,
    capacity         INT           NOT NULL,
    price_per_night  DECIMAL(10,2) NOT NULL,
    status           ENUM('AVAILABLE','OCCUPIED','MAINTENANCE','CLEANING') NOT NULL DEFAULT 'AVAILABLE',
    description      TEXT,
    image_url        VARCHAR(255),
    amenities        VARCHAR(500),
    is_active        BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (type_id) REFERENCES room_types(type_id),
    INDEX idx_rooms_status (status),
    INDEX idx_rooms_type   (type_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS bookings (
    booking_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT        NOT NULL,
    room_id             BIGINT        NOT NULL,
    check_in_date       DATE          NOT NULL,
    check_out_date      DATE          NOT NULL,
    num_guests          INT           NOT NULL,
    status              ENUM('PENDING','CONFIRMED','CHECKED_IN','CHECKED_OUT','CANCELLED','NO_SHOW') NOT NULL DEFAULT 'PENDING',
    confirmation_code   VARCHAR(30)   NOT NULL UNIQUE,
    special_requests    TEXT,
    total_amount        DECIMAL(10,2) NOT NULL,
    booking_date        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cancelled_at        DATETIME,
    cancellation_reason VARCHAR(255),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (room_id) REFERENCES rooms(room_id),
    INDEX idx_bookings_user   (user_id),
    INDEX idx_bookings_room   (room_id),
    INDEX idx_bookings_status (status),
    INDEX idx_bookings_dates  (check_in_date, check_out_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id      BIGINT        NOT NULL UNIQUE,
    room_charges    DECIMAL(10,2) NOT NULL,
    service_charges DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    tax_percent     DECIMAL(5,2)  NOT NULL DEFAULT 18.00,
    tax_amount      DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount    DECIMAL(10,2) NOT NULL,
    amount_paid     DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    status          ENUM('UNPAID','PARTIAL','PAID','REFUNDED') NOT NULL DEFAULT 'UNPAID',
    invoice_date    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payments (
    payment_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    invoice_id      BIGINT        NOT NULL,
    amount          DECIMAL(10,2) NOT NULL,
    method          ENUM('CASH','CARD','UPI','BANK_TRANSFER') NOT NULL,
    transaction_ref VARCHAR(100),
    status          ENUM('SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'SUCCESS',
    paid_at         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS housekeeping_tasks (
    task_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_id      BIGINT NOT NULL,
    assigned_to  BIGINT,
    task_type    ENUM('CLEANING','INSPECTION','MAINTENANCE') NOT NULL DEFAULT 'CLEANING',
    priority     ENUM('LOW','NORMAL','HIGH','URGENT') NOT NULL DEFAULT 'NORMAL',
    status       ENUM('PENDING','IN_PROGRESS','COMPLETED','SKIPPED') NOT NULL DEFAULT 'PENDING',
    notes        TEXT,
    assigned_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    FOREIGN KEY (room_id)     REFERENCES rooms(room_id),
    FOREIGN KEY (assigned_to) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_logs (
    log_id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT,
    action      VARCHAR(100) NOT NULL,
    entity_type VARCHAR(50)  NOT NULL,
    entity_id   BIGINT,
    details     TEXT,
    ip_address  VARCHAR(45),
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_user   (user_id),
    INDEX idx_audit_action (action)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
