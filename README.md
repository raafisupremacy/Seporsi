# Seporsi

Aplikasi Android untuk mencatat pesanan, pembayaran, dan menu **Warung Makan Berkah**, lengkap dengan laporan penjualan untuk pemilik. Tugas besar mata kuliah Pengembangan Aplikasi Bergerak.

| Bagian | Teknologi | Folder |
| --- | --- | --- |
| Aplikasi Android | Kotlin, Jetpack Compose, MVVM, Retrofit | `android/` |
| REST API | Laravel + Sanctum | `backend/` |
| Database | MySQL (7 tabel berelasi) | `database/seporsi.sql` |
| Dokumentasi API | Postman Collection | `docs/postman/` |

## Mulai dari sini

1. Baca `docs/spec/01-prd.md` untuk tahu aplikasinya apa.
2. Ambil task di rencana kerja sesuai peranmu:
   - Backend: `docs/superpowers/plans/2026-12-19-backend-api.md`
   - Android: `docs/superpowers/plans/2026-12-19-android-app.md`
3. Ikuti alur Git di `CONTRIBUTING.md`.
4. Kalau memakai AI coding (Claude Code, Codex, Cursor, Gemini, Copilot), AI otomatis membaca `AGENTS.md`. Cara menyuruhnya ada di bagian "Memakai AI" di bawah.

## Dokumen

| File | Isi |
| --- | --- |
| `docs/spec/01-prd.md` | Fitur, peran, alur status pesanan, daftar 20 layar |
| `docs/spec/02-api-contract.md` | 25 endpoint: request, respons, kode status, pesan |
| `docs/spec/03-database.md` | Tabel, relasi, data awal |
| `docs/spec/04-android.md` | Arsitektur, struktur paket, navigasi |
| `docs/spec/05-design-system.md` | Warna, huruf, ukuran, aturan teks |
| `docs/spec/06-trd.md` | TRD: lingkungan, konfigurasi, keamanan, error, pengujian, keterlacakan, berkas pengumpulan |
| `.github/` | Template Pull Request dan Issue, CI tes otomatis |
| `docs/mockups/` | Mockup final S01–S20 |
| `docs/erd.png` | ERD |

## Menjalankan secara lokal

**Backend** (butuh PHP 8.2+, Composer, MySQL dari XAMPP/Laragon):

```bash
cd backend
cp .env.example .env          # isi DB_DATABASE=seporsi dan APP_URL=http://<IP-laptop>:8000
composer install
php artisan key:generate
php artisan migrate --seed
php artisan storage:link
php artisan serve --host=0.0.0.0 --port=8000
```

Akun awal: `pemilik@seporsi.test` / `password` (pemilik) dan `karyawan@seporsi.test` / `password` (karyawan).

**Android** (Android Studio terbaru):

1. Buka folder `android/`.
2. Tambahkan ke `android/local.properties`: `api.base.url=http://10.0.2.2:8000/api/` (emulator) atau `http://<IP-laptop>:8000/api/` (HP di Wi-Fi yang sama).
3. Run.

## Memakai AI

Contoh perintah untuk AI coding agent:

```
Kerjakan Task 3 di docs/superpowers/plans/2026-12-19-backend-api.md.
Baca dulu AGENTS.md dan docs/spec/02-api-contract.md.
Ikuti langkahnya berurutan: tulis tes dulu, pastikan gagal, implementasi, pastikan lulus, lalu commit.
Setelah selesai, jelaskan dalam 5 poin apa yang kamu buat supaya saya paham saat presentasi.
```

Aturan tugas besar: penggunaan AI wajib dicantumkan di laporan, dan setiap anggota harus bisa menjelaskan kode yang dikumpulkan. Jangan menggabungkan kode yang belum kamu pahami.

## Tim

| Nama | Peran | Task |
| --- | --- | --- |
| [isi] | Backend | Backend Task 1–9 |
| [isi] | Android A | Android Task 1–4, 8–9, 11 |
| [isi] | Android B | Android Task 5–7, 10, 12 |
| [isi] | Desain dan QA | Laporan, pengujian, presentasi |
