# Hasil uji black-box T01–T18

- **Tanggal:** 21 Desember 2026
- **Perangkat:** HP vivo 1920 (Android 12), tersambung ke laptop lewat kabel USB (`adb reverse tcp:8000 tcp:8000`)
- **Server:** Laravel (`php artisan serve --host=0.0.0.0 --port=8000`) + MySQL XAMPP, database hasil `php artisan migrate --seed`
- **Akun:** `pemilik@seporsi.test` dan `karyawan@seporsi.test`, plus akun baru dari uji registrasi
- **Daftar skenario:** [android/README.md](../../android/README.md#daftar-uji-black-box-t01t18)

Semua 18 skenario **lulus** setelah tiga bug yang ditemukan selama uji diperbaiki (lihat bagian bawah).

| No | Skenario | Hasil yang terlihat | Status | Tangkapan layar |
| --- | --- | --- | --- | --- |
| T01 | Login sukses pemilik dan karyawan | Masuk ke Beranda sesuai peran | Lulus | `T01a`, `T01b` |
| T02 | Login gagal | Muncul "Email atau password salah" | Lulus | `T02` |
| T03 | Registrasi sukses | Kembali ke Masuk dengan pesan "Akun berhasil dibuat, silakan masuk"; akun baru berperan karyawan | Lulus | `T03`, `T01a` |
| T04 | Validasi registrasi | "Konfirmasi password tidak sama" dan "Email sudah digunakan" | Lulus | `T04a`, `T04b` |
| T05 | Dashboard per peran dan kelola pengguna | Pemilik melihat penjualan (Rp) dan menu Laporan, Kelola pengguna, Kategori; karyawan hanya jumlah pesanan, tanpa menu pemilik, tanpa tombol Tambah menu/Kategori. Ubah peran ke Pemilik dan hapus akun berhasil | Lulus | `T05a`–`T05j` |
| T06 | Tambah menu dengan foto | Validasi form tampil; foto 5,2 MB terunggah sebagai 199 KB dan tampil tegak di daftar | Lulus | `T06a`–`T06d` |
| T07 | Ubah menu dan tolak hapus menu yang pernah dipesan | Harga dan keterangan tersimpan; hapus ditolak "Menu sudah pernah dipesan, tandai habis saja" | Lulus | `T07a`–`T07e` |
| T08 | Daftar, cari, dan filter menu | Pencarian "nasi" dan filter kategori Minuman menampilkan menu yang sesuai | Lulus | `T08a`–`T08c` |
| T09 | Ubah tersedia/habis | Status berubah di daftar dan di database; menu habis tidak bisa dipilih di form pesanan | Lulus | `T09a`, `T09b`, `T11a` |
| T10 | Kelola kategori | Tambah, ubah, dan hapus kategori kosong berhasil; hapus kategori berisi menu ditolak "Kategori masih dipakai menu, pindahkan atau hapus menunya dulu" | Lulus | `T10a`–`T10f` |
| T11 | Buat, ubah, daftar, dan cari pesanan | Pesanan dibuat dan diubah (total ikut berubah); cari nama "rina" dan nomor "4"; filter status | Lulus | `T11a`–`T11j` |
| T12 | Ubah status, batal, hapus pesanan | Menunggu → Diproses → Siap diambil; batal dengan konfirmasi; hapus oleh pemilik; karyawan tidak punya tombol hapus | Lulus | `T12a`–`T12g` |
| T13 | Pembayaran Tunai, QRIS, Transfer | Tunai Rp100.000 untuk total Rp59.000 → kembalian Rp41.000; nominal kurang ditolak; QRIS dan Transfer tercatat otomatis; pesanan menjadi Selesai | Lulus | `T13a`–`T13g` |
| T14 | Laporan harian, mingguan, bulanan | Total Rp82.000 dari 3 pesanan selesai (cocok dengan Rp59.000 + Rp13.000 + Rp10.000); grafik, 5 menu terlaris, dan per metode bayar sesuai | Lulus | `T14a`–`T14d` |
| T15 | Kondisi memuat | Skeleton tampil selama server belum menjawab | Lulus | `T15` |
| T16 | Sesi tersimpan, logout, token dicabut | Tetap login setelah aplikasi ditutup paksa; Keluar dengan konfirmasi; token dihapus di server → otomatis kembali ke Masuk | Lulus | `T16a`–`T16d` |
| T17 | Pencarian/daftar kosong | "Tidak ada menu untuk "pizza"" dan "Belum ada menu" pada kategori kosong | Lulus | `T17-*` |
| T18 | Gagal terhubung + Coba lagi | "Server tidak dapat dihubungi"; setelah server tersambung, "Coba lagi" memuat data | Lulus | `T18a`, `T18b` |

## Cara beberapa kondisi dibuat

- **T15 (memuat):** port 8000 di HP sementara diarahkan ke server tiruan yang menerima koneksi tetapi tidak pernah menjawab.
- **T18 (server mati):** server tiruan itu dimatikan sehingga koneksi ditolak, lalu `adb reverse` dikembalikan ke server Laravel sebelum menekan "Coba lagi".
- **T16 (token dicabut):** baris token pemilik dihapus dari tabel `personal_access_tokens`, lalu aplikasi berpindah tab.

## Bug yang ditemukan dan diperbaiki selama uji

1. **Setelah registrasi berhasil, halaman Masuk masih menampilkan error login lama** ("Email atau password salah" dan isian lama). `LoginViewModel` sekarang punya `resetForm()` yang dipanggil saat pesan registrasi berhasil ditampilkan. Tes baru: `reset_form_after_register_clears_old_error`. Bukti setelah perbaikan: `T03`.
2. **Menyimpan pesanan tanpa menu terlihat tidak bereaksi.** Pesan "Pilih minimal satu menu" ada di paling atas daftar, sedangkan tombol Simpan ditekan saat layar sedang di bawah. Daftar sekarang otomatis menggulir ke atas saat ada pesan error. Bukti: `T11g`.
3. **Label "Selesai" di urutan status pesanan lebih tinggi dari label lain**, karena lingkaran tahap yang belum dicapai lebih kecil. Baris lingkaran sekarang tingginya tetap 22dp. `T12f` masih diambil sebelum perbaikan; `T12g` sesudahnya.

## Perbaikan setelah uji: titik ribuan saat mengetik nominal

Saat membandingkan layar dengan mockup, ditemukan bahwa kolom Harga dan Uang diterima tidak konsisten. Harga yang dimuat dari server tampil "4.000", tetapi angka yang diketik tampil "5000" (`T07a`, `T13c`). Sekarang kolom hanya menyimpan angka, dan `ThousandsTransformation` menampilkannya dengan titik ribuan saat mengetik. Bukti: `T07e` (harga 7.500) dan `T13g` (uang diterima 25.000, kembalian Rp21.000).

Perbedaan lain dengan mockup murni kosmetik (misalnya posisi pesan kosong) dan dibiarkan, karena mockup hanya acuan umum.

## Catatan untuk laporan

- Notifikasi aplikasi lain yang kebetulan muncul saat pengambilan gambar ditutup kotak abu-abu di `T05h`, `T06a`, dan `T13c`.

- Gambar menu `Nasi uduk` memakai foto uji (pola warna, bilah merah di atas untuk mengecek orientasi), bukan foto makanan. Untuk laporan, sebaiknya tambah ulang dengan foto makanan asli.
- Menghapus kategori kosong langsung terjadi tanpa dialog konfirmasi, berbeda dengan hapus menu, pesanan, dan akun.
- Filter status pesanan yang tidak punya isi menampilkan "Belum ada pesanan hari ini", padahal ada pesanan lain di status berbeda.
