<?php

namespace Tests\Feature;

use App\Models\Cinema;
use App\Models\ApiToken;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use App\Support\ShowtimeLifecycle;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class ShowtimeLifecycleTest extends TestCase
{
    use RefreshDatabase;

    protected function setUp(): void
    {
        parent::setUp();
        ShowtimeLifecycle::reset();
    }

    private function makeShowtime(string $id, $start, $end): Showtime
    {
        $cinema = Cinema::create([
            'name'    => 'Lifecycle Cinema ' . $id,
            'city'    => 'Sidoarjo',
            'address' => 'Jl. Test',
        ]);

        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => 'Studio ' . $id,
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);

        $title = Title::create([
            'id'                => 'lifecycle_film_' . $id,
            'title'             => 'Lifecycle Film ' . $id,
            'overview'          => 'Test',
            'type'              => 'movie',
            'status'            => 'Released',
            'cinema_status'     => 'NOW_PLAYING',
            'duration'          => 120,
            'has_cinemas_track' => true,
        ]);

        return Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => $start,
            'end_time'   => $end,
            'price'      => 45000,
            'is_active'  => true,
        ]);
    }

    public function test_showtime_that_already_ended_is_deactivated(): void
    {
        $past = $this->makeShowtime('past', now()->subDays(2), now()->subDays(2)->addHours(2));

        ShowtimeLifecycle::deactivateExpired();

        $this->assertFalse($past->fresh()->is_active);
    }

    public function test_upcoming_showtime_stays_active(): void
    {
        $future = $this->makeShowtime('future', now()->addDay(), now()->addDay()->addHours(2));

        ShowtimeLifecycle::deactivateExpired();

        $this->assertTrue($future->fresh()->is_active);
    }

    public function test_expired_showtime_is_hidden_from_the_app_cinema_list(): void
    {
        $past = $this->makeShowtime('app', now()->subDay(), now()->subDay()->addHours(2));

        $user = User::create([
            'name'     => 'Viewer',
            'email'    => 'viewer@filmverse.com',
            'password' => bcrypt('password123'),
            'role'     => 'user',
        ]);

        $plain = bin2hex(random_bytes(20));
        ApiToken::create([
            'user_id' => $user->id,
            'name'    => 'lifecycle-test',
            'token'   => hash('sha256', $plain),
        ]);

        // Endpoint cinemas memanggil lifecycle lalu menyaring jadwal aktif
        $this->withHeaders([
            'Authorization' => 'Bearer ' . $plain,
            'Accept'        => 'application/json',
        ])->getJson('/api/films/' . $past->title_id . '/cinemas')->assertStatus(200);

        $this->assertFalse($past->fresh()->is_active);
    }
}
