# 01 — PRD Seporsi

Seporsi adalah aplikasi Android untuk pemilik dan karyawan **Warung Makan Berkah** (pemilik: Ibu Siti, 3 karyawan, 30–50 pelanggan per hari). Aplikasi mencatat pesanan, pembayaran, dan menu, lalu menampilkan laporan penjualan. Aplikasi terhubung ke REST API buatan sendiri (Laravel + MySQL) dan hanya dijalankan lokal (emulator atau HP + server di laptop).

Dokumen ini adalah ringkasan PRD lengkap. Kalau ada yang bertentangan, urutan acuannya: **kontrak API (`02-api-contract.md`) > dokumen ini > mockup**.

## Masalah yang diselesaikan

| No. | Masalah dari wawancara | Fitur yang menjawab |
| --- | --- | --- |
| M1 | Pesanan dicatat manual, tertukar atau terlewat saat ramai | F11–F15 pesanan dengan status |
| M2 | Mencatat sambil melayani membuat pelanggan menunggu lama | F11 form pesanan cepat, F17 kembalian otomatis |
| M3 | Uang diterima tidak cocok dengan catatan | F16 pencatatan pembayaran |
| M4 | Pemilik tidak tahu penjualan saat tidak di warung | F18 dashboard, F19 laporan |
| M5 | Menu habis hanya diketahui dari dapur | F09 status tersedia/habis |

## Peran

| Peran | Nilai di database | Bisa |
| --- | --- | --- |
| Pemilik | `owner` | Semua fitur |
| Karyawan | `employee` | Pesanan, pembayaran, lihat menu, ubah ketersediaan menu, dashboard tanpa total uang |

Akun hasil registrasi selalu `employee`. Akun pemilik dibuat oleh seeder.

## Kebutuhan fungsional

| ID | Kebutuhan | Peran | Prioritas |
| --- | --- | --- | --- |
| F01 | Registrasi akun (nama, email, password, konfirmasi) | Publik | Wajib |
| F02 | Login email + password, server mengembalikan token | Publik | Wajib |
| F03 | Logout menghapus token di server dan HP | Semua | Wajib |
| F04 | Tetap login sampai logout atau token ditolak | Semua | Penting |
| F05 | Daftar menu (foto, nama, harga, status), filter kategori | Semua | Wajib |
| F06 | Cari menu berdasarkan nama | Semua | Wajib |
| F07 | Tambah, ubah, hapus menu dengan validasi | Pemilik | Wajib |
| F08 | Unggah foto menu dari galeri | Pemilik | Wajib |
| F09 | Ubah status menu tersedia/habis | Semua | Penting |
| F10 | Tambah, ubah, hapus kategori | Pemilik | Wajib |
| F11 | Buat pesanan: pilih menu tersedia, jumlah, pelanggan (opsional), catatan, total otomatis | Semua | Wajib |
| F12 | Daftar pesanan dengan filter status dan pencarian nama/nomor | Semua | Wajib |
| F13 | Detail pesanan dan ubah status sesuai alur | Semua | Wajib |
| F14 | Ubah isi pesanan selama status Menunggu | Semua | Penting |
| F15 | Batalkan pesanan (Menunggu/Diproses); hapus pesanan | Semua; hapus: Pemilik | Penting |
| F16 | Catat pembayaran: tunai, transfer, QRIS + nominal | Semua | Wajib |
| F17 | Hitung kembalian otomatis | Semua | Tambahan |
| F18 | Dashboard ringkasan hari ini (total uang hanya pemilik) | Semua | Penting |
| F19 | Laporan harian/mingguan/bulanan: pendapatan, jumlah pesanan, menu terlaris, per metode bayar | Pemilik | Wajib |
| F20 | Grafik batang penjualan dalam periode | Pemilik | Tambahan |
| F21 | Daftar pengguna, ubah peran, hapus akun | Pemilik | Wajib |
| F22 | Loading dan pesan error di setiap pemanggilan API; token ditolak → kembali ke Masuk | Semua | Wajib |

## Alur status pesanan

```
pending (Menunggu) → processing (Diproses) → ready (Siap diambil) → completed (Selesai)
pending | processing → cancelled (Dibatalkan)
```

- `ready → completed` hanya terjadi lewat pencatatan pembayaran (`POST /orders/{id}/transaction`).
- Isi pesanan hanya bisa diubah saat `pending`.
- Laporan dan total penjualan hanya menghitung pesanan `completed`.

## Kebutuhan non-fungsional

| ID | Kebutuhan |
| --- | --- |
| NF01 | Password di-hash bcrypt dan tidak pernah dikirim di respons |
| NF02 | Semua endpoint kecuali register dan login butuh token Bearer (Sanctum); endpoint pemilik menolak karyawan dengan 403 |
| NF03 | Token disimpan di DataStore |
| NF04 | Teks minimal 13sp, teks penting 16sp, tombol 52dp, area sentuh minimal 48dp |
| NF05 | Foto dikompres maksimal 1 MB di HP; server menolak di atas 2 MB |
| NF06 | Semua respons JSON memakai amplop `{status, message, data}` |
| NF07 | Validasi di Android dan diulang di server |
| NF08 | minSdk 26 (Android 8.0) |
| NF09 | Android memakai MVVM; satu repositori Git dengan commit dari semua anggota |
| NF10 | API terdokumentasi di Postman Collection (`docs/postman/`) |

## Layar dan mockup

Mockup final ada di `docs/mockups/`. Nama file = nomor layar.

| No. | Layar | Peran | Mockup |
| --- | --- | --- | --- |
| S01 | Masuk | Publik | `S01-masuk.png` |
| S02 | Daftar akun | Publik | `S02-daftar.png` |
| S03 | Beranda (pemilik) | Pemilik | `S03-beranda-pemilik.png` |
| S04 | Beranda (karyawan) | Karyawan | `S04-beranda-karyawan.png` |
| S05 | Daftar pesanan | Semua | `S05-daftar-pesanan.png` |
| S06 | Pesanan baru / ubah pesanan | Semua | `S06-pesanan-baru.png` |
| S07 | Detail pesanan | Semua | `S07-detail-pesanan.png` |
| S08 | Catat pembayaran (bottom sheet) | Semua | `S08-catat-pembayaran.png` |
| S09 | Detail pesanan selesai + snackbar | Semua | `S09-pesanan-selesai.png` |
| S10 | Dialog konfirmasi batal | Semua | `S10-konfirmasi-batal.png` |
| S11 | Daftar menu | Semua | `S11-daftar-menu.png` |
| S12 | Tambah menu | Pemilik | `S12-tambah-menu.png` |
| S13 | Ubah menu | Pemilik | `S13-ubah-menu.png` |
| S14 | Kategori (bottom sheet) | Pemilik | `S14-kategori.png` |
| S15 | Laporan penjualan | Pemilik | `S15-laporan.png` |
| S16 | Lainnya | Semua | `S16-lainnya.png` |
| S17 | Kelola pengguna | Pemilik | `S17-kelola-pengguna.png` |
| S18 | Kondisi memuat (skeleton) | Semua | `S18-memuat.png` |
| S19 | Kondisi pencarian kosong | Semua | `S19-pencarian-kosong.png` |
| S20 | Kondisi gagal terhubung | Semua | `S20-gagal-terhubung.png` |

## Di luar cakupan

Aplikasi pelanggan, pembayaran online, stok bahan baku, cetak struk, notifikasi WhatsApp, mode offline, rilis Play Store.

## Syarat tugas besar yang wajib terpenuhi

Kotlin; login/registrasi/logout; ≥6 screen; CRUD ≥2 entitas lewat API (menu, kategori, pesanan); pencarian; unggah gambar; validasi input; loading dan error; ≥2 peran; REST API + MySQL; ≥4 tabel berelasi (7); ≥12 endpoint (25); endpoint terproteksi token; password di-hash; JSON seragam; dokumentasi Postman; MVVM; Git.
