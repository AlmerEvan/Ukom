<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Activity;
use App\Models\FilmSubmission;
use App\Models\Notification;
use App\Models\Person;
use App\Models\RelatedMovie;
use App\Models\SimilarMovie;
use App\Models\Title;
use App\Models\User;
use App\Support\ProfilePrivacy;
use App\Support\TitleAvailability;
use App\Models\WatchedFilm;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;

class FilmApiController extends Controller
{
    /**
     * Get list of all films/series
     */
    public function index(Request $request): JsonResponse
    {
        $q = Title::with(['genres', 'providers', 'cast', 'crew', 'director']);

        if ($request->filled('category')) {
            $q->where('category', strtoupper($request->query('category')));
        }

        if ($request->filled('type')) {
            $q->where('type', strtolower($request->query('type')));
        }

        if ($request->boolean('trending')) {
            $q->where('is_trending', true);
        }

        if ($request->filled('search')) {
            $s = $request->query('search');
            $q->where(fn ($sub) => $sub->where('title', 'like', "%{$s}%")
                ->orWhere('synopsis', 'like', "%{$s}%"));
        }

        if ($request->filled('genre')) {
            $genre = $request->query('genre');
            $q->whereHas('genres', fn ($subG) => $subG->where('name', 'like', "%{$genre}%"));
        }

        if ($request->filled('person_id')) {
            $personId = (string) $request->query('person_id');
            $role = strtolower((string) $request->query('role', 'cast'));

            if ($role === 'director') {
                $q->where(function ($sub) use ($personId) {
                    $sub->where('director_id', $personId)
                        ->orWhereHas('crew', function ($c) use ($personId) {
                            $c->where(function ($cp) use ($personId) {
                                $cp->where('people.id', $personId)
                                   ->orWhere('cast_title.person_id', $personId);
                            })->where(function ($w) {
                                $w->where('cast_title.character_name', 'like', '%director%')
                                  ->orWhere('people.job', 'like', '%director%');
                            });
                        });
                });
            } else {
                $q->whereHas('cast', function ($c) use ($personId) {
                    $c->where('people.id', $personId)
                      ->orWhere('cast_title.person_id', $personId);
                });
            }
        }

        // `limit` opsional (dipakai app untuk memuat sebagian saja).
        // Tanpa parameter ini perilaku lama dipertahankan: semua film dikirim.
        $limit = $request->filled('limit') ? max(1, min(200, (int) $request->query('limit'))) : null;

        $titlesQuery = $q->distinct()->orderByDesc('release_date');
        if ($limit !== null) {
            $titlesQuery->limit($limit);
        }

        $titles = $titlesQuery->get();
        $titles = $titles->unique('id')->values();

        $userId = Auth::id();
        $userFavorites = $userId
            ? Activity::where('user_id', $userId)->where('type', 'favorite')->pluck('title_id')->flip()->toArray()
            : [];
        $userWatchlist = $userId
            ? Activity::where('user_id', $userId)->where('type', 'watchlist')->pluck('title_id')->flip()->toArray()
            : [];

        $result = $titles->map(fn ($title) => $this->formatFilm(
            $title,
            isset($userFavorites[$title->id]),
            isset($userWatchlist[$title->id])
        ));

        return response()->json($result);
    }

    /**
     * Get films by person ID (cast or director)
     */
    public function personFilms(Request $request, string $personId): JsonResponse
    {
        $request->merge(['person_id' => $personId]);
        return $this->index($request);
    }

    /**
     * Get film detail by ID
     */
    public function show(Request $request, string $id): JsonResponse
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);

        if (!$title) {
            return response()->json([
                'success' => false,
                'message' => 'Film not found.',
            ], 404);
        }

        $userId = Auth::id();
        $isFav = $userId
            ? Activity::where('user_id', $userId)->where('title_id', $id)->where('type', 'favorite')->exists()
            : (bool) $title->is_favorite;
        $isWatch = $userId
            ? Activity::where('user_id', $userId)->where('title_id', $id)->where('type', 'watchlist')->exists()
            : (bool) $title->is_watchlist;
        $isReminded = $userId
            ? Activity::where('user_id', $userId)->where('title_id', $id)->where('type', 'reminder')->exists()
            : false;

        $watchedRecord = $userId
            ? WatchedFilm::where('user_id', $userId)->where('title_id', $id)->first()
            : null;
        $isWatched = $watchedRecord ? (bool) $watchedRecord->is_watched : false;
        $userRating = $watchedRecord ? (float) $watchedRecord->rating : 0.0;

        $relatedIds = RelatedMovie::where('movie_id', $id)->pluck('related_movie_id');
        $relatedFilms = Title::whereIn('id', $relatedIds)
            ->orderBy('release_date', 'asc')
            ->get()
            ->map(fn ($t) => $this->formatSimpleFilm($t))
            ->values()
            ->all();

        $similarIds = SimilarMovie::where('movie_id', $id)
            ->whereNotIn('similar_movie_id', $relatedIds)
            ->where('similar_movie_id', '!=', $id)
            ->orderByDesc('score')
            ->limit(20)
            ->pluck('similar_movie_id');

        $similarFilms = Title::whereIn('id', $similarIds)
            ->get()
            ->sortBy(function ($t) use ($similarIds) {
                return array_search($t->id, $similarIds->toArray());
            })
            ->values()
            ->map(fn ($t) => $this->formatSimpleFilm($t))
            ->values()
            ->all();

        return response()->json($this->formatFilm(
            $title,
            $isFav,
            $isWatch,
            $isReminded,
            $isWatched,
            $userRating,
            $relatedFilms,
            $similarFilms
        ));
    }

    /**
     * Get films currently playing in cinema (NOW_PLAYING)
     */
    public function inCinema(Request $request): JsonResponse
    {
        // Status tayang dihitung dari jadwal aktif yang benar-benar ada (bukan flag manual):
        // film yang semua bioskopnya mencabut / tidak punya jadwal aktif otomatis hilang dari section ini.
        TitleAvailability::syncAll();

        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->where('is_now_playing', true)
            ->where('is_verified', true)
            ->orderBy('release_date')
            ->get();

        $userId = Auth::id();
        $userFavorites = $userId
            ? Activity::where('user_id', $userId)->where('type', 'favorite')->pluck('title_id')->flip()->toArray()
            : [];
        $userWatchlist = $userId
            ? Activity::where('user_id', $userId)->where('type', 'watchlist')->pluck('title_id')->flip()->toArray()
            : [];
        $userReminders = $userId
            ? Activity::where('user_id', $userId)->where('type', 'reminder')->pluck('title_id')->flip()->toArray()
            : [];

        $result = $titles->map(fn ($title) => $this->formatFilm(
            $title,
            isset($userFavorites[$title->id]),
            isset($userWatchlist[$title->id]),
            isset($userReminders[$title->id])
        ));

        return response()->json($result);
    }

    /**
     * Get films coming soon (COMING_SOON)
     */
    public function comingSoon(Request $request): JsonResponse
    {
        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->where('cinema_status', 'COMING_SOON')
            ->orderBy('release_date')
            ->get();

        $userId = Auth::id();
        $userFavorites = $userId
            ? Activity::where('user_id', $userId)->where('type', 'favorite')->pluck('title_id')->flip()->toArray()
            : [];
        $userWatchlist = $userId
            ? Activity::where('user_id', $userId)->where('type', 'watchlist')->pluck('title_id')->flip()->toArray()
            : [];
        $userReminders = $userId
            ? Activity::where('user_id', $userId)->where('type', 'reminder')->pluck('title_id')->flip()->toArray()
            : [];

        $result = $titles->map(fn ($title) => $this->formatFilm(
            $title,
            isset($userFavorites[$title->id]),
            isset($userWatchlist[$title->id]),
            isset($userReminders[$title->id])
        ));

        return response()->json($result);
    }

    /**
     * Toggle reminder for a coming soon film
     */
    public function toggleRemind(Request $request, string $id): JsonResponse
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $userId = Auth::id();
        $isReminded = false;

        if ($userId) {
            $remind = Activity::where('user_id', $userId)
                ->where('title_id', $id)
                ->where('type', 'reminder')
                ->first();

            $actionKey = 'remind_' . $userId . '_' . $id;

            if ($remind) {
                $remind->delete();
                $isReminded = false;

                // Hapus notifikasi pengingat jika dibatalkan
                Notification::where('action_key', $actionKey)->delete();
                Notification::where('action_key', 'remind_released_' . $userId . '_' . $id)->delete();
            } else {
                Activity::updateOrCreate([
                    'user_id'  => $userId,
                    'title_id' => $id,
                    'type'     => 'reminder',
                ]);
                $isReminded = true;

                // Buat notifikasi bahwa pengingat ditambahkan
                $filmTitle = $title->title ?? 'Film';
                Notification::firstOrCreate(
                    [
                        'action_key' => $actionKey,
                    ],
                    [
                        'user_id'    => $userId,
                        'type'       => 'remind_added',
                        'title'      => 'Reminder Added',
                        'message'    => "You will be reminded when {$filmTitle} is released",
                        'film_id'    => $title->id,
                        'extra_data' => [
                            'film_title'   => $filmTitle,
                            'film_poster'  => $title->poster_url,
                            'release_date' => $title->release_date,
                        ],
                    ]
                );
            }
        } else {
            $requestedState = $request->input('is_reminded');
            $isReminded = $requestedState !== null ? (bool) $requestedState : true;
        }

        $isFav = $userId
            ? Activity::where('user_id', $userId)->where('title_id', $id)->where('type', 'favorite')->exists()
            : (bool) $title->is_favorite;
        $isWatch = $userId
            ? Activity::where('user_id', $userId)->where('title_id', $id)->where('type', 'watchlist')->exists()
            : (bool) $title->is_watchlist;

        return response()->json(array_merge(
            $this->formatFilm($title, $isFav, $isWatch, $isReminded),
            ['is_reminded' => $isReminded]
        ));
    }

    /**
     * Search films
     */
    public function search(Request $request): JsonResponse
    {
        $query = trim($request->query('query', ''));
        if (empty($query)) {
            return response()->json([]);
        }

        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->where(function ($q) use ($query) {
                $q->where('title', 'like', "%{$query}%");
            })
            ->get();

        $userId = Auth::id();
        $userFavorites = $userId
            ? Activity::where('user_id', $userId)->where('type', 'favorite')->pluck('title_id')->flip()->toArray()
            : [];
        $userWatchlist = $userId
            ? Activity::where('user_id', $userId)->where('type', 'watchlist')->pluck('title_id')->flip()->toArray()
            : [];

        $result = $titles->map(fn ($title) => $this->formatFilm(
            $title,
            isset($userFavorites[$title->id]),
            isset($userWatchlist[$title->id])
        ))->toArray();

        // Sort by relevance (exact match -> starts with -> rating desc)
        usort($result, function ($a, $b) use ($query) {
            $ta = strtolower($a['title'] ?? '');
            $tb = strtolower($b['title'] ?? '');
            $q = strtolower($query);

            $aExact = $ta === $q;
            $bExact = $tb === $q;
            if ($aExact !== $bExact) return $bExact <=> $aExact;

            $aPrefix = str_starts_with($ta, $q);
            $bPrefix = str_starts_with($tb, $q);
            if ($aPrefix !== $bPrefix) return $bPrefix <=> $aPrefix;

            return ($b['rating'] ?? 0) <=> ($a['rating'] ?? 0);
        });

        return response()->json(array_values($result));
    }

    /**
     * Search people (cast & director only)
     */
    public function searchPeople(Request $request): JsonResponse
    {
        $query = trim($request->query('query', ''));
        if (empty($query) || mb_strlen($query) < 2) {
            return response()->json([]);
        }

        $people = Person::where('name', 'like', "%{$query}%")
            ->orderBy('name')
            ->limit(50)
            ->get();

        $result = [];
        foreach ($people as $p) {
            $isDirector = Title::where('director_id', $p->id)->exists()
                || collect((array) $p->role_type)->contains(fn ($r) => strtolower($r) === 'director')
                || str_contains(strtolower((string) $p->job), 'director');

            // Cast hanya dihitung dari credit bertipe "cast". Sebelumnya baris
            // cast_title bertipe crew (mis. sutradara) ikut terhitung sehingga
            // seorang director diberi primary_role "cast" dan filmografinya kosong.
            $isCast = DB::table('cast_title')
                    ->where('person_id', $p->id)
                    ->where('credit_type', 'cast')
                    ->exists()
                || collect((array) $p->role_type)->contains(fn ($r) => in_array(strtolower($r), ['actor', 'cast']))
                || str_contains(strtolower((string) $p->department), 'acting');

            if (!$isDirector && !$isCast) {
                continue;
            }

            $roles = [];
            if ($isCast) $roles[] = 'Cast';
            if ($isDirector) $roles[] = 'Director';
            $roleLabel = implode(', ', $roles);
            $primaryRole = $isDirector && !$isCast ? 'director' : 'cast';

            $result[] = [
                'id'           => (string) $p->id,
                'name'         => (string) $p->name,
                'role'         => $roleLabel,
                'primary_role' => $primaryRole,
                'avatar_url'   => null,
            ];
        }

        // Sort by relevance (exact match -> starts with -> alphabetical)
        usort($result, function ($a, $b) use ($query) {
            $qa = strtolower($a['name']);
            $qb = strtolower($b['name']);
            $q = strtolower($query);

            $aExact = $qa === $q;
            $bExact = $qb === $q;
            if ($aExact !== $bExact) return $bExact <=> $aExact;

            $aPrefix = str_starts_with($qa, $q);
            $bPrefix = str_starts_with($qb, $q);
            if ($aPrefix !== $bPrefix) return $bPrefix <=> $aPrefix;

            return strcasecmp($a['name'], $b['name']);
        });

        return response()->json(array_values($result));
    }

    /**
     * Get user favorites
     */
    public function favorites(Request $request): JsonResponse
    {
        $userId = $request->query('user_id') ?: Auth::id();
        if (!$userId) {
            return response()->json([]);
        }

        // Profil private: hanya pemilik akun & pengikut yang disetujui yang boleh melihat
        $privacyOwner = User::find($userId);
        if ($privacyOwner && !ProfilePrivacy::canViewContent(Auth::id(), $privacyOwner)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
            ], 403);
        }

        $activities = Activity::where('user_id', $userId)
            ->where('type', 'favorite')
            ->orderByDesc('created_at')
            ->get();

        $titleIds = $activities->pluck('title_id');

        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->whereIn('id', $titleIds)
            ->get()
            ->keyBy('id');

        $userWatchlist = Activity::where('user_id', $userId)
            ->where('type', 'watchlist')
            ->pluck('title_id')
            ->flip()
            ->toArray();

        $result = [];
        foreach ($activities as $act) {
            if (isset($titles[$act->title_id])) {
                $title = $titles[$act->title_id];
                $result[] = $this->formatFilm(
                    $title,
                    true,
                    isset($userWatchlist[$title->id]),
                    false,
                    false,
                    0.0,
                    [],
                    [],
                    $act->created_at ? (string) $act->created_at : null
                );
            }
        }

        return response()->json($result);
    }

    /**
     * Toggle favorite
     */
    public function toggleFavorite(Request $request, string $id): JsonResponse
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $userId = Auth::id();
        if (!$userId) {
            // If anonymous, toggle fallback flag
            $title->is_favorite = !$title->is_favorite;
            $title->save();
            return response()->json($this->formatFilm($title, $title->is_favorite, (bool) $title->is_watchlist));
        }

        $fav = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'favorite')
            ->first();

        if ($fav) {
            $fav->delete();
            $isFav = false;
        } else {
            Activity::updateOrCreate([
                'user_id'  => $userId,
                'title_id' => $id,
                'type'     => 'favorite',
            ]);
            $isFav = true;
        }

        $isWatch = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'watchlist')
            ->exists();

        return response()->json($this->formatFilm($title, $isFav, $isWatch));
    }

    /**
     * Get user watchlist
     */
    public function watchlist(Request $request): JsonResponse
    {
        $userId = $request->query('user_id') ?: Auth::id();
        if (!$userId) {
            return response()->json([]);
        }


        // Profil private: hanya pemilik akun & pengikut yang disetujui yang boleh melihat
        $privacyOwner = User::find($userId);
        if ($privacyOwner && !ProfilePrivacy::canViewContent(Auth::id(), $privacyOwner)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
            ], 403);
        }

        $activities = Activity::where('user_id', $userId)
            ->where('type', 'watchlist')
            ->orderByDesc('created_at')
            ->get();

        $titleIds = $activities->pluck('title_id');

        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->whereIn('id', $titleIds)
            ->get()
            ->keyBy('id');

        $userFavorites = Activity::where('user_id', $userId)
            ->where('type', 'favorite')
            ->pluck('title_id')
            ->flip()
            ->toArray();

        $result = [];
        foreach ($activities as $act) {
            if (isset($titles[$act->title_id])) {
                $title = $titles[$act->title_id];
                $result[] = $this->formatFilm(
                    $title,
                    isset($userFavorites[$title->id]),
                    true,
                    false,
                    false,
                    0.0,
                    [],
                    [],
                    $act->created_at ? (string) $act->created_at : null
                );
            }
        }

        return response()->json($result);
    }

    /**
     * Toggle watchlist
     */
    public function toggleWatchlist(Request $request, string $id): JsonResponse
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $userId = Auth::id();
        if (!$userId) {
            $title->is_watchlist = !$title->is_watchlist;
            $title->save();
            return response()->json($this->formatFilm($title, (bool) $title->is_favorite, $title->is_watchlist));
        }

        $watch = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'watchlist')
            ->first();

        if ($watch) {
            $watch->delete();
            $isWatch = false;
        } else {
            Activity::updateOrCreate([
                'user_id'  => $userId,
                'title_id' => $id,
                'type'     => 'watchlist',
            ]);
            $isWatch = true;
        }

        $isFav = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'favorite')
            ->exists();

        return response()->json($this->formatFilm($title, $isFav, $isWatch));
    }

    /**
     * Get user watched films
     */
    public function watched(Request $request): JsonResponse
    {
        $userId = $request->query('user_id') ?: Auth::id();
        if (!$userId) {
            return response()->json([]);
        }


        // Profil private: hanya pemilik akun & pengikut yang disetujui yang boleh melihat
        $privacyOwner = User::find($userId);
        if ($privacyOwner && !ProfilePrivacy::canViewContent(Auth::id(), $privacyOwner)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
            ], 403);
        }

        $watchedRecords = WatchedFilm::where('user_id', $userId)
            ->where('is_watched', true)
            ->orderByDesc('updated_at')
            ->get();

        if ($watchedRecords->isEmpty()) {
            return response()->json([]);
        }

        $titleIds = $watchedRecords->pluck('title_id');
        $titles = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])
            ->whereIn('id', $titleIds)
            ->get()
            ->keyBy('id');

        $userFavorites = Activity::where('user_id', $userId)
            ->where('type', 'favorite')
            ->pluck('title_id')
            ->flip()
            ->toArray();

        $userWatchlist = Activity::where('user_id', $userId)
            ->where('type', 'watchlist')
            ->pluck('title_id')
            ->flip()
            ->toArray();

        $result = [];
        foreach ($watchedRecords as $rec) {
            if (isset($titles[$rec->title_id])) {
                $title = $titles[$rec->title_id];
                $result[] = $this->formatFilm(
                    $title,
                    isset($userFavorites[$title->id]),
                    isset($userWatchlist[$title->id]),
                    false,
                    true,
                    (float) $rec->rating,
                    [],
                    [],
                    $rec->watched_at ? (string) $rec->watched_at : ($rec->updated_at ? (string) $rec->updated_at : null)
                );
            }
        }

        return response()->json($result);
    }

    /**
     * Toggle or update watched status and rating
     */
    public function toggleWatched(Request $request, string $id): JsonResponse
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['message' => 'Please sign in to update watched status'], 401);
        }

        $existing = WatchedFilm::where('user_id', $userId)
            ->where('title_id', $id)
            ->first();

        $rawWatched = $request->input('is_watched') ?? $request->input('watched');
        $hasWatchedInput = $rawWatched !== null && $rawWatched !== '';
        $inputWatched = $hasWatchedInput ? filter_var($rawWatched, FILTER_VALIDATE_BOOLEAN, FILTER_NULL_ON_FAILURE) : null;
        if ($inputWatched === null && $hasWatchedInput) {
            $inputWatched = filter_var($rawWatched, FILTER_VALIDATE_BOOLEAN);
        }

        $rawRating = $request->input('rating');
        $hasRatingInput = $rawRating !== null && $rawRating !== '';
        $inputRating = $hasRatingInput ? (float) $rawRating : null;

        if ($hasWatchedInput && $inputWatched === false) {
            if ($existing) {
                $existing->delete();
            }
            $isWatched = false;
            $userRating = 0.0;
        } elseif ($hasWatchedInput && $inputWatched === true) {
            $isWatched = true;
            if ($hasRatingInput && $inputRating > 0) {
                $userRating = max(0.0, min(5.0, $inputRating));
            } else {
                $userRating = $existing ? (float) $existing->rating : 0.0;
            }
            WatchedFilm::updateOrCreate(
                ['user_id' => $userId, 'title_id' => $id],
                ['is_watched' => true, 'rating' => $userRating]
            );
        } elseif ($hasRatingInput && $inputRating > 0) {
            $userRating = max(0.0, min(5.0, $inputRating));
            $isWatched = true;
            WatchedFilm::updateOrCreate(
                ['user_id' => $userId, 'title_id' => $id],
                ['is_watched' => true, 'rating' => $userRating]
            );
        } else {
            if ($existing && $existing->is_watched) {
                $existing->delete();
                $isWatched = false;
                $userRating = 0.0;
            } else {
                $isWatched = true;
                $userRating = $existing ? (float) $existing->rating : 0.0;
                WatchedFilm::updateOrCreate(
                    ['user_id' => $userId, 'title_id' => $id],
                    ['is_watched' => true, 'rating' => $userRating]
                );
            }
        }

        $isFav = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'favorite')
            ->exists();

        $isWatch = Activity::where('user_id', $userId)
            ->where('title_id', $id)
            ->where('type', 'watchlist')
            ->exists();

        return response()->json($this->formatFilm($title, $isFav, $isWatch, false, $isWatched, $userRating));
    }

    /**
     * Get related films (sequels, prequels, spin-offs, same universe)
     */
    public function related(Request $request, string $id): JsonResponse
    {
        $title = Title::find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $relatedIds = RelatedMovie::where('movie_id', $id)
            ->pluck('related_movie_id');

        $titles = Title::whereIn('id', $relatedIds)
            ->orderBy('release_date', 'asc')
            ->get();

        $result = $titles->map(fn ($t) => $this->formatSimpleFilm($t))->values();
        return response()->json($result);
    }

    /**
     * Get similar films (thematic, genre, story similarity)
     */
    public function similar(Request $request, string $id): JsonResponse
    {
        $title = Title::find($id);
        if (!$title) {
            return response()->json(['message' => 'Film not found'], 404);
        }

        $relatedIds = RelatedMovie::where('movie_id', $id)->pluck('related_movie_id');

        $similarIds = SimilarMovie::where('movie_id', $id)
            ->whereNotIn('similar_movie_id', $relatedIds)
            ->where('similar_movie_id', '!=', $id)
            ->orderByDesc('score')
            ->limit(20)
            ->pluck('similar_movie_id');

        $titles = Title::whereIn('id', $similarIds)
            ->get()
            ->sortBy(function ($t) use ($similarIds) {
                return array_search($t->id, $similarIds->toArray());
            })
            ->values();

        $result = $titles->map(fn ($t) => $this->formatSimpleFilm($t))->values();
        return response()->json($result);
    }

    private function formatSimpleFilm(Title $t): array
    {
        return [
            'id'            => (string) $t->id,
            'title'         => (string) $t->title,
            'poster_url'    => $this->normalizeMediaUrl($t->poster_url),
            'backdrop_url'  => $this->normalizeMediaUrl($t->backdrop_url),
            'rating'        => (float) $t->rating,
            'synopsis'      => (string) ($t->synopsis ?? ''),
            'release_date'  => (string) ($t->release_date ? substr($t->release_date, 0, 10) : ''),
            'duration'      => (int) ($t->duration ?? 0),
            'genres'        => [],
            'type'          => (string) ($t->type ?? 'film'),
            'category'      => (string) ($t->category ?? 'FILM'),
            'is_favorite'   => false,
            'is_watchlist'  => false,
            'is_watched'    => false,
            'user_rating'   => 0.0,
        ];
    }

    /**
     * Format Title model to match Android Film.kt schema
     */
    private function formatFilm(
        Title $title,
        bool $isFavorite,
        bool $isWatchlist,
        bool $isReminded = false,
        bool $isWatched = false,
        float $userRating = 0.0,
        array $relatedFilms = [],
        array $similarFilms = [],
        ?string $addedAt = null
    ): array
    {
        $castMembers = $title->cast->map(fn ($p) => [
            'person_id'      => (string) $p->id,
            'name'           => (string) $p->name,
            'character_name' => (string) ($p->pivot->character_name ?? ''),
            'order'          => (int) ($p->pivot->order ?? 0),
        ])->values()->all();

        $crewMembers = $title->crew->map(fn ($p) => [
            'id'         => (int) (is_numeric($p->id) ? $p->id : 0),
            'person_id'  => (string) $p->id,
            'name'       => (string) $p->name,
            'character'  => '',
            'job'        => (string) (
                !empty($p->pivot->character_name)
                    ? $p->pivot->character_name
                    : (!empty($p->job)
                        ? $p->job
                        : (!empty($p->role_type)
                            ? ucfirst(implode(', ', (array) $p->role_type))
                            : 'Crew'))
            ),
            'department' => (string) ($p->department ?? 'Production'),
        ])->values()->all();

        if ($title->director && !collect($crewMembers)->contains(fn ($c) => strtolower($c['name']) === strtolower($title->director->name) && strtolower($c['job']) === 'director')) {
            array_unshift($crewMembers, [
                'id'         => (int) (is_numeric($title->director->id) ? $title->director->id : 0),
                'person_id'  => (string) $title->director->id,
                'name'       => (string) $title->director->name,
                'character'  => '',
                'job'        => 'Director',
                'department' => 'Directing',
            ]);
        }

        $creditCast = $title->cast->map(fn ($p) => [
            'id'         => (int) (is_numeric($p->id) ? $p->id : 0),
            'person_id'  => (string) $p->id,
            'name'       => (string) $p->name,
            'character'  => (string) ($p->pivot->character_name ?? ''),
            'job'        => '',
            'department' => 'Acting',
        ])->values()->all();

        $streamProviders = $title->providers
            ->filter(fn ($prov) => !$prov->is_cinema && $prov->type !== 'cinema')
            ->map(fn ($prov) => [
                'provider_id'      => (int) ($prov->tmdb_provider_id ?? 0),
                'provider_name'    => (string) $prov->name,
                'logo_path'        => $this->normalizeMediaUrl($prov->logo_url),
                'display_priority' => (int) ($prov->display_priority ?? 1),
            ])->values()->all();

        return [
            'id'                   => (string) $title->id,
            'title'                => (string) $title->title,
            'poster_url'           => $this->normalizeMediaUrl($title->poster_url),
            'backdrop_url'         => $this->normalizeMediaUrl($title->backdrop_url),
            'rating'               => (float) $title->rating,
            'synopsis'             => (string) ($title->synopsis ?? ''),
            'release_date'         => (string) ($title->release_date ? substr($title->release_date, 0, 10) : ''),
            'announced_at'         => $title->announced_at ? substr($title->announced_at, 0, 10) : null,
            'cinema_status'        => $title->cinema_status,
            'genres'               => $title->genres->pluck('name')->values()->all(),
            'duration'             => (int) ($title->duration ?? 0),
            'trailer_url'          => $title->trailer_url,
            'is_favorite'          => $isFavorite,
            'is_watchlist'         => $isWatchlist,
            'is_reminded'          => $isReminded,
            'is_watched'           => $isWatched,
            'user_rating'          => $userRating,
            'type'                 => (string) ($title->type ?? 'film'),
            'category'             => (string) ($title->category ?? 'FILM'),
            'is_trending'          => (bool) $title->is_trending,
            'total_seasons'        => $title->total_seasons ? (int) $title->total_seasons : null,
            'episode_count'        => $title->episode_count ? (int) $title->episode_count : null,
            'status'               => $title->status ?: 'Ongoing',
            'studio'               => $title->studio,
            'country'              => $title->country,
            'added_at'             => $addedAt ? (string) $addedAt : ($title->created_at ? (string) $title->created_at : null),
            'director'             => $title->director ? [
                'person_id' => (string) $title->director->id,
                'name'      => (string) $title->director->name,
            ] : null,
            'cast'                 => $castMembers,
            'credits'              => [
                'cast' => $creditCast,
                'crew' => $crewMembers,
            ],
            'watch_providers'      => [
                'flatrate' => $streamProviders,
                'rent'     => [],
                'buy'      => [],
                'ads'      => [],
            ],
            'production_companies' => $title->studio ? [
                [
                    'id'   => 1,
                    'name' => $title->studio,
                ]
            ] : [],
            'production_countries' => $title->country ? [
                [
                    'iso_3166_1' => strtoupper(substr($title->country, 0, 2)),
                    'name'       => $title->country,
                ]
            ] : [],
            'spoken_languages'     => [],
            'networks'             => [],
            'related_films'        => $relatedFilms,
            'similar_films'        => $similarFilms,
        ];
    }

    /**
     * Get all genre names
     */
    public function genres(): JsonResponse
    {
        $genres = \App\Models\Genre::orderBy('name')->pluck('name')->values()->all();
        return response()->json($genres);
    }

    /**
     * Get all country names
     */
    public function countries(): JsonResponse
    {
        $countries = Title::whereNotNull('country')
            ->where('country', '!=', '')
            ->distinct()
            ->orderBy('country')
            ->pluck('country')
            ->values()
            ->all();

        return response()->json($countries);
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
