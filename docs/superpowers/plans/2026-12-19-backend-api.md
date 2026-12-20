# Backend API Seporsi — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking. Agen tanpa skill tersebut: kerjakan task berurutan, satu task satu branch, jalankan semua tes sebelum commit.

**Goal:** REST API Laravel + MySQL untuk aplikasi Seporsi: 25 endpoint sesuai kontrak, autentikasi token Sanctum, dua peran, respons JSON seragam.

**Architecture:** Laravel standar: route `routes/api.php` → middleware `auth:sanctum` dan `role:owner` → controller tipis per sumber daya → Form Request untuk validasi → Eloquent model → API Resource untuk bentuk JSON. Satu helper `ApiResponse` membungkus semua respons ke amplop `{status, message, data}`; exception handler membungkus 401/403/404/422/500 ke amplop yang sama.

**Tech Stack:** PHP 8.2+, Laravel 11 atau lebih baru, Laravel Sanctum, MySQL 8 / MariaDB (XAMPP atau Laragon), PHPUnit (tes memakai SQLite in-memory bawaan Laravel).

**Spec:** `docs/spec/02-api-contract.md` (utama), `docs/spec/03-database.md`, `docs/spec/01-prd.md`.

## Global Constraints

- Semua respons memakai amplop dari `02-api-contract.md` § Amplop respons; pesan persis seperti tertulis di kontrak.
- Uang selalu integer rupiah di JSON; kolom DECIMAL di database.
- Zona waktu `config/app.php` `timezone` = `Asia/Jakarta`; tanggal-waktu ISO 8601 dengan offset.
- Role: `owner`, `employee`; registrasi selalu `employee`.
- Status pesanan: `pending`, `processing`, `ready`, `completed`, `cancelled`; transisi hanya sesuai tabel endpoint 19; `ready → completed` hanya lewat endpoint 21.
- Foto di disk `public`, folder `products/`, maks 2048 KB, jpg/jpeg/png/webp; `php artisan storage:link` wajib.
- Nama tabel dan kolom persis seperti `03-database.md`.
- Setiap task: tes fitur di `tests/Feature/`, semua tes lulus (`php artisan test`) sebelum commit.

## Review Focus

- Karyawan memanggil endpoint pemilik (laporan, hapus pesanan, kelola pengguna, ubah menu) → 403 dengan amplop, bukan HTML. Tes di Task 3 dan setiap task sumber daya.
- Pesanan berisi menu yang sedang habis atau `product_id` dobel → 422 dengan pesan jelas, tidak ada pesanan setengah jadi di database. Tes di Task 6.
- Harga menu dinaikkan setelah pesanan dibuat → total pesanan lama dan laporan tidak ikut berubah. Tes di Task 6 dan Task 8.
- Mencatat pembayaran dua kali atau sebelum pesanan siap → 409, tidak ada transaksi ganda. Tes di Task 7.
- Laporan periode tanpa transaksi → angka 0 dan `by_payment_method` tetap memuat tiga kunci, bukan error. Tes di Task 8.

---

### Task 1: Proyek Laravel, Sanctum, dan amplop respons

**Files:**
- Create: `backend/` (proyek Laravel baru), `backend/app/Support/ApiResponse.php`
- Modify: `backend/bootstrap/app.php` (routing API, alias middleware, render exception), `backend/config/app.php` (timezone), `backend/.env.example`
- Test: `backend/tests/Feature/ApiEnvelopeTest.php`

**Interfaces:**
- Produces: `App\Support\ApiResponse::success(mixed $data, string $message = 'Berhasil', int $code = 200): JsonResponse` dan `ApiResponse::error(string $message, int $code, array $errors = []): JsonResponse` (kunci `errors` hanya ditulis bila tidak kosong). Semua task berikutnya memakai keduanya.

- [x] **Step 1: Buat proyek** di folder `backend/`: `composer create-project laravel/laravel backend`, lalu `php artisan install:api` (memasang Sanctum dan `routes/api.php`). Set `APP_TIMEZONE`/`timezone` ke `Asia/Jakarta`, `.env.example` berisi `DB_CONNECTION=mysql`, `DB_DATABASE=seporsi`, `APP_URL=http://10.0.2.2:8000`.

- [x] **Step 2: Tulis tes yang gagal**

```php
public function test_unauthenticated_request_returns_json_envelope(): void
{
    $this->getJson('/api/dashboard')
        ->assertStatus(401)
        ->assertExactJson(['status' => 'error', 'message' => 'Sesi berakhir, silakan masuk lagi']);
}

public function test_unknown_route_returns_404_envelope(): void
{
    $this->getJson('/api/tidak-ada')
        ->assertStatus(404)
        ->assertJson(['status' => 'error', 'message' => 'Data tidak ditemukan']);
}
```
Tambahkan route sementara `Route::middleware('auth:sanctum')->get('/dashboard', fn () => ApiResponse::success(null));` supaya tes pertama punya target.

- [x] **Step 3: Jalankan** `php artisan test --filter=ApiEnvelopeTest` → FAIL (respons default Laravel).

- [x] **Step 4: Implementasi** `ApiResponse` dan di `bootstrap/app.php` `->withExceptions()` render `AuthenticationException` (401), `AuthorizationException`/`AccessDeniedHttpException` (403), `ModelNotFoundException`/`NotFoundHttpException` (404), `ValidationException` (422 dengan `errors`), dan `Throwable` lain (500, hanya jika `!config('app.debug')`) untuk request `api/*`, dengan pesan dari tabel kode di kontrak.

- [x] **Step 5: Jalankan tes** → PASS.

- [x] **Step 6: Commit** `git commit -m "feat(api): setup laravel, sanctum, dan amplop respons"`

---

### Task 2: Migrasi, model, dan seeder

**Files:**
- Create: migrasi untuk `categories`, `products`, `customers`, `orders`, `order_details`, `transactions`; ubah migrasi `users` (tambah `role`, hapus `email_verified_at` dan `remember_token` tidak wajib); model `Category`, `Product`, `Customer`, `Order`, `OrderDetail`, `Transaction`; `database/seeders/DatabaseSeeder.php`
- Test: `backend/tests/Feature/SchemaSeederTest.php`

**Interfaces:**
- Produces: relasi `Category::products()`, `Product::category()`, `Product::orderDetails()`, `Order::items()` (hasMany OrderDetail), `Order::customer()`, `Order::user()`, `Order::transaction()` (hasOne), `OrderDetail::product()`, `User::orders()`. Konstanta `Order::STATUSES = ['pending','processing','ready','completed','cancelled']`, `Order::ACTIVE_STATUSES = ['pending','processing','ready']`. Cast: `price`, `total`, `subtotal`, `amount` → `decimal:2`; `is_available` → `boolean`; `order_date` → `datetime`.

- [x] **Step 1: Tulis tes yang gagal**

```php
public function test_seeder_creates_owner_employee_categories_and_menu(): void
{
    $this->seed();
    $this->assertDatabaseHas('users', ['email' => 'pemilik@seporsi.test', 'role' => 'owner']);
    $this->assertDatabaseHas('users', ['email' => 'karyawan@seporsi.test', 'role' => 'employee']);
    $this->assertSame(3, Category::count());
    $this->assertSame(7, Product::count());
    $this->assertEquals(15000, Product::where('name', 'Nasi ayam goreng')->value('price'));
}

public function test_deleting_category_with_products_is_restricted(): void
{
    $this->seed();
    $this->expectException(\Illuminate\Database\QueryException::class);
    Category::where('name', 'Minuman')->first()->delete();
}
```
Pastikan SQLite tes menegakkan foreign key (`DB_FOREIGN_KEYS=true` di `phpunit.xml` bila perlu).

- [x] **Step 2: Jalankan** → FAIL.
- [x] **Step 3: Implementasi** migrasi persis sesuai `03-database.md` (tipe, panjang, nullable, ON DELETE), model + relasi + cast, dan seeder sesuai tabel "Data awal".
- [x] **Step 4: Jalankan** `php artisan test` → PASS; lalu `php artisan migrate:fresh --seed` di MySQL lokal berhasil.
- [x] **Step 5: Ekspor** struktur + data dari phpMyAdmin ke `database/seporsi.sql` (timpa file lama) dan cek isinya setara dengan migrasi.
- [x] **Step 6: Commit** `feat(db): migrasi, model, dan seeder`

---

### Task 3: Autentikasi dan middleware peran

**Files:**
- Create: `app/Http/Controllers/AuthController.php`, `app/Http/Requests/RegisterRequest.php`, `app/Http/Requests/LoginRequest.php`, `app/Http/Middleware/EnsureRole.php`, `app/Http/Resources/UserResource.php`
- Modify: `routes/api.php`, `bootstrap/app.php` (alias `role`)
- Test: `tests/Feature/AuthTest.php`

**Interfaces:**
- Produces: alias middleware `role:owner`; `UserResource` → `{id, name, email, role}`; route group `auth:sanctum` yang dipakai semua task berikutnya.

- [x] **Step 1: Tulis tes yang gagal**

```php
public function test_register_creates_employee_without_returning_password(): void
{
    $this->postJson('/api/register', ['name' => 'Andi Pratama', 'email' => 'andi@seporsi.test',
        'password' => 'rahasia123', 'password_confirmation' => 'rahasia123'])
        ->assertCreated()
        ->assertJsonPath('data.role', 'employee')
        ->assertJsonMissingPath('data.password')
        ->assertJsonPath('message', 'Akun berhasil dibuat, silakan masuk');
}

public function test_register_rejects_duplicate_email_and_mismatched_confirmation(): void
{
    User::factory()->create(['email' => 'andi@seporsi.test']);
    $this->postJson('/api/register', ['name' => 'A', 'email' => 'andi@seporsi.test',
        'password' => 'rahasia123', 'password_confirmation' => 'beda12345'])
        ->assertStatus(422)
        ->assertJsonPath('errors.email.0', 'Email sudah digunakan')
        ->assertJsonPath('errors.password.0', 'Konfirmasi password tidak sama');
}

public function test_login_returns_token_and_user(): void
{
    $this->seed();
    $this->postJson('/api/login', ['email' => 'pemilik@seporsi.test', 'password' => 'password'])
        ->assertOk()->assertJsonStructure(['data' => ['token', 'user' => ['id', 'name', 'email', 'role']]])
        ->assertJsonPath('data.user.role', 'owner');
}

public function test_login_with_wrong_password_returns_401(): void
{
    $this->seed();
    $this->postJson('/api/login', ['email' => 'pemilik@seporsi.test', 'password' => 'salah'])
        ->assertStatus(401)->assertJsonPath('message', 'Email atau password salah');
}

public function test_logout_revokes_current_token(): void
{
    $this->seed();
    $token = $this->postJson('/api/login', ['email' => 'karyawan@seporsi.test', 'password' => 'password'])->json('data.token');
    $this->withToken($token)->postJson('/api/logout')->assertOk();
    $this->assertDatabaseCount('personal_access_tokens', 0);
}

public function test_employee_gets_403_on_owner_route(): void
{
    $this->seed();
    Sanctum::actingAs(User::where('role', 'employee')->first());
    $this->getJson('/api/users')->assertForbidden()
        ->assertJsonPath('message', 'Anda tidak punya akses ke fitur ini');
}
```
Untuk tes 403, daftarkan dulu `GET /users` di grup `role:owner` (controller-nya dibuat di Task 5; sementara boleh kembalikan `ApiResponse::success([])`).

- [x] **Step 2: Jalankan** → FAIL.
- [x] **Step 3: Implementasi** register (hash bcrypt via cast `hashed`), login (`Auth::attempt`, `createToken('android')`), logout (`currentAccessToken()->delete()`), `EnsureRole` (403 lewat `ApiResponse::error`). Pesan validasi Bahasa Indonesia di method `messages()` Form Request.
- [x] **Step 4: Jalankan** → PASS.
- [x] **Step 5: Commit** `feat(auth): register, login, logout, dan middleware peran`

---

### Task 4: Kategori dan menu (CRUD, pencarian, ketersediaan, foto)

**Files:**
- Create: `CategoryController`, `ProductController`, `CategoryRequest`, `ProductRequest`, `AvailabilityRequest`, `CategoryResource`, `ProductResource`
- Modify: `routes/api.php`
- Test: `tests/Feature/CategoryTest.php`, `tests/Feature/ProductTest.php`

**Interfaces:**
- Produces: `ProductResource` dengan `price` integer dan `image_url` (`Storage::disk('public')->url($image)` atau `null`); `CategoryResource` dengan `products_count` (`withCount('products')`). Dipakai Task 6 (nama menu) dan Android.

- [ ] **Step 1: Tulis tes yang gagal** (setiap tes memanggil `$this->seed()` dan `Sanctum::actingAs($owner)` kecuali disebut lain):

```php
// CategoryTest
test_owner_can_create_category()                      // POST {name:"Gorengan"} → 201, data.name "Gorengan", data.products_count 0
test_category_name_must_be_unique()                   // POST {name:"Minuman"} → 422, errors.name.0 "Nama kategori sudah ada"
test_deleting_category_with_products_returns_409()    // DELETE Minuman → 409, message "Kategori masih dipakai menu, pindahkan atau hapus menunya dulu"
test_employee_cannot_create_category()                // actingAs employee → 403
// ProductTest
test_list_products_supports_search_and_category()     // GET /products?search=nasi → 4 data; ?category_id=<Minuman> → 2 data; urut nama A–Z
test_list_products_available_filter()                 // set Nasi ikan is_available=false; GET ?available=1 → tidak memuat "Nasi ikan"
test_owner_creates_product_with_image()               // Storage::fake('public'); POST multipart name,price=14000,category_id,image=UploadedFile::fake()->image('a.jpg') → 201, data.price === 14000, file ada di disk
test_product_validation_messages()                    // POST price=0, tanpa category_id → 422, errors.price.0 "Harga harus lebih dari 0", errors.category_id.0 "Pilih kategori dulu"
test_update_product_via_post_method_spoofing_replaces_image()  // POST /products/{id} dengan _method=PUT dan image baru → 200, file lama hilang
test_employee_can_toggle_availability_but_not_edit()  // employee PUT /products/{id}/availability {is_available:false} → 200 data.is_available false; employee POST _method=PUT → 403
test_deleting_ordered_product_returns_409()           // buat OrderDetail untuk menu itu → DELETE → 409 "Menu sudah pernah dipesan, tandai habis saja"
```

- [ ] **Step 2: Jalankan** → FAIL.
- [ ] **Step 3: Implementasi** route: `GET categories`, `GET products`, `GET products/{product}`, `PUT products/{product}/availability` untuk semua; `POST/PUT/DELETE categories`, `POST products`, `PUT products/{product}`, `DELETE products/{product}` di grup `role:owner`. Simpan foto dengan `$request->file('image')->store('products', 'public')`.
- [ ] **Step 4: Jalankan** → PASS.
- [ ] **Step 5: Commit** `feat(menu): crud kategori dan menu, pencarian, ketersediaan, foto`

---

### Task 5: Kelola pengguna

**Files:**
- Create: `UserController`, `UpdateUserRoleRequest`
- Test: `tests/Feature/UserManagementTest.php`

- [ ] **Step 1: Tulis tes yang gagal**

```php
test_owner_lists_users_owner_first()          // GET /users → data[0].role "owner", sisanya urut nama
test_owner_changes_employee_role()            // PUT /users/{karyawan} {role:"owner"} → 200 data.role "owner"
test_owner_cannot_change_own_role()           // PUT /users/{diri sendiri} → 409 "Anda tidak bisa mengubah peran akun sendiri"
test_owner_cannot_delete_self()               // DELETE /users/{diri sendiri} → 409 "Anda tidak bisa menghapus akun sendiri"
test_deleting_user_keeps_orders_and_revokes_tokens()  // karyawan punya pesanan & token → DELETE → 200; orders.user_id null; token karyawan terhapus
```

- [ ] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [ ] **Step 5: Commit** `feat(users): kelola pengguna`

---

### Task 6: Pesanan (buat, daftar, detail, ubah isi)

**Files:**
- Create: `OrderController`, `StoreOrderRequest` (dipakai juga untuk update), `OrderResource`, `OrderItemResource`, `app/Services/OrderService.php`
- Test: `tests/Feature/OrderTest.php`

**Interfaces:**
- Produces: `OrderService::create(User $user, array $validated): Order` dan `OrderService::replaceItems(Order $order, array $validated): Order` (keduanya dalam `DB::transaction`, menghitung `subtotal` dan `total` dari harga menu saat itu, `firstOrCreate` pelanggan by `name`+`phone`). `OrderResource` sesuai bentuk Order di kontrak, termasuk `total_quantity` dan `transaction` (atau `null`). Dipakai Task 7 dan Task 8.

- [ ] **Step 1: Tulis tes yang gagal** (seed + actingAs karyawan):

```php
test_create_order_calculates_total_from_current_prices()
// POST items [{Nasi ayam goreng, 2}, {Es teh manis, 1}], customer_name "Bu Rina", notes "Tidak pedas"
// → 201, data.status "pending", data.total 34000, data.total_quantity 3, data.items.0.subtotal 30000, data.customer.name "Bu Rina", data.user.name "Karyawan Satu"

test_order_total_does_not_change_when_menu_price_changes()
// buat pesanan, lalu ubah harga Nasi ayam goreng jadi 17000 → GET /orders/{id} data.total tetap 34000

test_create_order_rejects_unavailable_product_without_partial_rows()
// Nasi ikan is_available=false; POST items [Nasi ikan] → 422, errors.items.0 "Nasi ikan sedang habis"; assertDatabaseCount('orders', 0)

test_create_order_rejects_empty_and_duplicate_items()
// items [] → 422 errors.items.0 "Pilih minimal satu menu"; items dengan product_id sama dua kali → 422

test_list_orders_defaults_to_today_and_sorts_active_first()
// buat 1 completed lalu 1 pending hari ini, 1 pending kemarin → GET /orders → 2 data, data.0.status "pending"

test_list_orders_search_by_customer_or_number()
// GET /orders?search=rina → memuat pesanan Bu Rina; ?search=%23{id} → tepat 1 pesanan itu

test_update_items_only_when_pending()
// PUT /orders/{id} items baru → 200 total baru; set status processing → PUT → 409 "Pesanan hanya bisa diubah saat Menunggu"
```

- [ ] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [ ] **Step 5: Commit** `feat(orders): buat, daftar, detail, ubah pesanan`

---

### Task 7: Status pesanan, hapus, dan pembayaran

**Files:**
- Create: `OrderStatusController` (atau method di `OrderController`), `UpdateOrderStatusRequest`, `TransactionController`, `StoreTransactionRequest`
- Test: `tests/Feature/OrderStatusTest.php`, `tests/Feature/TransactionTest.php`

**Interfaces:**
- Consumes: `OrderService`, `OrderResource` dari Task 6.
- Produces: `Order::canTransitionTo(string $status): bool` dengan tabel transisi dari kontrak endpoint 19.

- [ ] **Step 1: Tulis tes yang gagal**

```php
test_valid_status_transitions()            // pending→processing→ready masing-masing 200
test_invalid_transition_returns_409()      // pending→ready → 409 "Status pesanan tidak bisa diubah ke ready"; ready→completed → 409
test_cancel_from_processing()              // processing→cancelled → 200
test_only_owner_can_delete_order()         // employee DELETE → 403; owner DELETE → 200, order_details ikut hilang
test_cash_payment_completes_order_with_change()
// pesanan total 30000 status ready; POST transaction {cash, 50000} → 201, data.status "completed",
// data.transaction.amount 50000, data.transaction.change 20000, message "Pembayaran dicatat. Pesanan selesai."
test_qris_amount_is_stored_as_total()      // {qris, 999999} → data.transaction.amount 30000, change 0
test_payment_rejected_when_not_ready_or_already_paid()
// status processing → 409 "Pesanan belum siap dibayar"; bayar sukses lalu bayar lagi → 409 "Pesanan sudah dibayar"; assertDatabaseCount('transactions', 1)
test_payment_amount_less_than_total_returns_422()  // {cash, 20000} → 422 errors.amount.0 "Nominal kurang dari total"
```

- [ ] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [ ] **Step 5: Commit** `feat(orders): status pesanan, hapus, dan pembayaran`

---

### Task 8: Dashboard dan laporan penjualan

**Files:**
- Create: `DashboardController`, `ReportController`, `app/Services/SalesReportService.php`
- Modify: hapus route sementara `/dashboard` dari Task 1
- Test: `tests/Feature/DashboardTest.php`, `tests/Feature/ReportTest.php`

**Interfaces:**
- Produces: `SalesReportService::build(string $period, CarbonImmutable $date): array` mengembalikan array persis berbentuk `data` endpoint 22.

- [ ] **Step 1: Tulis tes yang gagal** (pakai `Carbon::setTestNow('2026-12-19 13:00:00')`):

```php
test_dashboard_for_owner_includes_sales_today()    // 2 completed (34000 + 30000), 1 pending, 1 cancelled → data.sales_today 64000, orders_today 4, status_counts.pending 1, active_orders count 1
test_dashboard_for_employee_hides_sales_today()    // actingAs employee → assertJsonMissingPath('data.sales_today')
test_daily_report_totals_and_chart()               // pesanan completed jam 12 dan 19 → total_revenue benar, chart punya 14 label "08".."21", batang "12" dan "19" > 0
test_weekly_report_range_is_monday_to_sunday()     // date=2026-12-19 (Sabtu) → start_date "2026-12-14", end_date "2026-12-20", chart.0.label "Sen"
test_monthly_report_has_one_bar_per_day()          // date=2026-12-19 → 31 batang, start "2026-12-01", end "2026-12-31"
test_report_counts_only_completed_and_uses_order_price() // ubah harga menu setelah selesai → revenue tetap dari order_details
test_empty_period_returns_zeros()                  // tanpa pesanan → total_revenue 0, top_products [], by_payment_method {cash:0, transfer:0, qris:0}
test_top_products_limited_to_five_sorted_by_quantity()
test_employee_cannot_open_report()                 // 403
```

- [ ] **Step 2–4:** jalankan → FAIL, implementasi (query agregat `SUM`/`GROUP BY` dengan rentang tanggal `startOfDay`/`endOfDay` zona Asia/Jakarta), jalankan → PASS.
- [ ] **Step 5: Commit** `feat(report): dashboard dan laporan penjualan`

---

### Task 9: Dokumentasi API dan uji manual

**Files:**
- Modify: `docs/postman/seporsi.postman_collection.json` (sudah ada kerangka 25 request; sesuaikan contoh respons dengan hasil nyata)
- Modify: `backend/README.md` (cara instal, `.env`, `migrate --seed`, `storage:link`, `serve --host=0.0.0.0`)

- [ ] **Step 1:** Jalankan server lokal, impor koleksi Postman, jalankan request "Login (pemilik)" (menyimpan token ke variabel koleksi otomatis), lalu jalankan semua request berurutan. Semua harus mengembalikan kode yang tertulis di nama request.
- [ ] **Step 2:** Simpan contoh respons nyata ("Save as example") untuk setiap request, ekspor koleksi, timpa file di `docs/postman/`.
- [ ] **Step 3:** `php artisan test` → semua PASS. Ekspor ulang `database/seporsi.sql`.
- [ ] **Step 4: Commit** `docs(api): postman collection dan panduan backend`
