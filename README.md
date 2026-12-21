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

## Cara menjalankan aplikasi

Aplikasi Android tidak menyimpan data sendiri. Semua data diambil dari server Laravel di laptop, dan server itu memakai database MySQL. Jadi urutannya selalu: **MySQL nyala → server Laravel nyala → aplikasi Android dibuka.** Kalau salah satu belum jalan, aplikasi menampilkan "Server tidak dapat dihubungi".

Perintah di bawah ditulis untuk PowerShell di Windows.

### 1. Yang perlu dipasang (sekali saja)

- **XAMPP** (berisi PHP 8.2+ dan MySQL/MariaDB). Tambahkan `C:\xampp\php` ke PATH Windows supaya perintah `php` dikenali.
- **Composer** 2.x
- **Android Studio** versi terbaru. Bawaannya sudah berisi Android SDK, emulator, dan `adb`.

### 2. Menyiapkan backend (sekali saja)

1. Buka XAMPP Control Panel, lalu klik **Start** pada **MySQL**. Apache tidak perlu dinyalakan.
2. Jalankan perintah berikut dari folder utama repo:

```powershell
cd backend
copy .env.example .env
composer install
php artisan key:generate
php artisan migrate --seed
php artisan storage:link
```

Kalau `migrate` bertanya apakah database `seporsi` mau dibuat, jawab `yes`. Perintah ini membuat 7 tabel beserta data awal.

Akun awal untuk login:

| Peran | Email | Password |
| --- | --- | --- |
| Pemilik | `pemilik@seporsi.test` | `password` |
| Karyawan | `karyawan@seporsi.test` | `password` |

### 3. Menyalakan server (setiap kali mau memakai aplikasi)

1. Pastikan **MySQL** di XAMPP sudah **Start**.
2. Dari folder `backend`, jalankan perintah berikut dan biarkan jendela terminalnya terbuka:

```powershell
php artisan serve --host=0.0.0.0 --port=8000
```

Server berhenti kalau jendela ditutup atau ditekan `Ctrl+C`.

### 4. Menjalankan aplikasi Android

Di Android Studio pilih **File → Open**, lalu pilih folder **`android/`**, bukan folder utama `Seporsi`. Kalau yang dibuka folder utama, tombol Run abu-abu dan yang muncul hanya "Add Configuration". Tunggu sampai Gradle Sync selesai.

Alamat server untuk aplikasi diatur di `android/local.properties` lewat baris `api.base.url`. File ini dibuat otomatis oleh Android Studio dan tidak ikut ter-commit. Isinya berbeda tergantung cara menjalankan, jadi pilih salah satu cara di bawah.

> Setiap kali `api.base.url` diubah, ubah juga `APP_URL` di `backend/.env` ke alamat yang sama tanpa `/api/` (supaya foto menu tampil), nyalakan ulang server, lalu klik **Run** lagi di Android Studio.

#### Cara A — Emulator (HP virtual di laptop)

1. Isi `android/local.properties`:

   ```properties
   api.base.url=http://10.0.2.2:8000/api/
   ```

   Lalu di `backend/.env`: `APP_URL=http://10.0.2.2:8000`. Alamat `10.0.2.2` adalah cara emulator memanggil laptop.
2. Buat emulator lewat **Device Manager** (ikon HP di sisi kanan Android Studio) → **+** → pilih perangkat, misalnya Pixel, dengan system image API 35.
3. Pilih emulator itu di daftar perangkat di atas, lalu klik **Run ▶**.

#### Cara B — HP Android asli lewat kabel USB (disarankan untuk HP asli)

Cara ini tidak bergantung pada Wi-Fi maupun firewall, karena HP memanggil server lewat kabel.

1. Di HP, nyalakan **Opsi pengembang**: buka **Setelan → Tentang ponsel**, lalu ketuk **Nomor versi** (Build number) 7 kali. Lokasinya bisa sedikit berbeda di tiap merek HP.
2. Di **Setelan → Opsi pengembang**, nyalakan **USB debugging**.
3. Colok HP ke laptop. Kalau di HP muncul pertanyaan "Izinkan USB debugging?", pilih **Izinkan**.
4. Isi `android/local.properties`:

   ```properties
   api.base.url=http://127.0.0.1:8000/api/
   ```

   Lalu di `backend/.env`: `APP_URL=http://127.0.0.1:8000`.
5. Sambungkan port 8000 di HP ke laptop:

   ```powershell
   & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8000 tcp:8000
   ```

   **Ulangi perintah ini setiap kali kabel dicabut atau HP di-restart.**
6. Pilih HP-mu di daftar perangkat di atas Android Studio, lalu klik **Run ▶**.

#### Cara C — HP Android asli lewat Wi-Fi (tanpa kabel)

1. Sambungkan HP dan laptop ke **Wi-Fi yang sama**. Hotspot dari HP itu sendiri tidak bisa dipakai.
2. Cek IP laptop dengan `ipconfig` (baris **IPv4 Address** di bagian Wi-Fi), misalnya `192.168.1.22`.
3. Isi `android/local.properties` dengan `api.base.url=http://192.168.1.22:8000/api/`, lalu di `backend/.env`: `APP_URL=http://192.168.1.22:8000`. Pakai IP laptopmu sendiri.
4. Pasang aplikasi lewat kabel USB sekali (langkah 1–3 dan 6 di Cara B). Setelah itu HP boleh dilepas.
5. Kalau Windows menanyakan izin firewall untuk PHP, pilih **Allow**. IP laptop bisa berubah kalau pindah Wi-Fi, dan kalau berubah, ulangi langkah 2–3.

### Kalau ada masalah

| Gejala | Penyebab dan cara memperbaiki |
| --- | --- |
| Tombol Run abu-abu, hanya ada "Add Configuration" | Yang dibuka folder utama. Buka folder `android/`. |
| "Server tidak dapat dihubungi" | Cek berurutan: MySQL di XAMPP sudah Start, `php artisan serve` masih jalan, `api.base.url` cocok dengan cara yang dipakai (A/B/C), dan untuk Cara B perintah `adb reverse` sudah dijalankan lagi. |
| Server error soal database atau tabel tidak ada | MySQL belum Start, atau `php artisan migrate --seed` belum dijalankan. |
| Login gagal "Email atau password salah" | Pakai akun awal di tabel atas. Kalau datanya berantakan, `php artisan migrate:fresh --seed` mengembalikan data awal (semua data lain terhapus). |
| Foto menu tidak muncul | `APP_URL` di `backend/.env` belum sama dengan alamat di `api.base.url`, atau `php artisan storage:link` belum dijalankan. |
| HP tidak muncul di daftar perangkat | USB debugging belum menyala, izin di HP belum diterima, atau kabelnya hanya untuk mengisi daya. |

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
