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

---

## Backend Task 2: Migrasi, model, dan seeder

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-2-database`
- **File dibuat/diubah:**
  - `backend/database/migrations/0001_01_01_000000_create_users_table.php` (disesuaikan: tambah `role`, hapus `email_verified_at` dan `remember_token`)
  - `backend/database/migrations/2026_12_20_100001_create_categories_table.php`
  - `backend/database/migrations/2026_12_20_100002_create_products_table.php`
  - `backend/database/migrations/2026_12_20_100003_create_customers_table.php`
  - `backend/database/migrations/2026_12_20_100004_create_orders_table.php`
  - `backend/database/migrations/2026_12_20_100005_create_order_details_table.php`
  - `backend/database/migrations/2026_12_20_100006_create_transactions_table.php`
  - `backend/app/Models/{User,Category,Product,Customer,Order,OrderDetail,Transaction}.php`
  - `backend/database/factories/UserFactory.php`
  - `backend/database/seeders/DatabaseSeeder.php`
  - `backend/phpunit.xml` (tambah `DB_FOREIGN_KEYS=true`)
  - `backend/tests/Feature/SchemaSeederTest.php`
  - `database/seporsi.sql` (diselaraskan dengan tabel `personal_access_tokens` Sanctum 4)
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. Tujuh tabel utama (`users`, `categories`, `products`, `customers`, `orders`, `order_details`, `transactions`) dibuat lewat file migrasi Laravel dengan tipe data, panjang kolom, indeks, dan aturan foreign key persis seperti `docs/spec/03-database.md`.
2. Foreign key memakai aturan yang sesuai proses bisnis: `RESTRICT` pada kategori yang masih punya menu dan menu yang pernah dipesan; `CASCADE` pada detail pesanan dan transaksi jika pesanan dihapus; `SET NULL` pada `orders.user_id` dan `orders.customer_id` agar riwayat pesanan tidak hilang jika akun/pelanggan dihapus.
3. Setiap tabel diwakili oleh satu model Eloquent lengkap dengan `$fillable`, `casts()` (uang sebagai `decimal:2`, `is_available` sebagai `boolean`, `order_date` sebagai `datetime`, `password` sebagai `hashed`), konstanta status di `Order`, dan relasi (`hasMany`, `belongsTo`, `hasOne`).
4. `DatabaseSeeder` mengisi data awal Warung Makan Berkah: 2 akun (Ibu Siti sebagai `owner` dan Karyawan Satu sebagai `employee`, password `password`), 3 kategori, dan 7 menu awal.
5. `SchemaSeederTest` memastikan seeder mengisi data yang tepat dan aturan `RESTRICT` menolak penghapusan kategori yang masih memiliki menu, lalu skema diverifikasi berjalan di MySQL lokal (`migrate:fresh --seed`) serta selaras dengan `database/seporsi.sql`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa kolom `price` disimpan lagi di tabel `order_details` padahal sudah ada di `products`?**
   Supaya riwayat pesanan dan laporan penjualan lama tidak ikut berubah ketika suatu saat Ibu Siti menaikkan harga menu di tabel `products`.
2. **Apa bedanya `ON DELETE RESTRICT`, `CASCADE`, dan `SET NULL` di database Seporsi?**
   `RESTRICT` mencegah penghapusan data induk yang masih dipakai (misalnya kategori berisi menu atau menu yang pernah dipesan). `CASCADE` ikut menghapus data anak yang tidak berarti tanpa induknya (detail dan transaksi saat pesanan dihapus). `SET NULL` mengosongkan referensi saja agar riwayat pesanan tetap utuh saat akun karyawan dihapus.
3. **Kenapa tipe kolom uang di database `DECIMAL`, sedangkan di API dikirim sebagai integer rupiah?**
   `DECIMAL(10,2)` / `DECIMAL(12,2)` adalah tipe standar SQL untuk uang agar presisi terjaga tanpa galat floating-point, sementara di JSON API kita kirim integer rupiah (misalnya `15000`) karena mata uang Rupiah di warung tidak memakai sen dan lebih sederhana dihitung di Android.

### Baris untuk Lampiran Laporan
- Backend Task 2 (`backend/task-2-database`): Pembuatan 7 migrasi tabel berelasi, 7 model Eloquent beserta relasi dan cast, `DatabaseSeeder`, penyelarasan `database/seporsi.sql`, dan tes `SchemaSeederTest` dibantu AI lalu diverifikasi di SQLite tes dan MySQL lokal.

---

## Backend Task 3: Autentikasi dan middleware peran

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-3-auth`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/AuthController.php`
  - `backend/app/Http/Requests/RegisterRequest.php`
  - `backend/app/Http/Requests/LoginRequest.php`
  - `backend/app/Http/Middleware/EnsureRole.php`
  - `backend/app/Http/Resources/UserResource.php`
  - `backend/bootstrap/app.php` (daftarkan alias middleware `role`)
  - `backend/routes/api.php`
  - `backend/tests/Feature/AuthTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. `POST /api/register` memvalidasi input lewat `RegisterRequest` (pesan Bahasa Indonesia), membuat akun baru yang perannya selalu dipaksa `employee` (password otomatis di-hash bcrypt lewat cast `hashed` di model `User`), lalu mengembalikan `UserResource` tanpa field password.
2. `POST /api/login` mencocokkan email dan password memakai `Hash::check()` agar tidak memakai session web; jika cocok, Sanctum membuat personal access token (`createToken('android')`) dan mengembalikannya bersama data user, jika salah mengembalikan 401 `Email atau password salah`.
3. `POST /api/logout` menghapus token Bearer yang sedang dipakai (`currentAccessToken()->delete()`) dari tabel `personal_access_tokens` sehingga token lama tidak bisa dipakai lagi.
4. Middleware `EnsureRole` didaftarkan dengan alias `role` di `bootstrap/app.php`; jika peran pengguna bukan yang diizinkan (misalnya karyawan mengakses rute `role:owner`), server langsung mengembalikan 403 `Anda tidak punya akses ke fitur ini`.
5. `AuthTest` menguji seluruh skenario: registrasi sukses, validasi email duplikat/konfirmasi password, login sukses/salah, logout menghapus token, dan pembatasan akses 403 bagi karyawan.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana keamanan password dan token ditangani di backend?**
   Password tidak pernah disimpan polos — model `User` memakai cast `hashed` (bcrypt) dan disembunyikan lewat `$hidden` serta `UserResource`. Setelah login, Sanctum menyimpan hash SHA-256 token di tabel `personal_access_tokens` dan mengirim token asli satu kali saja ke Android.
2. **Kenapa peran registrasi selalu `employee` meskipun klien mengirim `role: "owner"`?**
   Di `AuthController::register`, nilai `'role' => 'employee'` ditulis langsung di server dan tidak diambil dari input request, sehingga orang luar tidak bisa mendaftar sendiri sebagai pemilik.
3. **Kenapa cek password saat login memakai `Hash::check()` bukan `Auth::attempt()`?**
   Karena REST API bersifat stateless (memakai Bearer token, bukan cookie session). `Hash::check()` memeriksa kecocokan password tanpa membuka session web, sehingga autentikasi di request berikutnya benar-benar memakai token Sanctum.

### Baris untuk Lampiran Laporan
- Backend Task 3 (`backend/task-3-auth`): Implementasi endpoint `/register`, `/login`, `/logout`, `UserResource`, Form Request validasi Bahasa Indonesia, middleware `EnsureRole`, dan tes `AuthTest` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Backend Task 4: Kategori dan menu (CRUD, pencarian, ketersediaan, foto)

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-4-menu`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/CategoryController.php`
  - `backend/app/Http/Controllers/ProductController.php`
  - `backend/app/Http/Requests/CategoryRequest.php`
  - `backend/app/Http/Requests/ProductRequest.php`
  - `backend/app/Http/Requests/AvailabilityRequest.php`
  - `backend/app/Http/Resources/CategoryResource.php`
  - `backend/app/Http/Resources/ProductResource.php`
  - `backend/routes/api.php`
  - `backend/tests/Feature/CategoryTest.php`
  - `backend/tests/Feature/ProductTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. `CategoryController` menangani daftar kategori (diurutkan A–Z lengkap dengan `products_count` lewat `withCount('products')`), tambah/ubah kategori khusus pemilik, dan hapus kategori yang menolak dengan 409 jika masih punya menu.
2. `ProductController` menangani daftar menu (mendukung query `search` tidak peka huruf besar, `category_id`, dan `available=1`, urut A–Z), detail menu, tambah/ubah/hapus menu khusus pemilik, serta ubah ketersediaan (`PUT /products/{id}/availability`) untuk pemilik maupun karyawan.
3. Foto menu divalidasi di `ProductRequest` (hanya JPG/PNG/WEBP maksimal 2 MB), disimpan di disk `public` folder `products/`, dan file foto lama otomatis dihapus dari storage saat foto diganti atau menu dihapus.
4. `ProductResource` memformat `price` menjadi integer rupiah (`(int) round(...)`) dan mengubah path relatif foto menjadi URL lengkap memakai `Storage::disk('public')->url()` (berbasis `APP_URL`).
5. `CategoryTest` dan `ProductTest` menguji seluruh aturan termasuk method spoofing `POST` + `_method=PUT`, pesan validasi Bahasa Indonesia, hak akses karyawan, dan penolakan 409 saat menghapus menu yang sudah pernah dipesan.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa ubah menu memakai `POST /products/{id}` dengan field `_method=PUT` bukan langsung `PUT`?**
   PHP tidak mem-parsing body `multipart/form-data` (tempat file foto dikirim) pada HTTP method `PUT`. Dengan mengirim `POST` beserta `_method=PUT`, Laravel tetap mengarahkannya ke route `PUT /products/{product}` sambil bisa membaca file foto.
2. **Kenapa menu yang pernah dipesan tidak boleh dihapus dan menghasilkan status 409?**
   Karena tabel `order_details` merujuk ke `products.id` (`ON DELETE RESTRICT`). Menghapus menu akan merusak riwayat pesanan dan laporan penjualan lama, sehingga solusinya cukup ditandai habis (`is_available = false`).
3. **Kenapa karyawan boleh mengubah ketersediaan menu tapi tidak boleh mengubah harga atau menghapus menu?**
   Saat warung ramai, karyawan perlu langsung menandai menu yang habis dari dapur agar tidak terpesan lagi, sedangkan perubahan harga, nama, atau penghapusan menu hanya menjadi wewenang Ibu Siti (pemilik).

### Baris untuk Lampiran Laporan
- Backend Task 4 (`backend/task-4-menu`): Pembuatan CRUD kategori & menu, pencarian/filter, unggah foto ke disk `public`, toggle ketersediaan, serta tes `CategoryTest` dan `ProductTest` dibantu AI lalu diverifikasi dengan `php artisan test`.
