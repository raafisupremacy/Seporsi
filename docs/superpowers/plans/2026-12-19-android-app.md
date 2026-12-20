# Aplikasi Android Seporsi — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking. Agen tanpa skill tersebut: kerjakan task berurutan, satu task satu branch, jalankan `./gradlew testDebugUnitTest` sebelum commit.

**Goal:** Aplikasi Android Kotlin "Seporsi" dengan 20 layar/kondisi sesuai mockup, terhubung ke REST API Seporsi, memakai MVVM.

**Architecture:** Compose Screen hanya menampilkan `StateFlow` dari ViewModel; ViewModel memanggil Repository; Repository memanggil `ApiService` (Retrofit) lewat `safeApiCall` yang mengembalikan `ApiResult`. Sesi (token + user) di DataStore, disuntik ke OkHttp lewat `AuthInterceptor`. DI manual lewat `AppContainer`.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Navigation Compose, Lifecycle ViewModel, Retrofit + Gson, OkHttp, DataStore Preferences, Coil, JUnit4, kotlinx-coroutines-test, MockWebServer. minSdk 26, targetSdk 35, package `com.seporsi.app`.

**Spec:** `docs/spec/04-android.md` (arsitektur), `docs/spec/02-api-contract.md` (data), `docs/spec/05-design-system.md` (tampilan), `docs/spec/01-prd.md` (fitur), mockup di `docs/mockups/`.

## Global Constraints

- Semua warna, ukuran, dan gaya teks hanya dari `05-design-system.md`; tema terang saja; tanpa dynamic color.
- Semua teks UI Bahasa Indonesia persis seperti mockup; uang `Rp15.000`, waktu `12.40`, tanggal `Sab, 19 Des 2026`.
- Base URL dari `BuildConfig.API_BASE_URL` (`local.properties` → `api.base.url`), tidak ditulis di kode.
- Setiap layar daftar punya kondisi memuat (S18), gagal (S20), dan kosong (S19).
- `Failure.code == 401` di mana pun → `SessionStore.clear()` → kembali ke Masuk.
- Fitur khusus pemilik disembunyikan untuk `employee` (tetap dijaga server dengan 403).
- Maksimal satu tombol `PrimaryButton` per layar.
- Setiap task: tes unit untuk logika (ViewModel, util), pengecekan visual terhadap mockup yang disebut, commit.

## Review Focus

- Server mati atau HP beda Wi-Fi → setiap layar menampilkan "Server tidak dapat dihubungi" + "Coba lagi", aplikasi tidak force close. Tes `safeApiCall` di Task 2, tampilan di setiap task layar daftar.
- Token kedaluwarsa atau akun dihapus pemilik saat karyawan sedang memakai aplikasi → kembali ke Masuk tanpa crash. Tes di Task 3.
- Tombol simpan ditekan dua kali cepat (pesanan, pembayaran) → hanya satu request. Tes `isSubmitting` di Task 6 dan Task 7.
- Nominal uang dengan titik ribuan diketik pengguna ("50.000") → terbaca 50000. Tes `Rupiah.parse` di Task 1.
- Menu berubah habis setelah form pesanan dibuka → server menolak 422, pesan per menu ditampilkan, pilihan tidak hilang. Tes di Task 6.

---

### Task 1: Proyek, tema, dan util format

**Files:**
- Create: proyek Android di `android/` (Empty Activity Compose, package `com.seporsi.app`), `core/ui/theme/{Color,Type,Dimens,Theme}.kt`, `res/font/plus_jakarta_sans_*.ttf`, `core/util/Rupiah.kt`, `core/util/DateFormat.kt`, `res/xml/network_security_config.xml`
- Modify: `app/build.gradle.kts` (dependensi, `buildConfigField API_BASE_URL`), `AndroidManifest.xml` (INTERNET, `networkSecurityConfig`, `android:name=".SeporsiApp"`)
- Test: `app/src/test/java/com/seporsi/app/core/util/RupiahTest.kt`, `DateFormatTest.kt`

**Interfaces:**
- Produces: `object Rupiah { fun format(value: Long): String; fun parse(input: String): Long? }`; `object DateFormat { fun time(iso: String): String; fun date(iso: String): String; fun dateOnly(yyyyMmDd: String): String }`; `SeporsiTheme { }` dan objek warna/dimensi dengan nama persis dari `05-design-system.md`.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun format_uses_dot_thousands_without_space() {
    assertEquals("Rp15.000", Rupiah.format(15000))
    assertEquals("Rp1.245.000", Rupiah.format(1245000))
    assertEquals("Rp0", Rupiah.format(0))
}
@Test fun parse_accepts_dots_and_prefix() {
    assertEquals(50000L, Rupiah.parse("50.000"))
    assertEquals(50000L, Rupiah.parse("Rp 50.000"))
    assertNull(Rupiah.parse(""))
    assertNull(Rupiah.parse("abc"))
}
@Test fun date_and_time_in_indonesian() {
    assertEquals("12.40", DateFormat.time("2026-12-19T12:40:00+07:00"))
    assertEquals("Sab, 19 Des 2026", DateFormat.date("2026-12-19T12:40:00+07:00"))
    assertEquals("Sab, 19 Des 2026", DateFormat.dateOnly("2026-12-19"))
}
```
- [x] **Step 2: Jalankan** `./gradlew testDebugUnitTest` → FAIL.
- [x] **Step 3: Implementasi** util (pakai `java.time`, `Locale("id","ID")` untuk nama hari/bulan singkat), tema, dan konfigurasi proyek.
- [x] **Step 4: Jalankan** → PASS; aplikasi kosong terpasang di emulator dengan latar `#FFF8F1`.
- [x] **Step 5: Commit** `feat(android): proyek, tema seporsi, util format`

---

### Task 2: Lapisan jaringan dan sesi

**Files:**
- Create: `core/network/ApiService.kt`, `ApiEnvelope.kt`, `ApiResult.kt`, `SafeApiCall.kt`, `AuthInterceptor.kt`, `dto/*.kt` (UserDto, LoginDto, CategoryDto, ProductDto, OrderDto, OrderItemDto, TransactionDto, DashboardDto, SalesReportDto + body request), `core/session/SessionStore.kt`, `SeporsiApp.kt`, `AppContainer.kt`
- Test: `app/src/test/.../core/network/SafeApiCallTest.kt` (MockWebServer)

**Interfaces:**
- Produces:
  - `data class ApiEnvelope<T>(val status: String, val message: String, val data: T?, val errors: Map<String, List<String>>?)`
  - `ApiResult` dan `UiState` persis seperti `04-android.md`.
  - `suspend fun <T> safeApiCall(call: suspend () -> Response<ApiEnvelope<T>>): ApiResult<T>`
  - `ApiService`: satu fungsi `suspend` per endpoint kontrak, mengembalikan `Response<ApiEnvelope<…>>`; endpoint 11/12 memakai `@Multipart` dengan `RequestBody`/`MultipartBody.Part` (12 lewat `@POST("products/{id}")` + part `_method=PUT`).
  - `class SessionStore(context) { val session: Flow<Session?>; suspend fun save(token: String, user: UserDto); suspend fun clear() }`, `data class Session(val token: String, val user: UserDto)`; `val UserDto.isOwner: Boolean get() = role == "owner"`.
  - `AppContainer` menyediakan `apiService`, `sessionStore`, dan repository yang ditambahkan task berikutnya.

- [x] **Step 1: Tulis tes yang gagal** (MockWebServer, Retrofit menunjuk `server.url("/api/")`):

```kotlin
@Test fun success_envelope_maps_to_success() // body {"status":"success","message":"Berhasil masuk","data":{"token":"t","user":{...}}} → Success, data.token == "t", message == "Berhasil masuk"
@Test fun validation_error_maps_field_errors() // 422 {"status":"error","message":"Data yang dikirim belum valid","errors":{"price":["Harga harus lebih dari 0"]}} → Failure(422), fieldErrors["price"] == listOf("Harga harus lebih dari 0")
@Test fun unauthorized_keeps_code_401() // 401 envelope → Failure.code == 401, message "Sesi berakhir, silakan masuk lagi"
@Test fun network_failure_maps_to_code_zero() // server.shutdown() lalu panggil → Failure(0, "Server tidak dapat dihubungi")
@Test fun non_json_error_body_falls_back() // 500 body "<html>" → Failure(500, "Terjadi kesalahan pada server")
@Test fun auth_interceptor_adds_bearer_and_accept_headers() // takeRequest().getHeader("Authorization") == "Bearer t", "Accept" == "application/json"
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Commit** `feat(android): retrofit, safeApiCall, sesi datastore`

---

### Task 3: Masuk, daftar, dan navigasi sesi (S01, S02)

**Files:**
- Create: `core/util/Validators.kt`, `feature/auth/{AuthRepository,LoginViewModel,RegisterViewModel,LoginScreen,RegisterScreen}.kt`, `core/ui/components/{PrimaryButton,SecondaryButton,SeporsiTextField}.kt`, `navigation/{Routes,AppNavGraph}.kt`, `core/ui/components/SeporsiBottomBar.kt`
- Test: `ValidatorsTest.kt`, `LoginViewModelTest.kt`, `RegisterViewModelTest.kt` (repository palsu `FakeAuthRepository`)

**Interfaces:**
- Produces: `object Validators { fun email(v: String): String?; fun password(v: String): String?; fun required(v: String, label: String): String? }` (null = valid; pesan: `"Format email belum benar"`, `"Password minimal 8 karakter"`, `"$label wajib diisi"`); `interface AuthRepository { suspend fun login(email: String, password: String): ApiResult<LoginDto>; suspend fun register(name: String, email: String, password: String, confirmation: String): ApiResult<UserDto>; suspend fun logout() }`; `SeporsiTextField(value, onValueChange, label, error: String?, …)`; route constants di `Routes`.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun validators_messages() // email("andi@seporsi") == "Format email belum benar"; email("andi@seporsi.test") == null; password("1234567") == "Password minimal 8 karakter"
@Test fun login_success_saves_session() // Fake mengembalikan Success → sessionStore.save dipanggil dengan token "t"; state.loggedIn == true
@Test fun login_failure_shows_server_message() // Failure(401,"Email atau password salah") → state.errorMessage == "Email atau password salah", state.isLoading == false
@Test fun login_validates_before_calling_server() // email kosong → state.emailError == "Email wajib diisi", repository tidak dipanggil
@Test fun register_maps_field_errors() // Failure(422, fieldErrors email=["Email sudah digunakan"]) → state.emailError == "Email sudah digunakan"
@Test fun register_success_emits_navigate_to_login_with_message() // pesan "Akun berhasil dibuat, silakan masuk"
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S01-masuk.png` dan `S02-daftar.png`; `AppNavGraph` membuka `dashboard` (placeholder) jika sesi ada, `login` jika tidak; saat `SessionStore.clear()` dipanggil dari mana pun, aplikasi kembali ke `login` dan backstack dibersihkan.
- [x] **Step 6: Commit** `feat(auth): layar masuk, daftar, dan navigasi sesi`

---

### Task 4: Komponen bersama dan Beranda (S03, S04, S18, S20)

**Files:**
- Create: `core/ui/components/{StatusChip,OrderCard,LoadingSkeleton,ErrorState,EmptyState}.kt`, `core/ui/OrderStatus.kt`, `feature/dashboard/{DashboardRepository,DashboardViewModel,DashboardScreen}.kt`
- Test: `OrderStatusTest.kt`, `DashboardViewModelTest.kt`

**Interfaces:**
- Produces: `enum class OrderStatus(val api: String, val label: String) { PENDING("pending","Menunggu"), PROCESSING("processing","Diproses"), READY("ready","Siap diambil"), COMPLETED("completed","Selesai"), CANCELLED("cancelled","Dibatalkan"); companion object { fun from(api: String): OrderStatus } }`; `StatusChip(status: OrderStatus)`; `OrderCard(order: OrderDto, onClick)`; `ErrorState(message, onRetry)`; `EmptyState(icon, title, body, actionLabel?, onAction?)`; `LoadingSkeleton(count: Int)`.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun status_labels() // OrderStatus.from("ready").label == "Siap diambil"; from("cancelled").label == "Dibatalkan"
@Test fun dashboard_owner_shows_sales() // Success dengan sales_today 1245000, session owner → state.salesText == "Rp1.245.000"
@Test fun dashboard_employee_has_no_sales() // sales_today null, session employee → state.salesText == null
@Test fun dashboard_error_then_retry() // Failure(0,…) → UiState.Error; retry() → Loading lalu Success
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S03`, `S04`, `S18`, `S20`; bottom bar 4 tab berfungsi (tab lain placeholder).
- [x] **Step 6: Commit** `feat(dashboard): komponen bersama dan beranda`

---

### Task 5: Daftar pesanan (S05, S19)

**Files:**
- Create: `feature/orders/{OrderRepository,OrderListViewModel,OrderListScreen}.kt`, `feature/menu/{MenuRepository,CategoryRepository}.kt` (interface + implementasi Retrofit; UI menu dibuat di Task 8)
- Test: `OrderListViewModelTest.kt`

**Interfaces:**
- Produces: `interface OrderRepository { suspend fun list(status: String?, search: String?, date: String?): ApiResult<List<OrderDto>>; suspend fun get(id: Long): ApiResult<OrderDto>; suspend fun create(body: OrderBody): ApiResult<OrderDto>; suspend fun update(id: Long, body: OrderBody): ApiResult<OrderDto>; suspend fun updateStatus(id: Long, status: String): ApiResult<OrderDto>; suspend fun delete(id: Long): ApiResult<Unit>; suspend fun pay(id: Long, method: String, amount: Long): ApiResult<OrderDto> }`, `data class OrderBody(val customerName: String?, val customerPhone: String?, val notes: String?, val items: List<OrderItemBody>)`.
  - `interface MenuRepository { suspend fun list(search: String?, categoryId: Long?, availableOnly: Boolean): ApiResult<List<ProductDto>>; suspend fun get(id: Long): ApiResult<ProductDto>; suspend fun setAvailability(id: Long, available: Boolean): ApiResult<ProductDto>; suspend fun save(id: Long?, form: MenuForm, image: File?): ApiResult<ProductDto>; suspend fun delete(id: Long): ApiResult<Unit> }` dan `data class MenuForm(val name: String, val price: String, val categoryId: Long?, val description: String, val isAvailable: Boolean)`.
  - `interface CategoryRepository { suspend fun list(): ApiResult<List<CategoryDto>>; suspend fun create(name: String): ApiResult<CategoryDto>; suspend fun update(id: Long, name: String): ApiResult<CategoryDto>; suspend fun delete(id: Long): ApiResult<Unit> }`.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun filter_chip_passes_status() // selectStatus(OrderStatus.READY) → repository.list dipanggil dengan status "ready"
@Test fun search_is_debounced_300ms() // ketik "r","ri","rina" dalam 100ms → hanya 1 panggilan dengan "rina" setelah advanceTimeBy(300)
@Test fun empty_result_shows_empty_state_with_query() // list kosong, query "Joko" → state.empty == true, state.emptyTitle == "Tidak ada pesanan untuk \"Joko\""
@Test fun clear_search_reloads() // clearSearch() → query "" dan list dipanggil ulang tanpa search
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S05` dan `S19`; tarik ke bawah untuk memuat ulang.
- [x] **Step 6: Commit** `feat(orders): daftar pesanan, filter, pencarian`

---

### Task 6: Form pesanan baru dan ubah pesanan (S06)

**Files:**
- Create: `core/ui/components/QuantityStepper.kt`, `feature/orders/{OrderFormViewModel,OrderFormScreen}.kt`
- Test: `OrderFormViewModelTest.kt`

**Interfaces:**
- Consumes: `MenuRepository.list(search = null, categoryId, availableOnly = false)` dan `CategoryRepository.list()` dari Task 5; `OrderRepository` dari Task 5.
- Produces: `OrderFormViewModel(orderId: Long?)` — `null` untuk pesanan baru.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun quantities_drive_total() // tambah Nasi ayam goreng 2×, Es teh manis 1× → state.totalText == "Rp34.000", state.totalQuantity == 3
@Test fun unavailable_menu_cannot_be_added() // add(Nasi ikan habis) → quantity tetap 0
@Test fun save_requires_at_least_one_item() // save() tanpa item → state.error == "Pilih minimal satu menu", repository tidak dipanggil
@Test fun save_sends_body_once_even_if_tapped_twice() // save(); save() cepat → repository.create dipanggil 1×
@Test fun server_422_keeps_selection_and_shows_message() // Failure(422, fieldErrors items=["Nasi ikan sedang habis"]) → pilihan tetap, state.error berisi pesan itu
@Test fun edit_mode_loads_existing_items() // orderId 128 → state berisi item dan catatan pesanan 128; save memanggil update, bukan create
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S06`; bar total menempel di bawah; setelah simpan pindah ke Detail pesanan.
- [x] **Step 6: Commit** `feat(orders): form pesanan baru dan ubah`

---

### Task 7: Detail pesanan, status, batal, pembayaran (S07–S10)

**Files:**
- Create: `feature/orders/{OrderDetailViewModel,OrderDetailScreen,PaymentSheet,PaymentCalculator}.kt`
- Test: `OrderDetailViewModelTest.kt`, `PaymentCalculatorTest.kt`

**Interfaces:**
- Produces: `object PaymentCalculator { fun change(total: Long, amount: Long): Long?; fun quickAmounts(total: Long): List<Long> }` (`change` null bila amount < total; `quickAmounts` = `[total, kelipatan 50.000 berikutnya, kelipatan 100.000 berikutnya]` tanpa duplikat dan tanpa nilai ≤ total kecuali yang pertama); `OrderDetailViewModel.primaryAction: StateFlow<PrimaryAction?>` dengan `PrimaryAction(label, …)`.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun change_and_quick_amounts() // change(30000, 50000) == 20000; change(30000, 20000) == null; quickAmounts(30000) == listOf(30000, 50000, 100000); quickAmounts(50000) == listOf(50000, 100000)
@Test fun primary_action_per_status() // pending → "Mulai proses"; processing → "Tandai siap diambil"; ready → "Catat pembayaran"; completed/cancelled → null
@Test fun cancel_allowed_only_pending_or_processing() // canCancel true untuk pending/processing, false lainnya
@Test fun employee_cannot_see_delete() // session employee → canDelete false; owner → true
@Test fun pay_success_shows_snackbar_and_completed() // pay("cash", 50000) Success → state.order.status "completed", snackbar "Pembayaran dicatat. Pesanan selesai."
@Test fun pay_twice_sends_one_request() // pay dipanggil 2× cepat → repository.pay 1×
@Test fun transfer_and_qris_use_total_as_amount() // pilih "qris" → amount yang dikirim == total
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S07`, `S08` (bottom sheet), `S09` (snackbar), `S10` (dialog "Batalkan pesanan #126?" dengan tombol "Kembali" dan "Batalkan pesanan").
- [x] **Step 6: Commit** `feat(orders): detail, status, batal, pembayaran`

---

### Task 8: Daftar menu, ketersediaan, dan kategori (S11, S14)

**Files:**
- Create: `core/ui/components/MenuCard.kt`, `feature/menu/{MenuListViewModel,MenuListScreen,CategorySheet,CategoryViewModel}.kt`
- Test: `MenuListViewModelTest.kt`, `CategoryViewModelTest.kt`

**Interfaces:**
- Consumes: `MenuRepository` dan `CategoryRepository` dari Task 5.

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun toggle_availability_is_optimistic_and_reverts_on_failure() // toggle → item langsung habis; Failure → kembali tersedia, pesan error tampil
@Test fun category_chip_filters() // pilih kategori Minuman → list dipanggil dengan categoryId Minuman
@Test fun employee_hides_owner_actions() // session employee → state.canManage == false
@Test fun delete_category_conflict_shows_message() // Failure(409,"Kategori masih dipakai menu, pindahkan atau hapus menunya dulu") → pesan tampil, daftar tidak berubah
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi visual** terhadap `S11` dan `S14`.
- [x] **Step 6: Commit** `feat(menu): daftar menu, ketersediaan, kategori`

---

### Task 9: Tambah dan ubah menu dengan foto (S12, S13)

**Files:**
- Create: `feature/menu/{MenuFormViewModel,MenuFormScreen}.kt`, `core/util/ImageCompressor.kt`
- Test: `MenuFormViewModelTest.kt`

**Interfaces:**
- Consumes: `MenuRepository.save`, `MenuForm` dari Task 5.
- Produces: `ImageCompressor.compress(context, uri): File` (JPEG, sisi terpanjang maks 1280 px, ukuran ≤ 1 MB).

- [x] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun validation_messages_match_contract() // name kosong → "Nama menu wajib diisi"; price "0" → "Harga harus lebih dari 0"; categoryId null → "Pilih kategori dulu"
@Test fun price_accepts_dotted_input() // price "14.000" → dikirim 14000
@Test fun edit_mode_prefills_and_calls_save_with_id() // id 1 → form terisi "Nasi ayam goreng"; save → repository.save(1, …)
@Test fun delete_conflict_suggests_mark_unavailable() // Failure(409, "Menu sudah pernah dipesan, tandai habis saja") → pesan tampil, tetap di layar
```
- [x] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [x] **Step 5: Verifikasi manual**: pilih foto 5 MB dari galeri → terunggah (server menerima, ukuran file di `storage/app/public/products` ≤ 1 MB); visual terhadap `S12` dan `S13`.
- [x] **Step 6: Commit** `feat(menu): tambah dan ubah menu dengan foto`

---

### Task 10: Laporan penjualan (S15)

**Files:**
- Create: `feature/report/{ReportRepository,ReportViewModel,ReportScreen,SalesBarChart}.kt`
- Test: `ReportViewModelTest.kt`

**Interfaces:**
- Produces: `SalesBarChart(points: List<ChartPointDto>)` digambar dengan Compose `Canvas` (batang `Sambal600`, garis bantu `Garis`, tanpa gradasi).

- [ ] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun switching_period_requests_report() // pilih "Mingguan" → repository dipanggil dengan "weekly"
@Test fun maps_totals_and_payment_rows() // total_revenue 1245000 → "Rp1.245.000"; by_payment_method → 3 baris urut Tunai, QRIS, Transfer
@Test fun top_product_first_row_has_star() // state.topProducts[0].highlight == true, lainnya false
@Test fun empty_period_shows_zero_not_error() // total 0, top_products [] → state Success dengan teks "Belum ada penjualan pada periode ini"
```
- [ ] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [ ] **Step 5: Verifikasi visual** terhadap `S15`.
- [ ] **Step 6: Commit** `feat(report): laporan penjualan dan grafik`

---

### Task 11: Lainnya, kelola pengguna, dan keluar (S16, S17)

**Files:**
- Create: `feature/more/{UserRepository,UserViewModel,MoreScreen,UserManagementScreen}.kt`
- Test: `UserViewModelTest.kt`

- [ ] **Step 1: Tulis tes yang gagal**

```kotlin
@Test fun own_account_has_no_actions() // baris dengan id == session.user.id → canEdit false
@Test fun change_role_updates_row() // changeRole(2, "owner") Success → baris 2 role "owner"
@Test fun delete_user_removes_row_after_confirm() // delete(3) Success → baris 3 hilang
@Test fun logout_clears_session_even_if_server_fails() // repository.logout Failure(0) → sessionStore.clear dipanggil
```
- [ ] **Step 2–4:** jalankan → FAIL, implementasi, jalankan → PASS.
- [ ] **Step 5: Verifikasi visual** terhadap `S16` dan `S17`; karyawan tidak melihat Laporan, Kelola pengguna, dan Kategori menu.
- [ ] **Step 6: Commit** `feat(more): lainnya, kelola pengguna, keluar`

---

### Task 12: APK dan uji black-box

**Files:**
- Modify: `android/README.md` (cara set `api.base.url`, build, instal)

- [ ] **Step 1:** `./gradlew testDebugUnitTest` → semua PASS.
- [ ] **Step 2:** `./gradlew assembleDebug`; salin `app/build/outputs/apk/debug/app-debug.apk` sebagai `Seporsi.apk` untuk pengumpulan (jangan di-commit).
- [ ] **Step 3:** Jalankan 18 skenario T01–T18 di laporan Bab 5 di HP asli dengan server laptop; isi kolom Status dan simpan tangkapan layar di `docs/screenshots/`.
- [ ] **Step 4: Commit** `docs(android): panduan build dan hasil uji`
