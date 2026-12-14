# FilmVerse

Aplikasi katalog film + tiket bioskop (monorepo) untuk **tugas sekolah**.
Terdiri dari dua bagian:

| Folder | Isi |
|---|---|
| `filmverse-backend/` | Laravel 12 — REST API untuk aplikasi Android + Web Admin (Blade) |
| `filmverse-frontend/` | Aplikasi Android native (Kotlin + Jetpack Compose) |

> Fokus proyek: katalog film, interaksi sosial (review, komentar, list), manajemen bioskop oleh pemilik, dan panel admin. **Pembayaran nyata tidak digunakan** (Midtrans hanya tersedia sebagai simulasi/sandbox dan tidak ditampilkan pada demo).

---

## 1. Fitur

### Pengguna (app Android)
- Daftar akun dengan OTP email, verifikasi, login, lupa password (OTP → reset).
- Beranda: film tayang (Now Playing), Coming Soon, Trending, genre, pencarian film/orang/pengguna.
- Detail film: sinopsis, genre, durasi, cast & crew, trailer, tempat menonton, film terkait/serupa.
- Favorit, Watchlist, Watched (dengan rating), Reminder untuk Coming Soon.
- Review: tulis/ubah/hapus, like, **komentar**, laporkan review.
- Custom List: buat/ubah/hapus, tambah & urutkan film, publik/privat, like, komentar, laporkan.
- Profil: edit foto/bio, follow/follow-request, blokir akun, preferensi notifikasi, ganti password, hapus akun.
- Tiket: pilih bioskop → jadwal → kursi → booking, e-ticket ber-QR, batalkan booking, ajukan refund (maks. 1 jam setelah bayar).
- Notifikasi in-app, pencarian dengan riwayat, deep link `filmverse://film/{id}`.

### Pemilik Bioskop (app Android)
- Kelola profil bioskop dan studio (termasuk pembuatan kursi otomatis).
- Kelola jadwal tayang: tambah, ubah jam/harga, hapus.
- Ajukan film ke bioskop (persetujuan otomatis) dan ajukan penghapusan film.
- Laporan penjualan + ekspor CSV.

### Admin (web `/admin`)
- Dashboard ringkasan, manajemen film (`/admin/titles`), genre, orang (cast & director).
- Menu admin dibagi 4 bagian: **Main** (Dashboard), **Content catalog** (Titles & films, Featured & trending, Genres, Cast & directors, Film Submissions), **Directory** (Cinemas & studios, Cinema Applications), **Audience & activity** (App users, Bookings & payments, Films in Cinema, Refund requests, E-tickets, Review moderation, Comments, Custom lists, User reports, Social graph, Announcements).
- Manajemen bioskop, pengajuan bioskop, pengajuan film, featured/trending.
- Booking + **approve/decline refund**, tiket.
- **Films in Cinema** (`/admin/cinema-catalog`): verifikasi film baru dari bioskop, tampilkan/tarik film dari section In Cinema, gabungkan film duplikat, setujui/tolak permintaan pencabutan film.
- Moderasi review (sembunyikan/hapus) + **moderasi komentar** (komentar review & custom list), **custom list** pengguna + laporan list.
- **E-tickets** (daftar tiket + kode), **Refund requests** (antrean approve/decline), laporan pengguna, sosial (follow request), pengumuman.

---

## 2. Teknologi

**Backend**
- Laravel 12, PHP ≥ 8.2, MySQL (database `filmverse`), zona waktu `Asia/Jakarta`
- Blade + Tailwind (web admin), autentikasi API memakai Bearer token (`api_tokens`, SHA-256)
- Midtrans SDK (sandbox, opsional/tidak dipakai untuk demo)

**Android**
- Kotlin 2.0.21, Jetpack Compose + Material 3, MVVM + Repository
- Retrofit 2.11 + OkHttp 4.11, Kotlinx Serialization, Coil 2.6, Navigation Compose
- `minSdk 26`, `targetSdk 36`, `applicationId com.example.filmversefe`

**Tema (dipakai konsisten di seluruh layar)**
| Warna | Hex |
|---|---|
| Midnight Black (background) | `#0A0E17` |
| Dark Slate (card) | `#1A1F2E` |
| Crimson (aksen) | `#E50914` |
| Off White (teks) | `#F5F5F5` |
| Light Gray (teks sekunder) | `#9CA3AF` |
| Border | `#374151` |
| Surface Variant | `#252A3B` |

Font: **Plus Jakarta Sans**.

---

## 3. Struktur Repositori

```
Ukom/
├── filmverse-backend/          # Laravel 12 (API + Web Admin)
│   ├── app/Http/Controllers/Api        # endpoint untuk aplikasi Android
│   ├── app/Http/Controllers/Admin      # endpoint web admin
│   ├── app/Services                    # logika bisnis (BookingService, dsb)
│   ├── app/Support                     # helper (ProfilePrivacy, MediaUrl, PosterThumbs)
│   ├── database/migrations             # 47 tabel
│   ├── database/seeders                # data film, bioskop, studio, jadwal, owner
│   ├── resources/views/admin           # tampilan web admin (Blade)
│   ├── routes/api.php                  # 111 route API
│   └── tools/gen_thumbs.php            # generator thumbnail poster/backdrop (WebP)
├── filmverse-frontend/         # Android (Kotlin + Compose)
│   └── app/src/main/java/com/example/filmversefe
│       ├── data/{api,model,repository,local}
│       └── ui/{screens,components,viewmodel,navigation,theme,utils}
├── artifacts/                  # laporan HTML (hasil uji alur, dsb)
├── tools/                      # skrip bantu (uji API, web admin, cek sintaks)
├── docs/                       # spesifikasi tambahan
└── README.md
```

### Tabel penting (nama harus tepat)
- `titles` — data film/series (BUKAN `films`), status tayang di `cinema_status` (`NOW_PLAYING`, `COMING_SOON`)
- `reviews`, `review_likes`, `review_comments`, `review_reports`
- `custom_lists`, `custom_list_items`, `custom_list_likes`, `custom_list_comments`, `custom_list_reports`
- `cinemas`, `providers`, `studios`, `seats`, `showtimes`
- `bookings`, `booking_seats`, `payments`, `tickets`
- `users`, `user_follows`, `user_blocks`, `user_reports`, `api_tokens`, `notifications`, `notification_preferences`

---

## 4. Prasyarat

- PHP 8.2+ dan Composer
- MySQL/MariaDB (Laragon/XAMPP)
- Android Studio (JDK 17) untuk build aplikasi
- Ekstensi PHP **GD** (untuk thumbnail poster) — opsional, lihat bagian 5.6

---

## 5. Menjalankan Backend

### 5.1 Instalasi
```bash
cd filmverse-backend
composer install
cp .env.example .env        # lalu sesuaikan kredensial di bawah
php artisan key:generate
```

Isi `.env` minimal:
```env
APP_NAME="FilmVerse Admin"
APP_URL=http://127.0.0.1:8000
APP_TIMEZONE=Asia/Jakarta

DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3306
DB_DATABASE=filmverse
DB_USERNAME=root
DB_PASSWORD=

MAIL_MAILER=smtp            # dipakai untuk OTP email
```

### 5.2 Buat database & migrasi
```bash
mysql -u root -e "CREATE DATABASE filmverse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
php artisan migrate
php artisan db:seed                       # data film + bioskop + studio + jadwal
php artisan storage:link                  # agar /storage/... bisa diakses
```

Seeder tambahan (opsional, urut):
```bash
php artisan db:seed --class=CinemaAndComingSoonSeeder
php artisan db:seed --class=CinemaOwnerSeeder
php artisan db:seed --class=TicketingSeeder
php artisan db:seed --class=ShowtimeScheduleSeeder   # jadwal demo 1-7 Desember untuk bioskop milik owner
```

### 5.3 Jalankan server
```bash
php artisan serve --host=0.0.0.0 --port=8000
```
- Web admin: `http://127.0.0.1:8000/admin`
- API: `http://127.0.0.1:8000/api`

### 5.4 Akun demo
| Peran | Email | Password | Keterangan |
|---|---|---|---|
| Cinema Owner | `owner.ciplaz@filmverse.com` | `owner123` | dibuat oleh `CinemaOwnerSeeder` |
| Akun user | — | — | daftar sendiri dari aplikasi (OTP) |

Akun admin tidak ikut ter-seed. Buat sekali dengan:
```bash
php artisan tinker --execute='
App\Models\User::firstOrCreate(
  ["email" => "admin@filmverse.com"],
  ["name" => "Administrator", "password" => bcrypt("admin123"),
   "role" => "admin", "is_active" => true, "is_verified" => true,
   "status" => "active"]
);'
```
Lalu login web admin: `admin@filmverse.com` / `admin123`.

### 5.5 Thumbnail poster (opsional, mempercepat gambar)
```bash
# butuh PHP dengan ekstensi GD + WebP (mis. PHP Laragon)
php tools/gen_thumbs.php
```
Menghasilkan `storage/app/public/uploads/posters/thumbs/*.webp` (300×450). File asli tidak diubah; aplikasi otomatis memakai thumbnail dan kembali ke poster asli bila thumbnail tidak ada.

---

## 6. Menjalankan Aplikasi Android

1. Buka `filmverse-frontend/` di Android Studio, tunggu Gradle sync.
2. Atur base URL API di:
   `app/src/main/java/com/example/filmversefe/data/api/RetrofitClient.kt`
   ```kotlin
   const val BASE_URL = "http://192.168.43.26:8000/api/"   // Wi-Fi LAN (HP & laptop satu jaringan)
   ```
   Emulator: `http://10.0.2.2:8000/api/`
   Perangkat via USB: `adb reverse tcp:8000 tcp:8000` lalu `http://127.0.0.1:8000/api/`
3. Build & install:
   ```bash
   ./gradlew assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
4. Jalankan backend (`php artisan serve --host=0.0.0.0 --port=8000`) sebelum membuka aplikasi.

### 6.1 Memakai ngrok (opsional, untuk akses dari luar jaringan lokal)
1. `ngrok http 8000` → salin URL HTTPS.
2. Set `BASE_URL` ke `https://<domain-ngrok>/api/` (harus diakhiri `/`).
   Interceptor sudah otomatis mengirim header `ngrok-skip-browser-warning`.
3. Set `APP_URL` di `.env` ke URL ngrok agar gambar/poster ikut benar.
4. Untuk demo di sekolah, **Wi-Fi LAN lebih disarankan** (lebih cepat dan tidak butuh internet).

---

## 7. Alur Demo (5 menit)

**A. Aplikasi — pengguna**
1. Daftar akun baru (OTP dikirim ke email; untuk demo bisa pakai akun yang sudah terdaftar).
2. Beranda → buka detail film → tambahkan ke **Favorit / Watchlist**.
3. Tulis **review** + rating → like → buka **komentar** → kirim komentar.
4. Buat **custom list** (nama + deskripsi + tambah film) → bagikan/laporkan list orang lain.
5. Profil → **Follower / Following / Blocked Accounts** (angkanya tampil) → Notifikasi.

**B. Aplikasi — pemilik bioskop**
1. Login sebagai `owner.ciplaz@filmverse.com`.
2. Kelola Studio → generate kursi.
3. Kelola Jam Tayang → tambah jadwal → **edit** jam/harga → hapus.
4. Laporan Penjualan → **ekspor CSV**.

**C. Web admin**
1. Login `/admin` → Dashboard.
2. Moderasi review + laporan pengguna.
3. Approve pengajuan bioskop/film, kelola booking & refund.

---

## 8. Ringkasan API

- Total **111 route** API di `routes/api.php`, prefix `/api`.
- Autentikasi: header `Authorization: Bearer <token>` (token disimpan sebagai SHA-256 di tabel `api_tokens`).
- Format respons konsisten: `{ "success": true, ... }`; error memakai `message` (+ `errors` untuk validasi).

Kelompok endpoint utama:
| Kelompok | Contoh |
|---|---|
| Auth | `POST /auth/login`, `POST /auth/register-otp`, `GET /auth/me`, `POST /auth/forgot-password` |
| Film | `GET /films`, `GET /films/{id}`, `GET /films/in-cinema`, `GET /films/search` |
| Interaksi film | `POST /films/{id}/favorite`, `.../watchlist`, `.../watched`, `.../remind` |
| Review | `GET/POST /films/{id}/reviews`, `POST /reviews/{id}/like`, `POST /reviews/{id}/report`, `GET/POST /reviews/{id}/comments` |
| List | `GET/POST /user/lists`, `PUT /user/lists/{id}`, `POST /lists/{id}/like`, `GET /lists/search` |
| Sosial | `POST /users/{id}/follow`, `POST /users/{id}/block`, `GET /user/follow-requests` |
| Tiket | `GET /films/{id}/cinemas`, `GET /showtimes/{id}/seats`, `POST /bookings`, `POST /bookings/{id}/cancel`, `POST /bookings/{id}/refund-request` |
| Owner | `GET/PUT /owner/cinema`, `GET/POST/PUT/DELETE /owner/showtimes`, `GET /owner/reports/sales`, `GET /owner/sales/export` |
| Notifikasi | `GET /notifications`, `GET /notifications/unread-count`, `PUT /user/notification-preferences` |

Aturan bisnis penting:
- Login email, Google Sign-In, permintaan/resend OTP registrasi, dan pendaftaran pemilik bioskop memerlukan `captcha_token` Turnstile; backend memvalidasinya melalui Cloudflare Siteverify. Halaman widget aplikasi tersedia di `GET /captcha/{flow}`. Konfigurasikan `TURNSTILE_SITE_KEY` dan `TURNSTILE_SECRET_KEY` di `.env` backend; jangan simpan secret di aplikasi Android.
- Kursi dikunci saat booking dibuat (`PENDING`) dan dilepas jika dibatalkan/kedaluwarsa.
- Refund hanya bisa diajukan **maksimal 1 jam** setelah pembayaran dan harus **disetujui admin**; tiket tetap aktif sampai disetujui.
- `POST /user/lists` mengembalikan **201 Created**.
- `PUT /user/notification-preferences` memakai body `{"preferences":[{"category":"follow","enabled":true}]}`.

---

## 9. Pengujian

```bash
cd filmverse-backend
php artisan test          # 38 lolos, 3 gagal (lihat bagian 10)
```

```bash
cd filmverse-frontend
./gradlew testDebugUnitTest
```

Uji alur via HTTP (tanpa membuka aplikasi) tersedia di `tools/`:
```bash
bash tools/api_smoke.sh        # alur API aplikasi (auth, film, review, list, notifikasi, owner)
bash tools/api_smoke2.sh       # alur bioskop, jadwal, kursi, booking
bash tools/web_admin_smoke.sh  # login + seluruh halaman web admin
```

Laporan hasil uji (HTML): `artifacts/reports/filmverse-flow-test.html`
(indeks semua laporan: `artifacts/index.html`)

---

## 10. Batasan & Catatan

- **Pembayaran dan tiket tidak dipakai secara nyata** pada demo; Midtrans hanya konfigurasi sandbox.
- Jadwal yang jam tayangnya sudah lewat **otomatis dinonaktifkan** (`is_active = false`) saat daftar jadwal dibuka — data tidak dihapus agar riwayat booking/tiket tetap utuh.
- Belum ada fitur **scan/validasi tiket** untuk petugas bioskop.
- Belum ada rate limiting (login/OTP/komentar) — cukup untuk skala tugas sekolah.
- 3 test backend masih gagal dan bersifat lama:
  `AdminCinemaApplicationTest` (2 test mengharapkan teks lama) dan `CinemaOwnerApiTest > crud showtime` (tanggal uji hardcoded yang sudah lewat).
- Deep link baru aktif untuk `filmverse://film/{id}`; `filmverse://list/{id}` masih berupa teks saat berbagi.
- String aplikasi masih ditulis langsung di kode (belum `strings.xml`), sehingga belum multi-bahasa.

---

## 11. Dokumentasi Tambahan

- `CLAUDE.md` — aturan kerja & konvensi proyek (backend: controller tipis + service, Android: MVVM, tema warna wajib).
- `filmverse-backend/docs/` — catatan analisis frontend & konteks proyek.
- `artifacts/` — laporan uji berbentuk HTML.
