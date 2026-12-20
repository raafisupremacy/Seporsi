-- =====================================================================
-- Seporsi: Aplikasi Pengelolaan Pesanan dan Penjualan Warung Makan Berkah
-- Tugas Besar Pengembangan Aplikasi Bergerak
-- Database : MySQL 8 / MariaDB 10.4 ke atas
-- Isi      : 7 tabel utama + 1 tabel token Laravel Sanctum + data awal
-- =====================================================================

DROP DATABASE IF EXISTS seporsi;
CREATE DATABASE seporsi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE seporsi;

-- ---------------------------------------------------------------------
-- 1. users: akun pemilik dan karyawan
-- ---------------------------------------------------------------------
CREATE TABLE users (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)    NOT NULL,
    email       VARCHAR(100)    NOT NULL,
    password    VARCHAR(255)    NOT NULL COMMENT 'hash bcrypt',
    role        ENUM('owner','employee') NOT NULL DEFAULT 'employee',
    created_at  TIMESTAMP NULL DEFAULT NULL,
    updated_at  TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY users_email_unique (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 2. categories: kategori menu
-- ---------------------------------------------------------------------
CREATE TABLE categories (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(50)     NOT NULL,
    created_at  TIMESTAMP NULL DEFAULT NULL,
    updated_at  TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY categories_name_unique (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 3. products: data menu
--    Kategori yang masih punya menu tidak bisa dihapus (RESTRICT).
-- ---------------------------------------------------------------------
CREATE TABLE products (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    category_id   BIGINT UNSIGNED NOT NULL,
    name          VARCHAR(100)    NOT NULL,
    price         DECIMAL(10,2)   NOT NULL,
    description   TEXT            NULL,
    image         VARCHAR(255)    NULL COMMENT 'lokasi file foto di storage',
    is_available  TINYINT(1)      NOT NULL DEFAULT 1 COMMENT '1 = tersedia, 0 = habis',
    created_at    TIMESTAMP NULL DEFAULT NULL,
    updated_at    TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    KEY products_category_id_index (category_id),
    KEY products_name_index (name),
    CONSTRAINT products_category_id_foreign FOREIGN KEY (category_id)
        REFERENCES categories (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 4. customers: pelanggan yang memesan (opsional di setiap pesanan)
-- ---------------------------------------------------------------------
CREATE TABLE customers (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)    NOT NULL,
    phone       VARCHAR(20)     NULL,
    created_at  TIMESTAMP NULL DEFAULT NULL,
    updated_at  TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    KEY customers_phone_index (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 5. orders: pesanan
--    pending = Menunggu, processing = Diproses, ready = Siap diambil,
--    completed = Selesai, cancelled = Dibatalkan.
--    Jika akun pengguna dihapus, pesanan tetap ada (user_id menjadi NULL).
-- ---------------------------------------------------------------------
CREATE TABLE orders (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      BIGINT UNSIGNED NULL,
    customer_id  BIGINT UNSIGNED NULL,
    order_date   DATETIME        NOT NULL,
    status       ENUM('pending','processing','ready','completed','cancelled') NOT NULL DEFAULT 'pending',
    total        DECIMAL(12,2)   NOT NULL DEFAULT 0,
    notes        TEXT            NULL,
    created_at   TIMESTAMP NULL DEFAULT NULL,
    updated_at   TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    KEY orders_user_id_index (user_id),
    KEY orders_customer_id_index (customer_id),
    KEY orders_order_date_index (order_date),
    KEY orders_status_index (status),
    CONSTRAINT orders_user_id_foreign FOREIGN KEY (user_id)
        REFERENCES users (id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT orders_customer_id_foreign FOREIGN KEY (customer_id)
        REFERENCES customers (id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 6. order_details: menu di dalam setiap pesanan
--    price = harga menu saat dipesan, agar laporan tidak berubah
--    ketika harga menu dinaikkan. Menu yang pernah dipesan tidak bisa
--    dihapus (RESTRICT); cukup ditandai habis.
-- ---------------------------------------------------------------------
CREATE TABLE order_details (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_id    BIGINT UNSIGNED NOT NULL,
    product_id  BIGINT UNSIGNED NOT NULL,
    quantity    INT UNSIGNED    NOT NULL,
    price       DECIMAL(10,2)   NOT NULL,
    subtotal    DECIMAL(12,2)   NOT NULL,
    created_at  TIMESTAMP NULL DEFAULT NULL,
    updated_at  TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    KEY order_details_order_id_index (order_id),
    KEY order_details_product_id_index (product_id),
    CONSTRAINT order_details_order_id_foreign FOREIGN KEY (order_id)
        REFERENCES orders (id) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT order_details_product_id_foreign FOREIGN KEY (product_id)
        REFERENCES products (id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- 7. transactions: pembayaran pesanan (maksimal satu per pesanan)
--    amount = uang yang diterima; kembalian = amount - orders.total.
-- ---------------------------------------------------------------------
CREATE TABLE transactions (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_id        BIGINT UNSIGNED NOT NULL,
    payment_method  ENUM('cash','transfer','qris') NOT NULL,
    amount          DECIMAL(12,2)   NOT NULL,
    payment_status  ENUM('paid','unpaid') NOT NULL DEFAULT 'paid',
    created_at      TIMESTAMP NULL DEFAULT NULL,
    updated_at      TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY transactions_order_id_unique (order_id),
    CONSTRAINT transactions_order_id_foreign FOREIGN KEY (order_id)
        REFERENCES orders (id) ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------
-- Tabel pendukung: token login Laravel Sanctum
-- (dibuat otomatis oleh migrasi Sanctum; dicantumkan agar skrip ini
--  bisa langsung dipakai tanpa menjalankan migrasi)
-- ---------------------------------------------------------------------
CREATE TABLE personal_access_tokens (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    tokenable_type  VARCHAR(255)    NOT NULL,
    tokenable_id    BIGINT UNSIGNED NOT NULL,
    name            TEXT            NOT NULL,
    token           VARCHAR(64)     NOT NULL,
    abilities       TEXT            NULL,
    last_used_at    TIMESTAMP NULL DEFAULT NULL,
    expires_at      TIMESTAMP NULL DEFAULT NULL,
    created_at      TIMESTAMP NULL DEFAULT NULL,
    updated_at      TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY personal_access_tokens_token_unique (token),
    KEY personal_access_tokens_tokenable_type_tokenable_id_index (tokenable_type, tokenable_id),
    KEY personal_access_tokens_expires_at_index (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =====================================================================
-- DATA AWAL
-- =====================================================================

-- Akun awal. Password keduanya: password  (ganti setelah login pertama)
INSERT INTO users (name, email, password, role, created_at, updated_at) VALUES
('Ibu Siti',       'pemilik@seporsi.test',  '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'owner',    NOW(), NOW()),
('Karyawan Satu',  'karyawan@seporsi.test', '$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'employee', NOW(), NOW());

-- Kategori sesuai hasil wawancara
INSERT INTO categories (name, created_at, updated_at) VALUES
('Makanan utama',  NOW(), NOW()),
('Makanan ringan', NOW(), NOW()),
('Minuman',        NOW(), NOW());

-- Menu dari hasil wawancara.
-- PERHATIAN: harga di bawah hanya contoh. Ganti dengan harga asli dari
-- daftar menu Warung Makan Berkah. Menu makanan ringan dan nama minuman
-- juga perlu disesuaikan dengan daftar menu asli.
INSERT INTO products (category_id, name, price, description, image, is_available, created_at, updated_at) VALUES
(1, 'Nasi ayam goreng', 15000, 'Nasi putih dengan ayam goreng', NULL, 1, NOW(), NOW()),
(1, 'Nasi telur',       10000, 'Nasi putih dengan telur',       NULL, 1, NOW(), NOW()),
(1, 'Nasi ikan',        15000, 'Nasi putih dengan ikan',        NULL, 1, NOW(), NOW()),
(1, 'Nasi goreng',      13000, NULL,                            NULL, 1, NOW(), NOW()),
(1, 'Mi goreng',        12000, NULL,                            NULL, 1, NOW(), NOW()),
(3, 'Es teh manis',      4000, NULL,                            NULL, 1, NOW(), NOW()),
(3, 'Air mineral',       4000, NULL,                            NULL, 1, NOW(), NOW());
