# 06 — TRD (Technical Requirements Document) Seporsi

TRD ini merangkum keputusan teknis lintas bagian: lingkungan, konfigurasi, keamanan, penanganan error, pengujian, keterlacakan kebutuhan, dan berkas yang dikumpulkan. Detail per bagian ada di `02-api-contract.md`, `03-database.md`, `04-android.md`, dan `05-design-system.md`.

## 1. Konteks sistem

```
[HP Android / emulator]  --HTTP + JSON, Bearer token-->  [Laravel REST API di laptop :8000]  -->  [MySQL: seporsi]
        Seporsi app                                              │
   (MVVM, Retrofit, DataStore)                                   └──>  storage/app/public/products (foto menu)
```

Semua komponen berjalan di jaringan lokal. Tidak ada server daring, tidak ada layanan pihak ketiga.

## 2. Lingkungan pengembangan

| Komponen | Versi minimum | Catatan |
| --- | --- | --- |
| OS pengembang | Windows 10/11 | Perintah di README memakai terminal Git Bash atau PowerShell |
| PHP | 8.2 | Ekstensi: pdo_mysql, mbstring, openssl, fileinfo, gd |
| Composer | 2.x | |
| Laravel | 11 | Boleh versi lebih baru selama `install:api` dan Sanctum tersedia |
| MySQL / MariaDB | 8.0 / 10.4 | Lewat XAMPP atau Laragon, database `seporsi` collation `utf8mb4_unicode_ci` |
| Android Studio | Versi stabil terbaru | JDK 17 bawaan Android Studio |
| Android | minSdk 26, targetSdk 35 | Uji di emulator API 34+ dan minimal 1 HP asli |
| Git | 2.x | Satu repositori, branch per task |
| Postman | Versi desktop terbaru | Impor `docs/postman/seporsi.postman_collection.json` |

Semua anggota memakai versi mayor yang sama. Versi akhir dicatat di laporan Bab 4.1.

## 3. Konfigurasi

**`backend/.env`** (salin dari `.env.example`, jangan di-commit)

| Kunci | Nilai |
| --- | --- |
| `APP_URL` | `http://<IP-laptop>:8000` (dipakai untuk membentuk `image_url`, harus bisa diakses HP) |
| `APP_TIMEZONE` | `Asia/Jakarta` |
| `DB_CONNECTION` / `DB_DATABASE` | `mysql` / `seporsi` |
| `DB_USERNAME` / `DB_PASSWORD` | sesuai XAMPP/Laragon (default `root` / kosong) |
| `FILESYSTEM_DISK` | `public` |

**`android/local.properties`** (jangan di-commit)

| Kunci | Nilai |
| --- | --- |
| `api.base.url` | `http://10.0.2.2:8000/api/` (emulator) atau `http://<IP-laptop>:8000/api/` (HP) |

Cara mencari IP laptop di Windows: `ipconfig` → "IPv4 Address" pada adaptor Wi-Fi. Jika HP tidak bisa terhubung, izinkan port 8000 di Windows Defender Firewall.

## 4. Keamanan

| Aspek | Ketentuan |
| --- | --- |
| Autentikasi | Laravel Sanctum personal access token; satu token per login; logout menghapus token itu |
| Password | Hash bcrypt (cast `hashed`); minimal 8 karakter; tidak pernah dikirim di respons |
| Otorisasi | Middleware `role:owner` untuk endpoint pemilik; Android juga menyembunyikan menu pemilik, tetapi server tetap menjadi penjaga utama |
| Validasi | Form Request di server untuk setiap input; validasi yang sama di Android sebelum mengirim |
| Unggahan | Hanya jpg/jpeg/png/webp ≤ 2 MB; nama file acak dari Laravel; disimpan di disk `public` |
| Rahasia | `.env`, `local.properties`, keystore tidak masuk Git (`.gitignore`) |
| Jaringan | HTTP polos diizinkan hanya karena server lokal (`network_security_config`); ini dicatat sebagai batasan di laporan |

## 5. Penanganan error

| Lapisan | Perilaku |
| --- | --- |
| Server | Semua error di `api/*` dibungkus amplop `{status:"error", message, errors?}` dengan kode dan pesan dari kontrak |
| Android jaringan | `safeApiCall` mengubah 2xx → `Success`, 4xx/5xx → `Failure(code, message, fieldErrors)`, putus koneksi → `Failure(0, "Server tidak dapat dihubungi")` |
| Android UI | `fieldErrors` ditampilkan di bawah input terkait; pesan lain di snackbar atau `ErrorState`; kode 401 → hapus sesi → layar Masuk |
| Aksi ganda | Tombol simpan/bayar diabaikan selama `isSubmitting = true` |

## 6. Kinerja dan batasan data

- Tanpa paginasi: daftar pesanan dibatasi per tanggal, daftar menu diperkirakan < 100 item.
- Indeks database: `orders.order_date`, `orders.status`, semua foreign key.
- Foto dikompres di HP (JPEG, sisi terpanjang 1280 px, ≤ 1 MB) sebelum diunggah.
- Target respons daftar < 2 detik di jaringan lokal.

## 7. Strategi pengujian

| Jenis | Alat | Cakupan | Kapan |
| --- | --- | --- | --- |
| Tes fitur backend | PHPUnit, SQLite in-memory | Setiap endpoint, aturan status, hak akses, laporan | Setiap task backend |
| Tes unit Android | JUnit4, coroutines-test, MockWebServer | Util format, validasi, `safeApiCall`, ViewModel dengan repository palsu | Setiap task Android |
| Uji API manual | Postman | 31 request di koleksi | Backend Task 9 |
| Uji black-box | Manual di HP asli | Skenario T01–T18 (laporan Bab 5) | Android Task 12 |
| Uji pengguna | Ibu Siti | Mencatat 3 pesanan, membayar, membuka laporan | Setelah APK jadi |

CI (`.github/workflows/ci.yml`) menjalankan tes backend dan Android otomatis di setiap Pull Request begitu folder `backend/` dan `android/` sudah berisi proyek.

## 8. Keterlacakan kebutuhan

| Kebutuhan | Endpoint | Layar | Tes black-box |
| --- | --- | --- | --- |
| F01 Registrasi | 1 | S02 | T03, T04 |
| F02 Login | 2 | S01 | T01, T02 |
| F03 Logout | 3 | S16 | T16 |
| F04 Sesi tersimpan | — | semua | T16 |
| F05 Daftar menu | 9 | S11 | T08 |
| F06 Cari menu | 9 | S11 | T08 |
| F07 Kelola menu | 11, 12, 14 | S12, S13 | T06, T07 |
| F08 Unggah foto | 11, 12 | S12, S13 | T06 |
| F09 Tersedia/habis | 13 | S11 | T09 |
| F10 Kelola kategori | 5–8 | S14 | T10 |
| F11 Buat pesanan | 17 | S06 | T11 |
| F12 Daftar & cari pesanan | 15 | S05, S19 | T11 |
| F13 Ubah status | 16, 19 | S07 | T12 |
| F14 Ubah isi pesanan | 18 | S06 | T11 |
| F15 Batal & hapus pesanan | 19, 20 | S10, S07 | T12 |
| F16 Catat pembayaran | 21 | S08, S09 | T13 |
| F17 Kembalian | 21 | S08 | T13 |
| F18 Dashboard | 4 | S03, S04 | T05 |
| F19 Laporan | 22 | S15 | T14 |
| F20 Grafik | 22 | S15 | T14 |
| F21 Kelola pengguna | 23–25 | S17 | T05 |
| F22 Loading & error | semua | S18, S20 | T15, T17, T18 |

## 9. Berkas yang dikumpulkan (Minggu ke-16)

ZIP `TUBES_[NamaKelompok]_[KELAS].zip`:

```
TUBES_<Kelompok>_<Kelas>/
├── Laporan.pdf
├── Presentasi.pdf            (maks 15 slide)
└── Program/
    ├── android/              (source code, tanpa build/)
    ├── backend/              (source code, tanpa vendor/ dan .env)
    ├── seporsi.sql
    ├── Seporsi.apk
    └── seporsi.postman_collection.json
```

## 10. Risiko teknis

| Risiko | Pencegahan |
| --- | --- |
| HP tidak terhubung ke server laptop | `--host=0.0.0.0`, satu Wi-Fi, izinkan port 8000 di firewall, cek `APP_URL` |
| Foto tidak tampil di HP | `php artisan storage:link` dan `APP_URL` memakai IP laptop, bukan `localhost` |
| Versi tool berbeda antar anggota | Samakan versi di Bagian 2, CI sebagai penengah |
| Kontrak API berubah sepihak | Perubahan kontrak hanya lewat PR ke `02-api-contract.md` |
| Kode dari AI tidak dipahami | Aturan `AGENTS.md`: ringkasan wajib; PR dibaca anggota lain |
