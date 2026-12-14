<?php

namespace Database\Seeders;

use App\Models\CinemaApplication;
use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        // Seeder khusus untuk dataset baru agar data lama tidak tertimpa/berubah
        $this->call([
            FilmverseMovieDatasetSeeder::class,
            RelatedAndSimilarMoviesSeeder::class,
        ]);
    }
}
