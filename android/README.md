# Aplikasi Android Seporsi

Aplikasi Android **Seporsi** untuk Warung Makan Berkah dibangun dengan Kotlin, Jetpack Compose, Material 3, dan arsitektur MVVM.

## Spesifikasi teknis

- **Package:** `com.seporsi.app`
- **minSdk / targetSdk / compileSdk:** 26 / 35 / 35
- **Bahasa & UI:** Kotlin 2.2.10, Jetpack Compose (BOM 2025.05.00), Material 3, font Plus Jakarta Sans
- **Jaringan & Sesi:** Retrofit 2.11.0 + Gson + OkHttp 4.12.0, DataStore Preferences 1.1.4, Coil 2.7.0
- **Build:** Gradle 9.5.0 Kotlin DSL, Android Gradle Plugin 9.3.3

## Konfigurasi `local.properties`

File `android/local.properties` tidak masuk Git (`.gitignore`). Buat atau ubah `android/local.properties` dengan isi:

```properties
sdk.dir=C\:\\Users\\<NamaUser>\\AppData\\Local\\Android\\Sdk
api.base.url=http://10.0.2.2:8000/api/
```

| Cara menjalankan | `api.base.url` | `APP_URL` di `backend/.env` |
| --- | --- | --- |
| Emulator | `http://10.0.2.2:8000/api/` | `http://10.0.2.2:8000` |
| HP asli lewat kabel USB (+ `adb reverse tcp:8000 tcp:8000`) | `http://127.0.0.1:8000/api/` | `http://127.0.0.1:8000` |
| HP asli di Wi-Fi yang sama dengan laptop | `http://<IP-laptop>:8000/api/` | `http://<IP-laptop>:8000` |

Langkah lengkap tiap cara ada di bagian [Cara menjalankan aplikasi](../README.md#cara-menjalankan-aplikasi) di README utama. Setelah `api.base.url` diubah, klik **Run** lagi supaya aplikasi dibuild ulang dengan alamat baru.

## Menjalankan tes unit

Dari folder `android/`:

```powershell
# PowerShell (jika JAVA_HOME belum diset di sistem)
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat testDebugUnitTest
```

## Build dan instal APK

1. Bangun APK debug:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat assembleDebug
```

2. Hasil build berada di `android/app/build/outputs/apk/debug/app-debug.apk`. Salin menjadi `Seporsi.apk` untuk berkas pengumpulan (file `.apk` diabaikan Git).
3. Untuk memasang langsung ke HP atau emulator via ADB:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Atau buka folder `android/` di Android Studio lalu klik **Run**.

## Daftar uji black-box (T01–T18)

Sebelum pengumpulan, jalankan server backend (`php artisan serve --host=0.0.0.0 --port=8000`) dan uji 18 skenario T01–T18 sesuai tabel keterlacakan di [docs/spec/06-trd.md](../docs/spec/06-trd.md) di HP asli, lalu simpan tangkapan layar ke `docs/screenshots/`:

- **T01–T02:** Login sukses (pemilik/karyawan) dan login gagal (401)
- **T03–T04:** Registrasi sukses (peran karyawan) dan validasi duplikat/konfirmasi
- **T05:** Dashboard pemilik vs karyawan dan kelola pengguna (ubah peran, hapus)
- **T06–T07:** Tambah menu dengan unggah foto (kompresi ≤ 1 MB), ubah menu, dan tolak hapus menu yang pernah dipesan (409)
- **T08–T09:** Daftar/pencarian/filter menu dan toggle ketersediaan tersedia/habis
- **T10:** Tambah, ubah, dan tolak hapus kategori berisi menu (409)
- **T11:** Buat pesanan baru, ubah isi pesanan (saat Menunggu), daftar + cari pesanan
- **T12:** Ubah status Menunggu → Diproses → Siap diambil, batal pesanan, hapus pesanan (pemilik)
- **T13:** Catat pembayaran Tunai (dengan kembalian), QRIS, dan Transfer → Selesai
- **T14:** Laporan Harian, Mingguan, Bulanan beserta grafik batang, menu terlaris, dan metode bayar
- **T15, T17, T18:** Kondisi memuat (skeleton S18), pencarian kosong (S19), gagal terhubung saat server dimatikan (S20) + tombol Coba lagi
- **T16:** Sesi tetap login saat aplikasi ditutup-buka kembali, logout, dan redirect otomatis ke Masuk saat token dicabut (401)
