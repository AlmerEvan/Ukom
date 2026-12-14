<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Http\Requests\CreateBookingRequest;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Showtime;
use App\Services\BookingService;
use Illuminate\Database\UniqueConstraintViolationException;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;

class BookingApiController extends Controller
{
    public function __construct(private BookingService $bookingService)
    {
    }

    /**
     * POST /api/bookings
     * Buat pesanan baru + kunci kursi + buat transaksi Midtrans Snap.
     */
    public function store(CreateBookingRequest $request): JsonResponse
    {
        $showtime = Showtime::find($request->validated('showtime_id'));

        if (!$showtime->is_active) {
            return response()->json(['message' => 'Showtime is not active.'], 422);
        }

        try {
            $booking = $this->bookingService->createBooking(
                Auth::user(),
                $showtime,
                $request->validated('seat_ids')
            );
        } catch (UniqueConstraintViolationException $e) {
            // Race condition milidetik — dua transaksi commit bersamaan
            return response()->json(['message' => 'Seat already booked.'], 422);
        } catch (\Illuminate\Http\Exceptions\HttpResponseException $e) {
            return $e->getResponse();
        } catch (\Exception $e) {
            if ($e->getCode() == 422 || str_contains($e->getMessage(), 'already booked')) {
                return response()->json(['message' => 'Seat already booked.'], 422);
            }
            return response()->json(['message' => 'Booking failed. Please try again.'], 500);
        }

        $formatted = $this->formatBooking($booking->fresh([
            'showtime.studio.cinema.provider',
            'showtime.title',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ]));

        return response()->json(
            array_merge(['success' => true, 'booking' => $formatted], $formatted),
            201
        );
    }

    /**
     * GET /api/bookings/{id}
     * Detail pesanan (untuk polling status).
     * Lazy expiry: jika masih PENDING tapi sudah lewat expires_at, langsung expire.
     */
    public function show(Request $request, int $id): JsonResponse
    {
        $booking = Booking::with([
            'showtime.studio.cinema.provider',
            'showtime.title',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ])
            ->where('id', $id)
            ->where('user_id', Auth::id())
            ->first();

        if (!$booking) {
            return response()->json(['message' => 'Booking not found.'], 404);
        }

        $this->expireIfOverdue($booking);

        $formatted = $this->formatBooking($booking->fresh([
            'showtime.studio.cinema.provider',
            'showtime.title',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ]));

        return response()->json(array_merge(['success' => true, 'booking' => $formatted], $formatted));
    }

    /**
     * GET /api/bookings
     * Riwayat pesanan user.
     */
    public function index(Request $request): JsonResponse
    {
        $bookings = Booking::with([
            'showtime.studio.cinema.provider',
            'showtime.title',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ])
            ->where('user_id', Auth::id())
            ->orderByDesc('created_at')
            ->get();

        $formatted = $bookings->map(fn ($b) => $this->formatBooking($b));

        return response()->json([
            'success'  => true,
            'bookings' => $formatted,
        ]);
    }

    /**
     * POST /api/bookings/{id}/cancel
     * Batalkan pesanan PENDING, bebaskan kursi.
     * Lazy expiry: jika sudah expired, kembalikan status terbaru (tidak bisa cancel).
     */
    public function cancel(Request $request, int $id): JsonResponse
    {
        $booking = Booking::where('id', $id)
            ->where('user_id', Auth::id())
            ->first();

        if (!$booking) {
            return response()->json(['message' => 'Booking not found.'], 404);
        }

        // Lazy expiry sebelum cek status
        $this->expireIfOverdue($booking);
        $booking->refresh();

        if ($booking->status !== 'PENDING') {
            return response()->json(['message' => "Only PENDING bookings can be cancelled. Current status: {$booking->status}."], 422);
        }

        DB::transaction(function () use ($booking) {
            BookingSeat::where('booking_id', $booking->id)->delete();
            $booking->update(['status' => 'CANCELLED']);
        });

        $formatted = $this->formatBooking($booking->fresh([
            'showtime.studio.cinema.provider',
            'showtime.title',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ]));

        return response()->json(array_merge(['success' => true, 'booking' => $formatted], $formatted));
    }

    /**
     * POST /api/bookings/{id}/refund-request
     * Ajukan refund untuk booking yang sudah PAID.
     */
    public function refundRequest(Request $request, int $id): JsonResponse
    {
        $booking = Booking::where('id', $id)->where('user_id', Auth::id())->first();

        if (!$booking) {
            return response()->json(['message' => 'Booking not found.'], 404);
        }

        if ($booking->status !== 'PAID') {
            return response()->json(['message' => 'Only paid bookings can be refunded.'], 422);
        }

        if (in_array($booking->refund_status, ['requested', 'approved'], true)) {
            return response()->json(['message' => 'A refund request is already in progress.'], 422);
        }

        // Refund hanya berlaku 1 jam setelah pembayaran berhasil.
        $paidAt = $booking->paid_at;
        if (!$paidAt || $paidAt->copy()->addHour()->isPast()) {
            return response()->json([
                'message' => 'Refund can only be requested within 1 hour after payment.',
            ], 422);
        }

        $validated = $request->validate([
            'reason' => ['nullable', 'string', 'max:300'],
        ]);

        $booking->update([
            'refund_status'        => 'requested',
            'refund_reason'        => $validated['reason'] ?? null,
            'refund_requested_at'  => now(),
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Refund request sent. Your ticket stays active until an admin approves the refund.',
            'refund_status' => 'requested',
        ]);
    }

    /**
     * Jika booking PENDING dan expires_at sudah lewat, ubah ke EXPIRED dan lepas kursi.
     */
    private function expireIfOverdue(Booking $booking): void
    {
        if ($booking->status === 'PENDING' && $booking->expires_at && $booking->expires_at->isPast()) {
            DB::transaction(function () use ($booking) {
                BookingSeat::where('booking_id', $booking->id)->delete();
                $booking->update(['status' => 'EXPIRED']);
            });
        }
    }

    /**
     * Format Booking model ke array response.
     */
    private function formatBooking(Booking $booking): array
    {
        $showtime = $booking->showtime;
        $studio   = $showtime?->studio;
        $cinema   = $studio?->cinema;

        $seats = $booking->bookingSeats->map(fn ($bs) => [
            'booking_seat_id' => $bs->id,
            'seat_id'         => $bs->seat_id,
            'row_label'       => $bs->seat?->row_label,
            'seat_number'     => $bs->seat?->seat_number,
            'seat_type'       => $bs->seat?->seat_type,
            'price'           => $bs->price,
        ]);

        $provider = $cinema?->provider;

        $cinemaObj = $cinema ? [
            'id'            => $cinema->id,
            'name'          => $cinema->name,
            'city'          => $cinema->city,
            'address'       => $cinema->address,
            'latitude'      => $cinema->latitude ? (float) $cinema->latitude : null,
            'longitude'     => $cinema->longitude ? (float) $cinema->longitude : null,
            'provider_id'   => $cinema->provider_id,
            'provider_name' => $provider?->name,
            'provider_logo' => $provider?->logo_url,
            'provider'      => $provider ? [
                'id'       => $provider->id,
                'key'      => $provider->key,
                'name'     => $provider->name,
                'logo_url' => $provider->logo_url,
            ] : null,
        ] : null;

        $studioObj = $studio ? [
            'id'   => $studio->id,
            'name' => $studio->name,
            'type' => $studio->type,
        ] : null;

        $paymentObj = $booking->payment ? [
            'snap_token'   => $booking->payment->snap_token,
            'redirect_url' => $booking->payment->redirect_url,
        ] : null;

        $ticketObj = $booking->ticket ? [
            'ticket_code' => $booking->ticket->ticket_code,
            'qr_payload'  => $booking->ticket->qr_payload,
            'issued_at'   => $booking->ticket->issued_at?->toIso8601String(),
        ] : null;

        return [
            'id'           => $booking->id,
            'booking_code' => $booking->booking_code,
            'status'       => $booking->status,
            'total_seats'  => $booking->total_seats,
            'seat_labels'  => $booking->seat_labels,
            'subtotal'     => $booking->subtotal,
            'service_fee'  => $booking->service_fee,
            'total_amount' => $booking->total_amount,
            'expires_at'   => $booking->expires_at?->toIso8601String(),
            'paid_at'      => $booking->paid_at?->toIso8601String(),
            'created_at'   => $booking->created_at?->toIso8601String(),
            'showtime'     => $showtime ? [
                'id'         => $showtime->id,
                'start_time' => $showtime->start_time?->toIso8601String(),
                'end_time'   => $showtime->end_time?->toIso8601String(),
                'price'      => $showtime->price,
                'title'      => $showtime->title ? [
                    'id'    => $showtime->title->id,
                    'title' => $showtime->title->title,
                ] : null,
                'studio'     => $studioObj,
                'cinema'     => $cinemaObj,
            ] : null,
            'seats'        => $seats,
            'payment'      => $paymentObj,
            'ticket'       => $ticketObj,
            'snap_token'   => $booking->payment?->snap_token,
            'redirect_url' => $booking->payment?->redirect_url,
        ];
    }
}
