-- =====================================================================
--  SEED DATA  |  mysql -u myuser -p1234 < sql/02_seed.sql
--  Passwords are PBKDF2-HMAC-SHA256 (65536 iter) -> see PasswordHasher.java
--  Required users:  cust/cust (Customer), sell/sell (Seller), admin/admin (Admin)
-- =====================================================================
SET NAMES utf8mb4;
USE ecommerce_db;

INSERT INTO categories (category_id, code, display_name) VALUES
 (1, 'HOME_FURNITURE',    'Home and Furniture'),
 (2, 'STATIONERY_OFFICE', 'Stationery and Office'),
 (3, 'ELECTRONICS',       'Electronics');

INSERT INTO users (user_id, username, password_hash, name, surname, email, role, seller_status) VALUES
 (1, 'cust',  '65536:iXLXVKSBCnaENZAEBSB9Hg==:Ck6ksfcTsqULWyuy07oSXNT3eG8twZZGNEey1eBPu40=', 'Göktuğ', 'Ateş',  'cust@example.com',  'CUSTOMER', 'NONE'),
 (2, 'sell',  '65536:Q5LZt9f0GiMnN+f9ICULXQ==:3lBc3sbaDNrITo9W8lyxmySGexShkIio3SuUqj5GVjc=', 'Zeynep', 'Şahin', 'sell@example.com',  'SELLER',   'APPROVED'),
 (3, 'admin', '65536:uNSzjJ/hFVyEHNxPpNvN2g==:rq5GdOZ8DSxgR/Pt1V+bH2F1NFo70b52EFcMkmeNsOQ=', 'Emre',   'Çelik', 'admin@example.com', 'ADMIN',    'NONE');

-- ---------------------------------------------------------------------
-- PRODUCTS: 15 per category = 45 (spec minimum)
-- (seller_id, category_id, name, price, item_condition, vat_rate, stock_quantity)
-- ---------------------------------------------------------------------
INSERT INTO products (seller_id, category_id, name, price, item_condition, vat_rate, stock_quantity) VALUES
-- Home and Furniture (1)
 (2,1,'Ahşap Yemek Masası',          4500.00,'NEW',        20.00, 8),
 (2,1,'Köşe Koltuk Takımı',          12999.90,'NEW',       20.00, 4),
 (2,1,'Çalışma Sandalyesi',          2199.00,'NEW',        20.00, 15),
 (2,1,'Kitaplık 5 Raflı',            1450.00,'NEW',        20.00, 12),
 (2,1,'Halı 160x230',                1899.00,'NEW',        20.00, 20),
 (2,1,'Gardırop 3 Kapılı',           6750.00,'NEW',        20.00, 5),
 (2,1,'Sehpa Seti',                  1299.00,'SECOND_HAND',20.00, 3),
 (2,1,'Yatak 160x200',               7999.00,'NEW',        20.00, 6),
 (2,1,'Abajur',                      399.90,'NEW',         20.00, 30),
 (2,1,'Duvar Saati',                 249.90,'NEW',         20.00, 40),
 (2,1,'Perde Takımı',                899.00,'NEW',         20.00, 18),
 (2,1,'Ayakkabılık',                 1150.00,'SECOND_HAND',20.00, 2),
 (2,1,'Nevresim Takımı Çift',        649.00,'NEW',         20.00, 25),
 (2,1,'TV Ünitesi',                  2850.00,'NEW',        20.00, 7),
 (2,1,'Banyo Dolabı',                3299.00,'NEW',        20.00, 4),
-- Stationery and Office (2)
 (2,2,'Kurşun Kalem 12li',           59.90,'NEW',          10.00, 200),
 (2,2,'Spiralli Defter A4',          84.50,'NEW',          10.00, 150),
 (2,2,'Tükenmez Kalem Seti',         99.00,'NEW',          10.00, 120),
 (2,2,'Dosya Klasörü',               45.00,'NEW',          10.00, 300),
 (2,2,'Zımba Makinesi',              129.90,'NEW',         10.00, 60),
 (2,2,'A4 Fotokopi Kağıdı',          189.00,'NEW',         10.00, 100),
 (2,2,'Masa Düzenleyici',            349.00,'NEW',         10.00, 35),
 (2,2,'Yapışkan Not Kağıdı',         74.90,'NEW',          10.00, 180),
 (2,2,'Hesap Makinesi',              459.00,'SECOND_HAND', 10.00, 10),
 (2,2,'Fosforlu Kalem 6lı',          89.90,'NEW',          10.00, 90),
 (2,2,'Beyaz Tahta 90x120',          1199.00,'NEW',        10.00, 9),
 (2,2,'Ajanda 2027',                 279.00,'NEW',         10.00, 70),
 (2,2,'Makas',                       54.90,'NEW',          10.00, 110),
 (2,2,'Etiket Makinesi',             899.00,'SECOND_HAND', 10.00, 5),
 (2,2,'Çizim Seti',                  159.00,'NEW',         10.00, 45),
-- Electronics (3)
 (2,3,'Akıllı Telefon X12',          18999.00,'NEW',       20.00, 10),
 (2,3,'Dizüstü Bilgisayar Pro 14',   34999.00,'NEW',       20.00, 6),
 (2,3,'Kablosuz Kulaklık',           2499.00,'NEW',        20.00, 25),
 (2,3,'Akıllı Saat',                 3299.00,'NEW',        20.00, 14),
 (2,3,'Tablet 10 inç',               7499.00,'SECOND_HAND',20.00, 3),
 (2,3,'Bluetooth Hoparlör',          1199.00,'NEW',        20.00, 22),
 (2,3,'Oyun Konsolu',                21999.00,'SECOND_HAND',20.00, 2),
 (2,3,'4K Monitör 27 inç',           8999.00,'NEW',        20.00, 8),
 (2,3,'Mekanik Klavye',              1799.00,'NEW',        20.00, 17),
 (2,3,'Kablosuz Mouse',              449.00,'NEW',         20.00, 50),
 (2,3,'Powerbank 20000 mAh',         899.00,'NEW',         20.00, 33),
 (2,3,'Robot Süpürge',               9999.00,'NEW',        20.00, 5),
 (2,3,'Kahve Makinesi',              1599.00,'NEW',        20.00, 11),
 (2,3,'Elektrikli Süpürge',          2899.00,'SECOND_HAND',20.00, 4),
 (2,3,'Akıllı Ampul 4lü',            749.00,'NEW',         20.00, 40);
