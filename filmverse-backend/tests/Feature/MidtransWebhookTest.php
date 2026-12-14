<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\Payment;
use App\Models\Provider;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Ticket;
use App\Models\Title;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class MidtransWebhookTest extends TestCase
{
    use RefreshDatabase;

    private Booking $booking;
    private Payment $payment;
    private Seat $seat;

    /** Midtrans server key yang dipakai di test — cocokkan dengan config/midtrans.php */
    private string $serverKey = 'TEST_SERVER_KEY';

    protected function setUp(): void
    {
        parent::setUp();

        // Set config key agar signature bisa diverifikasi dalam test
        config(['midtrans.signature_key' => $this->serverKey]);

        $user = User::factory()->create(['name' => 'Test User', 'email' => 'test@example.com']);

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

        $this->seat = Seat::create([
            'studio_id'   => $studio->id,
            'row_label'   => 'A',
            'seat_number' => 1,
            'seat_type'   => 'REGULAR',
        ]);

        $title = Title::create([
            'id'            => 'test_film_001',
            'title'         => 'Test Film',
            'type'          => 'film',
            'category'      => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 0.0,
        ]);

        $showtime = Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => Carbon::tomorrow()->setHour(10)->setMinute(0),
            'end_time'   => Carbon::tomorrow()->setHour(12)->setMinute(0),
            'price'      => 50000,
            'is_active'  => true,
        ]);

        $this->booking = Booking::create([
            'booking_code' => 'AB261106TEST',
            'user_id'      => $user->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 1,
            'seat_labels'  => 'A1',
            'subtotal'     => 50000,
            'service_fee'  => 5000,
            'total_amount' => 55000,
            'status'       => 'PENDING',
            'expires_at'   => now()->addMinutes(15),
        ]);

        BookingSeat::create([
            'booking_id'  => $this->booking->id,
            'showtime_id' => $showtime->id,
            'seat_id'     => $this->seat->id,
            'price'       => 50000,
        ]);

        $this->payment = Payment::create([
            'booking_id'         => $this->booking->id,
            'midtrans_order_id'  => $this->booking->booking_code,
            'snap_token'         => 'test-snap-token',
            'redirect_url'       => 'https://app.sandbox.midtrans.com/snap/v3/redirection/test-snap-token',
            'gross_amount'       => 55000,
            'transaction_status' => 'pending',
        ]);
    }

    /**
     * Buat payload notifikasi Midtrans dengan signature valid.
     */
    private function makePayload(array $overrides = []): array
    {
        $base = [
            'transaction_time'   => now()->toDateTimeString(),
            'transaction_status' => 'settlement',
            'transaction_id'     => 'trx-' . uniqid(),
            'status_message'     => 'midtrans payment notification',
            'status_code'        => '200',
            'payment_type'       => 'bank_transfer',
            'order_id'           => $this->booking->booking_code,
            'merchant_id'        => 'TEST_MERCHANT',
            'gross_amount'       => '55000.00',
            'fraud_status'       => 'accept',
            'currency'           => 'IDR',
        ];

        $merged = array_merge($base, $overrides);

        // Hitung signature
        $merged['signature_key'] = hash('sha512',
            $merged['order_id'] . $merged['status_code'] . $merged['gross_amount'] . $this->serverKey
        );

        return $merged;
    }

    /**
     * Test 1: settlement → booking PAID, tiket terbit.
     */
    public function test_valid_settlement_marks_booking_paid_and_issues_ticket(): void
    {
        $payload = $this->makePayload(['transaction_status' => 'settlement', 'fraud_status' => 'accept']);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        $this->assertDatabaseHas('bookings', [
            'id'     => $this->booking->id,
            'status' => 'PAID',
        ]);

        $this->assertDatabaseHas('payments', [
            'id'                 => $this->payment->id,
            'transaction_status' => 'settlement',
        ]);

        // Tiket harus terbit
        $this->assertDatabaseCount('tickets', 1);
        $ticket = Ticket::where('booking_id', $this->booking->id)->first();
        $this->assertNotNull($ticket);
        // Kode tiket sama dengan kode pesanan (FV-GENRE-DDMMYY-HHMM-NN)
        $this->assertSame($this->booking->booking_code, $ticket->ticket_code);

        // Booking seats tetap ada (kursi sudah PAID, tidak dilepas)
        $this->assertDatabaseHas('booking_seats', ['booking_id' => $this->booking->id]);
    }

    /**
     * Test 2: signature tidak valid → 403, booking tidak berubah.
     */
    public function test_invalid_signature_returns_403(): void
    {
        $payload = $this->makePayload(['transaction_status' => 'settlement']);
        $payload['signature_key'] = 'invalid_signature_abcdef';

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(403);

        // Booking tidak berubah
        $this->assertDatabaseHas('bookings', [
            'id'     => $this->booking->id,
            'status' => 'PENDING',
        ]);

        $this->assertDatabaseCount('tickets', 0);
    }

    /**
     * Test 3: notifikasi duplikat → 200, tiket tidak terbit dua kali.
     */
    public function test_duplicate_notification_does_not_issue_ticket_twice(): void
    {
        // Set booking ke PAID terlebih dahulu (simulasi sudah diproses)
        $this->booking->update(['status' => 'PAID', 'paid_at' => now()]);
        $this->payment->update(['transaction_status' => 'settlement']);

        // Buat tiket yang sudah ada
        Ticket::create([
            'booking_id'  => $this->booking->id,
            'ticket_code' => 'FV-AB261106TEST-0001',
            'qr_payload'  => '{}',
            'issued_at'   => now(),
        ]);

        // Kirim notifikasi settlement lagi
        $payload = $this->makePayload(['transaction_status' => 'settlement', 'fraud_status' => 'accept']);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        // Hanya 1 tiket, tidak ada duplikat
        $this->assertDatabaseCount('tickets', 1);
    }

    /**
     * Test 4: expire → booking EXPIRED, kursi dilepas.
     */
    public function test_expire_notification_expires_booking_and_releases_seats(): void
    {
        $payload = $this->makePayload([
            'transaction_status' => 'expire',
            'status_code'        => '407',
            'gross_amount'       => '55000.00',
        ]);

        // Recalculate signature dengan status_code yang berbeda
        $payload['signature_key'] = hash('sha512',
            $payload['order_id'] . $payload['status_code'] . $payload['gross_amount'] . $this->serverKey
        );

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        $this->assertDatabaseHas('bookings', [
            'id'     => $this->booking->id,
            'status' => 'EXPIRED',
        ]);

        // Kursi harus dilepas
        $this->assertDatabaseMissing('booking_seats', ['booking_id' => $this->booking->id]);
    }
}
