<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Notification;
use App\Models\Review;
use App\Models\ReviewLike;
use App\Models\Title;
use App\Models\User;
use App\Support\ProfilePrivacy;
use App\Models\WatchedFilm;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Validation\Rule;

class ReviewApiController extends Controller
{
    /**
     * Get paginated reviews for a content and current user's review if logged in
     */
    public function index(Request $request, string $id): JsonResponse
    {
        $title = Title::find($id);
        if (!$title) {
            return response()->json([
                'success' => false,
                'message' => 'Film not found.',
            ], 404);
        }

        $perPage = (int) $request->query('per_page', 10);
        $perPage = max(1, min($perPage, 50));

        $reviewsQuery = Review::with(['user:id,name,avatar_url'])
            ->where('content_id', $id)
            ->where('is_hidden', false)
            ->latest();

        $totalReviews = (clone $reviewsQuery)->count();
        $paginated = $reviewsQuery->paginate($perPage);

        $userId = Auth::id();
        $userReview = $userId
            ? Review::with(['user:id,name,avatar_url'])
                ->where('content_id', $id)
                ->where('user_id', $userId)
                ->first()
            : null;

        $items = collect($paginated->items())->map(fn ($r) => $this->formatReview($r))->values();

        return response()->json([
            'success'       => true,
            'total'         => $totalReviews,
            'current_page'  => $paginated->currentPage(),
            'last_page'     => $paginated->lastPage(),
            'per_page'      => $paginated->perPage(),
            'user_review'   => $userReview ? $this->formatReview($userReview) : null,
            'reviews'       => $items,
        ]);
    }

    /**
     * Create or update review for authenticated user
     */
    public function store(Request $request, string $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json([
                'success' => false,
                'message' => 'Please sign in to write a review.',
            ], 401);
        }

        $title = Title::find($id);
        if (!$title) {
            return response()->json([
                'success' => false,
                'message' => 'Film not found.',
            ], 404);
        }

        $allowedRatings = [0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 3.5, 4.0, 4.5, 5.0];

        $validated = $request->validate([
            'rating'      => ['required', 'numeric', Rule::in($allowedRatings)],
            'review_text' => ['required', 'string', 'min:1', 'max:5000'],
        ], [
            'rating.required'      => 'Rating is required.',
            'rating.in'            => 'Rating must be between 0.5 and 5.0 with 0.5 intervals.',
            'review_text.required' => 'Review text cannot be empty.',
        ]);

        $review = Review::updateOrCreate(
            [
                'user_id'    => $userId,
                'content_id' => $id,
            ],
            [
                'rating'      => (float) $validated['rating'],
                'review_text' => trim($validated['review_text']),
            ]
        );

        // Sinkronkan ke watched_films
        WatchedFilm::updateOrCreate(
            [
                'user_id'  => $userId,
                'title_id' => $id,
            ],
            [
                'is_watched' => true,
                'rating'     => (float) $validated['rating'],
            ]
        );

        $review->load('user:id,name,avatar_url');

        return response()->json([
            'success' => true,
            'message' => 'Review saved successfully.',
            'review'  => $this->formatReview($review),
        ]);
    }

    /**
     * Delete user's review for content
     */
    public function destroy(Request $request, string $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json([
                'success' => false,
                'message' => 'Please sign in to delete your review.',
            ], 401);
        }

        $review = Review::where('content_id', $id)
            ->where('user_id', $userId)
            ->first();

        if ($review) {
            $review->delete();
        }

        return response()->json([
            'success' => true,
            'message' => 'Review deleted successfully.',
        ]);
    }

    /**
     * Get all reviews created by the authenticated user
     */
    public function userReviews(Request $request): JsonResponse
    {
        $userId = $request->query('user_id') ?: Auth::id();
        if (!$userId) {
            return response()->json([
                'success' => false,
                'message' => 'User not found or unauthenticated.',
                'reviews' => [],
            ], 401);
        }

        // Profil private: hanya pemilik akun & pengikut yang disetujui yang boleh melihat
        $privacyOwner = User::find($userId);
        if ($privacyOwner && !ProfilePrivacy::canViewContent(Auth::id(), $privacyOwner)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
                'reviews'   => [],
            ], 403);
        }

        $reviews = Review::with('title')
            ->where('user_id', $userId)
            ->where('is_hidden', false)
            ->latest()
            ->get();

        $items = $reviews->map(function ($r) {
            $year = '';
            if (!empty($r->title?->release_date)) {
                $year = date('Y', strtotime($r->title->release_date));
            }
            return [
                'id'           => $r->id,
                'film_id'      => (string) $r->content_id,
                'film_title'   => (string) ($r->title?->title ?? 'Film'),
                'film_poster'  => $r->title ? $this->normalizeMediaUrl($r->title->poster_url) : null,
                'release_year' => $year,
                'rating'       => (float) $r->rating,
                'review_text'  => (string) ($r->review_text ?? ''),
                'created_at'   => $r->created_at ? $r->created_at->format('d M Y') : '',
            ];
        });

        return response()->json([
            'success' => true,
            'reviews' => $items,
        ]);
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

        return $url;
    }

    /**
     * POST /api/reviews/{id}/report
     */
    public function report(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $review = Review::find($id);
        if (!$review) {
            return response()->json(['success' => false, 'message' => 'Review not found.'], 404);
        }

        if ($review->user_id === $userId) {
            return response()->json(['success' => false, 'message' => 'You cannot report your own review.'], 422);
        }

        $validated = $request->validate([
            'reason'  => ['nullable', 'string', 'max:64'],
            'details' => ['nullable', 'string', 'max:500'],
        ]);

        \App\Models\ReviewReport::firstOrCreate(
            ['review_id' => $review->id, 'reporter_id' => $userId],
            ['reason' => $validated['reason'] ?? 'other', 'details' => $validated['details'] ?? null]
        );

        return response()->json(['success' => true, 'message' => 'Report submitted.']);
    }

    /**
     * Toggle like on a review
     */
    public function toggleLike(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json([
                'success' => false,
                'message' => 'Please sign in to like reviews.',
            ], 401);
        }

        $review = Review::with(['user', 'title'])->find($id);
        if (!$review) {
            return response()->json([
                'success' => false,
                'message' => 'Review not found.',
            ], 404);
        }

        $existing = ReviewLike::where('user_id', $userId)
            ->where('review_id', $id)
            ->first();

        $actionKey = 'review_like_' . $userId . '_' . $id;

        if ($existing) {
            $existing->delete();
            $isLiked = false;
            // Delete notification if exists
            Notification::where('action_key', $actionKey)->delete();
        } else {
            ReviewLike::create([
                'user_id'   => $userId,
                'review_id' => $id,
            ]);
            $isLiked = true;

            // Send notification to review author if not self
            if ($review->user_id && $review->user_id !== $userId) {
                $authUser = Auth::user();
                $filmTitle = $review->title?->title ?? 'Film';
                $actorName = $authUser?->name ?? 'Seseorang';

                Notification::firstOrCreate(
                    [
                        'action_key' => $actionKey,
                    ],
                    [
                        'user_id'    => $review->user_id,
                        'type'       => 'review_like',
                        'title'      => 'Review Liked',
                        'message'    => "{$actorName} liked your review of {$filmTitle}",
                        'actor_id'   => $userId,
                        'film_id'    => $review->content_id,
                        'review_id'  => $review->id,
                        'extra_data' => [
                            'film_title'   => $filmTitle,
                            'film_poster'  => $review->title?->poster_url,
                            'actor_name'   => $actorName,
                            'actor_avatar' => $authUser?->avatar_url,
                        ],
                    ]
                );
            }
        }

        $likesCount = ReviewLike::where('review_id', $id)->count();

        return response()->json([
            'success'     => true,
            'is_liked'    => $isLiked,
            'likes_count' => $likesCount,
        ]);
    }

    /**
     * GET /api/reviews/{id}/comments
     * Daftar komentar sebuah review (publik, urut terlama dulu).
     */
    public function comments(Request $request, int $id): JsonResponse
    {
        $review = Review::find($id);
        if (!$review) {
            return response()->json(['success' => false, 'message' => 'Review not found.'], 404);
        }

        $authId = Auth::id();

        $comments = \App\Models\ReviewComment::with('user:id,name,avatar_url')
            ->where('review_id', $review->id)
            ->orderBy('created_at')
            ->limit(300)
            ->get()
            ->map(fn ($c) => [
                'id'         => $c->id,
                'user_id'    => (string) $c->user_id,
                'user_name'  => (string) ($c->user->name ?? 'FilmVerse User'),
                'avatar_url' => $this->normalizeMediaUrl($c->user->avatar_url ?? null),
                'comment'    => (string) $c->comment,
                'is_own'     => $authId === (string) $c->user_id,
                'created_at' => $c->created_at ? $c->created_at->diffForHumans() : '',
            ]);

        return response()->json([
            'success'        => true,
            'review_id'      => $review->id,
            'review_owner'   => (string) ($review->user->name ?? 'FilmVerse User'),
            'review_text'    => (string) ($review->review_text ?? ''),
            'comments_count' => $comments->count(),
            'comments'       => $comments,
        ]);
    }

    /**
     * POST /api/reviews/{id}/comments
     * Body: comment
     */
    public function addComment(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $review = Review::find($id);
        if (!$review) {
            return response()->json(['success' => false, 'message' => 'Review not found.'], 404);
        }

        $validated = $request->validate([
            'comment' => ['required', 'string', 'max:1000'],
        ]);

        $comment = \App\Models\ReviewComment::create([
            'review_id' => $review->id,
            'user_id'   => $userId,
            'comment'   => trim($validated['comment']),
        ]);

        // Beri tahu pemilik review (kecuali berkomentar di review sendiri).
        if ((string) $review->user_id !== (string) $userId) {
            Notification::create([
                'user_id'    => $review->user_id,
                'type'       => 'review_comment',
                'title'      => 'New comment',
                'message'    => (Auth::user()->name ?? 'Someone') . ' commented on your review.',
                'actor_id'   => $userId,
                'film_id'    => (string) $review->content_id,
                'review_id'  => (string) $review->id,
                'extra_data' => json_encode(['comment_id' => $comment->id]),
            ]);
        }

        return response()->json([
            'success'        => true,
            'message'        => 'Comment added.',
            'comments_count' => \App\Models\ReviewComment::where('review_id', $review->id)->count(),
            'comment'        => [
                'id'         => $comment->id,
                'user_id'    => (string) $userId,
                'user_name'  => (string) (Auth::user()->name ?? 'FilmVerse User'),
                'avatar_url' => $this->normalizeMediaUrl(Auth::user()->avatar_url ?? null),
                'comment'    => $comment->comment,
                'is_own'     => true,
                'created_at' => 'Just now',
            ],
        ]);
    }

    /**
     * DELETE /api/reviews/{id}/comments/{commentId}
     * Boleh oleh penulis komentar atau pemilik review.
     */
    public function deleteComment(Request $request, int $id, int $commentId): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $review = Review::find($id);
        if (!$review) {
            return response()->json(['success' => false, 'message' => 'Review not found.'], 404);
        }

        $comment = \App\Models\ReviewComment::where('review_id', $review->id)->find($commentId);
        if (!$comment) {
            return response()->json(['success' => false, 'message' => 'Comment not found.'], 404);
        }

        $canDelete = (string) $comment->user_id === (string) $userId
            || (string) $review->user_id === (string) $userId;

        if (!$canDelete) {
            return response()->json(['success' => false, 'message' => 'You cannot delete this comment.'], 403);
        }

        $comment->delete();

        return response()->json([
            'success'        => true,
            'message'        => 'Comment deleted.',
            'comments_count' => \App\Models\ReviewComment::where('review_id', $review->id)->count(),
        ]);
    }

    private function formatReview(Review $review): array
    {
        $authId = Auth::id();
        $likesCount = ReviewLike::where('review_id', $review->id)->count();
        $isLiked = $authId
            ? ReviewLike::where('review_id', $review->id)->where('user_id', $authId)->exists()
            : false;

        return [
            'id'          => $review->id,
            'user_id'     => $review->user_id,
            'content_id'  => $review->content_id,
            'user_name'   => $review->user->name ?? 'FilmVerse User',
            'avatar_url'  => $review->user->avatar_url ?? null,
            'rating'      => (float) $review->rating,
            'review_text' => $review->review_text,
            'likes_count' => $likesCount,
            'is_liked'    => $isLiked,
            'comments_count' => \App\Models\ReviewComment::where('review_id', $review->id)->count(),
            'created_at'  => $review->created_at ? $review->created_at->diffForHumans() : '',
            'date'        => $review->created_at ? $review->created_at->format('M d, Y') : '',
        ];
    }
}
