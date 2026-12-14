<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Support\MediaUrl;
use App\Support\ShowtimeLifecycle;
use App\Support\TitleAvailability;
use Carbon\Carbon;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Symfony\Component\HttpFoundation\StreamedResponse;

class CinemaOwnerController extends Controller
{
    // ==========================================
    // HELPER
    // ==========================================

    /**
     * Bioskop milik owner yang sedang login.
     */
    private function getOwnerCinema(Request $request): Cinema
    {
        $user = $request->user();

        $cinema = $user?->cinema_id
            ? Cinema::find($user->cinema_id)
            : null;

        if (!$cinema && $user) {
            $cinema = Cinema::where('owner_id', $user->id)->first();
        }

        if (!$cinema) {
            abort(404, 'Cinema not found for this owner account');
        }

        return $cinema;
    }

    private function normalizeMediaUrl(?string $url): ?string
    {
        return MediaUrl::normalize($url);
    }

    /**
     * Simpan foto bioskop dari data URI base64 atau URL biasa.
     */
    private function storeCinemaPhoto(string $photo): ?string
    {
        $photo = trim($photo);

        if ($photo === '') {
            return null;
        }

        // Sudah berupa URL biasa → simpan apa adanya
        if (!str_starts_with($photo, 'data:image')) {
            return $photo;
        }

        $ext = 'jpg';
        if (preg_match('/^data:image\/(\w+);base64,/', $photo, $type)) {
            $ext = strtolower($type[1]);
            $photo = substr($photo, strpos($photo, ',') + 1);
        }

        $decoded = base64_decode(str_replace(' ', '+', $photo));
        if ($decoded === false) {
            return null;
        }

        $dir = public_path('cinemas');
        if (!file_exists($dir)) {
            @mkdir($dir, 0755, true);
        }

        $filename = 'cinema_' . time() . '_' . bin2hex(random_bytes(4)) . '.' . $ext;
        file_put_contents($dir . DIRECTORY_SEPARATOR . $filename, $decoded);

        return '/cinemas/' . $filename;
    }

    /**
     * Array bioskop untuk response.
     */
    private function formatCinema(Cinema $cinema): array
    {
        return [
            'id'           => $cinema->id,
            'name'         => $cinema->name,
            'address'      => $cinema->address,
            'city'         => $cinema->city,
            'phone'        => $cinema->phone,
            'photo_url'    => $this->normalizeMediaUrl($cinema->photo_url),
            'provider_id'  => $cinema->provider_id,
            'provider_name' => $cinema->provider?->name,
            'studio_count' => $cinema->studios()->count(),
        ];
    }

    /**
     * Array studio untuk response.
     */
    private function formatStudio(Studio $studio): array
    {
        return [
            'id'         => $studio->id,
            'name'       => $studio->name,
            'capacity'   => (int) ($studio->capacity ?? $studio->seats()->count()),
            'type'       => $studio->type ?? 'REGULAR',
            'total_rows' => (int) ($studio->total_rows ?? 0),
            'total_cols' => (int) ($studio->total_cols ?? 0),
            'seat_count' => $studio->seats()->count(),
        ];
    }

    /**
     * Array showtime untuk response owner (dipakai juga oleh bulk create).
     */
    private function formatShowtime(Showtime $showtime): array
    {
        $bookedCount = BookingSeat::where('showtime_id', $showtime->id)
            ->whereHas('booking', fn ($b) => $b->whereIn('status', ['PAID', 'PENDING']))
            ->count();

        $totalSeats = $showtime->studio?->capacity
            ?: ($showtime->studio ? $showtime->studio->seats()->count() : 0);

        return [
            'id'           => $showtime->id,
            'film_id'      => $showtime->title_id,
            'film_title'   => $showtime->title?->title,
            'film_poster'  => $this->normalizeMediaUrl($showtime->title?->poster_url),
            'studio_id'    => $showtime->studio_id,
            'studio_name'  => $showtime->studio?->name,
            'studio_type'  => $showtime->studio?->type,
            'start_time'   => $showtime->start_time?->toIso8601String(),
            'end_time'     => $showtime->end_time?->toIso8601String(),
            'price'        => (int) $showtime->price,
            'language'     => $showtime->language ?? 'SUBTITLE',
            'is_active'    => (bool) $showtime->is_active,
            'booked_seats' => $bookedCount,
            'total_seats'  => $totalSeats,
        ];
    }

    /**
     * Studio milik bioskop owner, atau null kalau bukan miliknya.
     */
    private function findOwnerStudio(Cinema $cinema, int $studioId): ?Studio
    {
        return Studio::where('cinema_id', $cinema->id)->where('id', $studioId)->first();
    }

    /**
     * Showtime milik bioskop owner, atau null kalau bukan miliknya.
     */
    private function findOwnerShowtime(Cinema $cinema, int $showtimeId): ?Showtime
    {
        return Showtime::with(['title', 'studio'])
            ->where('id', $showtimeId)
            ->whereHas('studio', fn ($q) => $q->where('cinema_id', $cinema->id))
            ->first();
    }

    /**
     * Film hanya boleh dijadwalkan bila datanya sudah diverifikasi admin dan
     * bioskop ini masih punya pengajuan yang aktif (tidak dicabut).
     */
    private function showtimeFilmError(Cinema $cinema, string $titleId): ?string
    {
        $title = Title::find($titleId);

        if (!$title) {
            return 'Film not found';
        }

        if (!$title->is_verified) {
            return 'This film is still waiting for admin verification';
        }

        $submission = FilmSubmission::where('cinema_id', $cinema->id)
            ->where('title_id', $titleId)
            ->where('status', 'approved')
            ->where(function ($query) {
                $query->where('removal_status', 'none');
            })
            ->exists();

        if (!$submission) {
            return 'This film is not active for your cinema. Submit it first.';
        }

        return null;
    }
    /**
     * Cek bentrok jadwal di studio yang sama.
     */
    private function hasOverlap(int $studioId, Carbon $start, Carbon $end, ?int $ignoreId = null): bool
    {
        return Showtime::where('studio_id', $studioId)
            ->where('is_active', true)
            ->when($ignoreId, fn ($q) => $q->where('id', '!=', $ignoreId))
            ->where(function ($q) use ($start, $end) {
                $q->where('start_time', '<', $end)
                  ->where('end_time', '>', $start);
            })
            ->exists();
    }

    /**
     * Total kursi yang sudah dibooking untuk satu jadwal.
     */
    private function bookedSeatsFor(Showtime $showtime): int
    {
        return BookingSeat::where('showtime_id', $showtime->id)
            ->whereHas('booking', fn ($b) => $b->whereIn('status', ['PAID', 'PENDING']))
            ->count();
    }

    // ==========================================
    // 1. API BIOSKOP
    // ==========================================

    /**
     * GET /api/owner/cinema
     */
    public function getCinema(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $cinema->load('provider');

        return response()->json($this->formatCinema($cinema));
    }

    /**
     * PUT /api/owner/cinema
     */
    public function updateCinema(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'name'      => ['nullable', 'string', 'max:150'],
            'address'   => ['nullable', 'string', 'max:255'],
            'city'      => ['nullable', 'string', 'max:100'],
            'phone'     => ['nullable', 'string', 'max:30'],
            'photo_url' => ['nullable', 'string'],
            'latitude'  => ['nullable', 'numeric'],
            'longitude' => ['nullable', 'numeric'],
        ]);

        $data = [];

        foreach (['name', 'address', 'city', 'phone'] as $field) {
            if (array_key_exists($field, $validated) && $validated[$field] !== null) {
                $data[$field] = trim((string) $validated[$field]);
            }
        }

        if (array_key_exists('latitude', $validated) && $validated['latitude'] !== null) {
            $data['latitude'] = $validated['latitude'];
        }

        if (array_key_exists('longitude', $validated) && $validated['longitude'] !== null) {
            $data['longitude'] = $validated['longitude'];
        }

        if (!empty($validated['photo_url'])) {
            $stored = $this->storeCinemaPhoto($validated['photo_url']);
            if ($stored) {
                $data['photo_url'] = $stored;
            }
        }

        if (!empty($data)) {
            $cinema->update($data);
        }

        $cinema->refresh()->load('provider');

        return response()->json($this->formatCinema($cinema));
    }

    // ==========================================
    // 2. API STUDIO
    // ==========================================

    /**
     * GET /api/owner/studios
     */
    public function getStudios(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $studios = Studio::where('cinema_id', $cinema->id)
            ->orderBy('name')
            ->get()
            ->map(fn (Studio $studio) => $this->formatStudio($studio));

        return response()->json($studios);
    }

    /**
     * POST /api/owner/studios
     */
    public function storeStudio(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'name'     => ['required', 'string', 'max:100'],
            'capacity' => ['nullable', 'integer', 'min:0'],
            'type'     => ['nullable', 'string', 'in:REGULAR,IMAX,PREMIERE,4DX'],
        ]);

        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => trim($validated['name']),
            'capacity'   => (int) ($validated['capacity'] ?? 0),
            'type'       => $validated['type'] ?? 'REGULAR',
            'total_rows' => 0,
            'total_cols' => 0,
        ]);

        return response()->json([
            'success' => true,
            'studio'  => $this->formatStudio($studio),
        ], 201);
    }

    /**
     * PUT /api/owner/studios/{id}
     */
    public function updateStudio(Request $request, int $id): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $studio = $this->findOwnerStudio($cinema, $id);

        if (!$studio) {
            return response()->json(['message' => 'Studio not found'], 404);
        }

        $validated = $request->validate([
            'name'     => ['nullable', 'string', 'max:100'],
            'capacity' => ['nullable', 'integer', 'min:0'],
            'type'     => ['nullable', 'string', 'in:REGULAR,IMAX,PREMIERE,4DX'],
        ]);

        $data = [];

        if (!empty($validated['name'])) {
            $data['name'] = trim($validated['name']);
        }

        if (array_key_exists('capacity', $validated) && $validated['capacity'] !== null) {
            $data['capacity'] = (int) $validated['capacity'];
        }

        if (!empty($validated['type'])) {
            $data['type'] = $validated['type'];
        }

        if (!empty($data)) {
            $studio->update($data);
        }

        return response()->json([
            'success' => true,
            'studio'  => $this->formatStudio($studio->refresh()),
        ]);
    }

    /**
     * DELETE /api/owner/studios/{id}
     */
    public function destroyStudio(Request $request, int $id): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $studio = $this->findOwnerStudio($cinema, $id);

        if (!$studio) {
            return response()->json(['message' => 'Studio not found'], 404);
        }

        $hasActiveShowtimes = Showtime::where('studio_id', $studio->id)
            ->where('is_active', true)
            ->where('end_time', '>=', now())
            ->exists();

        if ($hasActiveShowtimes) {
            return response()->json(['message' => 'Studio still has active showtimes'], 422);
        }

        DB::transaction(function () use ($studio) {
            Seat::where('studio_id', $studio->id)->delete();
            Showtime::where('studio_id', $studio->id)->delete();
            $studio->delete();
        });

        return response()->json([
            'success' => true,
            'message' => 'Studio deleted',
        ]);
    }

    // ==========================================
    // 3. API KURSI
    // ==========================================

    /**
     * POST /api/owner/studios/{studioId}/seats/generate
     */
    public function generateSeats(Request $request, int $studioId): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $studio = $this->findOwnerStudio($cinema, $studioId);

        if (!$studio) {
            return response()->json(['message' => 'Studio not found'], 404);
        }

        $validated = $request->validate([
            'rows'          => ['required', 'array', 'min:1'],
            'rows.*'        => ['required', 'string', 'max:3'],
            'seats_per_row' => ['required', 'integer', 'min:1', 'max:50'],
        ]);

        $rows = array_values(array_unique(array_map(
            fn ($row) => strtoupper(trim((string) $row)),
            $validated['rows']
        )));

        $seatsPerRow = (int) $validated['seats_per_row'];

        $totalSeats = DB::transaction(function () use ($studio, $rows, $seatsPerRow) {
            Seat::where('studio_id', $studio->id)->delete();

            $now = now();
            $insert = [];

            foreach ($rows as $row) {
                for ($number = 1; $number <= $seatsPerRow; $number++) {
                    $insert[] = [
                        'studio_id'   => $studio->id,
                        'row_label'   => $row,
                        'seat_number' => $number,
                        'seat_type'   => 'REGULAR',
                        'created_at'  => $now,
                        'updated_at'  => $now,
                    ];
                }
            }

            if (!empty($insert)) {
                Seat::insert($insert);
            }

            $total = count($rows) * $seatsPerRow;

            $studio->update([
                'capacity'   => $total,
                'total_rows' => count($rows),
                'total_cols' => $seatsPerRow,
            ]);

            return $total;
        });

        return response()->json([
            'success'     => true,
            'total_seats' => $totalSeats,
            'message'     => 'Seats generated successfully',
        ], 201);
    }

    /**
     * GET /api/owner/studios/{studioId}/seats
     */
    public function getSeats(Request $request, int $studioId): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $studio = $this->findOwnerStudio($cinema, $studioId);

        if (!$studio) {
            return response()->json(['message' => 'Studio not found'], 404);
        }

        $seats = Seat::where('studio_id', $studio->id)
            ->orderBy('row_label')
            ->orderBy('seat_number')
            ->get()
            ->map(fn (Seat $seat) => [
                'id'          => $seat->id,
                'row_label'   => $seat->row_label,
                'seat_number' => (int) $seat->seat_number,
                'seat_type'   => $seat->seat_type ?? 'REGULAR',
                'label'       => $seat->row_label . $seat->seat_number,
            ]);

        return response()->json([
            'studio'      => $this->formatStudio($studio),
            'total_seats' => $seats->count(),
            'seats'       => $seats,
        ]);
    }

    // ==========================================
    // 4. API SHOWTIME
    // ==========================================

    /**
     * GET /api/owner/showtimes
     */
    public function getShowtimes(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        // Jadwal yang sudah lewat otomatis dinonaktifkan (tidak dihapus)
        ShowtimeLifecycle::deactivateExpired();

        $query = Showtime::with(['title', 'studio'])
            ->whereHas('studio', fn ($q) => $q->where('cinema_id', $cinema->id));

        if ($request->filled('date')) {
            $query->whereDate('start_time', $request->query('date'));
        }

        if ($request->filled('film_id')) {
            $query->where('title_id', $request->query('film_id'));
        }

        $showtimes = $query->orderBy('start_time')
            ->get()
            ->map(fn (Showtime $showtime) => $this->formatShowtime($showtime));

        return response()->json($showtimes);
    }

    /**
     * POST /api/owner/showtimes
     */
    public function storeShowtime(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'film_id'    => ['required', 'string', 'exists:titles,id'],
            'studio_id'  => ['required', 'integer', 'exists:studios,id'],
            'start_time' => ['required', 'date'],
            'price'      => ['required', 'numeric', 'min:0'],
            'language'   => ['nullable', 'string', 'in:SUBTITLE,DUBBING'],
        ]);

        $studio = $this->findOwnerStudio($cinema, (int) $validated['studio_id']);
        if (!$studio) {
            return response()->json(['message' => 'Studio not found in your cinema'], 404);
        }

        $filmError = $this->showtimeFilmError($cinema, (string) $validated['film_id']);
        if ($filmError) {
            return response()->json(['message' => $filmError], 422);
        }

        $film = Title::find($validated['film_id']);
        $startTime = Carbon::parse($validated['start_time']);

        if ($startTime->isPast()) {
            return response()->json(['message' => 'Start time cannot be in the past'], 422);
        }

        $durationMinutes = (int) ($film->duration ?: 120);
        $endTime = $startTime->copy()->addMinutes($durationMinutes);

        if ($this->hasOverlap($studio->id, $startTime, $endTime)) {
            return response()->json([
                'message' => 'This showtime overlaps another showtime in the same studio',
            ], 422);
        }

        $showtime = Showtime::create([
            'title_id'   => $film->id,
            'studio_id'  => $studio->id,
            'start_time' => $startTime,
            'end_time'   => $endTime,
            'price'      => (int) $validated['price'],
            'language'   => $validated['language'] ?? 'SUBTITLE',
            'is_active'  => true,
        ]);

        $showtime->load(['title', 'studio']);

        // Film bisa jadi baru saja mulai tayang
        TitleAvailability::recalculate((string) $showtime->title_id);

        return response()->json([
            'success'  => true,
            'showtime' => $this->formatShowtime($showtime),
        ], 201);
    }

    /**
     * POST /api/owner/showtimes/bulk
     *
     * Membuat beberapa jam tayang sekaligus untuk satu film + studio + tanggal.
     */
    public function bulkShowtimes(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'film_id'   => ['required', 'string', 'exists:titles,id'],
            'studio_id' => ['required', 'integer', 'exists:studios,id'],
            'date'      => ['required', 'date_format:Y-m-d'],
            'times'     => ['required', 'array', 'min:1'],
            'times.*'   => ['required', 'date_format:H:i'],
            'price'     => ['required', 'numeric', 'min:0'],
            'language'  => ['nullable', 'string', 'in:SUBTITLE,DUBBING'],
        ]);

        $studio = $this->findOwnerStudio($cinema, (int) $validated['studio_id']);
        if (!$studio) {
            return response()->json(['message' => 'Studio not found in your cinema'], 404);
        }

        $filmError = $this->showtimeFilmError($cinema, (string) $validated['film_id']);
        if ($filmError) {
            return response()->json(['message' => $filmError], 422);
        }

        $film = Title::find($validated['film_id']);
        $durationMinutes = (int) ($film->duration ?: 120);
        $date = Carbon::parse($validated['date']);

        $created = [];
        $skipped = [];

        foreach (array_unique($validated['times']) as $time) {
            [$hour, $minute] = array_map('intval', explode(':', $time));

            $startTime = $date->copy()->setTime($hour, $minute);
            $endTime = $startTime->copy()->addMinutes($durationMinutes);

            if ($startTime->isPast()) {
                $skipped[] = ['time' => $time, 'reason' => 'Start time is in the past'];
                continue;
            }

            if ($this->hasOverlap($studio->id, $startTime, $endTime)) {
                $skipped[] = ['time' => $time, 'reason' => 'Overlaps another showtime'];
                continue;
            }

            $showtime = Showtime::create([
                'title_id'   => $film->id,
                'studio_id'  => $studio->id,
                'start_time' => $startTime,
                'end_time'   => $endTime,
                'price'      => (int) $validated['price'],
                'language'   => $validated['language'] ?? 'SUBTITLE',
                'is_active'  => true,
            ]);

            $showtime->load(['title', 'studio']);
            $created[] = $this->formatShowtime($showtime);
        }

        if (!empty($created)) {
            TitleAvailability::recalculate((string) $validated['film_id']);
        }

        $message = count($created) . ' showtime(s) created';
        if (count($skipped) > 0) {
            $message .= ', ' . count($skipped) . ' skipped';
        }

        return response()->json([
            'success' => true,
            'message' => $message,
            'created' => $created,
            'skipped' => $skipped,
        ]);
    }

    /**
     * PUT /api/owner/showtimes/{id}
     */
    public function updateShowtime(Request $request, int $id): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $showtime = $this->findOwnerShowtime($cinema, $id);

        if (!$showtime) {
            return response()->json(['message' => 'Showtime not found'], 404);
        }

        $validated = $request->validate([
            'start_time' => ['nullable', 'date'],
            'price'      => ['nullable', 'numeric', 'min:0'],
            'language'   => ['nullable', 'string', 'in:SUBTITLE,DUBBING'],
        ]);

        $data = [];

        if (array_key_exists('price', $validated) && $validated['price'] !== null) {
            $data['price'] = (int) $validated['price'];
        }

        if (!empty($validated['language'])) {
            $data['language'] = $validated['language'];
        }

        if (!empty($validated['start_time'])) {
            $newStart = Carbon::parse($validated['start_time']);
            $oldStart = $showtime->start_time;

            $timeChanged = !$oldStart || !$newStart->equalTo($oldStart);

            if ($timeChanged) {
                $hasTransactions = Booking::where('showtime_id', $showtime->id)
                    ->whereIn('status', ['PAID', 'PENDING'])
                    ->exists();

                if ($hasTransactions) {
                    return response()->json([
                        'message' => 'Cannot change the time of a showtime that already has bookings',
                    ], 422);
                }

                if ($newStart->isPast()) {
                    return response()->json(['message' => 'Start time cannot be in the past'], 422);
                }

                $durationMinutes = (int) ($showtime->title?->duration ?: 120);
                $endTime = $newStart->copy()->addMinutes($durationMinutes);

                if ($this->hasOverlap($showtime->studio_id, $newStart, $endTime, $showtime->id)) {
                    return response()->json([
                        'message' => 'This showtime overlaps another showtime in the same studio',
                    ], 422);
                }

                $data['start_time'] = $newStart;
                $data['end_time']   = $endTime;
            }
        }

        if (!empty($data)) {
            $showtime->update($data);
        }

        $showtime->refresh()->load(['title', 'studio']);

        return response()->json([
            'success'  => true,
            'showtime' => $this->formatShowtime($showtime),
        ]);
    }

    /**
     * DELETE /api/owner/showtimes/{id}
     */
    public function destroyShowtime(Request $request, int $id): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);
        $showtime = $this->findOwnerShowtime($cinema, $id);

        if (!$showtime) {
            return response()->json(['message' => 'Showtime not found'], 404);
        }

        $hasBookings = Booking::where('showtime_id', $showtime->id)->exists();

        if ($hasBookings) {
            return response()->json([
                'message' => 'Cannot delete a showtime that already has bookings',
            ], 422);
        }

        $titleId = (string) $showtime->title_id;

        DB::transaction(function () use ($showtime) {
            BookingSeat::where('showtime_id', $showtime->id)->delete();
            $showtime->delete();
        });

        // Kalau ini jadwal terakhir, film otomatis hilang dari section In Cinema
        TitleAvailability::recalculate($titleId);

        return response()->json([
            'success' => true,
            'message' => 'Showtime deleted',
        ]);
    }

    // ==========================================
    // 5. API LAPORAN PENJUALAN
    // ==========================================

    /**
     * Ringkasan penjualan untuk rentang tanggal (berdasarkan tanggal pembayaran).
     */
    private function buildSalesData(Cinema $cinema, ?string $from, ?string $to): array
    {
        $fromDate = $from ? Carbon::parse($from)->startOfDay() : now()->startOfMonth();
        $toDate   = $to ? Carbon::parse($to)->endOfDay() : now()->endOfDay();

        $bookings = Booking::with(['showtime.title'])
            ->whereHas('showtime.studio', fn ($q) => $q->where('cinema_id', $cinema->id))
            ->where('status', 'PAID')
            ->whereBetween('paid_at', [$fromDate, $toDate])
            ->get();

        $summary = [
            'total_bookings' => $bookings->count(),
            'total_revenue'  => (int) $bookings->sum('total_amount'),
            'total_tickets'  => (int) $bookings->sum('total_seats'),
        ];

        $byFilm = $bookings
            ->groupBy(fn (Booking $booking) => $booking->showtime?->title_id ?? 'unknown')
            ->map(function ($rows, $filmId) {
                $first = $rows->first();

                return [
                    'film_id'     => $filmId,
                    'film_title'  => $first->showtime?->title?->title ?? 'Unknown film',
                    'film_poster' => $this->normalizeMediaUrl($first->showtime?->title?->poster_url),
                    'bookings'    => $rows->count(),
                    'tickets'     => (int) $rows->sum('total_seats'),
                    'revenue'     => (int) $rows->sum('total_amount'),
                ];
            })
            ->sortByDesc('revenue')
            ->values();

        $byDate = $bookings
            ->groupBy(fn (Booking $booking) => $booking->paid_at?->toDateString() ?? '-')
            ->map(fn ($rows, $date) => [
                'date'     => $date,
                'bookings' => $rows->count(),
                'tickets'  => (int) $rows->sum('total_seats'),
                'revenue'  => (int) $rows->sum('total_amount'),
            ])
            ->sortBy('date')
            ->values();

        return [
            'period'   => [
                'from' => $fromDate->toDateString(),
                'to'   => $toDate->toDateString(),
            ],
            'summary'  => $summary,
            'by_film'  => $byFilm,
            'by_date'  => $byDate,
        ];
    }

    /**
     * GET /api/owner/reports/sales?from=YYYY-MM-DD&to=YYYY-MM-DD
     */
    public function getSalesReport(Request $request): JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'from' => ['nullable', 'date_format:Y-m-d'],
            'to'   => ['nullable', 'date_format:Y-m-d'],
        ]);

        $data = $this->buildSalesData(
            $cinema,
            $validated['from'] ?? null,
            $validated['to'] ?? null
        );

        $data['cinema'] = [
            'id'   => $cinema->id,
            'name' => $cinema->name,
        ];

        return response()->json($data);
    }

    /**
     * GET /api/owner/sales/export?from=YYYY-MM-DD&to=YYYY-MM-DD
     */
    public function exportSales(Request $request): StreamedResponse|JsonResponse
    {
        $cinema = $this->getOwnerCinema($request);

        $validated = $request->validate([
            'from' => ['nullable', 'date_format:Y-m-d'],
            'to'   => ['nullable', 'date_format:Y-m-d'],
        ]);

        $data = $this->buildSalesData(
            $cinema,
            $validated['from'] ?? null,
            $validated['to'] ?? null
        );

        $filename = 'sales_' . $cinema->id . '_' . $data['period']['from'] . '_' . $data['period']['to'] . '.csv';

        return response()->streamDownload(function () use ($cinema, $data) {
            $handle = fopen('php://output', 'w');

            // Ringkasan
            fputcsv($handle, ['Cinema', $cinema->name]);
            fputcsv($handle, ['Period', $data['period']['from'] . ' - ' . $data['period']['to']]);
            fputcsv($handle, ['Total bookings', $data['summary']['total_bookings']]);
            fputcsv($handle, ['Total tickets', $data['summary']['total_tickets']]);
            fputcsv($handle, ['Total revenue', $data['summary']['total_revenue']]);
            fputcsv($handle, []);

            // Per film
            fputcsv($handle, ['Film', 'Bookings', 'Tickets', 'Revenue']);
            foreach ($data['by_film'] as $film) {
                fputcsv($handle, [
                    $film['film_title'],
                    $film['bookings'],
                    $film['tickets'],
                    $film['revenue'],
                ]);
            }
            fputcsv($handle, []);

            // Per tanggal
            fputcsv($handle, ['Date', 'Bookings', 'Tickets', 'Revenue']);
            foreach ($data['by_date'] as $day) {
                fputcsv($handle, [
                    $day['date'],
                    $day['bookings'],
                    $day['tickets'],
                    $day['revenue'],
                ]);
            }

            fclose($handle);
        }, $filename, [
            'Content-Type' => 'text/csv',
        ]);
    }
}
