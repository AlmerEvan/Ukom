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

| Kebutuhan | Keterangan |
|---|---|
| **PHP 8.2+** | Laragon / XAMPP sudah cukup (`php -v`) |
| **Composer** | `composer -V` |
| **MySQL / MariaDB** | Ikut Laragon/XAMPP. Bisa juga memakai SQLite tanpa instalasi apa pun |
| **Android Studio** (JDK 17) | Untuk build aplikasi Android |
| Ekstensi PHP **GD** | Opsional, hanya untuk membuat thumbnail poster |

---

## 5. Menjalankan Backend (± 5 menit)

### 5.1 Clone & install

```bash
git clone https://github.com/AlmerEvan/Ukom.git
cd Ukom/filmverse-backend

composer install
cp .env.example .env          # Windows: copy .env.example .env
php artisan key:generate
```

Isi bagian penting di `.env`:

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

MAIL_MAILER=log              # OTP tampil di storage/logs/laravel.log untuk demo
```

> Tidak punya MySQL? Pakai SQLite: `DB_CONNECTION=sqlite`, lalu buat file kosong
> `filmverse-backend/database/database.sqlite` (tidak perlu mengisi host/user).

**Captcha (Cloudflare Turnstile).** `.env.example` sudah memakai *test key* resmi Cloudflare yang selalu lolos,
jadi login bisa langsung dipakai. Bila demo **tanpa internet**, set `TURNSTILE_ENABLED=false` agar verifikasi captcha dilewati.
Untuk memakai key sendiri: daftar di dash.cloudflare.com → Turnstile, lalu isi `TURNSTILE_SITE_KEY` & `TURNSTILE_SECRET_KEY`.

### 5.2 Buat database, lalu isi semua data demo (satu perintah)

```bash
mysql -u root -e "CREATE DATABASE filmverse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

php artisan migrate:fresh --seed     # semua tabel + seluruh data demo
php artisan storage:link             # supaya /storage/... bisa diakses
```

`migrate:fresh --seed` menjalankan seeder berurutan (`DatabaseSeeder`):

1. `FilmVerseSeeder` + `FilmverseMovieDatasetSeeder` + `RelatedAndSimilarMoviesSeeder` — katalog film, genre, pemain, film serupa
2. `CinemaAndComingSoonSeeder` — film Now Playing & Coming Soon
3. `TicketingSeeder` — provider + **6 bioskop**, studio, dan kursi
4. `DemoAccountsSeeder` — akun **admin** dan **user** demo
5. `CinemaOwnerSeeder` — 6 akun pemilik bioskop + pengajuan film tiap bioskop
6. `ShowtimeScheduleSeeder` — **jadwal tayang 7 hari ke depan** (mulai hari ini, 4 jam per studio per hari)

Hasil yang didapat: **±81 film** (6 berstatus Now Playing), **6 bioskop**, **15 studio**, **±900 kursi**, dan **±945 jadwal** — aplikasi langsung bisa dipakai seperti saat demo.

### 5.3 Jalankan server

```bash
php artisan serve --host=0.0.0.0 --port=8000
```

- Web admin: `http://127.0.0.1:8000/admin`
- API: `http://127.0.0.1:8000/api`

### 5.4 Akun demo (sudah otomatis dibuat)

| Peran | Email | Password | Untuk |
|---|---|---|---|
| Admin | `admin@filmverse.com` | `admin123` | Web admin `http://127.0.0.1:8000/admin` |
| Pengguna | `user@filmverse.com` | `user123` | Aplikasi Android |
| Pemilik bioskop | `owner.ciplaz@filmverse.com` | `owner123` | Aplikasi Android (pemilik **Ciplaz Sidoarjo XXI**) |

Pemilik bioskop lain: `owner.ciputra@…`, `owner.cinepolis.lippo@…`, `owner.cinepolis.cito@…`, `owner.cgv.marvell@…`, `owner.cgv.bgjunction@…` (domain `@filmverse.com`, password `owner123`).

Ingin akun pengguna sendiri? Daftar dari aplikasi. Pada demo, kode OTP juga tercetak di `storage/logs/laravel.log` dan ditampilkan pada toast bila `APP_DEBUG=true`.

### 5.5 Reset data demo

```bash
php artisan migrate:fresh --seed
```

Semua data dihapus lalu diisi ulang (jadwal selalu dimulai dari hari ini).

### 5.6 Thumbnail poster (opsional)

Poster asli **sudah ikut di repository** (`storage/app/public/uploads/…`), jadi gambar langsung tampil. Thumbnail hanya untuk mempercepat pemuatan dan menghemat kuota:

```bash
php tools/gen_thumbs.php     # butuh PHP dengan ekstensi GD + WebP (Laragon sudah punya)
```

---

## 6. Menjalankan Aplikasi Android

1. Buka folder `filmverse-frontend/` di **Android Studio**, tunggu Gradle sync selesai.
2. Atur alamat API di
   `app/src/main/java/com/example/filmversefe/data/api/RetrofitClient.kt`:
   ```kotlin
   const val BASE_URL = "http://192.168.43.26:8000/api/"   // HP & laptop di Wi-Fi yang sama
   ```
   - Emulator Android Studio → `http://10.0.2.2:8000/api/`
   - HP via kabel USB → `adb reverse tcp:8000 tcp:8000`, lalu `http://127.0.0.1:8000/api/`
   - Alamat IP laptop bisa dilihat dengan `ipconfig` (Windows) / `ip a` (Linux/Mac).
3. Backend harus berjalan (`php artisan serve --host=0.0.0.0 --port=8000`) sebelum aplikasi dibuka.
4. Jalankan aplikasi (Run ▶), lalu login dengan `user@filmverse.com` / `user123`
   atau `owner.ciplaz@filmverse.com` / `owner123` untuk mode pemilik bioskop.

Build lewat terminal (opsional):

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 6.1 Memakai ngrok (opsional, untuk akses dari luar jaringan lokal)
1. `ngrok http 8000` → salin URL HTTPS.
2. Set `BASE_URL` ke `https://<domain-ngrok>/api/` (harus diakhiri `/`).
   Interceptor sudah otomatis mengirim header `ngrok-skip-browser-warning`.
3. Set `APP_URL` di `.env` ke URL ngrok agar gambar/poster ikut benar.
4. Untuk demo di sekolah, **Wi-Fi LAN lebih disarankan** (lebih cepat, tanpa internet).

### 6.2 Login dari perangkat baru (OTP)
Login email + password langsung masuk bila perangkatnya sama dan terakhir dipakai < 30 hari.
Dari perangkat lain, aplikasi meminta kode OTP yang dikirim ke email (atau tercetak di log saat `APP_DEBUG=true`).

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

---

## 9. Kalau ada masalah saat mencoba

| Gejala | Penyebab & solusi |
|---|---|
| Aplikasi "Network error" / data kosong | Backend belum jalan atau `BASE_URL` salah. Jalankan `php artisan serve --host=0.0.0.0 --port=8000`, lalu pastikan IP di `RetrofitClient.kt` sama dengan IP laptop (`ipconfig`). HP & laptop harus satu Wi-Fi. |
| Poster/gambar tidak muncul | `php artisan storage:link` belum dijalankan. |
| Halaman admin putih / error 500 | `APP_KEY` kosong (`php artisan key:generate`) atau folder `storage/` tidak bisa ditulis. |
| Login/daftar gagal "CAPTCHA verification" | Tidak ada internet → set `TURNSTILE_ENABLED=false` di `.env`, lalu `php artisan config:clear`. |
| Error "could not find driver" (MySQL) | Ekstensi `pdo_mysql` belum aktif — pakai PHP bawaan Laragon/XAMPP, atau pindah ke SQLite. |
| Data jadwal kosong / "Now Playing" kosong | Jalankan `php artisan migrate:fresh --seed` (jadwal dibuat mulai hari ini). |
| OTP tidak masuk email | Pada demo, `MAIL_MAILER=log`: kode OTP ada di `filmverse-backend/storage/logs/laravel.log` dan di toast aplikasi saat `APP_DEBUG=true`. |
| Sudah login tapi diminta OTP terus | Perangkat baru dianggap perlu verifikasi. Masukkan kode dari log, atau kosongkan tabel `trusted_devices`. |

---

## 10. Pengujian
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

## 11. Batasan & Catatan

- **Pembayaran dan tiket tidak dipakai secara nyata** pada demo; Midtrans hanya konfigurasi sandbox.
- Jadwal yang jam tayangnya sudah lewat **otomatis dinonaktifkan** (`is_active = false`) saat daftar jadwal dibuka — data tidak dihapus agar riwayat booking/tiket tetap utuh.
- Belum ada fitur **scan/validasi tiket** untuk petugas bioskop.
- Belum ada rate limiting (login/OTP/komentar) — cukup untuk skala tugas sekolah.
- 3 test backend masih gagal dan bersifat lama:
  `AdminCinemaApplicationTest` (2 test mengharapkan teks lama) dan `CinemaOwnerApiTest > crud showtime` (tanggal uji hardcoded yang sudah lewat).
- Deep link baru aktif untuk `filmverse://film/{id}`; `filmverse://list/{id}` masih berupa teks saat berbagi.
- String aplikasi masih ditulis langsung di kode (belum `strings.xml`), sehingga belum multi-bahasa.

---

## 12. Dokumentasi Tambahan

- `CLAUDE.md` — aturan kerja & konvensi proyek (backend: controller tipis + service, Android: MVVM, tema warna wajib).
- `filmverse-backend/docs/` — catatan analisis frontend & konteks proyek.
- `artifacts/` — laporan uji berbentuk HTML.
