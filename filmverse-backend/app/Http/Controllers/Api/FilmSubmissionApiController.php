<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\FilmSubmission;
use App\Models\Genre;
use App\Models\Person;
use App\Models\Notification;
use App\Models\Title;
use App\Models\User;
use App\Support\TitleAvailability;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;

class FilmSubmissionApiController extends Controller
{
    /**
     * GET /api/owner/films?status=
     * Daftar submission film milik cinema owner ini. Filter opsional by status.
     */
    public function index(Request $request): JsonResponse
    {
        $cinema = Auth::user()->cinema;

        if (!$cinema) {
            return response()->json(['message' => 'Cinema not found'], 404);
        }

        $query = FilmSubmission::with('title')
            ->where('cinema_id', $cinema->id)
            // Film yang sudah dicabut (approved removal) tidak ditampilkan lagi,
            // sehingga juga tidak bisa dipilih saat membuat showtime.
            ->where('removal_status', '!=', 'approved');

        if ($request->filled('status')) {
            $query->where('status', $request->query('status'));
        }

        $submissions = $query
            ->orderByRaw("CASE WHEN status = 'pending' THEN 0 WHEN status = 'approved' THEN 1 ELSE 2 END")
            ->orderByDesc('created_at')
            ->get()
            ->map(fn ($sub) => $this->formatSubmission($sub));

        return response()->json($submissions);
    }

    /**
     * GET /api/owner/films/form-data
     * Data untuk form ajukan film baru: genres dan people.
     */
    public function formData(): JsonResponse
    {
        $genres = Genre::orderBy('name')->get(['id', 'name']);
        $people = Person::orderBy('name')->get(['id', 'name']);

        return response()->json([
            'genres' => $genres,
            'people' => $people,
        ]);
    }

    /**
     * GET /api/owner/films/catalog
     * Daftar film dari katalog yang bisa disubmit (belum ada submission pending/approved dari cinema ini).
     */
    public function catalog(Request $request): JsonResponse
    {
        $cinema = Auth::user()->cinema;

        if (!$cinema) {
            return response()->json(['message' => 'Cinema not found'], 404);
        }

        // ID film yang sudah disubmit (pending atau approved)
        $excludedTitleIds = FilmSubmission::where('cinema_id', $cinema->id)
            ->whereIn('status', ['pending', 'approved'])
            ->pluck('title_id');

        $query = Title::whereNotIn('id', $excludedTitleIds)
            ->where('type', 'film')
            ->where('is_verified', true)
            ->orderBy('title');

        if ($request->filled('q')) {
            $q = $request->query('q');
            $query->where('title', 'like', "%{$q}%");
        }

        $titles = $query->limit(50)->get()->map(fn ($t) => [
            'id'           => $t->id,
            'title'        => $t->title,
            'poster_url'   => $this->normalizeMediaUrl($t->poster_url),
            'release_date' => $t->release_date?->format('Y-m-d'),
        ]);

        return response()->json($titles);
    }

    /**
     * POST /api/owner/films
     * Ajukan film BARU untuk tayang di bioskop ini.
     * Membuat record Title baru + FilmSubmission.
     */
    public function store(Request $request): JsonResponse
    {
        $validated = $request->validate([
            // Mode 1: pilih film yang sudah ada di katalog
            'title_id'            => ['nullable', 'string', 'exists:titles,id'],
            // Mode 2: ajukan judul baru (detail lengkap diisi admin)
            'title'               => ['required_without:title_id', 'nullable', 'string', 'max:255'],
            'release_date'        => ['nullable', 'date'],
            'poster_url'          => ['nullable', 'string'],
            // Field lama tetap diterima (opsional) agar aplikasi versi lama tidak error
            'synopsis'            => ['nullable', 'string'],
            'duration'            => ['nullable', 'integer', 'min:1'],
            'backdrop_url'        => ['nullable', 'string'],
            'trailer_url'         => ['nullable', 'string'],
            'genres'              => ['nullable', 'array'],
            'genres.*'            => ['integer', 'exists:genres,id'],
            'cast'                => ['nullable', 'array'],
            'cast.*.person_id'    => ['required_with:cast', 'string', 'exists:people,id'],
            'cast.*.character'    => ['nullable', 'string'],
            'cast.*.order'        => ['nullable', 'integer'],
            'crew'                => ['nullable', 'array'],
            'crew.*.person_id'    => ['required_with:crew', 'string', 'exists:people,id'],
            'crew.*.job'          => ['required_with:crew', 'string'],
            'crew.*.order'        => ['nullable', 'integer'],
        ]);

        $cinema = Auth::user()->cinema;

        if (!$cinema) {
            return response()->json(['message' => 'Cinema not found'], 404);
        }

        // ============================================================
        // Mode 1: film sudah ada di katalog → submission langsung aktif,
        // data film TIDAK diubah (satu sumber data: milik admin).
        // ============================================================
        if (!empty($validated['title_id'])) {
            $title = Title::find($validated['title_id']);

            if (!$title) {
                return response()->json(['message' => 'Film not found in catalog'], 404);
            }

            if (!$title->is_verified) {
                return response()->json([
                    'message' => 'This film is still waiting for admin verification.',
                ], 422);
            }

            $existing = FilmSubmission::where('cinema_id', $cinema->id)
                ->where('title_id', $title->id)
                ->first();

            if ($existing && $existing->removal_status !== 'approved') {
                return response()->json([
                    'message' => 'This film is already submitted for your cinema.',
                ], 422);
            }

            $submission = DB::transaction(function () use ($cinema, $title, $existing) {
                if ($existing) {
                    $existing->update([
                        'status'            => 'approved',
                        'removal_requested' => false,
                        'removal_status'    => 'none',
                        'rejection_reason'  => null,
                        'reviewed_at'       => now(),
                    ]);

                    return $existing->fresh();
                }

                return FilmSubmission::create([
                    'cinema_id'      => $cinema->id,
                    'title_id'       => $title->id,
                    'status'         => 'approved',
                    'removal_status' => 'none',
                    'reviewed_at'    => now(),
                ]);
            });

            return response()->json($this->formatSubmission($submission->load('title')), 201);
        }

        // ============================================================
        // Mode 2: judul baru → dibuat dengan is_verified = false,
        // menunggu admin melengkapi data & verifikasi.
        // ============================================================
        $titleName = trim((string) $validated['title']);

        $duplicate = Title::whereRaw('LOWER(title) = ?', [mb_strtolower($titleName)])->first();

        if ($duplicate) {
            return response()->json([
                'message'           => 'This film already exists in the catalog. Please pick it from the catalog instead.',
                'existing_title_id' => $duplicate->id,
                'existing_title'    => $duplicate->title,
            ], 422);
        }

        $posterUrl = $this->resolvePosterUrl($validated['poster_url'] ?? null, $titleName);
        $backdropUrl = $this->resolveBackdropUrl($validated['backdrop_url'] ?? null, $titleName);

        $submission = DB::transaction(function () use ($validated, $cinema, $titleName, $posterUrl, $backdropUrl) {
            $titleId = Str::slug($titleName) . '_' . now()->year;
            if (Title::find($titleId)) {
                $titleId .= '_' . Str::random(4);
            }

            // Hanya judul (dan data opsional yang dikirim) — sisa data diisi admin.
            $title = Title::create([
                'id'             => $titleId,
                'title'          => $titleName,
                'synopsis'       => $validated['synopsis'] ?? null,
                'release_date'   => $validated['release_date'] ?? null,
                // 0 = belum diisi; admin melengkapi durasi saat verifikasi
                'duration'       => $validated['duration'] ?? 0,
                'poster_url'     => $posterUrl,
                'backdrop_url'   => $backdropUrl,
                'trailer_url'    => $validated['trailer_url'] ?? null,
                'type'           => 'film',
                'category'       => 'FILM',
                'cinema_status'  => null,
                'is_now_playing' => false,
                'is_verified'    => false,
                'rating'         => 0.0,
            ]);

            if (!empty($validated['genres'])) {
                $title->genres()->attach($validated['genres']);
            }

            foreach ($validated['cast'] ?? [] as $i => $c) {
                DB::table('cast_title')->insert([
                    'title_id'       => $title->id,
                    'person_id'      => $c['person_id'],
                    'credit_type'    => 'cast',
                    'character_name' => $c['character'] ?? null,
                    'order'          => $c['order'] ?? ($i + 1),
                ]);
            }

            foreach ($validated['crew'] ?? [] as $i => $c) {
                DB::table('cast_title')->insert([
                    'title_id'       => $title->id,
                    'person_id'      => $c['person_id'],
                    'credit_type'    => 'crew',
                    'character_name' => $c['job'] ?? null,
                    'order'          => $c['order'] ?? ($i + 1),
                ]);
            }

            $submission = FilmSubmission::create([
                'cinema_id'      => $cinema->id,
                'title_id'       => $title->id,
                'status'         => 'pending',
                'removal_status' => 'none',
            ]);

            // Beri tahu admin agar segera melengkapi data film baru.
            $admin = User::where('role', 'admin')->first();

            if ($admin) {
                Notification::create([
                    'user_id'    => $admin->id,
                    'type'       => 'film_submission',
                    'title'      => 'New Film Needs Data',
                    'message'    => $cinema->name . ' submitted a new film: "' . $titleName . '". Complete the film data and verify it.',
                    'extra_data' => [
                        'submission_id' => $submission->id,
                        'title_id'      => $title->id,
                        'cinema_id'     => $cinema->id,
                    ],
                ]);
            }

            return $submission;
        });

        return response()->json(
            $this->formatSubmission($submission->load('title')) + ['needs_verification' => true],
            201
        );
    }
    /**
     * DELETE /api/owner/films/{id}
     * Minta pencabutan film dari tayang.
     */
    public function requestRemoval(int $id): JsonResponse
    {
        $cinema = Auth::user()->cinema;

        if (!$cinema) {
            return response()->json(['message' => 'Cinema not found'], 404);
        }

        $submission = FilmSubmission::where('id', $id)
            ->where('cinema_id', $cinema->id)
            ->firstOrFail();

        if ($submission->status !== 'approved') {
            return response()->json(['message' => 'Only approved films can be requested for removal.'], 422);
        }

        if ($submission->removal_status === 'approved') {
            return response()->json(['message' => 'This film has already been removed.'], 422);
        }

        $submission->requestRemoval();

        return response()->json([
            'message' => 'Removal request sent. The film stays on screen until an admin approves the request.',
        ]);
    }

    // ===================== Helper =====================

    /**
     * Poster bisa berupa URL biasa atau data URI base64 dari aplikasi Android.
     * Data URI disimpan sebagai file di public/posters dan dikembalikan sebagai URL.
     */
    private function resolvePosterUrl(?string $poster, string $title): ?string
    {
        return $this->storeBase64Image($poster, $title, 'posters', 'poster');
    }

    /**
     * Backdrop juga bisa dikirim sebagai data URI base64 dari aplikasi Android.
     */
    private function resolveBackdropUrl(?string $backdrop, string $title): ?string
    {
        return $this->storeBase64Image($backdrop, $title, 'backdrops', 'backdrop');
    }

    /**
     * Simpan data URI base64 sebagai file di public/{folder} dan kembalikan URL publiknya.
     * Nilai yang sudah berupa URL biasa dikembalikan apa adanya.
     */
    private function storeBase64Image(?string $image, string $title, string $folder, string $prefix): ?string
    {
        if (empty($image)) {
            return null;
        }

        if (!str_starts_with($image, 'data:image')) {
            return $image;
        }

        $raw = $image;
        $ext = 'jpg';
        if (preg_match('/^data:image\/(\w+);base64,/', $image, $type)) {
            $raw = substr($image, strpos($image, ',') + 1);
            $ext = strtolower($type[1]) === 'jpeg' ? 'jpg' : strtolower($type[1]);
        }

        $decoded = base64_decode(str_replace(' ', '+', $raw));
        if ($decoded === false) {
            return null;
        }

        $dir = public_path($folder);
        if (!file_exists($dir)) {
            @mkdir($dir, 0755, true);
        }

        $filename = $prefix . '_' . Str::slug($title) . '_' . time() . '_' . Str::random(4) . '.' . $ext;
        file_put_contents($dir . DIRECTORY_SEPARATOR . $filename, $decoded);

        return url($folder . '/' . $filename);
    }

    private function formatSubmission(FilmSubmission $sub): array
    {
        return [
            'id'               => $sub->id,
            'title_id'         => $sub->title_id,
            'title'            => $sub->title?->title,
            'poster_url'       => $this->normalizeMediaUrl($sub->title?->poster_url),
            'status'           => $sub->status,
            'rejection_reason' => $sub->rejection_reason,
            'removal_status'   => $sub->removal_status,
            'is_verified'      => (bool) ($sub->title?->is_verified ?? true),
            'needs_verification' => !($sub->title?->is_verified ?? true),
            'submitted_at'     => $sub->created_at?->toIso8601String(),
        ];
    }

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
        if (str_starts_with($url, 'http://10.0.2.2:8000')) {
            return str_replace('http://10.0.2.2:8000', $root, $url);
        }

        return $url;
    }
}
