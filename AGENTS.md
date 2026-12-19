# Aturan untuk AI coding agent di repo Seporsi

Repo ini adalah tugas besar mahasiswa. Kode yang kamu tulis akan diperiksa dosen dan harus bisa dijelaskan oleh anggota kelompok. Utamakan kode yang sederhana, rapi, dan mudah dibaca dibanding kode yang canggih.

## Sebelum menulis kode

1. Baca task yang diminta di `docs/superpowers/plans/` dan semua dokumen di baris **Spec** pada rencana itu.
2. Kontrak API (`docs/spec/02-api-contract.md`) adalah acuan tertinggi. Jangan menambah, mengganti nama, atau mengubah bentuk endpoint, field, kode status, atau pesan. Kalau kontraknya kurang, berhenti dan tanyakan.
3. Kerjakan satu task saja per sesi, sesuai urutan langkahnya.

## Saat menulis kode

- Tes dulu: tulis tes dari rencana, jalankan dan pastikan gagal, baru implementasi.
- Backend: Laravel standar (controller tipis, Form Request, API Resource, `App\Support\ApiResponse`). Tanpa paket tambahan selain Sanctum, kecuali rencana menyebutnya.
- Android: MVVM sesuai `docs/spec/04-android.md`. Compose + Material 3. Tanpa Hilt, tanpa Room, tanpa library UI pihak ketiga.
- Tampilan: hanya warna, huruf, dan ukuran dari `docs/spec/05-design-system.md`. Cocokkan dengan mockup di `docs/mockups/` yang disebut task.
- Teks UI dan pesan error: Bahasa Indonesia, persis seperti kontrak dan mockup. Nama kelas, fungsi, dan variabel: bahasa Inggris.
- Jangan menulis IP, password, atau token di kode. Base URL lewat `local.properties` / `.env`.
- Jangan mengubah file di luar daftar **Files** pada task tanpa alasan yang ditulis di ringkasan.
- Fitur di luar cakupan (lihat `01-prd.md`) tidak dikerjakan.

## Sebelum selesai

- Backend: `php artisan test` lulus semua. Android: `./gradlew testDebugUnitTest` lulus semua.
- Commit dengan format di `CONTRIBUTING.md`, satu task satu commit atau lebih, di branch task itu.
- Tulis ringkasan untuk anggota kelompok: file apa saja yang dibuat, cara kerjanya dalam 3–5 poin, dan bagian yang paling mungkin ditanyakan dosen.
- Centang langkah yang selesai (`- [x]`) di file rencana.
