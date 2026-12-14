<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Mail\ETicketMail;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Payment;
use App\Models\Ticket;
use Carbon\Carbon;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Mail;
use Illuminate\Support\Str;

class MidtransWebhookController extends Controller
{
    /**
     * POST /api/payments/midtrans/notification
     * Webhook dari Midtrans — tanpa middleware api.auth.
     * Verifikasi signature SHA-512 sebelum memproses.
     */
    public function handle(Request $request): JsonResponse
    {
        $payload = $request->all();

        // 1. Verifikasi signature
        if (!$this->isSignatureValid($payload)) {
            return response()->json(['message' => 'Invalid signature.'], 403);
        }

        // 2. Cari payment record
        $payment = Payment::with(['booking.bookingSeats', 'booking.showtime.studio.cinema', 'booking.user'])
            ->where('midtrans_order_id', $payload['order_id'])
            ->first();

        if (!$payment) {
            // Order tidak ditemukan — kembalikan 200 agar Midtrans tidak retry
            return response()->json(['message' => 'Order not found.'], 200);
        }

        $booking = $payment->booking;

        // 3. Idempoten: jika sudah PAID atau FAILED, abaikan
        if (in_array($booking->status, ['PAID', 'FAILED'])) {
            return response()->json(['message' => 'Already processed.'], 200);
        }

        $transactionStatus = $payload['transaction_status'] ?? '';
        $fraudStatus       = $payload['fraud_status'] ?? '';

        // 4. Proses dalam satu DB transaction
        DB::transaction(function () use ($payment, $booking, $payload, $transactionStatus, $fraudStatus) {
            // Update payment record
            $payment->update([
                'transaction_status' => $transactionStatus,
                'payment_type'       => $payload['payment_type'] ?? null,
                'raw_notification'   => $payload,
            ]);

            if (in_array($transactionStatus, ['settlement', 'capture']) && $fraudStatus !== 'deny') {
                // PAID: perbarui booking, terbitkan tiket
                $payment->update(['paid_at' => now()]);
                $booking->update([
                    'status'  => 'PAID',
                    'paid_at' => now(),
                ]);
                $this->issueTicket($booking);

            } elseif (in_array($transactionStatus, ['deny', 'cancel', 'failure'])) {
                $booking->update(['status' => 'FAILED']);

            } elseif ($transactionStatus === 'expire') {
                // Lepas kursi
                BookingSeat::where('booking_id', $booking->id)->delete();
                $booking->update(['status' => 'EXPIRED']);
            }
            // 'pending' → tidak ubah status booking
        });

        return response()->json(['message' => 'OK'], 200);
    }

    /**
     * Verifikasi signature Midtrans:
     * SHA-512(order_id + status_code + gross_amount + SignatureKey)
     */
    private function isSignatureValid(array $payload): bool
    {
        if (empty($payload['signature_key']) || empty($payload['order_id'])
            || empty($payload['status_code']) || empty($payload['gross_amount'])) {
            return false;
        }

        $signatureKey = config('midtrans.signature_key', '');
        $expectedSig  = hash('sha512',
            $payload['order_id'] . $payload['status_code'] . $payload['gross_amount'] . $signatureKey
        );

        return hash_equals($expectedSig, $payload['signature_key']);
    }

    /**
     * Terbitkan e-ticket setelah booking PAID.
     * Idempoten: lewati jika tiket sudah ada.
     */
    private function issueTicket(Booking $booking): void
    {
        // Idempoten — jangan terbitkan tiket kedua kali
        if ($booking->ticket()->exists()) {
            return;
        }

        // Kode tiket sama dengan kode pesanan: FV-GENRE-DDMMYY-HHMM-NN
        $ticketCode = $booking->booking_code;

        $showtime = $booking->showtime;
        $studio   = $showtime?->studio;
        $cinema   = $studio?->cinema;

        $qrPayload = json_encode([
            'ticket_code'  => $ticketCode,
            'booking_code' => $booking->booking_code,
            'film'         => $showtime?->title?->title ?? '',
            'bioskop'      => $cinema?->name ?? '',
            'studio'       => $studio?->name ?? '',
            'jadwal'       => $showtime?->start_time?->toIso8601String() ?? '',
            'kursi'        => $booking->seat_labels ?? '',
            'penonton'     => $booking->user?->name ?? '',
            'issued_at'    => now()->toIso8601String(),
        ], JSON_UNESCAPED_UNICODE);

        $ticket = Ticket::create([
            'booking_id'  => $booking->id,
            'ticket_code' => $ticketCode,
            'qr_payload'  => $qrPayload,
            'status'      => 'active',
            'issued_at'   => now(),
        ]);

        if ($booking->user_id) {
            $filmTitle = $showtime?->title?->title ?? 'Film';
            $cinemaName = $cinema?->name ?? 'Bioskop';
            $timeStr = $showtime?->start_time ? Carbon::parse($showtime->start_time)->format('d M H:i') : '';

            // Notifikasi bukan bagian kritikal: kalau gagal, tiket & pembayaran
            // tetap sah dan webhook harus tetap membalas 200 OK.
            try {
                \App\Models\Notification::firstOrCreate(
                    [
                        'action_key' => 'ticket_' . $booking->user_id . '_' . $ticket->id,
                    ],
                    [
                        'user_id'    => $booking->user_id,
                        'type'       => 'ticket_success',
                        'title'      => 'Ticket Purchase Successful',
                        'message'    => "Ticket for {$filmTitle} purchased successfully • {$cinemaName}" . ($timeStr ? " ({$timeStr})" : ''),
                        'film_id'    => $showtime?->title_id,
                        'ticket_id'  => $ticket->id,
                        'extra_data' => [
                            'film_title'  => $filmTitle,
                            'film_poster' => $showtime?->title?->poster_url,
                            'cinema_name' => $cinemaName,
                            'studio_name' => $studio?->name,
                            'ticket_code' => $ticketCode,
                        ],
                    ]
                );
            } catch (\Throwable $e) {
                Log::error('Ticket notification failed: ' . $e->getMessage(), [
                    'booking_id' => $booking->id,
                    'ticket_id'  => $ticket->id,
                ]);
            }
        }

        // Notifikasi penjualan baru untuk pemilik bioskop.
        $ownerId = $cinema?->owner_id;
        if ($ownerId && $ownerId !== $booking->user_id) {
            try {
                $ownerFilmTitle = $showtime?->title?->title ?? 'Film';
                \App\Models\Notification::firstOrCreate(
                    ['action_key' => 'owner_booking_' . $booking->id],
                    [
                        'user_id'    => $ownerId,
                        'type'       => 'owner_booking',
                        'title'      => 'New ticket sale',
                        'message'    => $booking->total_seats . ' ticket(s) sold for ' . $ownerFilmTitle . ' • ' . ($cinema?->name ?? 'Cinema'),
                        'film_id'    => $showtime?->title_id,
                        'ticket_id'  => $ticket->id,
                        'extra_data' => [
                            'booking_code' => $booking->booking_code,
                            'amount'       => $booking->total_amount,
                            'seats'        => $booking->total_seats,
                        ],
                    ]
                );
            } catch (\Throwable $e) {
                Log::error('Owner sale notification failed: ' . $e->getMessage(), [
                    'booking_id' => $booking->id,
                ]);
            }
        }

        // Kirim email e-ticket jika user memiliki email.
        // Gagal kirim email di-catch dan TIDAK boleh menggagalkan status 200 OK webhook.
        try {
            $booking->load(['ticket', 'showtime.studio.cinema', 'showtime.title', 'user']);
            if ($booking->user?->email) {
                Mail::to($booking->user->email)->send(new ETicketMail($booking));
            }
        } catch (\Throwable $e) {
            Log::error('ETicketMail failed: ' . $e->getMessage(), [
                'booking_id' => $booking->id,
            ]);
        }
    }
}
