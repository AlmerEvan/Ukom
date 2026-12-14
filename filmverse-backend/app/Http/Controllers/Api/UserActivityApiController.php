<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Review;
use App\Models\User;
use App\Models\WatchedFilm;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class UserActivityApiController extends Controller
{
    /**
     * GET /api/user/activity
     * Diary / activity feed: review dan film ditonton terbaru.
     */
    public function index(Request $request): JsonResponse
    {
        /** @var User $user */
        $user = Auth::user();
        $targetId = $request->query('user_id') ?: $user?->id;

        if (!$targetId) {
            return response()->json(['success' => false, 'message' => 'User not found.'], 404);
        }

        $perPage = max(1, min((int) $request->query('per_page', 30), 60));

        $reviews = Review::with('title:id,title,poster_url,release_date')
            ->where('user_id', $targetId)
            ->latest()
            ->limit($perPage)
            ->get()
            ->map(fn ($r) => [
                'type'       => 'review',
                'id'         => 'review_' . $r->id,
                'title_id'   => $r->content_id,
                'film_title' => $r->title?->title,
                'poster_url' => $r->title?->poster_url,
                'release_year' => $r->title?->release_date ? substr((string) $r->title->release_date, 0, 4) : null,
                'rating'     => $r->rating,
                'text'       => $r->review_text,
                'created_at' => $r->created_at?->toIso8601String(),
            ]);

        $watched = WatchedFilm::with('title:id,title,poster_url,release_date')
            ->where('user_id', $targetId)
            ->latest('created_at')
            ->limit($perPage)
            ->get()
            ->map(fn ($w) => [
                'type'       => 'watched',
                'id'         => 'watched_' . $w->id,
                'title_id'   => $w->title_id,
                'film_title' => $w->title?->title,
                'poster_url' => $w->title?->poster_url,
                'release_year' => $w->title?->release_date ? substr((string) $w->title->release_date, 0, 4) : null,
                'rating'     => ($w->rating ?? 0) > 0 ? (float) $w->rating : null,
                'text'       => null,
                'created_at' => $w->created_at?->toIso8601String(),
            ]);

        $items = $reviews
            ->concat($watched)
            ->sortByDesc('created_at')
            ->take($perPage)
            ->values();

        return response()->json([
            'success' => true,
            'items'   => $items,
            'counts'  => [
                'reviews' => Review::where('user_id', $targetId)->count(),
                'watched' => WatchedFilm::where('user_id', $targetId)->count(),
            ],
        ]);
    }

    /**
     * GET /api/user/stats
     * Ringkasan angka untuk profil (dipakai halaman Diary).
     */
    public function stats(Request $request): JsonResponse
    {
        $userId = Auth::id();

        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $watchedIds = WatchedFilm::where('user_id', $userId)->pluck('title_id');
        $genres = \App\Models\Title::whereIn('id', $watchedIds)
            ->with('genres:id,name')
            ->get()
            ->flatMap(fn ($t) => $t->genres->pluck('name'))
            ->countBy()
            ->sortDesc()
            ->take(5);

        return response()->json([
            'success'            => true,
            'watched_count'      => $watchedIds->count(),
            'review_count'       => Review::where('user_id', $userId)->count(),
            'average_rating'     => round((float) Review::where('user_id', $userId)->avg('rating'), 1),
            'favorite_genres'    => $genres->map(fn ($count, $name) => ['name' => $name, 'count' => $count])->values(),
        ]);
    }
}
