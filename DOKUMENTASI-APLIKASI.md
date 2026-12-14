# Dokumentasi Aplikasi FilmVerse

Dokumen ini menjelaskan **apa aplikasinya, untuk apa, siapa penggunanya, bagaimana alurnya, apa saja fiturnya, dan bagaimana keamanannya** — tanpa membahas kode. Cocok dibaca penguji yang ingin memahami produknya, bukan teknisnya.

---

## 1. Apa itu FilmVerse?

**FilmVerse** adalah aplikasi katalog film sekaligus sistem informasi bioskop.

Ada dua bagian yang saling terhubung:

| Bagian | Bentuk | Dipakai oleh |
|---|---|---|
| **FilmVerse App** | Aplikasi Android | Penonton (pengguna umum) dan pemilik bioskop |
| **FilmVerse Admin** | Website (panel admin) | Pengelola sistem / admin |

Keduanya memakai **satu database yang sama**, sehingga perubahan dari web admin langsung terlihat di aplikasi.

---

## 2. Latar belakang & tujuan

**Masalah:** informasi film tersebar di banyak tempat — jadwal di situs bioskop, ulasan di media sosial, daftar film pribadi di catatan ponsel. Penonton harus membuka banyak aplikasi hanya untuk memutuskan mau menonton apa.

**Solusi yang dibuat:** satu aplikasi yang menggabungkan
- katalog film (tayang & akan tayang),
- jadwal dan lokasi bioskop,
- ulasan & komentar dari sesama penonton,
- koleksi film pribadi (favorit, watchlist, custom list),
- e-ticket pemesanan kursi,
- pengelolaan data bioskop oleh pemiliknya,
- panel admin untuk mengelola seluruh data.

**Tujuan pembuatan:** menyelesaikan tugas sekolah dengan membuat aplikasi yang alurnya lengkap dari hulu ke hilir (data film → interaksi pengguna → pemesanan → pengelolaan oleh pemilik bioskop → pengawasan admin).

---

## 3. Masalah yang ingin diselesaikan & alasan orang mau memakainya

FilmVerse tidak dibuat untuk menambah satu aplikasi lagi, tetapi untuk menutup celah yang membuat orang malas memutuskan mau menonton apa. Tiga pihak yang terlibat punya masalah berbeda:

| Pihak | Masalah yang dirasakan sekarang | Yang didapat dari FilmVerse |
|---|---|---|
| Penonton | Jadwal bioskop dicari di situs masing-masing bioskop, ulasan di media sosial, daftar film pribadi di catatan ponsel — berpindah-pindah aplikasi | Satu tempat untuk mencari film, melihat jadwal bioskop terdekat, membaca ulasan penonton lain, menyimpan koleksi, dan memesan kursi |
| Pemilik bioskop | Data film dan jadwal dikelola manual/spreadsheet, sulit memberi tahu publik apa yang tayang minggu ini | Aplikasi khusus pemilik: memilih film dari katalog, menyusun jadwal per studio, melihat laporan penjualan |
| Admin / pengelola | Data film, laporan pengguna, dan transaksi tersebar tanpa satu tempat pengawasan | Website admin tunggal untuk katalog film, verifikasi film baru, moderasi, tiket, dan refund |

**Alasan konkret orang mau memakai FilmVerse:**

1. **Tidak perlu berpindah aplikasi.** Dari "film apa yang bagus?" sampai "kursi mana yang masih kosong" selesai dalam satu alur.
2. **Jadwal yang benar-benar ada.** Jam tayang diambil dari jadwal yang dibuat pemilik bioskop, bukan perkiraan. Film yang jadwalnya sudah lewat otomatis tidak lagi muncul sebagai "tayang".
3. **Keputusan lebih cepat.** Rating bintang, ulasan, komentar, dan daftar pilihan orang lain membantu memilih film tanpa membaca banyak sumber.
4. **Tiket tercatat rapi.** Kursi yang dipilih tersimpan sebagai e-ticket, dan pembatalan maupun permintaan refund bisa diajukan dari aplikasi lalu diputuskan admin.
5. **Koleksi pribadi tidak hilang.** Favorit, watchlist, film yang sudah ditonton, dan daftar buatan sendiri (bisa publik atau privat) menetap di akun.
6. **Ada sisi pengelola.** Aplikasi ini bukan hanya untuk penonton: pemilik bioskop dan admin bekerja di sistem yang sama, sehingga isi katalog selalu sinkron dengan jadwal dan tiket yang dijual.

---

## 4. Referensi aplikasi & apa yang membedakannya

FilmVerse dibangun dengan belajar dari beberapa produk yang sudah dikenal, lalu menggabungkannya menjadi satu sistem. Referensi yang dipakai:

| Referensi | Yang diambil | Yang berbeda di FilmVerse |
|---|---|---|
| **TMDB** (The Movie Database) | Sumber data film: poster, sinopsis, genre, pemain & kru, serta penyedia layanan streaming | Film di FilmVerse bukan salinan bebas: admin memegang satu data induk, dan hanya film yang sudah diverifikasi yang bisa dijadwalkan bioskop |
| **Letterboxd** | Gaya interaksi sosial: rating bintang, review, komentar, like, mengikuti pengguna lain, daftar film, profil publik/privat | Review dan daftar di sini menempel pada film yang punya jadwal bioskop nyata, bukan katalog luas tanpa tiket |
| **TIX ID / aplikasi tiket bioskop** | Alur pemesanan: pilih film → bioskop → jadwal → pilih kursi → bayar → e-ticket | Pemilik bioskop memegang datanya sendiri (studio, kapasitas kursi, jadwal, harga), dan refund diputuskan admin melalui website |
| **IMDb** | Struktur halaman detail film yang lengkap (cast, crew, genre, tahun, durasi) | Tidak berhenti di informasi: pengguna langsung bisa membeli tiket dari halaman yang sama |
| **Layanan streaming (gaya tampilan gelap)** | Nuansa visual gelap dengan aksen merah agar terasa seperti aplikasi hiburan | Bukan layanan streaming — fokusnya bioskop fisik, dengan penanda "Where to watch" hanya sebagai pelengkap |

**Pembeda utama (yang tidak dimiliki referensinya masing-masing):**

1. **Satu aplikasi, tiga peran.** Penonton, pemilik bioskop, dan admin memakai satu backend dan satu database. Aplikasi tiket bioskop biasanya hanya melayani penonton.
2. **Data film tunggal milik admin.** Tidak ada judul ganda: pemilik bioskop memilih film dari katalog yang sudah ada, atau mengusulkan judul baru yang harus diverifikasi admin dulu. Referensi katalog film besar tidak memikirkan siapa yang berhak memasukkan data.
3. **Status "In Cinema" dihitung dari kenyataan.** Sebuah film dianggap tayang bila sudah terverifikasi **dan** punya jadwal aktif di studio, bukan karena ada tombol manual. Ini membuat daftar "Now Playing" tidak pernah berbohong.
4. **Kursi nyata per studio.** Setiap studio punya jumlah baris dan kolom sendiri, sehingga denah kursi pada saat memesan sesuai ruangan yang sebenarnya.
5. **Moderasi menyatu.** Laporan review, komentar, daftar, dan akun pengguna masuk ke satu halaman admin, lengkap dengan tindakan hapus atau blokir.
6. **Sosial dan tiket dalam satu tempat.** Sisi sosial (mengikuti, komentar, daftar publik) dan sisi transaksi (jadwal, kursi, e-ticket, refund) berada di aplikasi yang sama — dua hal yang di referensi mana pun terpisah.
7. **Konteks tugas sekolah.** Semua bagian dirancang agar bisa didemokan utuh: akun contoh untuk tiga peran, data film terisi, dan alur pemesanan memakai mode sandbox (tanpa uang sungguhan).

---

## 5. Siapa saja penggunanya?

Ada **tiga peran (role)** dengan hak akses berbeda.

### 5.1 Pengguna (penonton)
Pengguna umum yang mendaftar sendiri dari aplikasi.
Bisa: mencari film, melihat detail, menulis review, berkomentar, membuat daftar film, mengikuti pengguna lain, menyimpan tiket.

### 5.2 Pemilik Bioskop (Cinema Owner)
Akun khusus yang terhubung ke **satu bioskop**. Tidak mendaftar bebas — akun dan datanya disiapkan admin (dalam proyek ini sudah tersedia data contoh).
Bisa: mengatur profil bioskop, studio, kursi, jadwal tayang, mengajukan film, melihat laporan penjualan.

### 5.3 Admin
Pengelola sistem melalui website.
Bisa: mengelola seluruh data film, bioskop, pengguna, moderasi ulasan, menyetujui pengajuan, memproses refund.

### Akun demo
| Peran | Masuk lewat | Email | Password |
|---|---|---|---|
| Pemilik Bioskop | Aplikasi Android | `owner.ciplaz@filmverse.com` | `owner123` |
| Admin | Website `/admin` | `admin@filmverse.com` | `admin123` *(dibuat sekali melalui seeder/instruksi di README)* |
| Pengguna | Aplikasi Android | daftar sendiri (verifikasi OTP email) | sesuai saat daftar |

---

## 6. Alur aplikasi

### 6.1 Pendaftaran & masuk (pengguna baru)
1. Pengguna mengisi nama, email, password di aplikasi.
2. Sistem mengirim **kode OTP 6 digit ke email**.
3. Pengguna memasukkan kode. Kode **berlaku 5 menit** dan hanya boleh salah **5 kali**; lewat dari itu harus minta kode baru.
4. Setelah kode benar, akun aktif dan pengguna otomatis masuk.

**Lupa password** memakai jalur terpisah:
email → kirim OTP → verifikasi OTP → **sesi reset 15 menit** → isi password baru → sesi reset dihapus (sekali pakai) → kembali ke halaman masuk.

### 6.2 Menjelajah film
1. Beranda menampilkan beberapa kelompok: **Now Playing** (sedang tayang), **Coming Soon** (akan datang), **Trending**, dan kategori/genre.
2. Pengguna membuka detail film: sinopsis, genre, durasi, pemeran & kru, trailer, di bioskop mana film itu tayang, film terkait/serupa.
3. Pengguna bisa menandai film ke **Favorit**, **Watchlist**, atau **Watched** (sudah ditonton, bisa diberi rating), dan mengaktifkan **pengingat** untuk film yang belum tayang.
4. Pencarian tersedia untuk **film**, **orang (cast/kru)**, **pengguna lain**, dan **custom list**.

### 6.3 Interaksi sosial
1. **Review:** pengguna memberi rating bintang dan menulis ulasan pada film.
2. Review orang lain bisa **di-like** dan **dikomentari**; jumlah like & komentar tampil di baris review.
3. Review atau komentar yang tidak pantas bisa **dilaporkan** dengan memilih alasan. Laporan masuk ke panel admin.
4. **Custom List:** pengguna membuat daftar film bertema (mis. "Marathon Marvel"), memberi nama & deskripsi, mengatur urutan film, memilih **publik atau privat**.
5. List publik bisa dilihat pengguna lain, diberi **like**, dikomentari, dibagikan, dan dilaporkan.
6. **Follow:** mengikuti pengguna lain. Jika profil target **privat**, pengguna harus mengirim permintaan dan menunggu persetujuan.
7. **Blokir:** menyembunyikan seluruh aktivitas pengguna yang diblokir (beserta interaksinya). Jumlah akun yang diblokir tampil pada menu profil.

### 6.4 Memesan tiket (alur utama bioskop)
1. Dari detail film → pilih **bioskop** yang menayangkan film tersebut.
2. Pilih **tanggal & jam tayang** → pilih **kursi** pada denah studio.
3. Sistem membuat pesanan berstatus **PENDING**; kursi langsung **dikunci** agar tidak diambil orang lain, dengan batas waktu pembayaran.
4. Jika dibayar → status **PAID**, e-ticket dengan kode QR terbit.
5. Jika dibatalkan atau melewati batas waktu → kursi **dilepas kembali** dan pesanan berakhir **CANCELLED/EXPIRED**.
6. **Refund** hanya bisa diajukan **maksimal 1 jam** setelah pembayaran. Setelah diajukan, tiket **tetap aktif dan tetap bisa dipakai** sampai admin menyetujui refund. Jika disetujui: pesanan dibatalkan, kursi dilepas, tiket tidak berlaku, dan pengguna menerima notifikasi.

> Catatan: pada proyek ini pembayaran **tidak dilakukan secara nyata**. Alur di atas menggambarkan rancangan sistem yang sudah berjalan; pembayaran otomatis memakai layanan pihak ketiga (Midtrans) hanya sebagai konfigurasi sandbox.

### 6.5 Alur pemilik bioskop
1. Masuk aplikasi dengan akun owner → aplikasi langsung menampilkan menu pengelolaan bioskop.
2. **Kelola studio:** menambah studio dan **membuat kursi otomatis** berdasarkan jumlah baris & kursi per baris.
3. **Kelola jadwal tayang:** memilih film, studio, tanggal, jam, dan harga. Sistem menolak jadwal yang **bertabrakan** di studio yang sama.
4. **Ubah jadwal:** jam dan harga bisa diperbarui; jam tidak bisa diubah jika sudah ada pembayaran masuk.
4a. **Jadwal lewat otomatis nonaktif:** jadwal yang jam tayangnya sudah berakhir tidak lagi tampil di aplikasi (statusnya dinonaktifkan, bukan dihapus) supaya riwayat transaksi tetap utuh.
5. **Hapus jadwal:** hanya jika belum ada pemesanan aktif.
6. **Ajukan film:** pilih dari katalog bila film sudah ada (semua bioskop memakai satu data film yang sama), atau ajukan **judul baru** bila belum ada — data lengkapnya diisi dan diverifikasi **admin** sebelum bisa dijadwalkan.
7. **Cabut film:** permintaan menunggu persetujuan admin; jadwal tetap berjalan sampai disetujui.
8. **In Cinema otomatis akurat:** film tampil hanya jika punya jadwal aktif, dan hilang begitu semua bioskop mencabutnya.
9. **Laporan penjualan:** melihat rekap penjualan dan **mengekspor ke CSV**.

### 6.6 Alur admin (website)
1. Login di `/admin` (halaman admin tidak bisa dibuka tanpa login).
2. **Dashboard:** ringkasan jumlah film, bioskop, pengguna, pesanan, dan pekerjaan yang menunggu (pengajuan, laporan, refund).
3. **Data master:** film, genre, orang (cast/kru), bioskop, pengguna.
4. **Pengajuan:** menyetujui/menolak pengajuan bioskop baru dan pengajuan film dari pemilik bioskop. Menyetujui pengajuan film **otomatis memverifikasi film** dan langsung membuka layar Edit Film untuk melengkapi datanya.
4a. **Films in Cinema** hanya menampilkan film yang sedang tayang atau sudah diajukan minimal satu bioskop — bukan seluruh katalog.
5. **Moderasi:** menyembunyikan atau menghapus review yang dilaporkan, menghapus komentar review/list yang tidak pantas, menindak laporan pengguna (blokir/dismiss), serta menangani laporan custom list.
6. **Refund:** melihat permintaan refund pada detail pesanan, lalu **Approve** (pesanan batal, kursi dilepas, tiket hangus) atau **Decline** (pesanan tetap sah).

---

### 6.7 Arti kode pesanan di e-ticket

Kode pesanan (juga dipakai sebagai kode tiket) bukan huruf acak — setiap bagiannya menandai sesuatu:

```
F V - A C T - 0 5 1 2 2 6 - 2 0 0 0 - 0 1
│     │        │              │        └─ nomor urut pesanan hari itu
│     │        │              └────────── jam tayang (20:00)
│     │        └───────────────────────── tanggal tayang (5 Desember 2026)
│     └────────────────────────────────── kode genre film (ACT = Action)
└──────────────────────────────────────── penanda FilmVerse
```

- **Kode genre**: ACT (Action), ADV (Adventure), ANI (Animation), COM (Comedy), CRI (Crime), DRA (Drama), FAM (Family), FAN (Fantasy), HIS (History), HOR (Horror), MUS (Music), MYS (Mystery), ROM (Romance), SCI (Science Fiction), THR (Thriller), WAR (War), WES (Western). Film tanpa genre memakai **GEN**.
- **Tanggal & jam** diambil dari jadwal tayang yang dipesan, bukan dari waktu pemesanan.
- **Nomor urut** menandai pesanan ke berapa pada hari itu, sehingga dua pesanan pada film dan jadwal yang sama tetap berbeda kodenya.
- Semua karakter berupa huruf kapital A–Z, angka 0–9, dan tanda hubung, sehingga mudah dibaca dan disebutkan saat di bioskop.

---

## 7. Fitur lengkap

### Aplikasi Android — pengguna
- Registrasi + verifikasi OTP, login, lupa password, ganti password, hapus akun.
- Beranda: Now Playing, Coming Soon, Trending, genre.
- Pencarian: film, orang, pengguna, list (dengan riwayat pencarian yang bisa digeser untuk dihapus).
- Detail film: trailer, cast & crew, tempat menonton, film terkait & serupa.
- Favorit, Watchlist, Watched + rating, pengingat Coming Soon.
- Review: tulis, ubah, hapus, like, komentar, laporkan.
- Custom List: buat, ubah, urutkan, publik/privat, like, komentar, laporkan, bagikan.
- Profil: foto, bio, statistik, follower/following, permintaan follow, blokir akun, preferensi notifikasi.
- Tiket: pilih bioskop, jadwal, kursi, e-ticket (QR), bagikan tiket, batalkan, ajukan refund.
- Notifikasi dalam aplikasi (like, komentar, follow, pengingat, perubahan status refund/pesanan).
- Tema gelap konsisten (Midnight Black + aksen Crimson) di seluruh layar.

### Aplikasi Android — pemilik bioskop
- Profil bioskop, daftar studio, pembuatan kursi otomatis.
- Jadwal tayang: tambah, ubah jam/harga, hapus, deteksi bentrok jadwal.
- Pengajuan film ke bioskop & pengajuan penghapusan film.
- Laporan penjualan + ekspor CSV.

### Website admin
- Dashboard & antrean pekerjaan.
- CRUD film (`/admin/titles`), genre, orang (cast & director).
- Manajemen bioskop & pengajuan bioskop.
- Manajemen pengguna (aktif/nonaktif, hapus).
- Booking & refund (approve/decline), pembatalan tiket.
- **Films in Cinema:** verifikasi film baru dari bioskop, menampilkan/menarik film dari section In Cinema, menggabungkan film duplikat, serta menyetujui/menolak permintaan pencabutan film.
- Moderasi review, **moderasi komentar** (komentar review & custom list), laporan pengguna, **laporan custom list**.
- **Custom list** pengguna (lihat isi, hapus, tangani laporan).
- **E-tickets** (daftar tiket) dan **Refund requests** (antrean approve/decline).
- Pengumuman, featured/trending.
- Pencarian & filter pada daftar data.

---

## 8. Keamanan

### 8.1 Verifikasi email dengan OTP
- Kode 6 digit dikirim ke email, **berlaku 5 menit**.
- Maksimal **5 kali percobaan salah**; setelah itu kode hangus dan harus minta kode baru.
- Kode lama otomatis tidak berlaku saat kode baru dibuat.
- Setiap kode punya **tujuan** (`register` atau `reset password`) sehingga kode pendaftaran tidak bisa dipakai untuk reset, dan sebaliknya.

### 8.2 Lupa password
- Setelah OTP benar, sistem memberi **sesi reset** yang **berlaku 15 menit** dan **hanya bisa dipakai satu kali**.
- Sesi reset disimpan dalam bentuk **hash** — isi aslinya tidak bisa dibaca dari database.
- Setelah password diganti, sesi reset dihapus dan **semua sesi login lama dicabut**.

### 8.2a Akun Google (tanpa password)
- Akun yang daftar/masuk lewat **Google** tidak menyimpan password sama sekali (kolom password kosong).
- Form login email + password **menolak** akun Google dengan pesan agar lanjut lewat Google, sehingga emailnya tidak bisa dipakai orang lain untuk masuk dengan password sembarang.
- Pengguna Google tetap bisa **membuat password sendiri** lewat menu Settings → Set Password (tanpa perlu password lama), supaya bisa login dengan email juga.
- **Hapus akun** untuk pengguna Google dikonfirmasi dengan **mengetik email akunnya** (bukan password).

### 8.3 Sesi login aplikasi
- Login menghasilkan **token akses** yang dikirim pada setiap permintaan.
- Token disimpan di server dalam bentuk **hash SHA-256**, jadi bila database bocor, token asli tidak bisa dipakai.
- Endpoint yang butuh login dijaga middleware: tanpa token yang valid → ditolak.
- **Ganti password mencabut semua token lain**, tetapi sesi perangkat yang sedang dipakai tetap aktif.

### 8.4 Hapus akun
- Pengguna harus **mengonfirmasi dengan password**.
- Data pribadi dihapus/dinetralkan (nama menjadi "Deleted User", akun dinonaktifkan).
- **Riwayat transaksi tetap disimpan** untuk keperluan laporan keuangan bioskop/admin — namun tidak lagi terhubung ke identitas asli.

### 8.5 Privasi
- Profil bisa dibuat **privat**: hanya pengikut yang disetujui yang dapat melihat isi profil.
- Pengguna dapat memblokir akun lain; isi dari akun yang memblokir/memblokir kita disembunyikan dari feed.

### 8.6 Moderasi & pelaporan
- Review, custom list, dan pengguna bisa **dilaporkan** dengan alasan (spam, ujaran kebencian, spoiler, dsb).
- Satu pengguna hanya bisa melaporkan objek yang sama satu kali (tidak bisa spam laporan).
- Admin dapat **menyembunyikan** review (tidak dihapus permanen) sehingga bukti tetap ada, atau menghapusnya.
- Review yang disembunyikan tidak muncul di aplikasi.

### 8.7 Keamanan transaksi
- Kursi **dikunci** saat pesanan dibuat sehingga tidak terjadi pemesanan ganda.
- Batas waktu pembayaran mencegah kursi terkunci selamanya.
- **Refund tidak bisa menghapus tiket**: permintaan refund hanya menandai status, tiket tetap sah sampai admin menyetujui.
- **Refund dibatasi 1 jam** setelah pembayaran — kesalahan penyalahgunaan bisa dikembalikan aturannya di sisi server, bukan hanya di tampilan.
- Perubahan/hapus jadwal diblokir jika sudah ada pembayaran, melindungi data penonton.

### 8.8 Keamanan web admin
- Halaman admin memakai **sesi login**; tanpa login otomatis diarahkan ke halaman masuk.
- Aksi penting (approve refund, hapus data) memakai **konfirmasi** sebelum dijalankan.
- Admin tidak bisa melakukan aksi yang merusak data pengguna secara tidak sengaja karena semua form penting memiliki validasi.

---

### 8.9 Nama akun harus unik

Setiap akun memakai nama yang berbeda. Saat mendaftar — baik sebagai pengguna biasa maupun sebagai pemilik bioskop — sistem menolak nama yang sudah dipakai akun lain (tanpa membedakan huruf besar/kecil), dengan pesan **"This name is already taken. Please choose another name."**

Pemeriksaan dilakukan dua kali: saat kode OTP diminta dan saat akun benar-benar dibuat, sehingga nama tidak bisa "dititipkan" oleh dua pendaftar sekaligus. Nama akun yang sudah dihapus (dianonimkan menjadi *deleted user*) tidak ikut dihitung, jadi namanya bisa dipakai lagi.

### 8.10 Login dengan OTP pada kondisi tertentu

Password yang benar saja tidak selalu cukup. Aplikasi mengirim ID perangkat saat login, dan server meminta **kode OTP lewat email** bila:

1. **Perangkat berbeda / baru** — login pertama kali dari ponsel yang belum pernah dipakai untuk akun itu.
2. **Perangkat lama tidak dipakai** — perangkat yang sama tetapi terakhir dipakai lebih dari **30 hari** lalu.

Bila kondisinya aman (perangkat sama dan masih dalam 30 hari), login langsung berhasil tanpa OTP.

Alurnya: masukkan email + password → bila perlu verifikasi, aplikasi membuka halaman kode OTP (kode dikirim ke email, berlaku 5 menit, maksimal 5 percobaan) → setelah kode benar, sesi dibuat dan perangkat dicatat sebagai perangkat tepercaya.

Catatan: aplikasi versi lama yang belum mengirim ID perangkat tetap bisa login seperti biasa, sehingga perubahan ini tidak memutus pengguna lama.

### 8.11 Validasi form di aplikasi

Supaya kesalahan input ketahuan sebelum dikirim ke server, setiap kotak form memberi tanda langsung di dalam kotaknya:

| Tanda | Arti |
|---|---|
| Tanpa tanda | Field masih kosong |
| **Centang hijau** | Isi field sudah sesuai aturan |
| **Silang merah** | Isi field belum sesuai aturan |

Aturan yang dipakai:

- **Nama** — hanya huruf dan spasi. Angka, simbol, dan emoji membuat tanda berubah menjadi silang merah.
- **Email** — harus berformat email yang benar (mis. `nama@email.com`).
- **Password** — minimal 6 karakter dan harus gabungan **huruf, angka, dan simbol** (dipakai saat membuat atau mengganti password).
- **Konfirmasi password** — harus sama persis dengan password yang diketik.
- **Login** — password hanya dicek minimal 6 karakter, tidak mewajibkan simbol, agar akun yang sudah ada tetap bisa masuk.

Bila tombol ditekan sementara masih ada field bertanda silang merah, proses **tidak dilanjutkan** dan aplikasi menampilkan pesan singkat (toast) yang menjelaskan penyebabnya, misalnya "Cannot continue: Name cannot contain numbers, symbols or emoji" atau "Cannot continue: Password must contain at least one symbol".

Aturan ini berlaku di layar **Sign In**, **Register**, **Daftar Cinema Partner**, **Lupa Password**, **Ganti/Set Password**, dan **Edit Profil**.

---

## 9. Database (dijelaskan sederhana)
Database bernama **filmverse** dengan **47 tabel**. Dikelompokkan menjadi:

| Kelompok | Isi |
|---|---|
| **Film** | `titles` (data film; di proyek ini namanya `titles`, bukan `films`), genre, orang (cast/kru), relasi film terkait & serupa |
| **Bioskop** | `cinemas` (bioskop), `providers` (jaringan bioskop), `studios` (studio), `seats` (kursi), `showtimes` (jadwal tayang) |
| **Transaksi** | `bookings` (pesanan), `booking_seats` (kursi per pesanan), `payments` (pembayaran), `tickets` (e-ticket + kode QR) |
| **Interaksi** | `reviews`, `review_likes`, `review_comments`, `review_reports`, `watched_films`, `activities` (favorit/watchlist/reminder) |
| **Koleksi** | `custom_lists`, `custom_list_items`, `custom_list_likes`, `custom_list_comments`, `custom_list_reports` |
| **Sosial & akun** | `users`, `user_follows`, `user_blocks`, `user_reports`, `api_tokens`, `email_otps`, `notification_preferences` |
| **Notifikasi** | `notifications` |
| **Pengajuan** | pengajuan bioskop (`cinema_applications`), pengajuan film (`film_submissions`) |

**Relasi inti (mudah dijelaskan):**
- satu **user** punya banyak **review**, dan satu review punya banyak **komentar** (lewat `review_comments`).
- satu **user** punya banyak **custom list**, satu list punya banyak **film** (lewat `custom_list_items`, berurutan).
- satu **bioskop** punya banyak **studio**, satu studio punya banyak **kursi** dan banyak **jadwal**.
- satu **jadwal** punya banyak **pesanan**; satu pesanan punya beberapa **kursi** dan satu **e-ticket**.
- satu **user** bisa **follow**, **blokir**, dan **melaporkan** user lain.

**Mengapa namanya `titles`?** Karena data yang disimpan bukan hanya film layar lebar, tetapi juga **series** dan **animation**, sehingga istilah "judul/titles" lebih tepat.

**Mengapa status film dipisah?** Film punya status tayang `NOW_PLAYING` dan `COMING_SOON`, sehingga aplikasi bisa menampilkan dua kelompok berbeda di beranda.

---

## 10. Hubungan aplikasi dan website

```
Aplikasi Android  ─┐
                   ├──►  Server (Laravel)  ──►  Database MySQL (filmverse)
Website Admin     ─┘
```

- Aplikasi Android dan website admin **tidak menyimpan data sendiri**; keduanya membaca/menulis ke server yang sama.
- Karena itu: film yang ditambahkan admin langsung muncul di aplikasi; jadwal yang dibuat pemilik bioskop langsung bisa dipesan pengguna; laporan yang dikirim pengguna langsung muncul di panel admin.
- Gambar (poster/backdrop) dan e-ticket juga dilayani server yang sama.

---

## 11. Teknologi (ringkas)

| Bagian | Teknologi | Alasan |
|---|---|---|
| Server/API + web admin | Laravel 12 (PHP), MySQL | cepat dibangun, banyak fitur bawaan (validasi, migrasi, sesi, email) |
| Aplikasi Android | Kotlin + Jetpack Compose (Material 3) | tampilan modern, satu bahasa untuk UI & logika |
| Pola aplikasi | MVVM + Repository | memisahkan tampilan, logika, dan sumber data agar mudah dirawat |
| Gambar | Coil + thumbnail WebP 300×450 | poster tampil cepat tanpa mengunduh file besar |

---

## 12. Batasan yang perlu diketahui penguji

1. **Pembayaran tidak dilakukan nyata.** Midtrans hanya terkonfigurasi sebagai sandbox dan tidak ditampilkan pada demo.
2. **Belum ada scan tiket** oleh petugas bioskop; e-ticket hanya menampilkan kode QR.
3. **Belum ada pembatasan jumlah percobaan login** (rate limiting) — cukup untuk skala tugas sekolah.
4. Data yang dipakai adalah **data contoh**; dapat di-reset dengan seeder.

---

## 13. Pertanyaan yang mungkin ditanyakan penguji (beserta jawaban singkat)

**T: Aplikasi ini untuk apa?**
J: Katalog film yang sekaligus bisa dipakai memesan kursi bioskop, menulis ulasan, dan membuat daftar film pribadi. Ada juga panel admin untuk mengelola seluruh data.

**T: Siapa saja penggunanya?**
J: Tiga peran — penonton (pengguna umum), pemilik bioskop, dan admin.

**T: Kenapa ada website dan aplikasi?**
J: Aplikasi untuk penonton & pemilik bioskop; website untuk admin karena pengelolaan data lebih nyaman di layar besar.

**T: Bagaimana cara mencegah akun palsu?**
J: Pendaftaran harus diverifikasi lewat **kode OTP ke email**. Kode berlaku 5 menit dan hanya boleh salah 5 kali.

**T: Bagaimana kalau pengguna lupa password?**
J: Lewat OTP ke email. Setelah verifikasi, pengguna mendapat sesi reset 15 menit yang hanya bisa dipakai sekali; setelah password baru disimpan, semua sesi lama dicabut.

**T: Apakah password disimpan apa adanya?**
J: Tidak. Password disimpan dalam bentuk **hash**. Token login juga disimpan sebagai **hash SHA-256**.

**T: Bagaimana mencegah dua orang memesan kursi yang sama?**
J: Saat pesanan dibuat, kursi langsung **dikunci** dan pesanan berbatas waktu. Kursi baru dilepas jika pesanan dibatalkan atau kedaluwarsa.

**T: Bagaimana kalau pengguna ingin membatalkan dan minta uang kembali?**
J: Bisa mengajukan refund **maksimal 1 jam** setelah pembayaran. Tiket **tetap berlaku** sampai admin menyetujui. Jika disetujui, pesanan dibatalkan, kursi dilepas, dan pengguna mendapat notifikasi.

**T: Apa yang bisa dilakukan pemilik bioskop?**
J: Mengatur studio dan kursi, membuat/mengubah/menghapus jadwal tayang, mengajukan film, dan melihat laporan penjualan (bisa diekspor CSV).

**T: Bagaimana menangani ulasan yang tidak pantas?**
J: Pengguna bisa melaporkan review/list/akun dengan alasan tertentu. Admin dapat menyembunyikan atau menghapus review; review yang disembunyikan tidak tampil di aplikasi.

**T: Apa bedanya profil privat?**
J: Isi profil hanya terlihat oleh pengikut yang disetujui. Pengguna lain harus mengirim permintaan follow terlebih dahulu.

**T: Kalau pengguna memblokir orang lain?**
J: Aktivitas keduanya saling disembunyikan (termasuk daftar follow), dan jumlah akun yang diblokir terlihat di menu profil.

**T: Data apa saja yang tersimpan?**
J: Film, bioskop/studio/kursi, jadwal, pesanan & tiket, review & komentar, custom list, data sosial (follow/blokir/laporan), dan notifikasi — total **47 tabel** dalam satu database `filmverse`.

**T: Kenapa tabel film bernama `titles`?**
J: Karena isinya mencakup film, series, dan animation; istilah "titles" lebih tepat daripada "films".

**T: Bagaimana aplikasi tahu film mana yang tayang?**
J: Dihitung dari kenyataan, bukan dari tanda manual. Sebuah film masuk daftar "In Cinema" bila sudah diverifikasi admin **dan** punya jadwal tayang aktif di salah satu studio. Begitu jadwalnya berakhir, film itu otomatis keluar dari daftar.

**T: Kenapa orang mau memakai aplikasi ini, dan referensinya apa?**
J: Karena satu aplikasi menyelesaikan hal yang biasanya terpisah: mencari film, melihat jadwal bioskop yang benar-benar ada, membaca ulasan, menyimpan koleksi, dan memesan kursi. Referensinya TMDB (data film), Letterboxd (sisi sosial rating/review/list), dan TIX ID (alur tiket bioskop). Bedanya, FilmVerse menyatukan ketiganya dalam satu sistem dengan tiga peran — penonton, pemilik bioskop, dan admin — dengan satu data film induk yang dikelola admin (penjelasan lengkap ada di bagian 3 dan 4).

**T: Kalau data dihapus admin, apakah hilang dari aplikasi juga?**
J: Ya, karena aplikasi dan website memakai database yang sama.

**T: Apa yang belum ada di aplikasi ini?**
J: Pembayaran nyata dan scan tiket belum dipakai; keduanya berada di luar cakupan tugas ini. (Bisa disebutkan sebagai rencana pengembangan.)

---

## 14. Ringkasan satu paragraf (untuk pembuka presentasi)

> FilmVerse adalah aplikasi katalog film berbasis Android dengan panel admin berbasis web yang memakai satu database. Pengguna dapat mencari film, menulis ulasan dan komentar, membuat daftar film pribadi, mengikuti pengguna lain, serta memesan kursi bioskop dan menerima e-ticket. Pemilik bioskop mengelola studio, kursi, dan jadwal lewat aplikasi, sedangkan admin mengelola seluruh data, memoderasi ulasan, dan memproses refund melalui website. Keamanan dijaga dengan verifikasi OTP email, hash password dan token, sesi reset sekali pakai, pembatasan refund, penguncian kursi, serta moderasi berbasis laporan.
