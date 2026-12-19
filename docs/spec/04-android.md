# 04 — Arsitektur aplikasi Android

## Teknologi

| Bagian | Pilihan |
| --- | --- |
| Bahasa | Kotlin |
| UI | Jetpack Compose + Material 3 (tema dari `05-design-system.md`) |
| Arsitektur | MVVM: Screen → ViewModel (StateFlow) → Repository → ApiService |
| Jaringan | Retrofit + OkHttp + Gson |
| Sesi | DataStore Preferences |
| Gambar | Coil; pemilih foto: Photo Picker (`PickVisualMedia`) |
| Navigasi | Navigation Compose |
| DI | Manual (`AppContainer` di kelas `SeporsiApp`), tanpa Hilt |
| Tes | JUnit4, kotlinx-coroutines-test, OkHttp MockWebServer |
| minSdk / targetSdk | 26 / 35 |
| Package | `com.seporsi.app` |

Versi library: pakai versi stabil yang disarankan Android Studio saat proyek dibuat. Catat versi akhirnya di laporan Bab 4.1.

## Struktur paket

```
com.seporsi.app
├── SeporsiApp.kt              // Application, membuat AppContainer
├── AppContainer.kt            // membuat ApiService, SessionStore, semua Repository
├── MainActivity.kt            // setContent { SeporsiTheme { AppNavGraph() } }
├── core
│   ├── network                // ApiService, ApiEnvelope, ApiResult, safeApiCall, AuthInterceptor, dto/
│   ├── session                // SessionStore (token, user)
│   ├── ui/theme               // Color.kt, Type.kt, Dimens.kt, Theme.kt
│   ├── ui/components          // StatusChip, PrimaryButton, SecondaryButton, SeporsiTextField,
│   │                          // OrderCard, MenuCard, QuantityStepper, LoadingSkeleton,
│   │                          // ErrorState, EmptyState, SeporsiBottomBar
│   └── util                   // Rupiah.kt, DateFormat.kt, Validators.kt
├── navigation                 // Routes.kt, AppNavGraph.kt
└── feature
    ├── auth                   // LoginScreen, RegisterScreen, AuthViewModel, AuthRepository
    ├── dashboard              // DashboardScreen, DashboardViewModel, DashboardRepository
    ├── orders                 // OrderListScreen, OrderFormScreen, OrderDetailScreen, PaymentSheet,
    │                          // OrderListViewModel, OrderFormViewModel, OrderDetailViewModel, OrderRepository
    ├── menu                   // MenuListScreen, MenuFormScreen, CategorySheet,
    │                          // MenuListViewModel, MenuFormViewModel, MenuRepository, CategoryRepository
    ├── report                 // ReportScreen, ReportViewModel, SalesBarChart, ReportRepository
    └── more                   // MoreScreen, UserManagementScreen, UserViewModel, UserRepository
```

## Pola yang wajib diikuti

**Hasil pemanggilan API**

```kotlin
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T, val message: String) : ApiResult<T>
    data class Failure(val code: Int, val message: String, val fieldErrors: Map<String, List<String>> = emptyMap()) : ApiResult<Nothing>
}
```
`safeApiCall` mengubah respons menjadi `ApiResult`: 2xx → `Success`; 4xx/5xx → `Failure` dengan `message` dari body (amplop API); `IOException` → `Failure(code = 0, message = "Server tidak dapat dihubungi")`.

**State layar**

```kotlin
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
```
Setiap layar daftar menampilkan: `Loading` → `LoadingSkeleton` (mockup S18), `Error` → `ErrorState` dengan tombol "Coba lagi" (S20), daftar kosong → `EmptyState` (S19).

**Sesi dan 401**: `AuthInterceptor` menambah header `Authorization` dari `SessionStore`. Setiap `Failure` dengan `code == 401` membuat ViewModel memanggil `SessionStore.clear()`; `AppNavGraph` mengamati sesi dan kembali ke Masuk saat token hilang.

**Base URL**: diambil dari `local.properties` (`api.base.url=http://10.0.2.2:8000/api/`) ke `BuildConfig.API_BASE_URL`. HTTP polos diizinkan lewat `res/xml/network_security_config.xml` (`cleartextTrafficPermitted="true"`). Jangan menulis IP di kode.

## Navigasi

| Route | Layar | Bottom bar |
| --- | --- | --- |
| `login`, `register` | S01, S02 | Tidak |
| `dashboard` | S03/S04 (pilih berdasarkan `role`) | Ya |
| `orders` | S05 | Ya |
| `orders/new`, `orders/{id}/edit` | S06 | Tidak |
| `orders/{id}` | S07, S08 (sheet), S09, S10 (dialog) | Tidak |
| `menu` | S11, S14 (sheet) | Ya |
| `menu/new`, `menu/{id}/edit` | S12, S13 | Tidak |
| `report` | S15 (pemilik) | Tidak |
| `more` | S16 | Ya |
| `users` | S17 (pemilik) | Tidak |

Start destination: `dashboard` jika ada token tersimpan, selain itu `login`. Menu Laporan, Kelola pengguna, Kategori, tombol Tambah/Ubah/Hapus menu, dan Hapus pesanan disembunyikan untuk `employee`.
