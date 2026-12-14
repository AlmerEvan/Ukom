<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Support\ShowtimeLifecycle;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;

class CinemaApiController extends Controller
{
    /**
     * GET /api/films/{id}/cinemas?provider_id=&city=
     * Daftar cabang bioskop yang memutar film ini (ada showtime aktif).
     */
    public function cinemas(Request $request, string $filmId): JsonResponse
    {
        // Jadwal yang sudah lewat dinonaktifkan agar tidak muncul lagi di aplikasi
        ShowtimeLifecycle::deactivateExpired();

        $title = \App\Models\Title::find($filmId);

        $query = Cinema::with(['provider'])
            ->whereHas('filmSubmissions', function ($q) use ($filmId) {
                $q->where('title_id', $filmId)
                  ->where('status', 'approved')
                  ->where('removal_status', 'none');
            })
            ->whereHas('studios.showtimes', function ($q) use ($filmId) {
                $q->where('title_id', $filmId)->where('is_active', true);
            });

        if ($request->filled('provider_id')) {
            $query->where('provider_id', $request->query('provider_id'));
        }

        if ($request->filled('city')) {
            $query->where('city', $request->query('city'));
        }

        $cinemas = $query->orderBy('name')->get();

        $result = $cinemas->map(fn ($cinema) => [
            'id'            => $cinema->id,
            'name'          => $cinema->name,
            'city'          => $cinema->city,
            'address'       => $cinema->address,
            'latitude'      => $cinema->latitude ? (float) $cinema->latitude : null,
            'longitude'     => $cinema->longitude ? (float) $cinema->longitude : null,
            'provider_id'   => $cinema->provider_id,
            'provider_name' => $cinema->provider?->name,
            'provider_logo' => $this->normalizeMediaUrl($cinema->provider?->logo_url),
            'provider'      => $cinema->provider ? [
                'id'       => $cinema->provider->id,
                'key'      => $cinema->provider->key,
                'name'     => $cinema->provider->name,
                'logo_url' => $this->normalizeMediaUrl($cinema->provider->logo_url),
            ] : null,
        ]);

        return response()->json([
            'success'    => true,
            'film_id'    => $filmId,
            'film_title' => $title?->title ?? '',
            'cinemas'    => $result,
        ]);
    }

    /**
     * GET /api/films/{id}/showtimes?cinema_id=&date=YYYY-MM-DD
     * Jadwal tayang film pada bioskop dan tanggal tertentu.
     */
    public function showtimes(Request $request, string $filmId): JsonResponse
    {
        $request->validate([
            'cinema_id' => 'required|integer|exists:cinemas,id',
            'date'      => 'nullable|date_format:Y-m-d',
        ]);

        ShowtimeLifecycle::deactivateExpired();

        $cinemaId = $request->query('cinema_id');
        $date     = $request->query('date', now()->toDateString());

        $cinema = Cinema::with('provider')->findOrFail($cinemaId);

        // Studios yang ada di cinema ini
        $studios = Studio::where('cinema_id', $cinemaId)->get()->keyBy('id');

        // Showtimes untuk film + cinema pada tanggal yang diminta
        $showtimes = Showtime::with('studio')
            ->where('title_id', $filmId)
            ->where('is_active', true)
            ->whereHas('studio', fn ($q) => $q->where('cinema_id', $cinemaId))
            ->whereDate('start_time', $date)
            ->orderBy('start_time')
            ->get();

        // Hitung kursi terisi per showtime
        $showtimeIds = $showtimes->pluck('id');
        $bookedCounts = BookingSeat::whereIn('showtime_id', $showtimeIds)
            ->selectRaw('showtime_id, count(*) as cnt')
            ->groupBy('showtime_id')
            ->pluck('cnt', 'showtime_id');

        $showtimeData = $showtimes->map(function ($showtime) use ($bookedCounts, $cinema) {
            $studio       = $showtime->studio;
            $totalSeats   = $studio->total_rows * $studio->total_cols;
            $booked       = $bookedCounts[$showtime->id] ?? 0;
            $available    = $totalSeats - $booked;

            $studioObj = [
                'id'         => $studio->id,
                'name'       => $studio->name,
                'type'       => $studio->type,
                'total_rows' => $studio->total_rows,
                'total_cols' => $studio->total_cols,
            ];

            return [
                'id'              => $showtime->id,
                'studio_id'       => $studio->id,
                'studio_name'     => $studio->name,
                'studio_type'     => $studio->type,
                'studio'          => $studioObj,
                'cinema'          => [
                    'id'            => $cinema->id,
                    'name'          => $cinema->name,
                    'city'          => $cinema->city,
                    'address'       => $cinema->address,
                    'provider_name' => $cinema->provider?->name,
                    'provider_logo' => $cinema->provider?->logo_url,
                ],
                'start_time'      => $showtime->start_time->toIso8601String(),
                'end_time'        => $showtime->end_time->toIso8601String(),
                'price'           => $showtime->price,
                'total_seats'     => $totalSeats,
                'available_seats' => $available,
            ];
        });

        return response()->json([
            'success'   => true,
            'cinema'    => [
                'id'            => $cinema->id,
                'name'          => $cinema->name,
                'city'          => $cinema->city,
                'address'       => $cinema->address,
                'provider_id'   => $cinema->provider_id,
                'provider_name' => $cinema->provider?->name,
                'provider_logo' => $cinema->provider?->logo_url,
            ],
            'date'      => $date,
            'showtimes' => $showtimeData,
        ]);
    }

    /**
     * GET /api/showtimes/{id}/seats
     * Denah kursi + status (available/booked) untuk satu jadwal tayang.
     */
    public function seats(Request $request, int $showtimeId): JsonResponse
    {
        $showtime = Showtime::with(['studio.cinema.provider'])->findOrFail($showtimeId);
        $studio   = $showtime->studio;

        // Seat IDs yang sudah dipesan — bedakan PENDING (locked) vs PAID/EXPIRED (booked)
        // "locked" = kursi direservasi tapi belum bayar (PENDING, belum expired)
        // "booked" = kursi sudah lunas (PAID) — tidak bisa dilepas
        $lockedSeatIds = BookingSeat::where('showtime_id', $showtimeId)
            ->whereHas('booking', function ($q) {
                $q->where('status', 'PENDING')
                  ->where('expires_at', '>', now());
            })
            ->pluck('seat_id')
            ->flip()
            ->toArray();

        $bookedSeatIds = BookingSeat::where('showtime_id', $showtimeId)
            ->whereHas('booking', function ($q) {
                $q->where('status', 'PAID');
            })
            ->pluck('seat_id')
            ->flip()
            ->toArray();

        $seats = Seat::where('studio_id', $studio->id)
            ->orderBy('row_label')
            ->orderBy('seat_number')
            ->get()
            ->map(fn ($seat) => [
                'id'          => $seat->id,
                'row_label'   => $seat->row_label,
                'seat_number' => $seat->seat_number,
                'seat_type'   => $seat->seat_type,
                'status'      => isset($bookedSeatIds[$seat->id])
                    ? 'booked'
                    : (isset($lockedSeatIds[$seat->id]) ? 'locked' : 'available'),
            ]);

        $cinema = $studio->cinema;

        return response()->json([
            'success'     => true,
            'showtime_id' => $showtime->id,
            'start_time'  => $showtime->start_time->toIso8601String(),
            'end_time'    => $showtime->end_time->toIso8601String(),
            'price'       => $showtime->price,
            'studio'      => [
                'id'         => $studio->id,
                'name'       => $studio->name,
                'type'       => $studio->type,
                'total_rows' => $studio->total_rows,
                'total_cols' => $studio->total_cols,
                'cinema'     => [
                    'id'            => $cinema->id,
                    'name'          => $cinema->name,
                    'city'          => $cinema->city,
                    'provider_name' => $cinema->provider?->name,
                    'provider_logo' => $this->normalizeMediaUrl($cinema->provider?->logo_url),
                ],
            ],
            'seats'        => $seats,
        ]);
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
