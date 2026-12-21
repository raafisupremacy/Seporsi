# Backend REST API Seporsi

REST API untuk aplikasi **Seporsi** (Warung Makan Berkah), dibangun dengan Laravel 12, Laravel Sanctum, dan MySQL/MariaDB. Acuan lengkap endpoint ada di [docs/spec/02-api-contract.md](../docs/spec/02-api-contract.md).

## Kebutuhan

- PHP 8.2+ dengan ekstensi `pdo_mysql`, `pdo_sqlite`, `mbstring`, `openssl`, `fileinfo`, `gd`
- Composer 2.x
- MySQL 8.0+ atau MariaDB 10.4+ (XAMPP / Laragon)

## Cara instalasi dan menjalankan

1. Pastikan MySQL di XAMPP/Laragon sudah aktif, lalu buat database kosong bernama `seporsi` dengan collation `utf8mb4_unicode_ci`.
2. Masuk ke folder `backend/` dan pasang dependensi:

```bash
cd backend
composer install
```

3. Salin `.env.example` menjadi `.env`, lalu sesuaikan `DB_USERNAME`, `DB_PASSWORD`, dan `APP_URL`:

```bash
cp .env.example .env
```

- Untuk emulator Android: `APP_URL=http://10.0.2.2:8000`
- Untuk HP asli lewat kabel USB (`adb reverse`): `APP_URL=http://127.0.0.1:8000`
- Untuk HP asli di Wi-Fi yang sama: `APP_URL=http://<IP-laptop>:8000` (cek IP dengan `ipconfig`)

`APP_URL` dipakai untuk alamat foto menu, jadi harus sama dengan alamat server di `api.base.url` aplikasi Android (tanpa `/api/`). Langkah lengkapnya ada di [README utama](../README.md#cara-menjalankan-aplikasi).

4. Generate kunci aplikasi, jalankan migrasi + seeder, dan buat symbolic link storage untuk foto menu:

```bash
php artisan key:generate
php artisan migrate --seed
php artisan storage:link
```

5. Jalankan server agar bisa diakses dari emulator maupun HP satu jaringan Wi-Fi:

```bash
php artisan serve --host=0.0.0.0 --port=8000
```

> Jika HP tidak bisa mengakses server di laptop, izinkan port `8000` pada Windows Defender Firewall.

## Akun awal (seeder)

| Peran | Email | Password |
| --- | --- | --- |
| Pemilik (`owner`) | `pemilik@seporsi.test` | `password` |
| Karyawan (`employee`) | `karyawan@seporsi.test` | `password` |

## Menjalankan tes otomatis

Tes menggunakan SQLite in-memory (`phpunit.xml`), sehingga tidak mengubah data di database MySQL `seporsi`:

```bash
php artisan test
```

## Dokumentasi Postman

Impor berkas [docs/postman/seporsi.postman_collection.json](../docs/postman/seporsi.postman_collection.json) ke Postman. Jalankan **2a. Login pemilik (200)** terlebih dahulu agar variabel `{{token}}` terisi otomatis.
