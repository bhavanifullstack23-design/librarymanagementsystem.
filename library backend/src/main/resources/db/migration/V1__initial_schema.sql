-- =============================================
-- V1: Initial Schema - Library Management System
-- =============================================

CREATE TABLE book (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    author        VARCHAR(255) NOT NULL,
    isbn          VARCHAR(20)  NOT NULL UNIQUE,
    category      VARCHAR(100),
    total_copies  INT          NOT NULL DEFAULT 0,
    available_copies INT       NOT NULL DEFAULT 0,
    shelf_location VARCHAR(50),
    is_deleted    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_total_copies      CHECK (total_copies >= 0),
    CONSTRAINT chk_available_copies  CHECK (available_copies >= 0),
    CONSTRAINT chk_copies_not_exceed CHECK (available_copies <= total_copies)
);

CREATE INDEX idx_book_isbn     ON book (isbn);
CREATE INDEX idx_book_title    ON book (title);
CREATE INDEX idx_book_author   ON book (author);
CREATE INDEX idx_book_category ON book (category);
CREATE INDEX idx_book_deleted  ON book (is_deleted);

-- =============================================

CREATE TABLE member (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) NOT NULL UNIQUE,
    status     ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_member_email  (email),
    INDEX idx_member_status (status)
);

-- =============================================

CREATE TABLE issue_transaction (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    book_id     BIGINT   NOT NULL,
    member_id   BIGINT   NOT NULL,
    issued_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_date    DATETIME NOT NULL,
    returned_at DATETIME NULL,
    status      ENUM('ISSUED', 'RETURNED', 'OVERDUE') NOT NULL DEFAULT 'ISSUED',

    CONSTRAINT fk_transaction_book   FOREIGN KEY (book_id)   REFERENCES book(id),
    CONSTRAINT fk_transaction_member FOREIGN KEY (member_id) REFERENCES member(id),

    INDEX idx_txn_book_id   (book_id),
    INDEX idx_txn_member_id (member_id),
    INDEX idx_txn_status    (status),
    INDEX idx_txn_due_date  (due_date)
);
