-- =============================================
-- V3: Create Users Table and Seed Default Admin
-- =============================================

CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(60)  NOT NULL, -- BCrypt hash
    role        VARCHAR(20)  NOT NULL,
    is_active   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME     NULL ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_username ON users (username);
CREATE INDEX idx_user_email    ON users (email);

-- Seed default admin user (password is 'admin123')
INSERT INTO users (username, email, password, role, is_active) VALUES
('admin', 'admin@library.com', '$2a$10$vCX3t41w9UqR8bL0Xw9OieOa8U.0eN2G1aN9M8n9YmJgX0q8.ZtO2', 'ADMIN', TRUE);
