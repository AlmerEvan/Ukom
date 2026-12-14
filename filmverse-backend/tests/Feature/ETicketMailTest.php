<?php

namespace Tests\Feature;

use App\Mail\ETicketMail;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\Payment;
use App\Models\Provider;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Carbon\Carbon;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Mail;
use Tests\TestCase;

class ETicketMailTest extends TestCase
{
    use RefreshDatabase;

    private User $user;
    private Booking $booking;
    private Payment $payment;
    private Seat $seat;
    private string $serverKey = 'TEST_SERVER_KEY';

    protected function setUp(): void
    {
        parent::setUp();

        config(['midtrans.signature_key' => $this->serverKey]);

        $this->user = User::factory()->create([
            'name'  => 'Filmverse Tester',
            'email' => 'tester@filmverse.test',
        ]);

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
            'name'        => 'XXI Grand City',
            'city'        => 'Surabaya',
            'address'     => 'Jl. Walikota Mustajab No. 1',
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
            'row_label'   => 'C',
            'seat_number' => 7,
            'seat_type'   => 'REGULAR',
        ]);

        $title = Title::create([
            'id'            => 'film_interstellar_01',
            'title'         => 'Interstellar',
            'type'          => 'film',
            'category'      => 'FILM',
            'cinema_status' => 'NOW_PLAYING',
            'rating'        => 8.7,
        ]);

        $showtime = Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => Carbon::tomorrow()->setHour(19)->setMinute(30),
            'end_time'   => Carbon::tomorrow()->setHour(22)->setMinute(15),
            'price'      => 50000,
            'is_active'  => true,
        ]);

        $this->booking = Booking::create([
            'booking_code' => 'BK261106MAIL',
            'user_id'      => $this->user->id,
            'showtime_id'  => $showtime->id,
            'total_seats'  => 1,
            'seat_labels'  => 'C7',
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
            'snap_token'         => 'snap-token-mail-test',
            'redirect_url'       => 'https://app.sandbox.midtrans.com/snap/v3/redirection/snap-token-mail-test',
            'gross_amount'       => 55000,
            'transaction_status' => 'pending',
        ]);
    }

    private function makePayload(array $overrides = []): array
    {
        $base = [
            'transaction_time'   => now()->toDateTimeString(),
            'transaction_status' => 'settlement',
            'transaction_id'     => 'trx-mail-' . uniqid(),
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
        $signature = hash('sha512',
            $merged['order_id'] . $merged['status_code'] . $merged['gross_amount'] . $this->serverKey
        );
        $merged['signature_key'] = $signature;

        return $merged;
    }

    public function test_settlement_webhook_sends_eticket_mail(): void
    {
        Mail::fake();

        $payload = $this->makePayload(['transaction_status' => 'settlement']);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        Mail::assertSent(ETicketMail::class, function (ETicketMail $mail) {
            return $mail->hasTo('tester@filmverse.test')
                && str_contains($mail->envelope()->subject, 'Interstellar')
                && str_contains($mail->envelope()->subject, $this->booking->booking_code)
                && $mail->booking->id === $this->booking->id;
        });
    }

    public function test_capture_webhook_sends_eticket_mail(): void
    {
        Mail::fake();

        $payload = $this->makePayload([
            'transaction_status' => 'capture',
            'fraud_status'       => 'accept',
        ]);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        Mail::assertSent(ETicketMail::class, function (ETicketMail $mail) {
            return $mail->hasTo('tester@filmverse.test');
        });
    }

    public function test_pending_webhook_does_not_send_eticket_mail(): void
    {
        Mail::fake();

        $payload = $this->makePayload(['transaction_status' => 'pending']);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        Mail::assertNotSent(ETicketMail::class);
    }

    public function test_expire_webhook_does_not_send_eticket_mail(): void
    {
        Mail::fake();

        $payload = $this->makePayload(['transaction_status' => 'expire']);

        $response = $this->postJson('/api/payments/midtrans/notification', $payload);

        $response->assertStatus(200);

        Mail::assertNotSent(ETicketMail::class);
    }

    public function test_idempotent_webhook_does_not_resend_eticket_mail(): void
    {
        Mail::fake();

        // Panggilan pertama: berhasil terbit & kirim
        $payload = $this->makePayload(['transaction_status' => 'settlement']);
        $this->postJson('/api/payments/midtrans/notification', $payload)->assertStatus(200);

        Mail::assertSent(ETicketMail::class, 1);

        // Panggilan kedua: booking sudah PAID
        $this->postJson('/api/payments/midtrans/notification', $payload)->assertStatus(200);

        // Tidak boleh bertambah pengiriman email kedua
        Mail::assertSent(ETicketMail::class, 1);
    }

    public function test_eticket_mail_renders_html_without_error(): void
    {
        $this->booking->load(['ticket', 'showtime.studio.cinema', 'showtime.title', 'user']);
        $mailable = new ETicketMail($this->booking);

        $html = $mailable->render();

        $this->assertStringContainsString('E-TICKET', $html);
        $this->assertStringContainsString('Interstellar', $html);
        $this->assertStringContainsString('XXI Grand City', $html);
        $this->assertStringContainsString('C7', $html);
    }
}
