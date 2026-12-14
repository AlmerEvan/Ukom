<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class CinemaOwnerApiTest extends TestCase
{
    use RefreshDatabase;

    private User $owner;
    private Cinema $cinema;
    private string $ownerToken;

    protected function setUp(): void
    {
        parent::setUp();

        // Buat Owner & Bioskop miliknya
        $this->cinema = Cinema::create([
            'name'      => 'Grand Cineplex XXI',
            'city'      => 'Jakarta',
            'address'   => 'Jl. Thamrin No. 1',
            'phone'     => '021-12345678',
            'photo_url' => 'https://example.com/cineplex.jpg',
        ]);

        $this->owner = User::create([
            'name'      => 'Cinema Owner',
            'email'     => 'owner@filmverse.com',
            'password'  => bcrypt('password123'),
            'role'      => 'cinema_owner',
            'is_active' => true,
            'cinema_id' => $this->cinema->id,
        ]);

        $this->cinema->update(['owner_id' => $this->owner->id]);

        $plain = bin2hex(random_bytes(32));
        ApiToken::create([
            'user_id'    => $this->owner->id,
            'name'       => 'test-token',
            'token'      => hash('sha256', $plain),
            'expires_at' => now()->addDays(30),
        ]);
        $this->ownerToken = $plain;
    }

    private function authHeaders(): array
    {
        return [
            'Authorization' => 'Bearer ' . $this->ownerToken,
            'Accept'        => 'application/json',
        ];
    }

    public function test_get_cinema_info(): void
    {
        $response = $this->withHeaders($this->authHeaders())
            ->getJson('/api/owner/cinema');

        $response->assertStatus(200)
            ->assertJson([
                'id'           => $this->cinema->id,
                'name'         => 'Grand Cineplex XXI',
                'city'         => 'Jakarta',
                'phone'        => '021-12345678',
                'studio_count' => 0,
            ]);
    }

    public function test_update_cinema_info(): void
    {
        $payload = [
            'name'    => 'Grand XXI Updated',
            'city'    => 'Bandung',
            'address' => 'Jl. Asia Afrika No. 10',
            'phone'   => '022-87654321',
        ];

        $response = $this->withHeaders($this->authHeaders())
            ->putJson('/api/owner/cinema', $payload);

        $response->assertStatus(200)
            ->assertJson([
                'name'  => 'Grand XXI Updated',
                'city'  => 'Bandung',
                'phone' => '022-87654321',
            ]);

        $this->assertDatabaseHas('cinemas', [
            'id'   => $this->cinema->id,
            'name' => 'Grand XXI Updated',
            'city' => 'Bandung',
        ]);
    }

    public function test_crud_studio(): void
    {
        // 1. Store Studio
        $storeRes = $this->withHeaders($this->authHeaders())
            ->postJson('/api/owner/studios', [
                'name'     => 'Studio 1 IMAX',
                'capacity' => 150,
                'type'     => 'IMAX',
            ]);

        $storeRes->assertStatus(201)
            ->assertJson([
                'studio' => [
                    'name'     => 'Studio 1 IMAX',
                    'capacity' => 150,
                    'type'     => 'IMAX',
                ],
            ]);

        $studioId = $storeRes->json('studio.id');

        // 2. Get Studios
        $getRes = $this->withHeaders($this->authHeaders())
            ->getJson('/api/owner/studios');

        $getRes->assertStatus(200)
            ->assertJsonFragment(['name' => 'Studio 1 IMAX']);

        // 3. Update Studio
        $updateRes = $this->withHeaders($this->authHeaders())
            ->putJson("/api/owner/studios/{$studioId}", [
                'name' => 'Studio 1 Super IMAX',
            ]);

        $updateRes->assertStatus(200)
            ->assertJson([
                'studio' => ['name' => 'Studio 1 Super IMAX'],
            ]);

        // 4. Delete Studio
        $deleteRes = $this->withHeaders($this->authHeaders())
            ->deleteJson("/api/owner/studios/{$studioId}");

        $deleteRes->assertStatus(200);
        $this->assertDatabaseMissing('studios', ['id' => $studioId]);
    }

    public function test_cannot_delete_studio_with_active_showtime(): void
    {
        $studio = Studio::create([
            'cinema_id'  => $this->cinema->id,
            'name'       => 'Studio 2',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);

        $title = Title::create([
            'id'                => 'test_movie_001',
            'title'             => 'Test Movie',
            'overview'          => 'Overview',
            'type'              => 'movie',
            'status'            => 'Released',
            'cinema_status'     => 'NOW_PLAYING',
            'duration'          => 120,
            'has_cinemas_track' => true,
        ]);

        Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(2),
            'price'      => 50000,
            'is_active'  => true,
        ]);

        $res = $this->withHeaders($this->authHeaders())
            ->deleteJson("/api/owner/studios/{$studio->id}");

        $res->assertStatus(422)
            ->assertJson(['message' => 'Studio still has active showtimes']);
    }

    public function test_generate_and_get_seats(): void
    {
        $studio = Studio::create([
            'cinema_id'  => $this->cinema->id,
            'name'       => 'Studio Kursi',
            'type'       => 'REGULAR',
            'total_rows' => 0,
            'total_cols' => 0,
        ]);

        // Generate kursi: 3 baris (A, B, C), masing-masing 4 kursi = 12 kursi
        $payload = [
            'rows'          => ['A', 'B', 'C'],
            'seats_per_row' => 4,
        ];

        $res = $this->withHeaders($this->authHeaders())
            ->postJson("/api/owner/studios/{$studio->id}/seats/generate", $payload);

        $res->assertStatus(201)
            ->assertJson([
                'total_seats' => 12,
            ]);

        $this->assertDatabaseHas('studios', [
            'id'         => $studio->id,
            'capacity'   => 12,
            'total_rows' => 3,
            'total_cols' => 4,
        ]);

        $this->assertDatabaseHas('seats', [
            'studio_id'   => $studio->id,
            'row_label'   => 'A',
            'seat_number' => 1,
        ]);
        $this->assertDatabaseHas('seats', [
            'studio_id'   => $studio->id,
            'row_label'   => 'C',
            'seat_number' => 4,
        ]);

        // Get Seats
        $getSeatsRes = $this->withHeaders($this->authHeaders())
            ->getJson("/api/owner/studios/{$studio->id}/seats");

        $getSeatsRes->assertStatus(200)
            ->assertJsonCount(12, 'seats');
    }

    public function test_crud_showtime_with_overlap_detection(): void
    {
        $studio = Studio::create([
            'cinema_id'  => $this->cinema->id,
            'name'       => 'Studio 3',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);

        $film = Title::create([
            'id'                => 'film_interstellar',
            'title'             => 'Interstellar',
            'overview'          => 'Space exploration',
            'type'              => 'movie',
            'status'            => 'Released',
            'cinema_status'     => 'NOW_PLAYING',
            'duration'          => 120, // 2 jam
            'has_cinemas_track' => true,
        ]);

        // Film harus lebih dulu diajukan & disetujui untuk bioskop ini
        FilmSubmission::create([
            'cinema_id'      => $this->cinema->id,
            'title_id'       => $film->id,
            'status'         => 'approved',
            'removal_status' => 'none',
            'reviewed_at'    => now(),
        ]);

        // Tanggal dinamis: selalu beberapa hari ke depan agar tidak ditolak validasi jadwal lampau
        $startTime1 = Carbon::now()->addDays(3)->setTime(14, 0);

        // 1. Buat showtime pertama (14:00 - 16:00)
        $res1 = $this->withHeaders($this->authHeaders())
            ->postJson('/api/owner/showtimes', [
                'film_id'    => $film->id,
                'studio_id'  => $studio->id,
                'start_time' => $startTime1->toIso8601String(),
                'price'      => 45000,
            ]);

        $res1->assertStatus(201)
            ->assertJson([
                'showtime' => [
                    'film_title'  => 'Interstellar',
                    'studio_name' => 'Studio 3',
                    'price'       => 45000,
                    'language'    => 'SUBTITLE',
                ],
            ]);

        $showtimeId = $res1->json('showtime.id');

        // 2. Coba buat jadwal yang bentrok (overlap: 15:00 - 17:00 di studio yang sama) -> 422
        $startTimeOverlap = $startTime1->copy()->setTime(15, 0);
        $resOverlap = $this->withHeaders($this->authHeaders())
            ->postJson('/api/owner/showtimes', [
                'film_id'    => $film->id,
                'studio_id'  => $studio->id,
                'start_time' => $startTimeOverlap->toIso8601String(),
                'price'      => 45000,
            ]);

        $resOverlap->assertStatus(422)
            ->assertJson(['message' => 'This showtime overlaps another showtime in the same studio']);

        // 3. Get showtimes list
        $getListRes = $this->withHeaders($this->authHeaders())
            ->getJson('/api/owner/showtimes?film_id=' . $film->id);

        $getListRes->assertStatus(200)
            ->assertJsonFragment(['film_title' => 'Interstellar']);

        // 4. Update showtime (update harga)
        $resUpdate = $this->withHeaders($this->authHeaders())
            ->putJson("/api/owner/showtimes/{$showtimeId}", [
                'price'    => 55000,
            ]);

        $resUpdate->assertStatus(200)
            ->assertJson([
                'showtime' => [
                    'price'    => 55000,
                    'language' => 'SUBTITLE',
                ],
            ]);

        // 5. Delete showtime
        $resDelete = $this->withHeaders($this->authHeaders())
            ->deleteJson("/api/owner/showtimes/{$showtimeId}");

        $resDelete->assertStatus(200);
        $this->assertDatabaseMissing('showtimes', ['id' => $showtimeId]);
    }

    public function test_sales_report_aggregation(): void
    {
        $studio = Studio::create([
            'cinema_id'  => $this->cinema->id,
            'name'       => 'Studio Sales',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);

        $film = Title::create([
            'id'                => 'film_avatar3',
            'title'             => 'Avatar 3',
            'overview'          => 'Pandora adventure',
            'type'              => 'movie',
            'status'            => 'Released',
            'cinema_status'     => 'NOW_PLAYING',
            'duration'          => 180,
            'has_cinemas_track' => true,
        ]);

        $showtime = Showtime::create([
            'title_id'   => $film->id,
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(3),
            'price'      => 50000,
            'is_active'  => true,
        ]);

        // Buat 2 booking PAID pada tanggal 2026-11-15
        $bookingDate = Carbon::parse('2026-11-15 10:00:00');
        Booking::create([
            'booking_code' => 'BK-001',
            'user_id'      => $this->owner->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 2,
            'subtotal'     => 96000,
            'service_fee'  => 4000,
            'total_amount' => 100000,
            'status'       => 'PAID',
            'paid_at'      => $bookingDate,
            'expires_at'   => $bookingDate->copy()->addMinutes(15),
        ]);

        Booking::create([
            'booking_code' => 'BK-002',
            'user_id'      => $this->owner->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 3,
            'subtotal'     => 146000,
            'service_fee'  => 4000,
            'total_amount' => 150000,
            'status'       => 'PAID',
            'paid_at'      => $bookingDate,
            'expires_at'   => $bookingDate->copy()->addMinutes(15),
        ]);

        // 1 Booking PENDING (tidak boleh masuk hitungan report)
        Booking::create([
            'booking_code' => 'BK-003',
            'user_id'      => $this->owner->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 1,
            'subtotal'     => 46000,
            'service_fee'  => 4000,
            'total_amount' => 50000,
            'status'       => 'PENDING',
            'expires_at'   => now()->addMinutes(15),
        ]);

        $res = $this->withHeaders($this->authHeaders())
            ->getJson('/api/owner/reports/sales?from=2026-11-01&to=2026-11-30');

        $res->assertStatus(200)
            ->assertJson([
                'period' => [
                    'from' => '2026-11-01',
                    'to'   => '2026-11-30',
                ],
                'summary' => [
                    'total_bookings' => 2,
                    'total_revenue'  => 250000,
                    'total_tickets'  => 5,
                ],
            ]);

        $res->assertJsonFragment([
            'film_id'     => $film->id,
            'film_title'  => 'Avatar 3',
            'bookings'    => 2,
            'tickets'     => 5,
            'revenue'     => 250000,
        ]);

        $res->assertJsonFragment([
            'date'     => '2026-11-15',
            'bookings' => 2,
            'revenue'  => 250000,
        ]);
    }
}
