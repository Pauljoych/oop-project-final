-- =====================================================================
--  Run ONCE as MySQL root:  mysql -u root -p < sql/00_create_db_user.sql
--  Creates the shared course user required by the project spec.
-- =====================================================================
CREATE USER IF NOT EXISTS 'myuser'@'localhost' IDENTIFIED BY '1234';
CREATE DATABASE IF NOT EXISTS ecommerce_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
GRANT ALL PRIVILEGES ON ecommerce_db.* TO 'myuser'@'localhost';
FLUSH PRIVILEGES;
