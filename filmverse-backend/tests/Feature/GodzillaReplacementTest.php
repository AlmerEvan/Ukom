<?php

namespace Tests\Feature;

use App\Models\Booking;
use App\Models\Cinema;
use App\Models\Provider;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Database\Seeders\CinemaAndComingSoonSeeder;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class GodzillaReplacementTest extends TestCase
{
    use RefreshDatabase;

    public function test_seeder_replaces_practical_magic_with_godzilla_minus_zero(): void
    {
        // 1. Simulasikan adanya film lama Practical Magic 2 di database
        Title::create([
            'id'            => 'practical_magic_2_2026',
            'title'         => 'Practical Magic 2',
            'type'          => 'film',
            'category'      => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 0.0,
        ]);

        $this->assertDatabaseHas('titles', ['id' => 'practical_magic_2_2026']);

        // 2. Jalankan CinemaAndComingSoonSeeder
        $this->seed(CinemaAndComingSoonSeeder::class);

        // 3. Pastikan Practical Magic 2 terhapus
        $this->assertDatabaseMissing('titles', ['id' => 'practical_magic_2_2026']);

        // 4. Pastikan Godzilla Minus Zero ada dengan data yang benar
        $this->assertDatabaseHas('titles', [
            'id'            => 'godzilla_minus_zero_2026',
            'title'         => 'Godzilla Minus Zero',
            'duration'      => 119,
            'country'       => 'Japan',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 8.0,
            'director_id'   => 'dir_takashi_yamazaki',
        ]);

        // 5. In Cinema hanya menampilkan film yang punya jadwal aktif.
        //    Tanpa jadwal, film belum muncul.
        $firstResponse = $this->getJson('/api/films/in-cinema');
        $firstResponse->assertStatus(200);
        $firstIds = collect($firstResponse->json('data') ?? $firstResponse->json())->pluck('id');
        $this->assertFalse($firstIds->contains('godzilla_minus_zero_2026'));

        // 6. Buat bioskop + studio + jadwal untuk film tersebut
        $provider = \App\Models\Provider::create([
            'key'              => 'xxi-godzilla',
            'name'             => 'Cinema XXI',
            'tmdb_provider_id' => 0,
            'type'             => 'cinema',
            'is_cinema'        => true,
            'region'           => 'Indonesia',
            'display_priority' => 1,
        ]);

        $cinema = Cinema::create([
            'provider_id' => $provider->id,
            'name'        => 'Jadwal XXI',
            'city'        => 'Surabaya',
            'address'     => 'Jl. Jadwal No. 1',
        ]);

        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => 'Studio 1',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 10,
        ]);

        Showtime::create([
            'title_id'   => 'godzilla_minus_zero_2026',
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(2),
            'price'      => 45000,
            'is_active'  => true,
        ]);

        // 7. Sekarang film muncul di In Cinema
        $response = $this->getJson('/api/films/in-cinema');
        $response->assertStatus(200);

        $titles = collect($response->json('data') ?? $response->json())->pluck('id');
        $this->assertTrue($titles->contains('godzilla_minus_zero_2026'));
        $this->assertFalse($titles->contains('practical_magic_2_2026'));
    }

    public function test_deletion_is_skipped_when_paid_booking_exists(): void
    {
        $user = User::factory()->create();

        $provider = Provider::create([
            'key'              => 'xxi',
            'name'             => 'Cinema XXI',
            'tmdb_provider_id' => 0,
            'type'             => 'cinema',
            'is_cinema'        => true,
            'region'           => 'Indonesia',
            'display_priority' => 1,
        ]);

        $cinema = Cinema::create([
            'provider_id' => $provider->id,
            'name'        => 'Test XXI',
            'city'        => 'Surabaya',
            'address'     => 'Jl. Test No. 1',
        ]);

        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => 'Studio 1',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 10,
        ]);

        $title = Title::create([
            'id'            => 'practical_magic_2_2026',
            'title'         => 'Practical Magic 2',
            'type'          => 'film',
            'category'      => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 0.0,
        ]);

        $showtime = Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(2),
            'price'      => 50000,
            'is_active'  => true,
        ]);

        Booking::create([
            'booking_code' => 'TESTPAIDBOOKING',
            'user_id'      => $user->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 1,
            'subtotal'     => 50000,
            'service_fee'  => 5000,
            'total_amount' => 55000,
            'status'       => 'PAID',
            'expires_at'   => now()->addMinutes(15),
            'paid_at'      => now(),
        ]);

        // Jalankan seeder
        $this->seed(CinemaAndComingSoonSeeder::class);

        // Practical Magic 2 tidak boleh dihapus karena ada transaksi PAID
        $this->assertDatabaseHas('titles', ['id' => 'practical_magic_2_2026']);

        // Jalankan dengan force = true
        $seeder = new CinemaAndComingSoonSeeder();
        $seeder->force = true;
        $seeder->run();

        // Practical Magic 2 sekarang harus terhapus
        $this->assertDatabaseMissing('titles', ['id' => 'practical_magic_2_2026']);
        $this->assertDatabaseHas('titles', ['id' => 'godzilla_minus_zero_2026']);
    }
}
