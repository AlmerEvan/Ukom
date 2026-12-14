<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Ticket;
use Carbon\Carbon;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class TicketApiController extends Controller
{
    public function index(Request $request): JsonResponse
    {
        $tickets = $this->userTickets()->get();

        foreach ($tickets as $ticket) {
            if ($ticket->status === 'active' && $ticket->isExpired()) {
                $ticket->markAsExpired();
            }
        }

        $tickets = $this->userTickets()->get();
        $active = $tickets
            ->filter(fn (Ticket $ticket): bool => $ticket->status === 'active' && !$ticket->isExpired())
            ->values()
            ->map(fn (Ticket $ticket): array => $this->formatTicket($ticket));
        $history = $tickets
            ->filter(fn (Ticket $ticket): bool => $ticket->status !== 'active' || $ticket->isExpired())
            ->values()
            ->map(fn (Ticket $ticket): array => $this->formatTicket($ticket));

        return response()->json([
            'success' => true,
            'active' => $active,
            'history' => $history,
        ]);
    }

    private function userTickets()
    {
        return Ticket::with([
            'booking.showtime.title',
            'booking.showtime.studio.cinema',
            'booking.bookingSeats.seat',
        ])->whereHas('booking', function ($bookingQuery): void {
            $bookingQuery->where('user_id', Auth::id());
        })->orderByDesc('issued_at');
    }

    private function formatTicket(Ticket $ticket): array
    {
        $booking = $ticket->booking;
        $showtime = $booking?->showtime;
        $studio = $showtime?->studio;
        $cinema = $studio?->cinema;
        $startTime = $showtime?->start_time;

        return [
            'id' => $ticket->id,
            'booking_id' => $booking?->id,
            'booking_code' => $booking?->booking_code,
            'ticket_code' => $ticket->ticket_code,
            'film_title' => $showtime?->title?->title,
            'poster_url' => $this->normalizeMediaUrl($showtime?->title?->poster_url),
            'cinema_name' => $cinema?->name,
            'studio_name' => $studio?->name,
            'show_date' => $startTime?->format('Y-m-d'),
            'show_time' => $startTime?->format('H:i'),
            'showtime_datetime' => $startTime?->toIso8601String(),
            'seat_numbers' => $booking?->bookingSeats
                ->map(fn ($bookingSeat): ?string => $bookingSeat->seat
                    ? $bookingSeat->seat->row_label . $bookingSeat->seat->seat_number
                    : null)
                ->filter()
                ->values(),
            'total_price' => (int) ($booking?->total_amount ?? 0),
            'status' => $ticket->status,
            'qr_code' => $ticket->qr_payload,
            'issued_at' => $ticket->issued_at?->toIso8601String(),
        ];
    }

    /**
     * Normalize stored media URLs (e.g. 127.0.0.1 or relative) to the current request host.
     */
    private function normalizeMediaUrl(?string $url): ?string
    {
        if (empty($url)) {
            return null;
        }

        if (str_starts_with($url, '/')) {
            return url($url);
        }

        $root = request()->root();
        if (str_starts_with($url, 'http://127.0.0.1:8000')) {
            return str_replace('http://127.0.0.1:8000', $root, $url);
        }
        if (str_starts_with($url, 'http://localhost:8000')) {
            return str_replace('http://localhost:8000', $root, $url);
        }

        return $url;
    }
}
