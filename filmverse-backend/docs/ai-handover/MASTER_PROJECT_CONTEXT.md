# MASTER PROJECT CONTEXT — FilmVerse

## Overview
FilmVerse adalah aplikasi katalog film dengan fitur pembelian tiket bioskop.
Monorepo dua project:
- **filmverse-backend/** — Laravel 12, PHP 8.2+, REST API + Web Admin
- **filmverse-frontend/** — Android native, Kotlin 2.0.21, Jetpack Compose

## Tech Stack

### Backend
- Laravel 12, PHP 8.2+
- MySQL (database: `filmverse`, via Laragon)
- Midtrans (payment gateway)
- Custom auth via `api_tokens` table (SHA-256 Bearer token, BUKAN Sanctum)
- Admin panel custom Blade di `/admin` (BUKAN Filament)

### Frontend (Android)
- Kotlin 2.0.21, minSdk 26, targetSdk 36
- Jetpack Compose + Material 3
- MVVM + Repository pattern
- Retrofit 2.11 + OkHttp 4.11
- Kotlinx Serialization
- Coil (image loading)
- Navigation Compose

## Struktur Folder Penting

### Backend
```
filmverse-backend/
├── app/
│   ├── Http/Controllers/
│   │   ├── Api/           ← REST API controllers
│   │   └── Admin/         ← Web admin Blade controllers
│   ├── Http/Middleware/
│   ├── Models/
│   └── Services/          ← Business logic (BookingService, dll)
├── database/
│   ├── migrations/
│   └── seeders/
├── routes/
│   ├── api.php            ← prefix /api/
│   └── web.php            ← prefix /admin/
└── docs/ai-handover/      ← FOLDER INI
```

### Frontend
```
filmverse-frontend/app/src/main/java/com/example/filmversefe/
├── data/
│   ├── api/               ← Retrofit service interfaces + DTOs
│   ├── local/             ← UserPreferences (SharedPreferences)
│   ├── model/             ← Data classes / domain models
│   └── repository/        ← Repository implementations
└── ui/
    ├── components/        ← Reusable Composables
    ├── navigation/        ← Navigation.kt (NavHost + routes)
    ├── screens/           ← Screen Composables
    ├── theme/             ← Color.kt, Type.kt, Theme.kt
    └── viewmodel/         ← ViewModels (StateFlow, UDF)
```

---

## ⚠️ ATURAN KRITIS — WAJIB DIIKUTI

### Tipe Data Primary Key
- `users.id` = **VARCHAR(255)** UUID, bukan auto-increment
- `titles.id` = **string** (dari TMDB atau UUID)
- `cinemas.id` = **bigInteger** auto-increment
- `studios.id` = **bigInteger** auto-increment
- `bookings.id` = **bigInteger** auto-increment
- FK ke `users` harus `string`, FK ke `cinemas/studios` harus `bigInteger`

### Autentikasi
- API memakai custom `api_tokens` table, **BUKAN** Laravel Sanctum
- Token plain disimpan di klien, server menyimpan `hash('sha256', $plain)`
- Middleware: `api.auth` (required) atau `api.auth:false` (optional auth)
- Admin panel pakai session (`admin.auth` middleware)
- Role: `user`, `cinema_owner`, `admin`

### Admin Panel
- **Custom Blade** di `/admin`, bukan Filament atau Nova
- Controllers di `app/Http/Controllers/Admin/`
- Route: `Route::prefix('admin')->name('admin.')->group(...)`

### Transaksi Database
- Semua operasi create/update yang melibatkan relasi **WAJIB** `DB::transaction()`
- Terutama: booking (seats lock + payment create + ticket create)

### Payment / Midtrans
- Webhook endpoint: `POST /api/payments/midtrans/notification`
- Verifikasi dengan `MIDTRANS_SIGNATURE_KEY` (di `.env`), **BUKAN** `SERVER_KEY`
- **JANGAN** hardcode key Midtrans di kode

### Route Order (KRITIS)
- Route spesifik **HARUS** sebelum route parameter `{id}`
- Contoh di `routes/api.php`:
  ```php
  Route::get('/films/search', ...);    // ← HARUS sebelum
  Route::get('/films/favorites', ...); // ← HARUS sebelum
  Route::get('/films/{id}', ...);      // ← Ini terakhir
  ```
- Sama untuk `owner/films/form-data`, `owner/films/catalog` sebelum `owner/films/{id}`

### Nama Tabel
- Film disimpan di tabel **`titles`**, BUKAN `films`
- Jaringan bioskop di tabel **`providers`**
- Status tayang film: `cinema_status` enum `NOW_PLAYING` | `COMING_SOON`

### Design System Android
- Background utama: `FilmverseMidnightBlack` = `#0A0E17`
- Surface/card: `FilmverseDarkSlateGray` = `#1A1F2E`
- Aksen/tombol utama: `FilmverseCrimsonRed` = `#E50914`
- Border: `FilmverseBorder` = `#374151` (bukan `#2A3142` — cek Color.kt)
- Text: `FilmverseOffWhite` = `#F5F5F5`
- Jangan tambah warna baru di luar sistem ini

### Secret & Environment
- `.env` **tidak boleh di-commit** ke Git
- Semua key rahasia (Midtrans, DB password, APP_KEY) hanya dari `.env` via `config/`
- **Jangan hardcode** secret apapun di source code

---

## Base URL
- Emulator Android: `http://10.0.2.2:8000/api/`
- USB device: jalankan `adb reverse tcp:8000 tcp:8000`, gunakan `http://localhost:8000/api/`
- Backend: `php artisan serve --host=0.0.0.0 --port=8000`
