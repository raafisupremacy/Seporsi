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

---

## Backend Task 5: Kelola pengguna

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-5-users`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/UserController.php`
  - `backend/app/Http/Requests/UpdateUserRoleRequest.php`
  - `backend/routes/api.php`
  - `backend/tests/Feature/UserManagementTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. Semua endpoint kelola pengguna (`GET /users`, `PUT /users/{user}`, `DELETE /users/{user}`) berada di dalam grup middleware `role:owner`, sehingga hanya pemilik yang bisa mengaksesnya.
2. `UserController::index` mengurutkan akun `owner` di urutan teratas lalu mengurutkan nama A–Z menggunakan `CASE WHEN role = 'owner' THEN 0 ELSE 1 END` agar kompatibel dengan SQLite dan MySQL.
3. `UserController::update` memvalidasi nilai `role` lewat `UpdateUserRoleRequest` (`owner|employee`) dan menolak dengan 409 jika pemilik mencoba mengubah peran akunnya sendiri.
4. `UserController::destroy` menolak dengan 409 jika pemilik mencoba menghapus akunnya sendiri; untuk akun lain, semua token Sanctum akun tersebut dihapus dulu (`$user->tokens()->delete()`) sebelum akun dihapus agar sesi di HP karyawan langsung tidak berlaku sementara riwayat pesanan tetap aman (`orders.user_id = null`).

### Pertanyaan yang mungkin ditanyakan dosen
1. **Apa yang terjadi jika karyawan sedang membuka aplikasi lalu akunnya dihapus oleh Ibu Siti?**
   Karena `$user->tokens()->delete()` menghapus semua token karyawan di `personal_access_tokens`, pemanggilan API berikutnya dari HP karyawan otomatis ditolak 401 oleh Sanctum, dan aplikasi Android akan mengosongkan sesi lalu kembali ke layar Masuk.
2. **Kenapa pemilik dilarang mengubah peran atau menghapus akunnya sendiri?**
   Untuk mencegah kondisi warung kehilangan satu-satunya akun `owner` sehingga tidak ada lagi yang bisa mengakses laporan dan pengelolaan menu/pengguna.
3. **Kenapa pesanan yang dulu dicatat oleh karyawan yang sudah dihapus tidak ikut hilang?**
   Foreign key `orders.user_id` memakai `ON DELETE SET NULL`, sehingga baris pesanan dan data penjualannya di laporan tetap tersimpan utuh dengan field `user: null`.

### Baris untuk Lampiran Laporan
- Backend Task 5 (`backend/task-5-users`): Implementasi `UserController`, `UpdateUserRoleRequest`, proteksi akun sendiri (409), pencabutan token saat hapus akun, dan tes `UserManagementTest` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Backend Task 6: Pesanan (buat, daftar, detail, ubah isi)

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-6-orders`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/OrderController.php`
  - `backend/app/Http/Requests/StoreOrderRequest.php`
  - `backend/app/Http/Resources/OrderResource.php`
  - `backend/app/Http/Resources/OrderItemResource.php`
  - `backend/app/Services/OrderService.php`
  - `backend/routes/api.php`
  - `backend/tests/Feature/OrderTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. `OrderService::create()` dan `replaceItems()` membungkus proses penyimpanan pelanggan (`firstOrCreate`), pesanan, dan semua detail pesanan dalam satu `DB::transaction` sehingga jika salah satu menu sedang habis, tidak ada data pesanan setengah jadi yang tersimpan di database.
2. Harga setiap item diambil dari harga menu di database saat pesanan dibuat (bukan dari input HP), lalu `subtotal = price × quantity` dan `total` dihitung di server agar tidak bisa dimanipulasi dan tidak berubah ketika harga menu dinaikkan di masa depan.
3. `GET /api/orders` memfilter pesanan berdasarkan tanggal (default hari ini zona `Asia/Jakarta`), status opsional, dan pencarian nama pelanggan atau nomor pesanan (boleh diawali `#`), lalu mengurutkan status aktif dulu (`pending`, `processing`, `ready`), disusul `completed`, `cancelled`, dengan `order_date` terbaru di atas.
4. `PUT /api/orders/{order}` memeriksa status pesanan terlebih dahulu; hanya pesanan `pending` yang boleh diubah isinya, selain itu ditolak 409 `Pesanan hanya bisa diubah saat Menunggu`.
5. `OrderResource` dan `OrderItemResource` membentuk JSON persis sesuai kontrak termasuk `total_quantity`, `customer`, `user`, `transaction`, serta tanggal ISO 8601 zona `+07:00`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa logika pembuatan pesanan dipisah ke `OrderService` bukan ditulis langsung di `OrderController`?**
   Agar controller tetap tipis (hanya menerima request dan mengembalikan respons), sementara logika transaksi database (`DB::transaction`), pengecekan menu habis, hitung subtotal/total, dan `firstOrCreate` pelanggan tersentral di satu service yang rapi dan mudah diuji.
2. **Kenapa `DB::transaction` penting saat membuat dan mengubah pesanan?**
   Karena satu pesanan menyentuh 3 tabel sekaligus (`customers`, `orders`, `order_details`). Jika terjadi kegagalan di tengah proses (misalnya satu menu habis), `DB::transaction` otomatis melakukan rollback sehingga database tetap konsisten.
3. **Kenapa server tidak menerima field `price` atau `total` dari aplikasi Android?**
   Untuk menjaga integritas data dan mencegah ketidaksesuaian harga; sumber harga satu-satunya adalah tabel `products` di server, dan hasilnya disimpan sebagai snapshot di `order_details.price`.

### Baris untuk Lampiran Laporan
- Backend Task 6 (`backend/task-6-orders`): Pembuatan `OrderController`, `OrderService` dengan `DB::transaction`, `StoreOrderRequest`, `OrderResource`/`OrderItemResource`, serta tes `OrderTest` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Backend Task 7: Status pesanan, hapus, dan pembayaran

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-7-payment`
- **File dibuat/diubah:**
  - `backend/app/Models/Order.php` (tambah `canTransitionTo`)
  - `backend/app/Http/Controllers/OrderController.php` (tambah `destroy`)
  - `backend/app/Http/Controllers/OrderStatusController.php`
  - `backend/app/Http/Requests/UpdateOrderStatusRequest.php`
  - `backend/app/Http/Controllers/TransactionController.php`
  - `backend/app/Http/Requests/StoreTransactionRequest.php`
  - `backend/routes/api.php`
  - `backend/tests/Feature/OrderStatusTest.php`
  - `backend/tests/Feature/TransactionTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. Method `Order::canTransitionTo()` mengunci aturan perpindahan status: hanya `pending → processing/cancelled` dan `processing → ready/cancelled`. Transisi lain (termasuk melompat ke `ready` atau mengubah langsung ke `completed`) ditolak 409 oleh `OrderStatusController`.
2. Penghapusan pesanan (`DELETE /api/orders/{order}`) dipasang di grup `role:owner` sehingga karyawan mendapat 403, dan saat pemilik menghapus pesanan, detail serta transaksi ikut terhapus otomatis lewat `ON DELETE CASCADE`.
3. `TransactionController::store()` memeriksa lebih dulu apakah pesanan sudah punya transaksi (409 `Pesanan sudah dibayar`), lalu memastikan statusnya `ready` (409 `Pesanan belum siap dibayar`), lalu memvalidasi nominal uang tunai tidak kurang dari total (422 `Nominal kurang dari total`).
4. Untuk pembayaran non-tunai (`transfer` dan `qris`), nilai `amount` selalu disimpan persis sama dengan `orders.total` sehingga kembalian otomatis 0. Pembuatan transaksi dan perubahan status pesanan menjadi `completed` dibungkus `DB::transaction`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa `ready → completed` tidak boleh dilakukan lewat `PUT /orders/{id}/status`?**
   Supaya setiap pesanan yang berstatus `completed` dijamin memiliki catatan pembayaran di tabel `transactions`, sehingga uang yang masuk selalu cocok dengan angka di laporan penjualan (menjawab masalah M3 wawancara).
2. **Kenapa pengecekan "Pesanan sudah dibayar" diletakkan sebelum "Pesanan belum siap dibayar"?**
   Karena setelah pesanan dibayar, statusnya langsung berubah dari `ready` menjadi `completed`. Jika status dicek duluan, percobaan bayar dua kali akan keliru menampilkan pesan "belum siap dibayar" bukannya "sudah dibayar".
3. **Kenapa pembuatan baris `transactions` dan update `orders.status` dibungkus `DB::transaction`?**
   Agar keduanya berhasil atau gagal bersamaan — tidak mungkin terjadi kondisi transaksi tercatat tapi status pesanan masih tertinggal di `ready`.

### Baris untuk Lampiran Laporan
- Backend Task 7 (`backend/task-7-payment`): Implementasi transisi status (`Order::canTransitionTo`, `OrderStatusController`), hapus pesanan khusus pemilik, pencatatan pembayaran (`TransactionController`), serta tes `OrderStatusTest` dan `TransactionTest` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Backend Task 8: Dashboard dan laporan penjualan

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-8-report`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/DashboardController.php`
  - `backend/app/Http/Controllers/ReportController.php`
  - `backend/app/Services/SalesReportService.php`
  - `backend/routes/api.php` (hapus route sementara `/dashboard`, pasang controller asli & `/reports/sales`)
  - `backend/tests/Feature/DashboardTest.php`
  - `backend/tests/Feature/ReportTest.php`
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. `DashboardController::index()` menghitung ringkasan hari ini (zona `Asia/Jakarta`): jumlah pesanan per status (`pending`, `processing`, `ready`, `completed`, `cancelled`), 5 pesanan aktif terbaru, dan field `sales_today` yang hanya dimasukkan ke array respons jika `role === 'owner'` (dihilangkan sepenuhnya untuk karyawan).
2. `SalesReportService::build()` menentukan rentang tanggal untuk `daily` (hari itu), `weekly` (Senin–Minggu yang memuat tanggal itu), dan `monthly` (tanggal 1 sampai akhir bulan).
3. Pendapatan, 5 menu terlaris (`top_products` lewat `SUM`/`GROUP BY` pada `order_details`), dan ringkasan per metode bayar (`by_payment_method` selalu memuat ketiga kunci `cash`, `qris`, `transfer`) hanya menghitung pesanan `completed`, menggunakan harga/total yang tersimpan di pesanan.
4. Data grafik (`chart`) dibentuk dalam PHP dari pesanan `completed` sesuai periode: 14 batang jam `08`–`21` (harian), 7 batang `Sen`–`Min` (mingguan), atau `1`–`31` (bulanan) dengan label selalu string, agar konsisten di SQLite maupun MySQL.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa `by_payment_method` menjumlahkan `orders.total` dan bukan `transactions.amount`?**
   Karena pada pembayaran tunai (`cash`), `transactions.amount` adalah uang yang diserahkan pelanggan (misalnya Rp50.000 untuk total Rp30.000), yang masih mengandung kembalian. Pendapatan warung sebenarnya adalah `orders.total`.
2. **Kenapa untuk karyawan field `sales_today` dihilangkan di backend, bukan cuma disembunyikan di Android?**
   Untuk keamanan data usaha: karyawan tidak boleh tahu omzet warung meski memeriksa respons HTTP/JSON secara langsung, sehingga penyaringan dilakukan di server.
3. **Kenapa grafik harian hanya menampilkan jam `08` sampai `21`?**
   Sesuai jam operasional Warung Makan Berkah (kontrak API endpoint 22), sehingga grafik di layar HP tidak terlalu padat dan mudah dibaca oleh Ibu Siti.

### Baris untuk Lampiran Laporan
- Backend Task 8 (`backend/task-8-report`): Implementasi `DashboardController`, `ReportController`, `SalesReportService`, serta tes `DashboardTest` dan `ReportTest` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Backend Task 9: Dokumentasi API dan uji manual

- **Tanggal:** 2026-12-20
- **Branch:** `backend/task-9-docs`
- **File dibuat/diubah:**
  - `docs/postman/seporsi.postman_collection.json` (31 request diverifikasi terhadap server + MySQL dan dilengkapi contoh respons nyata)
  - `backend/README.md` (panduan instalasi, `.env`, `migrate --seed`, `storage:link`, `serve --host=0.0.0.0`, dan pengujian)
  - `docs/superpowers/plans/2026-12-19-backend-api.md`

### Cara kerjanya
1. Seluruh 31 request di koleksi Postman dijalankan berurutan terhadap backend Laravel dan database MySQL lokal `seporsi` — seluruhnya mengembalikan kode HTTP persis seperti tertulis di nama request (200, 201, 401, 409).
2. Contoh respons JSON nyata untuk setiap request disimpan langsung ke array `response` di `docs/postman/seporsi.postman_collection.json` (token asli diganti placeholder aman agar tidak ada token rahasia masuk Git).
3. `php artisan storage:link` dijalankan agar foto unggahan di `storage/app/public/products` dapat diakses lewat `/storage/products/...`, dan `backend/README.md` ditulis ulang dengan langkah instalasi dan jalan lokal yang jelas.
4. Seluruh 56 tes otomatis (`php artisan test`, 281 assertions) dipastikan lulus semua, dan MySQL lokal direset kembali ke data seeder awal (`migrate:fresh --seed`).

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana cara memastikan dokumentasi Postman selalu cocok dengan API yang berjalan?**
   Setiap request di koleksi Postman dijalankan langsung terhadap server lokal untuk memverifikasi kode status dan isi JSON-nya, lalu contoh respons disimpan di koleksi sehingga saat diimpor di Postman langsung terlihat struktur request dan responsnya.
2. **Kenapa server dijalankan dengan `--host=0.0.0.0` bukan `php artisan serve` biasa?**
   Default `php artisan serve` hanya mendengarkan di `127.0.0.1` (laptop sendiri). Dengan `--host=0.0.0.0`, HP asli di jaringan Wi-Fi yang sama dan emulator Android (`10.0.2.2`) bisa terhubung ke laptop.
3. **Apa fungsi `php artisan storage:link`?**
   Membuat tautan (symlink) dari `backend/public/storage` ke `backend/storage/app/public` supaya foto menu yang diunggah bisa dibuka oleh aplikasi Android lewat URL `http://<IP>:8000/storage/products/...`.

### Baris untuk Lampiran Laporan
- Backend Task 9 (`backend/task-9-docs`): Verifikasi 31 request koleksi Postman terhadap MySQL lokal, pengisian contoh respons di `docs/postman/seporsi.postman_collection.json`, dan penulisan `backend/README.md` dibantu AI lalu diverifikasi dengan `php artisan test`.

---

## Android Task 1: Proyek, tema, dan util format

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-1-setup`
- **File dibuat/diubah:**
  - `android/` (proyek Gradle 9.5.0 Kotlin DSL, AGP 9.3.3, Kotlin 2.2.10, minSdk 26, targetSdk 35, package `com.seporsi.app`)
  - `android/app/build.gradle.kts`, `android/gradle/libs.versions.toml`, `android/app/src/main/AndroidManifest.xml`, `android/app/src/main/res/xml/network_security_config.xml`
  - `android/app/src/main/res/font/plus_jakarta_sans_{regular,medium,semibold,bold,extrabold}.ttf`
  - `android/app/src/main/java/com/seporsi/app/core/ui/theme/{Color,Type,Dimens,Theme}.kt`
  - `android/app/src/main/java/com/seporsi/app/core/util/{Rupiah,DateFormat}.kt`
  - `android/app/src/main/java/com/seporsi/app/{SeporsiApp,MainActivity}.kt`
  - `android/app/src/test/java/com/seporsi/app/core/util/{RupiahTest,DateFormatTest}.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. Proyek Android Compose + Material 3 dibuat dengan Kotlin DSL (`app/build.gradle.kts`), membaca `api.base.url` dari `local.properties` ke `BuildConfig.API_BASE_URL` tanpa menulis IP di kode, dan mengizinkan HTTP lokal lewat `network_security_config.xml`.
2. Seluruh warna (`Sambal600`, `Krem50`, `Ink`, warna chip status), dimensi (`Dimens`), dan tipografi `Plus Jakarta Sans` (5 bobot `.ttf` di `res/font/`) didefinisikan persis sesuai `docs/spec/05-design-system.md` dengan tema terang tanpa dynamic color.
3. `Rupiah.format()` memformat angka menjadi format Rupiah titik ribuan tanpa spasi (`Rp15.000`), sedangkan `Rupiah.parse()` menerima input bertitik atau berawalan `Rp` (`"50.000"`, `"Rp 50.000"`) dan mengembalikan `null` jika tidak valid.
4. `DateFormat` memakai `java.time` zona `Asia/Jakarta` untuk memformat waktu (`12.40`) dan tanggal singkat Bahasa Indonesia (`Sab, 19 Des 2026`) secara konsisten di semua versi Android dan JVM.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa alamat server disimpan di `local.properties` bukan ditulis langsung di kode Kotlin?**
   Karena tiap laptop anggota kelompok punya alamat IP Wi-Fi berbeda (dan emulator memakai `10.0.2.2`). `local.properties` masuk `.gitignore` sehingga tiap pengembang cukup mengatur alamatnya sendiri tanpa bentrok di Git.
2. **Kenapa perlu `network_security_config.xml` dengan `cleartextTrafficPermitted="true"`?**
   Android 9 ke atas memblokir koneksi HTTP polos secara default. Karena server Laravel dijalankan lokal di laptop tanpa sertifikat HTTPS, konfigurasi ini diperlukan agar HP/emulator dapat terhubung ke API lokal.
3. **Kenapa `Rupiah.parse()` membersihkan titik dan awalan `"Rp"`?**
   Agar pengguna yang mengetik nominal uang dengan format lazim Indonesia seperti `"50.000"` atau `"Rp 50.000"` tetap terbaca benar sebagai angka `50000L` tanpa error validasi.

### Baris untuk Lampiran Laporan
- Android Task 1 (`android/task-1-setup`): Penyiapan proyek Android Jetpack Compose + Gradle wrapper, tema warna/tipografi Plus Jakarta Sans, util `Rupiah` dan `DateFormat`, serta unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 2: Lapisan jaringan dan sesi

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-2-network`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/network/{ApiEnvelope,ApiResult,SafeApiCall,AuthInterceptor,ApiService}.kt`
  - `android/app/src/main/java/com/seporsi/app/core/network/dto/{AuthDto,CategoryDto,ProductDto,OrderDto,DashboardDto,SalesReportDto}.kt`
  - `android/app/src/main/java/com/seporsi/app/core/session/SessionStore.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer,SeporsiApp}.kt`
  - `android/app/src/test/java/com/seporsi/app/core/network/SafeApiCallTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. Semua DTO JSON (`UserDto`, `CategoryDto`, `ProductDto`, `OrderDto`, `DashboardDto`, `SalesReportDto`, dan body request) dipetakan dengan `@SerializedName` persis sesuai `docs/spec/02-api-contract.md`, dan 25 endpoint didefinisikan di `ApiService` (termasuk `@Multipart` + `_method=PUT` untuk ubah menu).
2. `safeApiCall()` dan `safeApiCallUnit()` membungkus setiap pemanggilan Retrofit menjadi `ApiResult.Success` atau `ApiResult.Failure`; saat server mati (`IOException`) dikembalikan `Failure(0, "Server tidak dapat dihubungi")`, saat validasi gagal (422) `fieldErrors` diisi dari amplop JSON, dan saat body bukan JSON tetap aman dengan pesan cadangan.
3. `AuthInterceptor` otomatis menambahkan header `Accept: application/json` dan `Authorization: Bearer <token>` (jika sudah login) pada setiap request OkHttp.
4. `SessionStore` menyimpan token serta data pengguna di Jetpack DataStore Preferences melalui antarmuka `SessionManager`, dan dirakit secara manual (tanpa Hilt) di `AppContainer` milik `SeporsiApp`.
5. `SafeApiCallTest` memakai `MockWebServer` untuk menguji 6 skenario jaringan tanpa membutuhkan server sungguhan.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa memakai `safeApiCall` dan `ApiResult` alih-alih langsung `try/catch` di setiap ViewModel?**
   Agar penanganan HTTP 401, 422, 500, dan koneksi terputus cukup ditulis di satu tempat. ViewModel cukup memakai `when (result)` sehingga kode layar tetap pendek dan aplikasi tidak pernah crash saat server mati.
2. **Kenapa memakai DataStore Preferences untuk menyimpan token, bukan `SharedPreferences` atau Room?**
   Token dan data user hanya berupa pasangan kunci-nilai sederhana (bukan tabel relasional sehingga tidak butuh Room). DataStore adalah pengganti modern `SharedPreferences` yang asinkron berbasis `Flow` sehingga navigasi sesi bisa langsung bereaksi saat token dihapus.
3. **Kenapa kita memakai `AppContainer` manual alih-alih Hilt?**
   Sesuai arsitektur di `04-android.md`, DI manual membuat alur ketergantungan antar kelas terlihat jelas bagi seluruh anggota kelompok tanpa kode generasi otomatis yang sulit dijelaskan saat presentasi.

### Baris untuk Lampiran Laporan
- Android Task 2 (`android/task-2-network`): Implementasi `ApiService` (25 endpoint), semua DTO kontrak, `safeApiCall`, `AuthInterceptor`, `SessionStore` DataStore, `AppContainer`, dan tes `MockWebServer` (`SafeApiCallTest`) dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 3: Masuk, daftar, dan navigasi sesi (S01, S02)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-3-auth`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/util/Validators.kt`
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/{PrimaryButton,SecondaryButton,SeporsiTextField,SeporsiBottomBar}.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/auth/{AuthRepository,LoginViewModel,RegisterViewModel,LoginScreen,RegisterScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/{Routes,AppNavGraph}.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer,MainActivity}.kt`
  - `android/app/src/test/java/com/seporsi/app/core/util/ValidatorsTest.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/auth/{LoginViewModelTest,RegisterViewModelTest}.kt`
  - `android/app/src/test/java/com/seporsi/app/testutil/{MainDispatcherRule,FakeSessionManager}.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `Validators` memvalidasi input di HP sebelum dikirim ke server (email wajib & format benar, password minimal 8 karakter, konfirmasi harus sama), sedangkan error 422 dari server juga dipetakan langsung ke field terkait.
2. `LoginViewModel` dan `RegisterViewModel` memakai `StateFlow` dan `AuthRepository`; saat login berhasil token + profil disimpan ke `SessionStore`, sedangkan saat registrasi berhasil layar kembali ke Masuk dengan snackbar `"Akun berhasil dibuat, silakan masuk"`.
3. Komponen ulang-pakai (`PrimaryButton` 52dp warna `Sambal600`, `SecondaryButton`, `SeporsiTextField` dengan toggle mata password & pesan error merah, serta `SeporsiBottomBar` 4 tab) dibangun sesuai `05-design-system.md`.
4. `AppNavGraph` mengamati `sessionStore.session` secara reaktif: saat aplikasi dibuka langsung masuk ke Beranda jika token tersimpan atau ke Masuk jika belum, dan begitu `sessionStore.clear()` dipanggil (keluar atau error 401), backstack dibersihkan dan kembali ke layar Masuk.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana aplikasi tetap login setelah ditutup dan dibuka kembali?**
   Saat login berhasil, token dan data pengguna disimpan permanen ke DataStore Preferences oleh `SessionStore.save()`. Ketika aplikasi dibuka lagi, `AppNavGraph` membaca DataStore dulu sebelum menentukan `startDestination` (`dashboard` jika ada token, `login` jika kosong).
2. **Kenapa validasi dilakukan di Android sekaligus di server Laravel?**
   Validasi di Android memberi umpan balik instan tanpa menunggu jaringan dan menghemat kuota/request, sedangkan validasi di server tetap wajib untuk keamanan karena permintaan API bisa saja dikirim dari luar aplikasi Android.
3. **Kenapa unit test ViewModel memakai `FakeAuthRepository` dan `FakeSessionManager`?**
   Agar logika ViewModel (validasi, loading, pemetaan error, penyimpanan sesi) bisa diuji cepat di JVM tanpa server Laravel dan tanpa emulator Android.

### Baris untuk Lampiran Laporan
- Android Task 3 (`android/task-3-auth`): Implementasi `Validators`, komponen dasar UI, `LoginScreen`/`RegisterScreen` (S01–S02), ViewModel + `AuthRepository`, `AppNavGraph` reaktif sesi, dan 6 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 4: Komponen bersama dan Beranda (S03, S04, S18, S20)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-4-dashboard`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/ui/OrderStatus.kt`
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/{StatusChip,OrderCard,LoadingSkeleton,ErrorState,EmptyState}.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/dashboard/{DashboardRepository,DashboardViewModel,DashboardScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer.kt,navigation/AppNavGraph.kt}`
  - `android/app/src/test/java/com/seporsi/app/core/ui/OrderStatusTest.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/dashboard/DashboardViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `OrderStatus` memetakan 5 nilai status dari API (`pending`, `processing`, `ready`, `completed`, `cancelled`) ke label Bahasa Indonesia dan pasangan warna chip persis sesuai `05-design-system.md`.
2. Komponen bersama (`StatusChip`, `OrderCard`, `LoadingSkeleton` S18, `EmptyState` S19, `ErrorState` S20) dibangun dengan kartu datar bergaris `Garis` 1dp tanpa bayangan untuk dipakai ulang di semua layar berikutnya.
3. `DashboardViewModel` membaca peran pengguna dari `SessionManager` dan memanggil `GET /dashboard`; untuk pemilik ditampilkan total penjualan `salesText` (S03), sedangkan untuk karyawan `salesText` disembunyikan dan ditampilkan jumlah pesanan hari ini (S04); kode 401 otomatis mengosongkan sesi.
4. `DashboardScreen` mendukung tarik ke bawah (`PullToRefreshBox`), menampilkan skeleton saat memuat, `ErrorState` + tombol "Coba lagi" saat gagal, 3 kartu ringkasan status aktif, daftar `OrderCard`, dan tombol `"+ Pesanan baru"`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana satu layar `DashboardScreen` bisa menampilkan tampilan berbeda untuk pemilik (S03) dan karyawan (S04)?**
   `DashboardViewModel` membaca peran `user.isOwner` dari `SessionManager` dan mengecek `salesToday` dari API. Jika `isOwner`, kartu atas menampilkan `Penjualan hari ini` dan judul daftar `Pesanan aktif`; jika karyawan, kartu atas menampilkan `Pesanan hari ini` (jumlah saja) dan judul `Perlu diproses`.
2. **Kenapa memakai `LoadingSkeleton` dan `ErrorState` sebagai komponen terpisah?**
   Karena setiap layar daftar (Beranda, Pesanan, Menu, Laporan, Pengguna) wajib menampilkan kondisi memuat (S18) dan gagal terhubung (S20) secara seragam tanpa mengulang kode UI di tiap layar.
3. **Apa yang terjadi jika token tiba-tiba tidak berlaku saat Beranda dimuat?**
   Saat `DashboardViewModel` menerima `ApiResult.Failure` dengan `code == 401`, ViewModel memanggil `sessionStore.clear()`, yang langsung memicu `AppNavGraph` mengarahkan pengguna kembali ke layar Masuk.

### Baris untuk Lampiran Laporan
- Android Task 4 (`android/task-4-dashboard`): Pembuatan `OrderStatus`, komponen bersama (`StatusChip`, `OrderCard`, `LoadingSkeleton`, `ErrorState`, `EmptyState`), `DashboardScreen` pemilik/karyawan (S03–S04), `DashboardViewModel`, dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 5: Daftar pesanan (S05, S19)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-5-order-list`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/feature/orders/{OrderRepository,OrderListViewModel,OrderListScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/menu/{MenuRepository,CategoryRepository}.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer.kt,navigation/AppNavGraph.kt}`
  - `android/app/src/test/java/com/seporsi/app/feature/orders/OrderListViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. Tiga repositori utama (`OrderRepository`, `MenuRepository`, `CategoryRepository`) dibuat dengan pasangan interface dan implementasi Retrofit (`Network*Repository`) lalu didaftarkan di `AppContainer`, termasuk dukungan multipart + `_method=PUT` pada `NetworkMenuRepository.save()`.
2. `OrderListViewModel` menyimpan kata kunci pencarian, filter status aktif (`OrderStatus?`), dan `UiState<List<OrderDto>>`; saat pengguna mengetik di kolom cari, coroutine sebelumnya dibatalkan dan ditunda 300 ms (debounce) agar tidak membanjiri server dengan banyak request.
3. `OrderListScreen` menampilkan kolom pencarian, baris chip filter status (`Semua`, `Menunggu`, `Diproses`, `Siap diambil`, `Selesai`, `Dibatalkan`), tarik ke bawah untuk muat ulang, skeleton saat memuat (S18), error + Coba lagi (S20), dan kondisi pencarian kosong `"Tidak ada pesanan untuk \"...\""` beserta aksi `"Hapus pencarian"` (S19).
4. `OrderListViewModelTest` memverifikasi filter status, debounce 300 ms dengan virtual time (`advanceTimeBy`), teks kondisi kosong saat pencarian, dan muat ulang ketika pencarian dihapus.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa pencarian pesanan perlu debounce 300 ms?**
   Jika tanpa debounce, mengetik 4 huruf seperti `"rina"` mengirim 4 HTTP request terpisah ke server. Dengan membatalkan `Job` sebelumnya dan menunggu 300 ms, server hanya dipanggil sekali setelah pengguna berhenti mengetik.
2. **Kenapa `MenuRepository` dan `CategoryRepository` dibuat di Task 5 sebelum layar Menu dibuat di Task 8?**
   Karena form pesanan di Task 6 membutuhkan daftar kategori dan daftar menu dari server agar karyawan dapat memilih menu yang dipesan.
3. **Kenapa setiap repositori punya `interface` dan kelas `Network*Repository`?**
   Supaya ViewModel hanya bergantung pada interface, sehingga saat unit test di JVM kita bisa menyuntikkan `FakeOrderRepository` tanpa perlu menyalakan server Laravel.

### Baris untuk Lampiran Laporan
- Android Task 5 (`android/task-5-order-list`): Implementasi `OrderRepository`, `MenuRepository`, `CategoryRepository`, `OrderListViewModel` dengan debounce 300 ms, `OrderListScreen` (S05 & S19), dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 6: Form pesanan baru dan ubah pesanan (S06)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-6-order-form`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/QuantityStepper.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/orders/{OrderFormViewModel,OrderFormScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/AppNavGraph.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/orders/OrderFormViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `OrderFormViewModel` mendukung dua mode lewat parameter `orderId: Long?`: mode baru (`null`) memanggil `orderRepository.create()`, sedangkan mode ubah (`orderId != null`) memuat isi pesanan lama terlebih dahulu dan memanggil `orderRepository.update()`.
2. Daftar kategori dan menu dimuat dari server; menu dengan `isAvailable == false` tampil pudar bertuliskan `"Habis"` dan diabaikan jika dicoba ditambah. Total porsi dan total rupiah dihitung otomatis dari `quantities`.
3. `isSubmitting` menjaga agar klik ganda pada tombol `"Simpan pesanan"` hanya mengirim satu request; bila server menolak 422 (misalnya salah satu menu baru saja habis), pilihan menu pengguna tetap dipertahankan dan pesan error tampil di bagian atas form.
4. `OrderFormScreen` mengikuti mockup S06 lengkap dengan filter chip kategori, kartu menu terpilih berwarna `Sambal100`, `QuantityStepper`, input pelanggan/HP/catatan opsional, dan bar total menempel di bawah layar.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa satu layar `OrderFormScreen` dipakai untuk buat pesanan baru sekaligus ubah pesanan?**
   Karena tampilan dan aturan validasinya identik — cukup membedakan lewat parameter `orderId: Long?` sehingga kode lebih ringkas dan tidak duplikat.
2. **Bagaimana cara mencegah pesanan tercatat dua kali jika karyawan tidak sengaja menekan "Simpan pesanan" dua kali cepat?**
   Di awal `save()`, `OrderFormViewModel` memeriksa `if (current.isSubmitting) return` lalu langsung mengubah `isSubmitting = true` (sekaligus menonaktifkan tombol dan menampilkan spinner di `PrimaryButton`), sehingga klik kedua diabaikan.
3. **Apa yang terjadi jika menu mendadak ditandai habis di HP lain saat form pesanan sedang dibuka?**
   Server menolak dengan 422 `errors.items` (`"<nama menu> sedang habis"`). `OrderFormViewModel` menampilkan pesan tersebut di banner merah tanpa menghapus `quantities` yang sudah dipilih agar karyawan tinggal mengurangi item yang habis lalu menyimpan ulang.

### Baris untuk Lampiran Laporan
- Android Task 6 (`android/task-6-order-form`): Pembuatan `QuantityStepper`, `OrderFormViewModel` (mode buat & ubah, proteksi double submit), `OrderFormScreen` (S06), dan 6 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 7: Detail pesanan, status, batal, pembayaran (S07–S10)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-7-order-detail`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/feature/orders/{PaymentCalculator,OrderDetailViewModel,PaymentSheet,OrderDetailScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/AppNavGraph.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/orders/{PaymentCalculatorTest,OrderDetailViewModelTest}.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `PaymentCalculator` menghitung kembalian (`null` jika nominal < total) dan saran nominal cepat (`Uang pas`, kelipatan Rp50.000 berikutnya, kelipatan Rp100.000 berikutnya tanpa duplikat) agar kasir tidak perlu mengetik lama saat warung ramai.
2. `OrderDetailViewModel` menentukan tombol aksi utama sesuai status (`Menunggu` → `"Mulai proses"`, `Diproses` → `"Tandai siap diambil"`, `Siap diambil` → `"Catat pembayaran"`, `Selesai`/`Dibatalkan` → tidak ada), mengizinkan batal hanya saat `pending`/`processing`, dan menyembunyikan tombol hapus untuk karyawan.
3. `PaymentSheet` (S08) menampilkan 3 metode bayar (`Tunai`, `QRIS`, `Transfer`), kolom nominal uang diterima + chip cepat + kotak kembalian hijau untuk tunai, sedangkan untuk `QRIS` dan `Transfer` otomatis mengirim nominal sama dengan `order.total`.
4. `OrderDetailScreen` (S07, S09, S10) menampilkan stepper progres 4 langkah, rincian pelanggan & item, rincian pembayaran setelah lunas + snackbar `"Pembayaran dicatat. Pesanan selesai."`, dan dialog konfirmasi batal `"Batalkan pesanan #...?"`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana `PaymentCalculator.quickAmounts()` bekerja untuk nominal yang sudah kelipatan Rp50.000?**
   Rumusnya `((total / 50_000) + 1) * 50_000` dan `((total / 100_000) + 1) * 100_000` lalu `.distinct()`, sehingga untuk total Rp50.000 muncul pilihan `[50.000 (Uang pas), 100.000]` tanpa tombol kembar.
2. **Kenapa untuk QRIS dan Transfer kolom uang diterima tidak ditampilkan?**
   Karena pembayaran non-tunai selalu dibayar pas sesuai total pesanan tanpa kembalian, sehingga UI lebih ringkas dan menghindari kesalahan ketik kasir.
3. **Kenapa tombol hapus pesanan tetap perlu dijaga server dengan 403 padahal sudah disembunyikan di Android untuk karyawan?**
   Menyembunyikan tombol di UI hanya soal tampilan/UX; keamanan sesungguhnya tetap dijaga middleware `role:owner` di Laravel agar karyawan tidak bisa menghapus pesanan lewat Postman atau alat lain.

### Baris untuk Lampiran Laporan
- Android Task 7 (`android/task-7-order-detail`): Pembuatan `PaymentCalculator`, `OrderDetailViewModel`, `PaymentSheet` (S08), `OrderDetailScreen` (S07, S09, S10), dan 7 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 8: Daftar menu, ketersediaan, dan kategori (S11, S14)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-8-menu-list`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/MenuCard.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/menu/{MenuListViewModel,MenuListScreen,CategoryViewModel,CategorySheet}.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/AppNavGraph.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/menu/{MenuListViewModelTest,CategoryViewModelTest}.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `MenuCard` menampilkan foto 64dp (dipudarkan saat habis), nama, harga, label merah `"Habis"` bila tidak tersedia, serta sakelar (`Switch`) `Tersedia`/`Habis` yang bisa diakses pemilik maupun karyawan.
2. `MenuListViewModel` menerapkan pembaruan optimistik saat sakelar digeser: UI langsung berubah tanpa menunggu server, lalu jika pemanggilan API gagal (`Failure`), status dikembalikan ke semula sambil memunculkan snackbar error.
3. Pencarian menu memakai debounce 300 ms dan filter chip kategori langsung memanggil `GET /products?category_id=...`; untuk karyawan (`canManage == false`), tombol `"Kategori"`, `"+ Tambah menu"`, dan aksi tap ke ubah menu disembunyikan.
4. `CategorySheet` (S14) dan `CategoryViewModel` mengelola tambah, ubah, dan hapus kategori dalam bottom sheet; jika kategori masih berisi menu (409), pesan error tampil di dalam sheet tanpa mengubah daftar.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Apa maksud optimistic update pada tombol ketersediaan menu dan kenapa perlu revert saat gagal?**
   Saat sakelar digeser, state langsung diubah dulu supaya terasa responsif di tangan karyawan. Namun bila server gagal dihubungi, nilai sakelar dikembalikan lagi ke kondisi asli (`revert`) agar tampilan di HP tidak berbeda dengan data di server.
2. **Kenapa karyawan tetap bisa menggeser sakelar ketersediaan menu tetapi tidak bisa mengetuk kartu untuk mengubah menu?**
   Sesuai PRD F09 & F07, karyawan di dapur harus bisa cepat menandai menu yang habis tanpa mengganggu Ibu Siti, tetapi perubahan harga, nama, foto, atau penghapusan menu khusus pemilik.
3. **Kenapa daftar kategori di layar Menu dimuat ulang saat `CategorySheet` ditutup?**
   Agar perubahan kategori (tambah/ubah/hapus) yang baru saja dilakukan Ibu Siti di bottom sheet langsung terlihat di baris filter chip kategori pada layar Menu.

### Baris untuk Lampiran Laporan
- Android Task 8 (`android/task-8-menu-list`): Pembuatan `MenuCard`, `MenuListViewModel` (optimistic toggle + revert), `MenuListScreen` (S11), `CategoryViewModel` & `CategorySheet` (S14), dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 9: Tambah dan ubah menu dengan foto (S12, S13)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-9-menu-form`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/util/ImageCompressor.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/menu/{MenuFormViewModel,MenuFormScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/AppNavGraph.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/menu/MenuFormViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `ImageCompressor.compress(context, uri)` membaca dimensi gambar lebih dulu (`inJustDecodeBounds`) agar aman terhadap foto beresolusi besar, memperkecil sisi terpanjang ke maksimal 1280 px, lalu mengompres JPEG bertahap sampai ukuran file ≤ 1 MB sebelum dikirim sebagai multipart.
2. `MenuFormViewModel` mendukung mode tambah (`productId == null`) dan ubah (`productId != null`), memvalidasi nama, harga bertitik (`"14.000"` → `14000`), dan kategori dengan pesan persis kontrak API, serta memetakan error 422/409 dari server.
3. `MenuFormScreen` mengikuti mockup S12 (kotak pilih foto bergaris putus-putus + dropdown kategori + tombol `"Simpan menu"`) dan S13 (pratinjau foto + `"Ganti foto"` + sakelar `"Tersedia"` + `"Simpan perubahan"` + `"Hapus menu"` dengan dialog konfirmasi).
4. Pemilih foto memakai Android Photo Picker (`PickVisualMedia`) sehingga tidak perlu izin penyimpanan lawas (`READ_EXTERNAL_STORAGE`).

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa foto dikompres di HP sebelum diunggah ke Laravel?**
   Foto kamera HP modern sering berukuran 4–10 MB, padahal batas server 2 MB dan kebutuhan tampilan hanya 64dp–144dp. Kompresi ke ≤ 1 MB (maks 1280 px) mempercepat unggah di Wi-Fi warung dan menghemat penyimpanan server.
2. **Kenapa memakai Photo Picker (`PickVisualMedia`) daripada membuka galeri dengan `READ_EXTERNAL_STORAGE`?**
   Photo Picker adalah mekanisme resmi Android modern yang tidak memerlukan runtime permission penyimpanan tambahan dan bekerja otomatis dari Android 8 ke atas lewat AndroidX Activity Result.
3. **Apa yang terjadi ketika Ibu Siti mencoba menghapus menu yang sudah pernah dipesan?**
   Server mengembalikan 409 `"Menu sudah pernah dipesan, tandai habis saja"`. `MenuFormViewModel` menampilkannya di banner merah tanpa menutup halaman agar Ibu Siti bisa langsung menggeser sakelar `"Tersedia"` menjadi nonaktif lalu menekan `"Simpan perubahan"`.

### Baris untuk Lampiran Laporan
- Android Task 9 (`android/task-9-menu-form`): Implementasi `ImageCompressor` (≤ 1 MB, 1280 px), `MenuFormViewModel`, `MenuFormScreen` (S12 & S13) dengan `PickVisualMedia`, dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 10: Laporan penjualan (S15)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-10-report`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/feature/report/{ReportRepository,ReportViewModel,SalesBarChart,ReportScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer.kt,navigation/AppNavGraph.kt}`
  - `android/app/src/test/java/com/seporsi/app/feature/report/ReportViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `ReportRepository` memanggil `GET /reports/sales?period=daily|weekly|monthly` dan `ReportViewModel` mengubahnya menjadi `ReportContent` siap tampil: rentang tanggal Bahasa Indonesia, total pendapatan Rupiah, 5 menu terlaris (baris pertama bertanda `highlight = true` untuk bintang `Kunyit500`), dan 3 baris metode bayar urut `Tunai`, `QRIS`, `Transfer`.
2. Saat periode belum memiliki penjualan (`totalRevenue == 0` dan `topProducts` kosong), layar tetap berstatus `UiState.Success` dengan angka `Rp0` dan pesan `"Belum ada penjualan pada periode ini"` (bukan error).
3. `SalesBarChart` digambar langsung memakai Compose `Canvas` (tanpa library grafik pihak ketiga): 4 garis bantu horizontal warna `Garis`, batang solid warna `Sambal600` bersudut membulat tanpa gradasi, serta label sumbu X di bawah batang.
4. `ReportScreen` mengikuti mockup S15 dengan pemilih tab `Harian` / `Mingguan` / `Bulanan` yang langsung meminta ulang laporan dari server saat diganti.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa grafik batang digambar pakai Compose `Canvas` daripada memasang library grafik pihak ketiga?**
   Sesuai aturan arsitektur `04-android.md` (tanpa library UI pihak ketiga) dan `05-design-system.md`. Dengan `Canvas`, tinggi setiap batang cukup dihitung dari rasio `point.revenue / maxRevenue * canvasHeight` sehingga ringan, konsisten dengan warna tema, dan mudah dijelaskan.
2. **Bagaimana `SalesBarChart` mencegah pembagian dengan nol ketika semua batang bernilai 0?**
   Nilai maksimum memakai `.coerceAtLeast(1L)` dan batang dengan `revenue <= 0L` dilewati (`return@forEachIndexed`), sehingga tidak pernah terjadi `ArithmeticException` atau `NaN`.
3. **Kenapa pada periode bulanan (31 batang) tidak semua label angka 1–31 dicetak rapat?**
   Untuk menghindari teks bertumpuk di layar HP yang sempit, saat jumlah titik > 14 label hanya ditampilkan pada tanggal 1, kelipatan 5, dan tanggal terakhir. Sejak review akhir (PR #22), kelipatan 5 yang terlalu dekat dengan tanggal terakhir dilewati, jadi bulan 31 hari menampilkan 1, 5, 10, 15, 20, 25, 31 (angka 30 tidak lagi menempel pada 31), sedangkan harian (08–21) dan mingguan (Sen–Min) menampilkan seluruh label.

### Baris untuk Lampiran Laporan
- Android Task 10 (`android/task-10-report`): Pembuatan `ReportRepository`, `ReportViewModel`, grafik `Canvas` `SalesBarChart`, `ReportScreen` (S15), dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 11: Lainnya, kelola pengguna, dan keluar (S16, S17)

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-11-more-users`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/feature/more/{UserRepository,UserViewModel,MoreScreen,UserManagementScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/{AppContainer.kt,navigation/AppNavGraph.kt}`
  - `android/app/src/test/java/com/seporsi/app/feature/more/UserViewModelTest.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md`

### Cara kerjanya
1. `MoreScreen` (S16) menampilkan kartu profil dengan avatar inisial, nama, peran (`Pemilik`/`Karyawan`), tombol `"Keluar"` dengan konfirmasi dialog, dan kartu menu khusus pemilik (`Laporan penjualan`, `Kelola pengguna`, `Kategori menu` via `CategorySheet`) yang disembunyikan sepenuhnya untuk karyawan.
2. `UserViewModel` memuat daftar pengguna dari `GET /users` dan menandai `canEdit = false` untuk baris akun yang sedang login (`user.id == selfId`) sehingga akun pemilik sendiri tampil sebagai lencana `"Pemilik"` + `"Akun Anda"` tanpa dropdown ubah peran atau tombol hapus.
3. Untuk akun lain, `UserManagementScreen` (S17) menyediakan dropdown peran (`Pemilik`/`Karyawan`) dan tombol hapus dengan dialog konfirmasi yang menghapus baris langsung dari daftar setelah server merespons 200.
4. `UserViewModel.logout()` memakai blok `try { authRepository.logout() } finally { sessionStore.clear() }` sehingga walaupun server sedang mati atau HP terputus dari Wi-Fi, sesi lokal tetap dibersihkan dan pengguna langsung kembali ke layar Masuk.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa saat logout `sessionStore.clear()` ditaruh di blok `finally`?**
   Jika server sedang mati atau tidak satu Wi-Fi, `authRepository.logout()` akan gagal. Tanpa `finally`, pengguna akan terjebak tidak bisa keluar dari akunnya; dengan `finally`, token lokal selalu terhapus dan aplikasi kembali ke layar Masuk.
2. **Kenapa baris akun sendiri di `UserManagementScreen` tidak menampilkan tombol ubah peran dan hapus?**
   Agar pemilik tidak salah klik menurunkan peran atau menghapus akunnya sendiri, sekaligus selaras dengan aturan 409 di backend `UserController`.
3. **Kenapa setelah semua layar selesai tidak ada lagi layar placeholder di `AppNavGraph`?**
   Seluruh 13 rute (`login`, `register`, `dashboard`, `orders`, `orders/new`, `orders/{id}/edit`, `orders/{id}`, `menu`, `menu/new`, `menu/{id}/edit`, `report`, `more`, `users`) sudah terhubung ke layar dan ViewModel masing-masing sesuai `04-android.md`.

### Baris untuk Lampiran Laporan
- Android Task 11 (`android/task-11-more-users`): Pembuatan `UserRepository`, `UserViewModel`, `MoreScreen` (S16), `UserManagementScreen` (S17), penyambungan akhir `AppNavGraph`, dan 4 unit test dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest`.

---

## Android Task 12: APK dan uji black-box

- **Tanggal:** 2026-12-20
- **Branch:** `android/task-12-apk`
- **File dibuat/diubah:**
  - `android/README.md` (panduan konfigurasi `local.properties`, unit test, build & instal APK, dan daftar skenario uji black-box T01–T18)
  - `android/Seporsi.apk` (dihasilkan dari `./gradlew assembleDebug`, 18,64 MB, diabaikan oleh `.gitignore` sehingga tidak di-commit)
  - `docs/superpowers/plans/2026-12-19-android-app.md` (Langkah 1, 2, 4 dicentang; Langkah 3 T01–T18 dibiarkan untuk uji manual di HP asli)

### Cara kerjanya
1. Seluruh 52 unit test Android (17 kelas tes) dijalankan lewat `./gradlew testDebugUnitTest` dan seluruh 56 tes fitur backend (`php artisan test`, 281 assertions) dipastikan lulus 100%.
2. `./gradlew assembleDebug` membangun `android/app/build/outputs/apk/debug/app-debug.apk`, lalu disalin ke `android/Seporsi.apk` siap pakai untuk instalasi di HP maupun berkas pengumpulan tugas besar.
3. `android/README.md` merangkum cara menyetel `api.base.url` untuk emulator (`10.0.2.2`) maupun HP asli (`<IP-laptop>`), perintah build/tes/instal, serta ringkasan 18 skenario black-box T01–T18.
4. Langkah 3 (menjalankan uji black-box T01–T18 di HP asli bersama server laptop dan menyimpan tangkapan layar ke `docs/screenshots/`) dibiarkan belum dicentang karena memerlukan perangkat fisik dan pengambilan tangkapan layar manual.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa file `Seporsi.apk` tidak di-commit ke GitHub tetapi tetap disiapkan di folder lokal?**
   Berkas biner hasil build (`*.apk`, `build/`, `vendor/`) tidak dimasukkan ke Git agar repositori tetap ringan dan bersih (sesuai `.gitignore`), lalu disertakan saat pengemasan ZIP pengumpulan akhir (`TUBES_<Kelompok>_<Kelas>.zip`).
2. **Apa perbedaan pengujian unit (`testDebugUnitTest`) dan pengujian black-box (T01–T18)?**
   Pengujian unit menguji logika kode secara terisolasi di JVM (format Rupiah/tanggal, `safeApiCall`, validasi, ViewModel, kalkulator kembalian) tanpa HP, sedangkan uji black-box T01–T18 memverifikasi alur nyata dari sudut pandang pengguna di HP asli yang terhubung ke server Laravel + MySQL.
3. **Apa yang harus diubah jika aplikasi dijalankan di HP asli dibanding emulator?**
   Ganti `api.base.url` di `android/local.properties` dari `http://10.0.2.2:8000/api/` menjadi `http://<IP-WiFi-laptop>:8000/api/`, ubah `APP_URL=http://<IP-WiFi-laptop>:8000` di `backend/.env`, jalankan server dengan `--host=0.0.0.0`, dan bangun ulang APK.

### Baris untuk Lampiran Laporan
- Android Task 12 (`android/task-12-apk`): Penulisan panduan `android/README.md`, verifikasi seluruh 52 unit test Android dan 56 tes Laravel, serta build `Seporsi.apk` dibantu AI (uji manual T01–T18 di HP asli dilakukan oleh anggota kelompok).

---

## Review akhir: perbaikan bug setelah semua task (PR #22)

- **Tanggal:** 2026-12-20
- **Branch:** `fix/review-akhir`
- **File dibuat/diubah:**
  - `backend/app/Http/Controllers/OrderController.php`, `backend/tests/Feature/OrderTest.php`
  - `android/app/src/main/java/com/seporsi/app/core/network/SafeApiCall.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/orders/{OrderFormViewModel,OrderFormScreen,OrderDetailScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/menu/MenuFormViewModel.kt`
  - `android/app/src/main/java/com/seporsi/app/core/util/ImageCompressor.kt`
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/QuantityStepper.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/report/SalesBarChart.kt`
  - `android/app/src/main/java/com/seporsi/app/navigation/AppNavGraph.kt`
  - `android/app/src/test/java/com/seporsi/app/{core/network/SafeApiCallTest,feature/orders/OrderFormViewModelTest,feature/menu/MenuFormViewModelTest}.kt`
  - `docs/postman/seporsi.postman_collection.json`

### Cara kerjanya
1. **Filter tanggal pesanan.** `GET /orders?date=abc` dulu langsung diberikan ke `CarbonImmutable::parse` sehingga server error 500. Sekarang `date` divalidasi dulu (`nullable`, `date_format:Y-m-d`), jadi format salah dijawab 422 `"Format tanggal harus YYYY-MM-DD"`. Tes baru: `test_list_orders_rejects_invalid_date`.
2. **Form tidak hilang saat HP diputar.** Layar memanggil `load()` lagi setiap kali dibuat ulang (misalnya saat rotasi), dan isian pengguna tertimpa data dari server. `OrderFormViewModel` dan `MenuFormViewModel` sekarang punya penanda `formLoaded`, jadi `load()` kedua tidak melakukan apa-apa. Tes baru: `load_again_after_rotation_keeps_filled_form` dan `load_again_after_rotation_keeps_edited_form`.
3. **Permintaan yang dibatalkan bukan error.** `safeApiCall` dulu menangkap semua `Exception`, termasuk `CancellationException` yang muncul saat coroutine dibatalkan (misalnya pengguna mengetik pencarian baru). Akibatnya layar bisa menampilkan "Server tidak dapat dihubungi" padahal server baik-baik saja. Sekarang `CancellationException` dilempar ulang. Tes baru: `cancelled_call_is_not_reported_as_failure`.
4. **Foto kamera tidak miring.** Kamera HP menyimpan arah foto di data EXIF, dan data itu hilang saat foto dikompres ulang ke JPEG. `ImageCompressor` sekarang membaca `TAG_ORIENTATION` dengan `ExifInterface` lalu memutar bitmap memakai `Matrix` sebelum dikompres.
5. **Perbaikan tampilan dan navigasi:**
   - `AppNavGraph` menandai inset sistem sudah terpakai (`consumeWindowInsets`) sehingga jarak di bawah status bar tidak dobel.
   - Pindah tab memakai `popUpTo(Routes.DASHBOARD)`, jadi tombol Back dari tab mana pun kembali ke Beranda.
   - Sesi hanya dibaca dari satu sumber (`loaded.session`).
   - Dialog konfirmasi dibuat lebih lebar supaya teks tombol tidak terpotong.
   - Tombol +/- di `QuantityStepper` punya area sentuh minimal 48dp.
   - Label tanggal 30 dan 31 di grafik bulanan tidak lagi bertumpuk.
   - Saat mengubah pesanan, menu yang sudah dipilih lalu berubah menjadi habis tetap bisa dikurangi dan ditandai "· Habis".
6. **Postman.** Urutan request disusun ulang supaya **Run collection** berjalan berurutan di database baru (`migrate:fresh --seed`): logout tidak lagi mematikan token yang masih dipakai, dan pesanan dibuat sebelum request yang membutuhkannya.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa tanggal yang salah harus dijawab 422, bukan dibiarkan error 500?**
   Input dari pengguna bisa salah, dan itu kesalahan input, bukan kerusakan server. Kode 422 dengan pesan yang jelas sesuai kontrak API dan bisa langsung ditampilkan aplikasi. Error 500 seharusnya hanya muncul untuk masalah di server.
2. **Kenapa isian form hilang saat HP diputar, padahal datanya disimpan di ViewModel?**
   ViewModel memang tetap hidup saat rotasi, tetapi layarnya dibuat ulang dan memanggil `load()` lagi lewat `LaunchedEffect`. Penanda `formLoaded` memastikan data dari server hanya dipasang sekali, sehingga isian pengguna yang ada di ViewModel tidak tertimpa.
3. **Apa itu `CancellationException`, dan kenapa harus dilempar ulang?**
   Coroutine dibatalkan dengan melempar `CancellationException`, misalnya saat `viewModelScope` dihentikan atau pencarian lama diganti pencarian baru. Kalau exception itu ditangkap dan dianggap gagal, pembatalan tidak berjalan semestinya dan pengguna melihat pesan error palsu.
4. **Bagaimana memastikan perbaikan ini benar-benar memperbaiki bug?**
   Untuk bug tanggal, rotasi, dan pembatalan, tes ditulis dulu dan dipastikan **gagal** pada kode lama, baru kodenya diperbaiki sampai tes lulus. Hasil akhir: 57 tes backend dan 55 tes Android lulus. Perbaikan tampilan dicek langsung di emulator.

### Baris untuk Lampiran Laporan
- Review akhir (`fix/review-akhir`, PR #22): Pemeriksaan seluruh PR, perbaikan 4 bug logika beserta 4 tes baru, perbaikan tampilan dan navigasi Android, serta penyusunan ulang koleksi Postman dibantu AI lalu diverifikasi dengan `php artisan test`, `./gradlew testDebugUnitTest`, uji koleksi Postman, dan uji di emulator.

---

## Uji black-box T01–T18 di HP asli dan perbaikan bug yang ditemukan

- **Tanggal:** 2026-12-21
- **Branch:** `test/uji-black-box-hp`
- **File dibuat/diubah:**
  - `docs/screenshots/README.md` (tabel hasil T01–T18) dan 71 tangkapan layar `docs/screenshots/T*.png`
  - `android/app/src/main/java/com/seporsi/app/feature/auth/{LoginViewModel,LoginScreen}.kt`
  - `android/app/src/test/java/com/seporsi/app/feature/auth/LoginViewModelTest.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/orders/{OrderFormScreen,OrderDetailScreen}.kt`
  - `docs/superpowers/plans/2026-12-19-android-app.md` (Android Task 12 langkah 3 dicentang)

### Cara kerjanya
1. Aplikasi dijalankan di HP vivo (Android 12) lewat kabel USB dengan `adb reverse tcp:8000 tcp:8000`, terhubung ke server Laravel dan MySQL di laptop. Ke-18 skenario dijalankan berurutan sebagai pemilik dan karyawan, dan hasilnya dicocokkan juga dengan isi database.
2. **Bug 1, error login lama setelah registrasi:** setelah daftar akun, aplikasi kembali ke halaman Masuk yang masih memakai `LoginViewModel` lama, sehingga pesan "Email atau password salah" dari percobaan sebelumnya ikut tampil. `resetForm()` mengosongkan state saat pesan "Akun berhasil dibuat, silakan masuk" ditampilkan.
3. **Bug 2, simpan pesanan kosong seolah tidak bereaksi:** pesan "Pilih minimal satu menu" berada di item pertama `LazyColumn`, sedangkan pengguna biasanya sedang di bagian bawah (kolom nama pelanggan). `OrderFormScreen` sekarang memakai `rememberLazyListState()` dan `animateScrollToItem(0)` setiap kali ada error.
4. **Bug 3, label urutan status tidak sejajar:** lingkaran tahap yang belum dicapai berukuran 18dp, sedangkan tahap lain 22dp, sehingga label "Selesai" naik 4dp. Baris lingkaran di `OrderProgressStepper` sekarang tingginya tetap 22dp.
5. Kondisi yang sulit dibuat secara manual direkayasa dari laptop: skeleton (T15) dengan server tiruan yang tidak pernah menjawab, server mati (T18) dengan menutup port, dan token dicabut (T16) dengan menghapus baris di `personal_access_tokens`.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Bagaimana cara HP asli memanggil server di laptop lewat USB?**
   `adb reverse tcp:8000 tcp:8000` meneruskan port 8000 di HP ke port 8000 di laptop lewat kabel. Aplikasi cukup memakai `http://127.0.0.1:8000/api/`, tanpa bergantung pada Wi-Fi atau firewall.
2. **Kenapa bug error login lama tidak tertangkap oleh tes unit sebelumnya?**
   Tes lama hanya menguji `LoginViewModel` dan `RegisterViewModel` secara terpisah. Bug-nya muncul dari alur navigasi: halaman Masuk tidak dibuat ulang setelah kembali dari Daftar. Uji black-box di HP yang menemukannya, lalu perilaku yang benar dikunci dengan tes `reset_form_after_register_clears_old_error`.
3. **Bagaimana membuktikan token yang dicabut membuat aplikasi kembali ke halaman Masuk?**
   Token dihapus langsung dari database. Permintaan berikutnya dijawab 401, `SessionStore` dikosongkan, dan `AppNavGraph` yang mengamati sesi membawa pengguna ke halaman Masuk (`T16d`).

### Baris untuk Lampiran Laporan
- Uji black-box T01–T18 (`docs/screenshots/`): Pelaksanaan 18 skenario di HP asli lewat ADB, pengambilan 71 tangkapan layar, serta perbaikan 3 bug (error login lama, pesan pesanan kosong tidak terlihat, label urutan status) dibantu AI lalu diverifikasi dengan `./gradlew testDebugUnitTest` (56 tes lulus) dan uji ulang di HP.

---

## Format titik ribuan saat mengetik nominal

- **Tanggal:** 2026-12-21
- **Branch:** `fix/format-ribuan`
- **File dibuat/diubah:**
  - `android/app/src/main/java/com/seporsi/app/core/util/{Rupiah,ThousandsTransformation}.kt`
  - `android/app/src/main/java/com/seporsi/app/core/ui/components/SeporsiTextField.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/menu/{MenuFormViewModel,MenuFormScreen}.kt`
  - `android/app/src/main/java/com/seporsi/app/feature/orders/PaymentSheet.kt`
  - `android/app/src/test/java/com/seporsi/app/{core/util/RupiahTest,feature/menu/MenuFormViewModelTest}.kt`
  - `docs/screenshots/README.md`, gambar baru `T07e` dan `T13g`, serta `T05h`, `T06a`, `T13c` (notifikasi pribadi ditutup)

### Cara kerjanya
1. Masalahnya: kolom Harga dan Uang diterima menampilkan "4.000" kalau nilainya dari server atau tombol cepat, tetapi "5000" kalau diketik sendiri. Tampilan jadi tidak konsisten.
2. Isi kolom sekarang selalu angka saja (`"5000"`). Karakter selain angka dibuang di `onPriceChange` dan di `onValueChange` lembar pembayaran.
3. `Rupiah.groupDigits("5000")` menghasilkan `"5.000"`. `ThousandsTransformation` (sebuah `VisualTransformation`) memakainya untuk mengubah **tampilan** saja, sedangkan nilai yang disimpan dan dikirim ke API tetap angka.
4. `OffsetMapping` di transformasi itu menerjemahkan posisi kursor antara teks asli dan teks bertitik. Tanpa itu, kursor akan melompat saat titik bertambah.
5. `SeporsiTextField` mendapat parameter `visualTransformation` (bawaan: tanpa transformasi), sehingga kolom lain tidak berubah.

### Pertanyaan yang mungkin ditanyakan dosen
1. **Kenapa tidak langsung menyimpan teks "5.000" di state?**
   Kalau teksnya diubah setiap kali mengetik, Compose tidak tahu posisi kursor yang benar dan kursor bisa pindah ke tengah angka. `VisualTransformation` memisahkan nilai (angka) dari tampilan (bertitik), cara yang disarankan Compose untuk format seperti ini.
2. **Apa yang dikirim ke server?**
   Tetap angka tanpa titik. Harga dikirim sebagai `"14000"` (diuji oleh `price_accepts_dotted_input`), sedangkan uang diterima diubah dengan `Rupiah.parse` menjadi `Long`.

### Baris untuk Lampiran Laporan
- Format titik ribuan saat mengetik nominal: `ThousandsTransformation` dan `Rupiah.groupDigits` dibantu AI, lalu diverifikasi dengan `./gradlew testDebugUnitTest` (58 tes lulus) dan dicoba di HP (`T07e`, `T13g`).
