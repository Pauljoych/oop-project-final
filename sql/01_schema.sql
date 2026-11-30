-- =====================================================================
--  CMPE343 Project 1 - Terminal E-Commerce  |  SCHEMA
--  mysql -u myuser -p1234 < sql/01_schema.sql
--  utf8mb4 + turkish collation => Ç Ğ İ Ö Ş Ü ç ğ ı ö ş ü work everywhere.
-- =====================================================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS ecommerce_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE ecommerce_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS action_history;
DROP TABLE IF EXISTS ratings;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS coupons;
DROP TABLE IF EXISTS cart_items;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

-- ---------------------------------------------------------------------
-- USERS  (spec fields: user_id, username, password_hash, name, surname,
--         role, seller_status, created_at)
-- seller_status : NONE -> PENDING (applied) -> APPROVED / REJECTED (admin)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,              -- PBKDF2: iter:salt:hash
    name           VARCHAR(60)  NOT NULL,
    surname        VARCHAR(60)  NOT NULL,
    email          VARCHAR(120) NOT NULL UNIQUE,
    role           ENUM('CUSTOMER','SELLER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    seller_status  ENUM('NONE','PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'NONE',
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CATEGORIES (exactly three)
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    category_id  INT PRIMARY KEY,
    code         VARCHAR(30) NOT NULL UNIQUE,          -- matches Java enum Category
    display_name VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- PRODUCTS
-- `condition` is a MySQL reserved word -> column is item_condition.
-- is_active = FALSE means deleted (rows referenced by old orders must stay).
-- avg_rating / rating_count are recalculated by RatingService.
-- ---------------------------------------------------------------------
CREATE TABLE products (
    product_id     INT AUTO_INCREMENT PRIMARY KEY,
    seller_id      INT           NOT NULL,
    category_id    INT           NOT NULL,
    name           VARCHAR(150)  NOT NULL,
    price          DECIMAL(10,2) NOT NULL,
    item_condition ENUM('NEW','SECOND_HAND') NOT NULL DEFAULT 'NEW',
    vat_rate       DECIMAL(5,2)  NOT NULL,
    stock_quantity INT           NOT NULL DEFAULT 0,
    avg_rating     DECIMAL(3,2)  NOT NULL DEFAULT 0.00,
    rating_count   INT           NOT NULL DEFAULT 0,
    is_active      BOOLEAN       NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_prod_seller   FOREIGN KEY (seller_id)   REFERENCES users(user_id),
    CONSTRAINT fk_prod_category FOREIGN KEY (category_id) REFERENCES categories(category_id),
    CONSTRAINT chk_price  CHECK (price >= 0),
    CONSTRAINT chk_stock  CHECK (stock_quantity >= 0),
    CONSTRAINT chk_vat    CHECK (vat_rate >= 0 AND vat_rate <= 100),
    INDEX idx_prod_name (name)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- CART (one cart per user)
-- ---------------------------------------------------------------------
CREATE TABLE cart_items (
    user_id    INT NOT NULL,
    product_id INT NOT NULL,
    quantity   INT NOT NULL,
    PRIMARY KEY (user_id, product_id),
    CONSTRAINT fk_cart_user    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT chk_cart_qty CHECK (quantity > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- COUPONS  (won after a purchase; PERCENTAGE or FIXED)
-- ---------------------------------------------------------------------
CREATE TABLE coupons (
    coupon_id      INT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(20)   NOT NULL UNIQUE,
    user_id        INT           NOT NULL,
    discount_type  ENUM('PERCENTAGE','FIXED') NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    is_used        BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_coupon_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT chk_coupon_val CHECK (discount_value > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ORDERS  (COD only, no courier -> always DELIVERED)
-- coupon_spin_used: every completed purchase gives ONE coupon spin.
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    order_id         INT AUTO_INCREMENT PRIMARY KEY,
    customer_id      INT           NOT NULL,
    subtotal         DECIMAL(12,2) NOT NULL,   -- sum(price*qty), excl. VAT
    vat_total        DECIMAL(12,2) NOT NULL,
    shipping_fee     DECIMAL(10,2) NOT NULL,
    discount_amount  DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    total_amount     DECIMAL(12,2) NOT NULL,
    coupon_id        INT           NULL,
    payment_method   ENUM('COD')   NOT NULL DEFAULT 'COD',
    status           ENUM('DELIVERED') NOT NULL DEFAULT 'DELIVERED',
    coupon_spin_used BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES users(user_id),
    CONSTRAINT fk_order_coupon   FOREIGN KEY (coupon_id)   REFERENCES coupons(coupon_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ORDER ITEMS  (price snapshot; seller_id for seller sales history)
-- ---------------------------------------------------------------------
CREATE TABLE order_items (
    order_item_id INT AUTO_INCREMENT PRIMARY KEY,
    order_id      INT           NOT NULL,
    product_id    INT           NOT NULL,
    seller_id     INT           NOT NULL,
    product_name  VARCHAR(150)  NOT NULL,
    unit_price    DECIMAL(10,2) NOT NULL,
    vat_rate      DECIMAL(5,2)  NOT NULL,
    quantity      INT           NOT NULL,
    line_total    DECIMAL(12,2) NOT NULL,      -- incl. VAT
    CONSTRAINT fk_oi_order   FOREIGN KEY (order_id)   REFERENCES orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_oi_product FOREIGN KEY (product_id) REFERENCES products(product_id),
    CONSTRAINT fk_oi_seller  FOREIGN KEY (seller_id)  REFERENCES users(user_id),
    CONSTRAINT chk_oi_qty CHECK (quantity > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- RATINGS  (1-5, only buyers, one rating per user per product)
-- ---------------------------------------------------------------------
CREATE TABLE ratings (
    rating_id  INT AUTO_INCREMENT PRIMARY KEY,
    user_id    INT     NOT NULL,
    product_id INT     NOT NULL,
    score      TINYINT NOT NULL,
    CONSTRAINT fk_rating_user    FOREIGN KEY (user_id)    REFERENCES users(user_id)       ON DELETE CASCADE,
    CONSTRAINT fk_rating_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
    CONSTRAINT chk_score CHECK (score BETWEEN 1 AND 5),
    UNIQUE KEY uq_rating (user_id, product_id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- ACTION HISTORY  (powers UNDO)
--  ACCOUNT_CHANGE : user changed own field (field_name, old_value, new_value)
--  SELLER_APPROVE / SELLER_REJECT : admin decision; target_id = applicant user
--  is_undone = TRUE after the action was reverted
-- ---------------------------------------------------------------------
CREATE TABLE action_history (
    action_id   INT AUTO_INCREMENT PRIMARY KEY,
    actor_id    INT          NOT NULL,
    action_type ENUM('ACCOUNT_CHANGE','SELLER_APPROVE','SELLER_REJECT') NOT NULL,
    target_id   INT          NULL,
    field_name  VARCHAR(50)  NULL,
    old_value   VARCHAR(255) NULL,
    new_value   VARCHAR(255) NULL,
    is_undone   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ah_actor FOREIGN KEY (actor_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB;
