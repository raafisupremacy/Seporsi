# 03 — Database Seporsi

Sumber kebenaran skema: migrasi Laravel di `backend/database/migrations/`. File `database/seporsi.sql` adalah salinan untuk pengumpulan dan harus selalu sama dengan migrasi (perbarui dengan mengekspor dari phpMyAdmin setelah migrasi berubah).

![ERD](../erd.png)

## Tabel

| Tabel | Kolom | Catatan |
| --- | --- | --- |
| `users` | id, name (100), email (100, unik), password (hash), role `owner|employee` default `employee`, timestamps | |
| `categories` | id, name (50, unik), timestamps | |
| `products` | id, category_id → categories (RESTRICT), name (100), price DECIMAL(10,2), description TEXT null, image VARCHAR(255) null, is_available TINYINT(1) default 1, timestamps | `image` menyimpan path relatif di disk `public`, contoh `products/abc123.jpg` |
| `customers` | id, name (100), phone (20) null, timestamps | |
| `orders` | id, user_id → users null (SET NULL), customer_id → customers null (SET NULL), order_date DATETIME, status `pending|processing|ready|completed|cancelled` default `pending`, total DECIMAL(12,2) default 0, notes TEXT null, timestamps | indeks `order_date`, `status` |
| `order_details` | id, order_id → orders (CASCADE), product_id → products (RESTRICT), quantity INT UNSIGNED, price DECIMAL(10,2), subtotal DECIMAL(12,2), timestamps | `price` = harga saat dipesan |
| `transactions` | id, order_id → orders (CASCADE, unik), payment_method `cash|transfer|qris`, amount DECIMAL(12,2), payment_status `paid|unpaid` default `paid`, timestamps | `created_at` dipakai sebagai `paid_at` |
| `personal_access_tokens` | tabel bawaan Laravel Sanctum | bukan bagian dari 7 tabel utama |

Kolom uang disimpan DECIMAL tetapi selalu dikirim ke API sebagai integer rupiah (`(int) round($value)`).

## Data awal (seeder)

| Data | Isi |
| --- | --- |
| Pemilik | Ibu Siti, `pemilik@seporsi.test`, password `password`, role `owner` |
| Karyawan | Karyawan Satu, `karyawan@seporsi.test`, password `password`, role `employee` |
| Kategori | Makanan utama, Makanan ringan, Minuman |
| Menu | Nasi ayam goreng 15000, Nasi telur 10000, Nasi ikan 15000, Nasi goreng 13000, Mi goreng 12000 (Makanan utama); Es teh manis 4000, Air mineral 4000 (Minuman) |

Harga di atas masih contoh. Ganti dengan harga asli dari Ibu Siti di seeder **dan** `database/seporsi.sql`.
