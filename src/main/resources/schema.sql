-- ============================================================
-- IT Department System - Database Schema
-- ============================================================

-- Permissions table
CREATE TABLE IF NOT EXISTS permissions (
    id      BIGSERIAL PRIMARY KEY,
    name    VARCHAR(255),
    description VARCHAR(255)
);

-- Roles table
CREATE TABLE IF NOT EXISTS roles (
    id   BIGSERIAL PRIMARY KEY,
    name VARCHAR(255)
);

-- Role <-> Permission join table
CREATE TABLE IF NOT EXISTS role_permissions (
    role_id       BIGINT NOT NULL REFERENCES roles(id),
    permission_id BIGINT NOT NULL REFERENCES permissions(id),
    PRIMARY KEY (role_id, permission_id)
);

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(255),
    password      VARCHAR(255),
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    refresh_token VARCHAR(500)
);

-- User <-> Role join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES users(id),
    role_id BIGINT NOT NULL REFERENCES roles(id),
    PRIMARY KEY (user_id, role_id)
);

-- IT Departments table
CREATE TABLE IF NOT EXISTS it_departments (
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(255) NOT NULL,
    employee_count INT          NOT NULL DEFAULT 0,
    manager_name   VARCHAR(255),
    status         VARCHAR(50)  NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);
