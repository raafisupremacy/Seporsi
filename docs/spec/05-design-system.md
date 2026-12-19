# 05 — Desain sistem Seporsi (untuk Jetpack Compose)

Versi lengkap dengan pratinjau komponen ada di artifact desain sistem "Seporsi". Dokumen ini adalah nilai yang dipakai di kode. Jangan memakai warna atau ukuran di luar daftar ini.

## Warna (`core/ui/theme/Color.kt`)

| Nama Kotlin | Hex | Dipakai untuk |
| --- | --- | --- |
| `Sambal600` | `#C2410C` | Tombol utama, tab aktif, sakelar aktif, batang grafik. Maks 1 tombol utama per layar |
| `Sambal700` | `#9A3412` | Tombol utama saat ditekan, tautan, teks aksen |
| `Sambal100` | `#FFEDD5` | Latar terpilih (pil tab aktif, chip filter terpilih, menu terpilih) |
| `OnSambal` | `#FFFFFF` | Teks di atas Sambal600/700 dan Merah700 |
| `Kunyit500` | `#F59E0B` | Hanya ikon bintang Terlaris dan titik notifikasi |
| `Kunyit900` | `#78350F` | Teks di atas Kunyit100 |
| `Kunyit100` | `#FEF3C7` | Latar chip Menunggu |
| `Krem50` | `#FFF8F1` | Latar semua layar |
| `Surface` | `#FFFFFF` | Kartu, input, bottom sheet, bottom navigation |
| `Garis` | `#EADFD3` | Garis tepi kartu dan input 1dp, pemisah |
| `GarisTegas` | `#8F7F73` | Garis tombol sekunder, stepper |
| `Ink` | `#2B1D14` | Teks utama |
| `InkMuted` | `#6B5A4E` | Teks pendukung, ikon tidak aktif |
| `Biru100` / `Biru800` | `#DBEAFE` / `#1E40AF` | Chip Diproses |
| `Hijau100` / `Hijau800` | `#DCFCE7` / `#166534` | Chip Siap diambil, kotak kembalian, snackbar berhasil |
| `Abu100` / `Abu700` | `#EFE9E3` / `#4A3F38` | Chip Selesai, menu habis, skeleton |
| `Merah100` / `Merah700` | `#FEE2E2` / `#B91C1C` | Chip Dibatalkan, error, tombol hapus |

Warna status pesanan (latar / teks):

| Status | Label | Latar | Teks |
| --- | --- | --- | --- |
| `pending` | Menunggu | Kunyit100 | Kunyit900 |
| `processing` | Diproses | Biru100 | Biru800 |
| `ready` | Siap diambil | Hijau100 | Hijau800 |
| `completed` | Selesai | Abu100 | Abu700 |
| `cancelled` | Dibatalkan | Merah100 | Merah700 |

Tema hanya terang (light). Jangan pakai dynamic color Material You.

## Huruf (`core/ui/theme/Type.kt`)

Keluarga: **Plus Jakarta Sans** (Google Fonts, simpan .ttf weight 400/500/600/700/800 di `res/font/`). Cadangan Roboto.

| Gaya | Ukuran / tinggi baris | Tebal | Dipakai |
| --- | --- | --- | --- |
| `display` | 32sp / 40sp | 700 | Angka utama (total penjualan) |
| `title` | 22sp / 28sp | 700 | Judul layar |
| `heading` | 18sp / 24sp | 600 | Judul kartu, nomor pesanan |
| `bodyStrong` | 16sp / 24sp | 600 | Nama menu, harga, total, teks tombol |
| `body` | 16sp / 24sp | 400 | Teks biasa, isian |
| `label` | 14sp / 20sp | 600 | Label input, label tab, chip |
| `caption` | 13sp / 18sp | 500 | Waktu, keterangan |

## Ukuran (`core/ui/theme/Dimens.kt`)

| Nama | Nilai |
| --- | --- |
| `space1` / `space2` / `space3` / `space4` / `space5` / `space6` / `space8` | 4 / 8 / 12 / 16 / 20 / 24 / 32 dp |
| `radiusSm` / `radiusMd` / `radiusLg` | 8 / 12 / 16 dp; chip memakai `RoundedCornerShape(50)` |
| `touchMin` | 48dp |
| `buttonHeight` / `inputHeight` | 52dp |
| `bottomNavHeight` | 72dp |
| `menuPhoto` | 64dp |

Padding kiri-kanan layar 16dp, jarak antar kartu 12dp, jarak antar bagian 24dp. Kartu memakai garis 1dp `Garis`, **tanpa bayangan** (`elevation = 0`). Bayangan hanya untuk bottom sheet dan bar total yang menempel di bawah.

## Ikon

Material Symbols Rounded / `Icons.Rounded.*` (material-icons-extended): `Home`, `ReceiptLong`, `RestaurantMenu`, `MoreHoriz`, `Add`, `Remove`, `Search`, `PhotoCamera`, `Payments`, `QrCode`, `AccountBalance`, `BarChart`, `Group`, `Category`, `Logout`, `Delete`, `Edit`, `Star`, `CloudOff`, `SearchOff`, `Refresh`, `Visibility`, `VisibilityOff`, `CheckCircle`.

## Teks dan format

- Bahasa Indonesia; istilah tetap: **Masuk**, **Keluar**, **Pesanan**, **Menu**, **Laporan**, **Pelanggan**.
- Tombol memakai kata kerja hasil: "Simpan pesanan", "Catat pembayaran", "Tandai siap diambil".
- Uang: `Rp15.000` (titik ribuan, tanpa spasi, tanpa desimal). Waktu `12.40`. Tanggal `Sab, 19 Des 2026`. Nomor pesanan `#128`. Jumlah `2×`.
- Dilarang: gradasi, emoji, ungu/biru sebagai warna merek, ilustrasi/maskot, kartu bergaris warna di kiri, kartu statistik dengan panah naik-turun, teks bahasa Inggris di UI.
