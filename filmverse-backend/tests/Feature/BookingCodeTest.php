<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Booking;
use App\Models\Cinema;
use App\Models\Genre;
use App\Models\Payment;
use App\Models\Provider;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

/**
 * Kode pesanan harus informatif: genre, tanggal tayang, jam tayang,
 * dan nomor urut pesanan hari itu.
 * Format: FV-GENRE-DDMMYY-HHMM-NN
 */
class BookingCodeTest extends TestCase
{
    use RefreshDatabase;

    private User $user;
    private string $token;
    private Showtime $showtime;
    private Seat $seat;
    private string $serverKey = 'TEST_SERVER_KEY';

    protected function setUp(): void
    {
        parent::setUp();

        config(['midtrans.signature_key' => $this->serverKey]);

        $this->user = User::factory()->create();
        $plain = bin2hex(random_bytes(32));
        ApiToken::create([
            'user_id'    => $this->user->id,
            'name'       => 'test',
            'token'      => hash('sha256', $plain),
            'expires_at' => now()->addDays(30),
        ]);
        $this->token = $plain;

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
            'name'        => 'Code Cinema',
            'city'        => 'Surabaya',
            'address'     => 'Jl. Kode No. 1',
        ]);

        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => 'Studio Kode',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 10,
        ]);

        $this->seat = Seat::create([
            'studio_id'   => $studio->id,
            'row_label'   => 'A',
            'seat_number' => 1,
            'seat_type'   => 'REGULAR',
        ]);

        $title = Title::create([
            'id'            => 'code_film_001',
            'title'         => 'Action Test Film',
            'type'          => 'film',
            'category'      => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 0.0,
        ]);

        $action = Genre::create([
            'name' => 'Action',
            'slug' => 'action',
        ]);
        $title->genres()->attach($action->id);

        $this->showtime = Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => Carbon::create(2026, 12, 5, 20, 0, 0),
            'end_time'   => Carbon::create(2026, 12, 5, 22, 0, 0),
            'price'      => 50000,
            'is_active'  => true,
        ]);
    }

    private function book(): string
    {
        $response = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson('/api/bookings', [
                'showtime_id' => $this->showtime->id,
                'seat_ids'    => [$this->seat->id],
            ]);

        $response->assertStatus(201);

        return $response->json('booking_code');
    }

    public function test_booking_code_contains_genre_date_time_and_sequence(): void
    {
        $code = $this->book();

        // FV-ACT-051226-2000-01 → genre Action, 5 Des 2026, 20:00, pesanan ke-1
        $this->assertMatchesRegularExpression('/^FV-ACT-051226-2000-\d{2}$/', $code);
        $this->assertSame('FV-ACT-051226-2000-01', $code);
    }

    public function test_sequence_increases_for_next_booking_on_same_day(): void
    {
        $first = $this->book();

        $seat2 = Seat::create([
            'studio_id'   => $this->showtime->studio_id,
            'row_label'   => 'A',
            'seat_number' => 2,
            'seat_type'   => 'REGULAR',
        ]);

        $second = $this->withHeaders(['Authorization' => "Bearer {$this->token}"])
            ->postJson('/api/bookings', [
                'showtime_id' => $this->showtime->id,
                'seat_ids'    => [$seat2->id],
            ])
            ->assertStatus(201)
            ->json('booking_code');

        $this->assertSame('FV-ACT-051226-2000-01', $first);
        $this->assertSame('FV-ACT-051226-2000-02', $second);
    }

    public function test_film_without_genre_uses_gen_marker(): void
    {
        $this->showtime->title->genres()->detach();

        $code = $this->book();

        $this->assertStringStartsWith('FV-GEN-051226-2000-', $code);
    }

    public function test_ticket_code_matches_booking_code_after_payment(): void
    {
        $code = $this->book();
        $booking = Booking::where('booking_code', $code)->firstOrFail();

        // Payment sudah dibuat otomatis oleh BookingService dengan order_id = kode pesanan
        $this->assertNotNull($booking->payment, 'Booking harus punya baris payment');
        $this->assertSame($code, $booking->payment->midtrans_order_id);

        $payload = [
            'transaction_time'   => now()->toDateTimeString(),
            'transaction_status' => 'settlement',
            'transaction_id'     => 'trx-' . uniqid(),
            'status_message'     => 'midtrans payment notification',
            'status_code'        => '200',
            'payment_type'       => 'bank_transfer',
            'order_id'           => $code,
            'merchant_id'        => 'TEST_MERCHANT',
            'gross_amount'       => '55000.00',
            'fraud_status'       => 'accept',
            'currency'           => 'IDR',
        ];
        $payload['signature_key'] = hash(
            'sha512',
            $payload['order_id'] . $payload['status_code'] . $payload['gross_amount'] . $this->serverKey
        );

        $this->postJson('/api/payments/midtrans/notification', $payload)->assertOk();

        $ticket = $booking->refresh()->ticket;
        $this->assertNotNull($ticket);
        $this->assertSame($code, $ticket->ticket_code);
        $this->assertStringContainsString('"ticket_code":"' . $code . '"', (string) $ticket->qr_payload);
    }
}
