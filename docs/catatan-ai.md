# Catatan Pengembangan untuk Kelompok (Seporsi)

Dokumen ini mencatat setiap task yang dikerjakan agar seluruh anggota kelompok memahami cara kerja kode dan siap menjawab pertanyaan saat presentasi tugas besar.

---

## Backend Task 1: Proyek Laravel, Sanctum, dan amplop respons

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-1-setup`
- **File dibuat/diubah:**
  - `backend/` (kerangka proyek Laravel 12 + Sanctum via `install:api`)
  - `backend/app/Support/ApiResponse.php`
  - `backend/bootstrap/app.php`
  - `backend/config/app.php`
  - `backend/.env.example`
  - `backend/routes/api.php` (route sementara `GET /api/dashboard` untuk tes 401)
  - `backend/tests/Feature/ApiEnvelopeTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. Proyek Laravel 12 dipasang di folder `backend/` dan Laravel Sanctum dipasang lewat `php artisan install:api` agar API bisa memakai autentikasi token Bearer serta file rute `routes/api.php`.
2. Zona waktu aplikasi diatur ke `Asia/Jakarta` di `config/app.php` dan `.env.example`, sedangkan koneksi database default diarahkan ke MySQL (`seporsi`) dan `APP_URL=http://10.0.2.2:8000`.
3. Kelas bantu `App\Support\ApiResponse` menyediakan dua fungsi statis: `success()` untuk respons berhasil `{status, message, data}` dan `error()` untuk respons gagal `{status, message}` (menambah `errors` hanya jika validasi gagal).
4. Di `bootstrap/app.php`, semua error pada rute `api/*` (401, 403, 404, 422, dan 500 saat `APP_DEBUG=false`) dicegat agar selalu keluar sebagai JSON seragam dalam Bahasa Indonesia sesuai kontrak API, bukan halaman HTML error bawaan Laravel.
5. `ApiEnvelopeTest` menguji dua kasus awal: akses rute terproteksi tanpa token menghasilkan 401 dan rute yang tidak dikenal menghasilkan 404 dengan format amplop yang tepat.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa perlu kelas `ApiResponse` padahal Laravel sudah punya `response()->json()`?**
   Agar semua endpoint punya bentuk JSON yang selalu sama (`status`, `message`, `data`/`errors`). Di sisi Android, Retrofit cukup membuat satu kelas pembungkus `ApiEnvelope<T>` untuk membaca semua respons tanpa menulis parsing berbeda-beda tiap layar.
2. **Kenapa error seperti 401, 404, dan 422 ditangani terpusat di `bootstrap/app.php`?**
   Karena error seperti token tidak valid atau URL tidak ditemukan terjadi sebelum masuk ke controller. Dengan menanganinya di `withExceptions()`, aplikasi Android dijamin tidak pernah menerima HTML error yang bikin crash saat parsing JSON.
3. **Kenapa tes berjalan pakai SQLite in-memory sementara aplikasi pakai MySQL?**
   Konfigurasi di `phpunit.xml` mengarahkan tes ke SQLite `:memory:` agar tes berjalan cepat dan bersih di memori tanpa mengotori data asli di database MySQL `seporsi`, sekaligus tetap bisa berjalan otomatis di GitHub Actions CI.

### Baris untuk Lampiran Laporan
- Backend Task 1 (`backend/task-1-setup`): Penyiapan proyek Laravel + Sanctum, kelas helper `ApiResponse`, penanganan exception JSON terpusat di `bootstrap/app.php`, dan tes `ApiEnvelopeTest` dibantu AI lalu diverifikasi dengan `php artisan test`.
