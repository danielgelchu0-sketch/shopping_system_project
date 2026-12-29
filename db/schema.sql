-- ============================================================================
-- Online Shopping (Product Ordering) System - Group 8
-- Advanced Programming Course Project (Haramaya University)
-- Target DBMS: MySQL 8.0+ / MariaDB 10.2+ (WampServer + phpMyAdmin compatible)
-- ============================================================================
-- How to import in WampServer:
--   1. Start WampServer (wait until tray icon turns GREEN).
--   2. Open http://localhost/phpmyadmin in your browser.
--   3. Click the "Import" tab, select this file (db/schema.sql), and click "Go".
--   4. Next, import db/seed.sql to load sample admin/customer accounts & products.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS online_shopping_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE online_shopping_db;

-- Optional clean reset (uncomment ONLY if you want to wipe all existing data):
-- SET FOREIGN_KEY_CHECKS = 0;
-- DROP TABLE IF EXISTS payments;
-- DROP TABLE IF EXISTS order_items;
-- DROP TABLE IF EXISTS orders;
-- DROP TABLE IF EXISTS cart_items;
-- DROP TABLE IF EXISTS products;
-- DROP TABLE IF EXISTS categories;
-- DROP TABLE IF EXISTS users;
-- SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. USERS (Admin & Customer accounts with RBAC + offline password recovery)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    user_code            VARCHAR(20)  NOT NULL UNIQUE,
    full_name            VARCHAR(120) NOT NULL,
    email                VARCHAR(150) NOT NULL UNIQUE,
    phone                VARCHAR(25)  NOT NULL,
    address              VARCHAR(255) NOT NULL,
    password_hash        VARCHAR(255) NOT NULL,
    role                 ENUM('ADMIN', 'CUSTOMER') NOT NULL DEFAULT 'CUSTOMER',
    security_question    VARCHAR(255) NOT NULL,
    security_answer_hash VARCHAR(255) NOT NULL,
    active               BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. CATEGORIES (Product classification for browsing & reports)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS categories (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80)  NOT NULL UNIQUE,
    description VARCHAR(255) DEFAULT NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. PRODUCTS (Catalog with image path, discount %, and stock constraints)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS products (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    product_code     VARCHAR(20)    NOT NULL UNIQUE,
    category_id      INT            NOT NULL,
    name             VARCHAR(150)   NOT NULL UNIQUE,
    description      TEXT           DEFAULT NULL,
    price            DECIMAL(12, 2) NOT NULL CHECK (price > 0),
    discount_percent DECIMAL(5, 2)  NOT NULL DEFAULT 0.00 CHECK (discount_percent >= 0 AND discount_percent <= 100),
    stock            INT            NOT NULL DEFAULT 0 CHECK (stock >= 0),
    image_path       VARCHAR(255)   DEFAULT NULL,
    active           BOOLEAN        NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_products_category (category_id),
    INDEX idx_products_price (price),
    INDEX idx_products_stock (stock)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. CART_ITEMS (Persistent shopping cart per customer)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cart_items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT       NOT NULL,
    product_id INT       NOT NULL,
    quantity   INT       NOT NULL CHECK (quantity > 0),
    added_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cart_user_product UNIQUE (user_id, product_id),
    CONSTRAINT fk_cart_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_cart_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. ORDERS (Order header with full discount, VAT, and delivery breakdown)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS orders (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    order_code       VARCHAR(20)    NOT NULL UNIQUE,
    user_id          INT            NOT NULL,
    subtotal         DECIMAL(12, 2) NOT NULL CHECK (subtotal >= 0),
    discount_total   DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (discount_total >= 0),
    tax_amount       DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (tax_amount >= 0),
    delivery_fee     DECIMAL(12, 2) NOT NULL DEFAULT 0.00 CHECK (delivery_fee >= 0),
    total_cost       DECIMAL(12, 2) NOT NULL CHECK (total_cost >= 0),
    status           ENUM('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED') NOT NULL DEFAULT 'PENDING',
    shipping_address VARCHAR(255)   NOT NULL,
    order_date       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_orders_user_status (user_id, status),
    INDEX idx_orders_date (order_date)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. ORDER_ITEMS (Historical line snapshots preserve receipt accuracy)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS order_items (
    id                    INT AUTO_INCREMENT PRIMARY KEY,
    order_id              INT            NOT NULL,
    product_id            INT            NOT NULL,
    product_name_snapshot VARCHAR(150)   NOT NULL,
    unit_price_snapshot   DECIMAL(12, 2) NOT NULL CHECK (unit_price_snapshot > 0),
    discount_snapshot     DECIMAL(5, 2)  NOT NULL DEFAULT 0.00 CHECK (discount_snapshot >= 0 AND discount_snapshot <= 100),
    quantity              INT            NOT NULL CHECK (quantity > 0),
    line_total            DECIMAL(12, 2) NOT NULL CHECK (line_total >= 0),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_order_items_order (order_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. PAYMENTS (Payment records, method tracking, and receipt reference codes)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS payments (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    payment_code   VARCHAR(20)    NOT NULL UNIQUE,
    order_id       INT            NOT NULL,
    user_id        INT            NOT NULL,
    amount         DECIMAL(12, 2) NOT NULL CHECK (amount >= 0),
    method         ENUM('CASH_ON_DELIVERY', 'TELEBIRR', 'BANK_TRANSFER', 'CARD') NOT NULL,
    status         ENUM('PENDING', 'PAID', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PENDING',
    reference_code VARCHAR(100)   DEFAULT NULL,
    paid_at        TIMESTAMP      NULL DEFAULT NULL,
    created_at     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_order
        FOREIGN KEY (order_id) REFERENCES orders(id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_payments_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_payments_order (order_id),
    INDEX idx_payments_user (user_id)
) ENGINE=InnoDB;
