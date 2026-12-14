<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;

/**
 * Satu perintah untuk menyiapkan seluruh data demo:
 *
 *     php artisan migrate:fresh --seed
 *
 * Urutan seeder penting:
 * 1. Katalog film + relasi (genre, pemain, film serupa)
 * 2. Provider & bioskop beserta studio dan kursinya
 * 3. Akun demo (admin & pengguna)
 * 4. Pemilik bioskop + pengajuan film tiap bioskop
 * 5. Jadwal tayang 7 hari ke depan
 */
class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $this->call([
            // 1. Katalog film
            FilmVerseSeeder::class,
            FilmverseMovieDatasetSeeder::class,
            RelatedAndSimilarMoviesSeeder::class,
            CinemaAndComingSoonSeeder::class,

            // 2. Bioskop, studio, dan kursi
            TicketingSeeder::class,

            // 3. Akun demo (admin, pengguna)
            DemoAccountsSeeder::class,

            // 4. Pemilik bioskop + film yang diajukan tiap bioskop
            CinemaOwnerSeeder::class,

            // 5. Jadwal tayang 7 hari ke depan
            ShowtimeScheduleSeeder::class,
        ]);
    }
}
