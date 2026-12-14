<?php

namespace App\Services;

use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Payment;
use App\Models\Seat;
use App\Models\Showtime;
use App\Support\BookingCode;
use App\Models\User;
use Illuminate\Database\UniqueConstraintViolationException;
use Illuminate\Support\Facades\DB;

class BookingService
{
    /**
     * Buat pesanan baru + kunci kursi dalam DB transaction.
     * Lempar abort(422) jika kursi sudah dipesan.
     * Lempar UniqueConstraintViolationException jika race condition ekstrim.
     */
    public function createBooking(User $user, Showtime $showtime, array $seatIds): Booking
    {
        $seatIds = array_values(array_unique($seatIds));

        // Verifikasi semua seat milik studio showtime ini
        $validSeatCount = Seat::where('studio_id', $showtime->studio_id)
            ->whereIn('id', $seatIds)
            ->count();

        if ($validSeatCount !== count($seatIds)) {
            abort(422, 'One or more seats are invalid for this showtime.');
        }

        $booking = DB::transaction(function () use ($user, $showtime, $seatIds) {
            // Kunci baris booking_seats — mencegah race condition
            $alreadyBooked = BookingSeat::where('showtime_id', $showtime->id)
                ->whereIn('seat_id', $seatIds)
                ->lockForUpdate()
                ->count();

            if ($alreadyBooked > 0) {
                abort(422, 'Seat already booked.');
            }

            // Label kursi (misal "A1, A2")
            $seats = Seat::whereIn('id', $seatIds)
                ->orderBy('row_label')
                ->orderBy('seat_number')
                ->get();

            $seatLabels = $seats->map(fn ($s) => $s->row_label . $s->seat_number)->implode(', ');

            $seatCount  = count($seatIds);
            $subtotal   = $showtime->price * $seatCount;
            $serviceFee = 5000 * $seatCount; // Rp 5.000 per tiket
            $total      = $subtotal + $serviceFee;

            // Format: FV-GENRE-DDMMYY-HHMM-NN
            // Contoh: FV-ACT-011226-2000-01 (Action, 1 Des 2026, 20:00, pesanan ke-1)
            $showtime->loadMissing('title.genres');
            $bookingCode = BookingCode::forNewBooking($showtime);

            $booking = Booking::create([
                'booking_code' => $bookingCode,
                'user_id'      => $user->id,
                'showtime_id'  => $showtime->id,
                'total_seats'  => $seatCount,
                'seat_labels'  => $seatLabels,
                'subtotal'     => $subtotal,
                'service_fee'  => $serviceFee,
                'total_amount' => $total,
                'status'       => 'PENDING',
                'expires_at'   => now()->addMinutes(15),
            ]);

            foreach ($seatIds as $seatId) {
                BookingSeat::create([
                    'booking_id'  => $booking->id,
                    'showtime_id' => $showtime->id,
                    'seat_id'     => $seatId,
                    'price'       => $showtime->price,
                ]);
            }

            return $booking;
        });

        // Buat transaksi Midtrans Snap (di luar DB transaction agar tidak memblokir koneksi)
        try {
            $this->createMidtransPayment($booking->load('bookingSeats.seat'), $user, $showtime);
        } catch (\Throwable $e) {
            // Midtrans gagal (tidak ada key, network error, dll) — booking tetap valid, snap_token = null
            // ponytail: graceful degradation; tambahkan queue retry di Tahap 6 jika diperlukan
            \Illuminate\Support\Facades\Log::warning('Midtrans payment creation failed: ' . $e->getMessage(), [
                'booking_id'   => $booking->id,
                'booking_code' => $booking->booking_code,
            ]);
        }

        return $booking->fresh(['payment']);
    }

    /**
     * Buat transaksi Snap Midtrans dan simpan ke tabel payments.
     * Lempar exception jika gagal (ditangkap di createBooking).
     */
    /**
     * Tambahkan URL webhook Midtrans otomatis mengikuti APP_URL,
     * supaya tidak perlu mengatur Notification URL di dashboard
     * ketika domain tunnel (ngrok/cloudflare) berubah.
     */
    private function withNotificationUrl(array $params): array
    {
        $baseUrl = rtrim((string) config('app.url'), '/');

        // Midtrans menolak URL lokal/privat sebagai notification URL.
        if ($baseUrl === '' || str_contains($baseUrl, 'localhost') || str_contains($baseUrl, '127.0.0.1')) {
            return $params;
        }

        $params['notification_url'] = $baseUrl . '/api/payments/midtrans/notification';

        return $params;
    }

    public function createMidtransPayment(Booking $booking, User $user, Showtime $showtime): Payment
    {
        $serverKey = config('midtrans.server_key');

        if (empty($serverKey)) {
            throw new \RuntimeException('Midtrans server key is not configured.');
        }

        // Konfigurasi Midtrans SDK
        \Midtrans\Config::$serverKey    = $serverKey;
        \Midtrans\Config::$isProduction = config('midtrans.is_production', false);
        \Midtrans\Config::$isSanitized  = true;
        \Midtrans\Config::$is3ds        = true;

        // Item details: satu item per kursi + service fee
        $itemDetails = [];
        foreach ($booking->bookingSeats as $bs) {
            $seatLabel = $bs->seat ? ($bs->seat->row_label . $bs->seat->seat_number) : "Kursi #{$bs->seat_id}";
            $itemDetails[] = [
                'id'       => "SEAT-{$bs->seat_id}",
                'price'    => (int) $bs->price,
                'quantity' => 1,
                'name'     => "Kursi {$seatLabel}",
            ];
        }

        $itemDetails[] = [
            'id'       => 'SERVICE_FEE',
            'price'    => (int) ($booking->service_fee / $booking->total_seats),
            'quantity' => (int) $booking->total_seats,
            'name'     => 'Biaya Layanan',
        ];

        // Hitung durasi expiry dalam menit dari sekarang
        $expiryMinutes = max(1, (int) now()->diffInMinutes($booking->expires_at, false));

        $params = [
            'transaction_details' => [
                'order_id'     => $booking->booking_code,
                'gross_amount' => (int) $booking->total_amount,
            ],
            'expiry' => [
                'unit'     => 'minutes',
                'duration' => $expiryMinutes,
            ],
            'item_details' => $itemDetails,
            'customer_details' => [
                'first_name' => $user->name,
                'email'      => $user->email,
            ],
        ];

        $snapResult = \Midtrans\Snap::createTransaction($this->withNotificationUrl($params));

        return Payment::create([
            'booking_id'         => $booking->id,
            'midtrans_order_id'  => $booking->booking_code,
            'snap_token'         => $snapResult->token,
            'redirect_url'       => $snapResult->redirect_url,
            'gross_amount'       => $booking->total_amount,
            'transaction_status' => 'pending',
        ]);
    }
}
