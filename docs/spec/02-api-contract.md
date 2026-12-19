# 02 — Kontrak API Seporsi

Kontrak ini mengikat backend dan Android. Nama field, kode status, dan pesan di sini **tidak boleh diubah sepihak**. Kalau perlu berubah, ubah dokumen ini dulu lewat pull request, baru kodenya.

## Aturan umum

- Base URL: `http://10.0.2.2:8000/api` (emulator) atau `http://<IP-laptop>:8000/api` (HP, satu Wi-Fi). Jalankan server dengan `php artisan serve --host=0.0.0.0 --port=8000`.
- Header semua request: `Accept: application/json`. Endpoint terproteksi: `Authorization: Bearer <token>`.
- Zona waktu server: `Asia/Jakarta`. Tanggal-waktu dikirim ISO 8601 dengan offset, contoh `2026-12-19T12:40:00+07:00`. Tanggal saja: `YYYY-MM-DD`.
- Uang dikirim sebagai **integer rupiah** (`15000`), tidak pernah string atau desimal.
- Boolean dikirim sebagai `true`/`false`.
- Tidak ada paginasi. Daftar pesanan dibatasi per tanggal.

### Amplop respons

Berhasil:

```json
{ "status": "success", "message": "Menu berhasil ditambahkan", "data": { } }
```

Gagal:

```json
{ "status": "error", "message": "Data yang dikirim belum valid", "errors": { "price": ["Harga harus lebih dari 0"] } }
```

`errors` hanya ada pada 422. `data` pada respons gagal tidak dikirim.

| Kode | Kapan | `message` |
| --- | --- | --- |
| 200 | Berhasil membaca, mengubah, menghapus | sesuai endpoint |
| 201 | Berhasil membuat | sesuai endpoint |
| 401 | Token tidak ada / tidak valid; login gagal | `Sesi berakhir, silakan masuk lagi` (login gagal: `Email atau password salah`) |
| 403 | Peran tidak berhak | `Anda tidak punya akses ke fitur ini` |
| 404 | Data tidak ditemukan | `Data tidak ditemukan` |
| 409 | Aksi tidak sesuai keadaan data | sesuai endpoint |
| 422 | Validasi gagal | `Data yang dikirim belum valid` |
| 500 | Kesalahan server | `Terjadi kesalahan pada server` |

### Bentuk objek

**User**
```json
{ "id": 2, "name": "Andi Pratama", "email": "andi@seporsi.test", "role": "employee" }
```

**Category**
```json
{ "id": 1, "name": "Makanan utama", "products_count": 5 }
```

**Product**
```json
{
  "id": 1, "category_id": 1, "category": { "id": 1, "name": "Makanan utama" },
  "name": "Nasi ayam goreng", "price": 15000, "description": "Nasi putih dengan ayam goreng",
  "image_url": "http://10.0.2.2:8000/storage/products/abc123.jpg", "is_available": true
}
```
`image_url` bernilai `null` jika belum ada foto. URL dibentuk dari `APP_URL` di `.env`, jadi `APP_URL` harus sama dengan alamat yang dipakai HP.

**Order**
```json
{
  "id": 128,
  "order_date": "2026-12-19T12:40:00+07:00",
  "status": "processing",
  "total": 34000,
  "notes": "Tidak pedas, sambal dipisah",
  "customer": { "id": 7, "name": "Bu Rina", "phone": null },
  "user": { "id": 2, "name": "Andi Pratama" },
  "items": [
    { "id": 301, "product_id": 1, "product_name": "Nasi ayam goreng", "quantity": 2, "price": 15000, "subtotal": 30000 },
    { "id": 302, "product_id": 6, "product_name": "Es teh manis", "quantity": 1, "price": 4000, "subtotal": 4000 }
  ],
  "total_quantity": 3,
  "transaction": null
}
```
- `customer` dan `user` bisa `null`.
- `status`: `pending` | `processing` | `ready` | `completed` | `cancelled`.
- `transaction` setelah dibayar:
```json
{ "payment_method": "cash", "amount": 50000, "change": 20000, "payment_status": "paid", "paid_at": "2026-12-19T12:51:00+07:00" }
```

## Daftar endpoint

Akses: **Publik** (tanpa token), **Semua** (pemilik dan karyawan), **Pemilik** (`owner` saja).

| No. | Metode | Path | Akses |
| --- | --- | --- | --- |
| 1 | POST | `/register` | Publik |
| 2 | POST | `/login` | Publik |
| 3 | POST | `/logout` | Semua |
| 4 | GET | `/dashboard` | Semua |
| 5 | GET | `/categories` | Semua |
| 6 | POST | `/categories` | Pemilik |
| 7 | PUT | `/categories/{id}` | Pemilik |
| 8 | DELETE | `/categories/{id}` | Pemilik |
| 9 | GET | `/products` | Semua |
| 10 | GET | `/products/{id}` | Semua |
| 11 | POST | `/products` | Pemilik |
| 12 | PUT | `/products/{id}` | Pemilik |
| 13 | PUT | `/products/{id}/availability` | Semua |
| 14 | DELETE | `/products/{id}` | Pemilik |
| 15 | GET | `/orders` | Semua |
| 16 | GET | `/orders/{id}` | Semua |
| 17 | POST | `/orders` | Semua |
| 18 | PUT | `/orders/{id}` | Semua |
| 19 | PUT | `/orders/{id}/status` | Semua |
| 20 | DELETE | `/orders/{id}` | Pemilik |
| 21 | POST | `/orders/{id}/transaction` | Semua |
| 22 | GET | `/reports/sales` | Pemilik |
| 23 | GET | `/users` | Pemilik |
| 24 | PUT | `/users/{id}` | Pemilik |
| 25 | DELETE | `/users/{id}` | Pemilik |

## Autentikasi

### 1. POST /register
Body:
```json
{ "name": "Andi Pratama", "email": "andi@seporsi.test", "password": "rahasia123", "password_confirmation": "rahasia123" }
```
Validasi: `name` wajib, maks 100; `email` wajib, format email, unik (pesan: `Email sudah digunakan`); `password` wajib, min 8, `confirmed` (pesan: `Konfirmasi password tidak sama`).
Respons 201, `message`: `Akun berhasil dibuat, silakan masuk`, `data`: User (role selalu `employee`).

### 2. POST /login
Body: `{ "email": "...", "password": "..." }`
Respons 200, `message`: `Berhasil masuk`, `data`:
```json
{ "token": "1|AbCdEf...", "user": { "id": 1, "name": "Ibu Siti", "email": "pemilik@seporsi.test", "role": "owner" } }
```
Email/password salah: 401 `Email atau password salah`.

### 3. POST /logout
Menghapus token yang sedang dipakai. Respons 200, `message`: `Berhasil keluar`, `data`: `null`.

## Dashboard

### 4. GET /dashboard
Respons 200, `data` (hari ini, zona Asia/Jakarta):
```json
{
  "date": "2026-12-19",
  "orders_today": 90, "completed_today": 86, "cancelled_today": 4,
  "status_counts": { "pending": 3, "processing": 2, "ready": 1 },
  "sales_today": 1245000,
  "active_orders": [ /* Order, status pending|processing|ready, terbaru dulu, maks 5 */ ]
}
```
`sales_today` = jumlah `total` pesanan `completed` hari ini. Untuk karyawan field ini **tidak dikirim** (bukan `null`, dihilangkan).

## Kategori

### 5. GET /categories
`data`: array Category, urut nama A–Z.

### 6. POST /categories — 7. PUT /categories/{id}
Body `{ "name": "Minuman" }`. Validasi: wajib, maks 50, unik (pesan: `Nama kategori sudah ada`). Respons 201/200 dengan Category, `message`: `Kategori berhasil disimpan`.

### 8. DELETE /categories/{id}
Masih punya menu → 409 `Kategori masih dipakai menu, pindahkan atau hapus menunya dulu`. Berhasil → 200 `Kategori berhasil dihapus`, `data`: `null`.

## Menu (products)

### 9. GET /products
Query opsional: `search` (nama, tidak peka huruf besar), `category_id`, `available` (`1` hanya yang tersedia). `data`: array Product, urut nama A–Z.

### 10. GET /products/{id}
`data`: Product.

### 11. POST /products — 12. PUT /products/{id}
`multipart/form-data`. Field: `name` (wajib, maks 100), `price` (wajib, integer 1–10000000, pesan: `Harga harus lebih dari 0`), `category_id` (wajib, ada di tabel, pesan: `Pilih kategori dulu`), `description` (opsional, maks 500), `image` (opsional, jpg/jpeg/png/webp, maks 2048 KB, pesan: `Foto harus JPG, PNG, atau WEBP maksimal 2 MB`), `is_available` (opsional, default `true`).
Endpoint 12 dikirim sebagai **POST** dengan field `_method=PUT` (Laravel tidak membaca file dari request PUT multipart). Foto baru mengganti foto lama (file lama dihapus).
Respons 201/200 dengan Product, `message`: `Menu berhasil disimpan`.

### 13. PUT /products/{id}/availability
Body JSON `{ "is_available": false }`. Respons 200 dengan Product, `message`: `Ketersediaan menu diperbarui`.

### 14. DELETE /products/{id}
Pernah dipesan → 409 `Menu sudah pernah dipesan, tandai habis saja`. Berhasil → 200 `Menu berhasil dihapus`, foto ikut dihapus.

## Pesanan (orders)

### 15. GET /orders
Query opsional: `date` (default hari ini), `status` (salah satu dari 5 status), `search` (cocok sebagian dengan nama pelanggan, atau sama persis dengan id jika berupa angka; boleh diawali `#`).
`data`: array Order. Urutan: status aktif (`pending`, `processing`, `ready`) dulu, lalu `completed`, `cancelled`; dalam kelompok yang sama, `order_date` terbaru dulu.

### 16. GET /orders/{id}
`data`: Order.

### 17. POST /orders
Body JSON:
```json
{
  "customer_name": "Bu Rina", "customer_phone": null, "notes": "Tidak pedas",
  "items": [ { "product_id": 1, "quantity": 2 }, { "product_id": 6, "quantity": 1 } ]
}
```
Validasi: `items` wajib, minimal 1 (pesan: `Pilih minimal satu menu`); `items.*.product_id` ada; `items.*.quantity` integer 1–99; `product_id` tidak boleh duplikat dalam satu pesanan; `customer_name` opsional maks 100; `customer_phone` opsional maks 20; `notes` opsional maks 255.
Menu yang `is_available=false` → 422 dengan `errors.items`: `["<nama menu> sedang habis"]`.
Proses (dalam satu transaksi database): jika `customer_name` diisi, cari pelanggan dengan `name` + `phone` yang sama, buat baru jika tidak ada; `user_id` = pengguna yang login; `order_date` = sekarang; `status` = `pending`; setiap item menyimpan `price` saat ini dan `subtotal = price × quantity`; `total` = jumlah subtotal.
Respons 201 dengan Order, `message`: `Pesanan berhasil dibuat`.

### 18. PUT /orders/{id}
Body sama dengan 17; item lama diganti seluruhnya. Hanya saat `pending`, selain itu 409 `Pesanan hanya bisa diubah saat Menunggu`. Respons 200 dengan Order, `message`: `Pesanan berhasil diubah`.

### 19. PUT /orders/{id}/status
Body `{ "status": "processing" }`. Transisi yang diizinkan:

| Dari | Ke |
| --- | --- |
| `pending` | `processing`, `cancelled` |
| `processing` | `ready`, `cancelled` |

Transisi lain (termasuk ke `completed`) → 409 `Status pesanan tidak bisa diubah ke <status>`. Respons 200 dengan Order, `message`: `Status pesanan diperbarui`.

### 20. DELETE /orders/{id}
Pemilik saja. Detail dan transaksi ikut terhapus. Respons 200 `Pesanan berhasil dihapus`.

### 21. POST /orders/{id}/transaction
Body `{ "payment_method": "cash", "amount": 50000 }`. Validasi: `payment_method` salah satu `cash|transfer|qris`; `amount` integer wajib.
Aturan: pesanan harus `ready` (selain itu 409 `Pesanan belum siap dibayar`); sudah punya transaksi → 409 `Pesanan sudah dibayar`; `amount < total` → 422 `errors.amount`: `["Nominal kurang dari total"]`; untuk `transfer` dan `qris`, `amount` disimpan sama dengan `total` berapa pun yang dikirim.
Proses: buat transaksi `payment_status=paid`, ubah pesanan ke `completed`. Respons 201 dengan Order (berisi `transaction`), `message`: `Pembayaran dicatat. Pesanan selesai.`

## Laporan

### 22. GET /reports/sales
Query: `period` wajib `daily|weekly|monthly`; `date` opsional `YYYY-MM-DD` (default hari ini).
Rentang: `daily` = tanggal itu; `weekly` = Senin–Minggu yang memuat tanggal itu; `monthly` = bulan kalender tanggal itu.
`data`:
```json
{
  "period": "daily", "start_date": "2026-12-19", "end_date": "2026-12-19",
  "total_revenue": 1245000, "orders_completed": 86, "orders_cancelled": 4,
  "top_products": [ { "product_id": 1, "name": "Nasi ayam goreng", "quantity": 32, "revenue": 480000 } ],
  "by_payment_method": { "cash": 812000, "qris": 301000, "transfer": 132000 },
  "chart": [ { "label": "08", "revenue": 45000 } ]
}
```
- Hanya pesanan `completed` yang dihitung pendapatannya; `orders_cancelled` menghitung `cancelled`.
- `top_products`: 5 teratas berdasarkan `quantity`, nama diambil dari menu.
- `by_payment_method`: jumlah `orders.total` per metode; ketiga kunci selalu ada (0 jika kosong).
- `chart`: `daily` → 14 batang jam `08`–`21`; `weekly` → 7 batang `Sen`,`Sel`,`Rab`,`Kam`,`Jum`,`Sab`,`Min`; `monthly` → satu batang per tanggal (`1`..`31`).

## Pengguna

### 23. GET /users
`data`: array User, pemilik dulu lalu nama A–Z.

### 24. PUT /users/{id}
Body `{ "role": "owner" }` (`owner|employee`). Mengubah akun sendiri → 409 `Anda tidak bisa mengubah peran akun sendiri`. Respons 200 User, `message`: `Peran pengguna diperbarui`.

### 25. DELETE /users/{id}
Menghapus akun sendiri → 409 `Anda tidak bisa menghapus akun sendiri`. Token pengguna itu ikut dihapus; pesanannya tetap ada dengan `user` = `null`. Respons 200 `Pengguna berhasil dihapus`.
