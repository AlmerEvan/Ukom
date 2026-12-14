<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\Provider;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class BookingTest extends TestCase
{
    use RefreshDatabase;

    private User $user;
    private string $token;
    private Showtime $showtime;
    private Seat $seat1;
    private Seat $seat2;

    protected function setUp(): void
    {
        parent::setUp();

        // Buat user dan token
        $this->user = User::factory()->create();
        $plain       = bin2hex(random_bytes(32));
        ApiToken::create([
            'user_id'    => $this->user->id,
            'name'       => 'test',
            'token'      => hash('sha256', $plain),
            'expires_at' => now()->addDays(30),
        ]);
        $this->token = $plain;

        // Buat provider, cinema, studio, seats, title, showtime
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
            'name'        => 'Test Cinema',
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

        $this->seat1 = Seat::create([
            'studio_id'   => $studio->id,
            'row_label'   => 'A',
            'seat_number' => 1,
            'seat_type'   => 'REGULAR',
        ]);

        $this->seat2 = Seat::create([
            'studio_id'   => $studio->id,
            'row_label'   => 'A',
            'seat_number' => 2,
            'seat_type'   => 'REGULAR',
        ]);

        $title = Title::create([
            'id'           => 'test_film_001',
            'title'        => 'Test Film',
            'type'         => 'film',
            'category'     => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'       => 0.0,
        ]);

        $this->showtime = Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => Carbon::tomorrow()->setHour(10)->setMinute(0),
            'end_time'   => Carbon::tomorrow()->setHour(12)->setMinute(0),
            'price'      => 50000,
            'is_active'  => true,
        ]);
    }

    /**
     * Test: kursi yang sama tidak bisa dipesan dua kali.
     * Request kedua harus mendapat 422 "Seat already booked."
     */
    public function test_double_seat_rejected(): void
    {
        // Request pertama — berhasil
        $response1 = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson('/api/bookings', [
                'showtime_id' => $this->showtime->id,
                'seat_ids'    => [$this->seat1->id],
            ]);

        $response1->assertStatus(201);
        $this->assertDatabaseHas('bookings', ['showtime_id' => $this->showtime->id]);

        // Request kedua — kursi sama, harus ditolak
        $response2 = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson('/api/bookings', [
                'showtime_id' => $this->showtime->id,
                'seat_ids'    => [$this->seat1->id],
            ]);

        $response2->assertStatus(422);
        $response2->assertJsonFragment(['message' => 'Seat already booked.']);

        // Pastikan hanya 1 booking yang terbuat
        $this->assertDatabaseCount('bookings', 1);
    }

    /**
     * Test: booking PENDING yang melewati expires_at di-expire oleh scheduler,
     * kursi dibebaskan (booking_seats dihapus).
     */
    public function test_expired_booking_releases_seats(): void
    {
        // Buat booking PENDING dengan expires_at di masa lalu
        $booking = Booking::create([
            'booking_code' => 'TESTEXPIRE',
            'user_id'      => $this->user->id,
            'showtime_id'  => $this->showtime->id,
            'total_seats'  => 1,
            'subtotal'     => 50000,
            'service_fee'  => 5000,
            'total_amount' => 55000,
            'status'       => 'PENDING',
            'expires_at'   => now()->subMinutes(1), // sudah lewat
        ]);

        BookingSeat::create([
            'booking_id'  => $booking->id,
            'showtime_id' => $this->showtime->id,
            'seat_id'     => $this->seat1->id,
            'price'       => 50000,
        ]);

        // Pastikan data ada sebelum scheduler jalan
        $this->assertDatabaseHas('booking_seats', ['booking_id' => $booking->id]);
        $this->assertDatabaseHas('bookings', ['id' => $booking->id, 'status' => 'PENDING']);

        // Jalankan logika scheduler secara langsung (sama persis dengan closure di console.php)
        \App\Models\Booking::where('status', 'PENDING')
            ->where('expires_at', '<', now())
            ->each(function ($b) {
                \App\Models\BookingSeat::where('booking_id', $b->id)->delete();
                $b->update(['status' => 'EXPIRED']);
            });

        // Booking sekarang harus EXPIRED
        $this->assertDatabaseHas('bookings', ['id' => $booking->id, 'status' => 'EXPIRED']);

        // Kursi harus sudah dilepas
        $this->assertDatabaseMissing('booking_seats', ['booking_id' => $booking->id]);
    }

    /**
     * Test: GET /api/bookings/{id} langsung expire booking PENDING yang sudah lewat waktu
     * dan mengembalikan status EXPIRED.
     */
    public function test_show_lazy_expires_overdue_pending_booking(): void
    {
        // Buat booking PENDING dengan expires_at di masa lalu
        $booking = Booking::create([
            'booking_code' => 'LAZYEXPIRE',
            'user_id'      => $this->user->id,
            'showtime_id'  => $this->showtime->id,
            'total_seats'  => 1,
            'subtotal'     => 50000,
            'service_fee'  => 5000,
            'total_amount' => 55000,
            'status'       => 'PENDING',
            'expires_at'   => now()->subSeconds(30),
        ]);

        BookingSeat::create([
            'booking_id'  => $booking->id,
            'showtime_id' => $this->showtime->id,
            'seat_id'     => $this->seat1->id,
            'price'       => 50000,
        ]);

        $response = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->getJson("/api/bookings/{$booking->id}");

        $response->assertStatus(200);
        $response->assertJsonFragment(['status' => 'EXPIRED']);

        // Kursi harus sudah dilepas
        $this->assertDatabaseMissing('booking_seats', ['booking_id' => $booking->id]);
        $this->assertDatabaseHas('bookings', ['id' => $booking->id, 'status' => 'EXPIRED']);
    }

    /**
     * Test: POST /api/bookings/{id}/cancel pada booking PENDING yang sudah lewat waktu
     * harus mengembalikan 422 dengan status EXPIRED (bukan membatalkan).
     */
    public function test_cancel_lazy_expires_overdue_pending_then_rejects(): void
    {
        $booking = Booking::create([
            'booking_code' => 'LAZYCANCEL',
            'user_id'      => $this->user->id,
            'showtime_id'  => $this->showtime->id,
            'total_seats'  => 1,
            'subtotal'     => 50000,
            'service_fee'  => 5000,
            'total_amount' => 55000,
            'status'       => 'PENDING',
            'expires_at'   => now()->subSeconds(30),
        ]);

        BookingSeat::create([
            'booking_id'  => $booking->id,
            'showtime_id' => $this->showtime->id,
            'seat_id'     => $this->seat1->id,
            'price'       => 50000,
        ]);

        $response = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson("/api/bookings/{$booking->id}/cancel");

        // Setelah lazy expire, status bukan PENDING lagi — cancel harus ditolak 422
        $response->assertStatus(422);
        $response->assertJsonFragment(['message' => 'Only PENDING bookings can be cancelled. Current status: EXPIRED.']);

        // Booking status harus EXPIRED, bukan CANCELLED
        $this->assertDatabaseHas('bookings', ['id' => $booking->id, 'status' => 'EXPIRED']);
    }

    /**
     * Test: booking baru memiliki seat_labels yang terisi dengan benar.
     */
    public function test_booking_stores_seat_labels(): void
    {
        $response = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson('/api/bookings', [
                'showtime_id' => $this->showtime->id,
                'seat_ids'    => [$this->seat1->id, $this->seat2->id],
            ]);

        $response->assertStatus(201);
        $response->assertJsonFragment(['seat_labels' => 'A1, A2']);

        $this->assertDatabaseHas('bookings', [
            'showtime_id' => $this->showtime->id,
            'seat_labels' => 'A1, A2',
        ]);
    }
}
