# Cara kerja tim

## Branch

- `main` selalu bisa dijalankan. Jangan push langsung ke `main`.
- Satu task satu branch: `backend/task-3-auth`, `android/task-6-form-pesanan`, `docs/laporan-bab-4`.
- Gabung ke `main` lewat Pull Request. Minimal satu anggota lain membaca dan menyetujui.

```bash
git checkout main
git pull
git checkout -b backend/task-3-auth
# kerjakan, commit
git push -u origin backend/task-3-auth
# buka Pull Request di GitHub
```

## Pesan commit

Format: `<jenis>(<bagian>): <apa yang dilakukan>` dalam Bahasa Indonesia, huruf kecil.

| Jenis | Dipakai untuk |
| --- | --- |
| `feat` | Fitur baru |
| `fix` | Perbaikan bug |
| `test` | Menambah atau memperbaiki tes |
| `docs` | Dokumentasi, laporan |
| `refactor` | Merapikan kode tanpa mengubah perilaku |
| `chore` | Konfigurasi, dependensi |

Contoh: `feat(orders): pembayaran tunai dengan kembalian`, `fix(android): crash saat server mati`.

Setiap anggota harus punya commit atas namanya sendiri. Riwayat commit dipakai sebagai bukti pembagian tugas di laporan.

## Pull Request

Isi deskripsi PR:

1. Task yang dikerjakan (tautan ke rencana).
2. Ringkasan perubahan 3–5 poin.
3. Bukti tes lulus (tangkapan layar atau keluaran terminal).
4. Untuk layar Android: tangkapan layar di samping mockup yang sesuai.
5. Bagian yang dibantu AI dan sudah dipahami.

## Yang tidak boleh di-commit

`.env`, `local.properties`, `vendor/`, `node_modules/`, `build/`, `.gradle/`, file APK, foto unggahan di `backend/storage/app/public/`. Semuanya sudah ada di `.gitignore`.

## Kalau kontrak API perlu berubah

Ubah `docs/spec/02-api-contract.md` dulu dalam PR tersendiri, minta persetujuan anggota backend dan Android, baru ubah kodenya.
