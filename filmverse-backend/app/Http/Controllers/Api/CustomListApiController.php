<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\CustomList;
use App\Models\CustomListComment;
use App\Models\CustomListItem;
use App\Models\CustomListLike;
use App\Models\CustomListReport;
use App\Models\Title;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;

class CustomListApiController extends Controller
{
    /**
     * GET /api/user/lists
     */
    public function index(): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $lists = CustomList::with(['items.title:id,title,poster_url,release_date', 'user:id,name,avatar_url'])
            ->withCount('likes')
            ->where('user_id', $userId)
            ->latest()
            ->get()
            ->map(fn ($list) => $this->formatList($list, $userId));

        return response()->json(['success' => true, 'lists' => $lists]);
    }

    /**
     * GET /api/users/{userId}/lists
     * Daftar list publik milik user lain (untuk halaman profil).
     */
    public function userLists(string $userId): JsonResponse
    {
        $authId = Auth::id();

        $lists = CustomList::with(['items.title:id,title,poster_url,release_date', 'user:id,name,avatar_url'])
            ->withCount('likes')
            ->where('user_id', $userId)
            ->when($authId !== $userId, fn ($q) => $q->where('is_public', true))
            ->latest()
            ->get()
            ->map(fn ($list) => $this->formatList($list, $authId));

        return response()->json(['success' => true, 'lists' => $lists]);
    }

    /**
     * GET /api/lists/search?query=
     * Cari list publik milik user lain.
     */
    public function search(Request $request): JsonResponse
    {
        $query = trim((string) $request->query('query', ''));
        if (mb_strlen($query) < 2) {
            return response()->json(['success' => true, 'lists' => []]);
        }

        $authId = Auth::id();

        $lists = CustomList::with(['items.title:id,title,poster_url,release_date', 'user:id,name,avatar_url'])
            ->withCount('likes')
            ->where('is_public', true)
            ->where(function ($q) use ($query) {
                $q->where('name', 'like', '%' . $query . '%')
                  ->orWhere('description', 'like', '%' . $query . '%')
                  // Bisa dicari lewat nama pemilik list juga.
                  ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $query . '%'));
            })
            ->latest()
            ->limit(30)
            ->get()
            ->map(fn ($list) => $this->formatList($list, $authId));

        return response()->json(['success' => true, 'lists' => $lists]);
    }

    /**
     * POST /api/user/lists
     * Body: name, description?, is_public?, entries?: [title_id, ...]
     */
    public function store(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $validated = $request->validate([
            'name'        => ['required', 'string', 'max:120'],
            'description' => ['nullable', 'string', 'max:500'],
            'is_public'   => ['nullable', 'boolean'],
            'entries'     => ['nullable', 'array'],
            'entries.*'   => ['string'],
        ]);

        $list = DB::transaction(function () use ($userId, $validated) {
            $list = CustomList::create([
                'user_id'     => $userId,
                'name'        => trim($validated['name']),
                'description' => $validated['description'] ?? null,
                'is_public'   => $validated['is_public'] ?? false,
            ]);

            $this->syncEntries($list, $validated['entries'] ?? []);

            return $list;
        });

        return response()->json([
            'success' => true,
            'message' => 'List created.',
            'list'    => $this->formatList($list->fresh(['items.title'])->loadCount('likes'), $userId),
        ], 201);
    }

    /**
     * GET /api/lists/{id}
     */
    public function show(int $id): JsonResponse
    {
        $list = CustomList::with(['items.title', 'user:id,name,avatar_url'])
            ->withCount('likes')
            ->find($id);

        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        $authId = Auth::id();

        if (!$list->is_public && $list->user_id !== $authId) {
            return response()->json(['success' => false, 'message' => 'This list is private.'], 403);
        }

        return response()->json([
            'success' => true,
            'list'    => $this->formatList($list, $authId),
        ]);
    }

    /**
     * PUT /api/user/lists/{id}
     */
    public function update(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        $list = $this->ownedList($id);

        $validated = $request->validate([
            'name'        => ['sometimes', 'required', 'string', 'max:120'],
            'description' => ['nullable', 'string', 'max:500'],
            'is_public'   => ['nullable', 'boolean'],
            'entries'     => ['nullable', 'array'],
            'entries.*'   => ['string'],
        ]);

        DB::transaction(function () use ($list, $validated, $request) {
            $list->update(array_filter([
                'name'        => isset($validated['name']) ? trim($validated['name']) : null,
                'description' => $request->has('description') ? $validated['description'] : null,
                'is_public'   => $validated['is_public'] ?? null,
            ], fn ($value) => $value !== null));

            if ($request->has('entries')) {
                $this->syncEntries($list, $validated['entries'] ?? []);
            }
        });

        return response()->json([
            'success' => true,
            'message' => 'List updated.',
            'list'    => $this->formatList(
                $list->fresh(['items.title', 'user:id,name,avatar_url'])->loadCount('likes'),
                $userId
            ),
        ]);
    }

    /**
     * DELETE /api/user/lists/{id}
     */
    public function destroy(int $id): JsonResponse
    {
        $this->ownedList($id)->delete();

        return response()->json(['success' => true, 'message' => 'List deleted.']);
    }

    /**
     * POST /api/user/lists/{id}/items
     */
    public function addItem(Request $request, int $id): JsonResponse
    {
        $list = $this->ownedList($id);

        $validated = $request->validate([
            'title_id' => ['required', 'string', 'exists:titles,id'],
        ]);

        $exists = CustomListItem::where('list_id', $list->id)
            ->where('title_id', $validated['title_id'])
            ->exists();

        if ($exists) {
            return response()->json([
                'success' => true,
                'message' => 'Film already in this list.',
                'list'    => $this->formatList($list->fresh(['items.title'])->loadCount('likes'), Auth::id()),
            ]);
        }

        $nextPosition = (int) CustomListItem::where('list_id', $list->id)->max('position') + 1;

        CustomListItem::create([
            'list_id'  => $list->id,
            'title_id' => $validated['title_id'],
            'position' => $nextPosition,
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Film added to list.',
            'list'    => $this->formatList($list->fresh(['items.title'])->loadCount('likes'), Auth::id()),
        ]);
    }

    /**
     * DELETE /api/user/lists/{id}/items/{titleId}
     */
    public function removeItem(int $id, string $titleId): JsonResponse
    {
        $list = $this->ownedList($id);

        DB::transaction(function () use ($list, $titleId) {
            CustomListItem::where('list_id', $list->id)->where('title_id', $titleId)->delete();
            $this->reindex($list);
        });

        return response()->json([
            'success' => true,
            'message' => 'Film removed from list.',
            'list'    => $this->formatList($list->fresh(['items.title'])->loadCount('likes'), Auth::id()),
        ]);
    }

    /**
     * POST /api/lists/{id}/like
     * Toggle like untuk list publik. Satu user hanya bisa like sekali.
     */
    public function toggleLike(int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $list = CustomList::find($id);
        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        if (!$list->is_public && $list->user_id !== $userId) {
            return response()->json(['success' => false, 'message' => 'This list is private.'], 403);
        }

        $existing = CustomListLike::where('list_id', $list->id)->where('user_id', $userId)->first();

        if ($existing) {
            $existing->delete();
            $liked = false;
        } else {
            CustomListLike::create(['list_id' => $list->id, 'user_id' => $userId]);
            $liked = true;
        }

        return response()->json([
            'success'     => true,
            'is_liked'    => $liked,
            'likes_count' => CustomListLike::where('list_id', $list->id)->count(),
        ]);
    }

    private function ownedList(int $id): CustomList
    {
        $list = CustomList::where('id', $id)->where('user_id', Auth::id())->first();

        abort_unless($list, 404, 'List not found.');

        return $list;
    }

    /**
     * Sinkronkan entri list dengan urutan yang dikirim dari aplikasi.
     * Film yang tidak ada di database dilewati (tidak bikin crash).
     *
     * @param  array<int, string>  $titleIds
     */
    private function syncEntries(CustomList $list, array $titleIds): void
    {
        $valid = Title::whereIn('id', $titleIds)->pluck('id')->all();
        $ordered = [];

        foreach ($titleIds as $titleId) {
            if (in_array($titleId, $valid, true) && !in_array($titleId, $ordered, true)) {
                $ordered[] = $titleId;
            }
        }

        CustomListItem::where('list_id', $list->id)
            ->whereNotIn('title_id', $ordered)
            ->delete();

        foreach ($ordered as $index => $titleId) {
            CustomListItem::updateOrCreate(
                ['list_id' => $list->id, 'title_id' => $titleId],
                ['position' => $index + 1]
            );
        }
    }

    private function reindex(CustomList $list): void
    {
        $items = CustomListItem::where('list_id', $list->id)
            ->orderBy('position')
            ->orderBy('id')
            ->get();

        foreach ($items as $index => $item) {
            $item->update(['position' => $index + 1]);
        }
    }

    /**
     * GET /api/lists/{id}/comments
     * Komentar publik sebuah list.
     */
    public function comments(int $id): JsonResponse
    {
        $list = CustomList::find($id);
        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        $authId = Auth::id();

        $comments = CustomListComment::with('user:id,name,avatar_url')
            ->where('list_id', $list->id)
            ->orderBy('created_at')
            ->limit(300)
            ->get()
            ->map(fn ($c) => [
                'id'         => $c->id,
                'user_id'    => (string) $c->user_id,
                'user_name'  => (string) ($c->user->name ?? 'FilmVerse User'),
                'avatar_url' => $c->user->avatar_url ?? null,
                'comment'    => (string) $c->comment,
                'is_own'     => $authId !== null && (string) $authId === (string) $c->user_id,
                'created_at' => $c->created_at ? $c->created_at->diffForHumans() : '',
            ]);

        return response()->json([
            'success'        => true,
            'comments_count' => $comments->count(),
            'comments'       => $comments,
        ]);
    }

    /**
     * POST /api/lists/{id}/comments
     * Body: comment
     */
    public function addComment(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $list = CustomList::find($id);
        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        $validated = $request->validate([
            'comment' => ['required', 'string', 'max:1000'],
        ]);

        $comment = CustomListComment::create([
            'list_id' => $list->id,
            'user_id' => $userId,
            'comment' => trim($validated['comment']),
        ]);

        // Notifikasi ke pemilik list bila bukan komentar sendiri.
        if ((string) $list->user_id !== (string) $userId) {
            \App\Models\Notification::create([
                'user_id'    => $list->user_id,
                'type'       => 'list_comment',
                'title'      => 'New comment',
                'message'    => (Auth::user()->name ?? 'Someone') . ' commented on your list.',
                'actor_id'   => $userId,
                'extra_data' => json_encode(['list_id' => $list->id, 'comment_id' => $comment->id]),
            ]);
        }

        return response()->json([
            'success'        => true,
            'message'        => 'Comment added.',
            'comments_count' => CustomListComment::where('list_id', $list->id)->count(),
            'comment'        => [
                'id'         => $comment->id,
                'user_id'    => (string) $userId,
                'user_name'  => (string) (Auth::user()->name ?? 'FilmVerse User'),
                'avatar_url' => Auth::user()->avatar_url ?? null,
                'comment'    => $comment->comment,
                'is_own'     => true,
                'created_at' => 'Just now',
            ],
        ]);
    }

    /**
     * DELETE /api/lists/{id}/comments/{commentId}
     * Boleh penulis komentar atau pemilik list.
     */
    public function deleteComment(int $id, int $commentId): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $list = CustomList::find($id);
        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        $comment = CustomListComment::where('list_id', $list->id)->find($commentId);
        if (!$comment) {
            return response()->json(['success' => false, 'message' => 'Comment not found.'], 404);
        }

        $canDelete = (string) $comment->user_id === (string) $userId
            || (string) $list->user_id === (string) $userId;

        if (!$canDelete) {
            return response()->json(['success' => false, 'message' => 'You cannot delete this comment.'], 403);
        }

        $comment->delete();

        return response()->json([
            'success'        => true,
            'message'        => 'Comment deleted.',
            'comments_count' => CustomListComment::where('list_id', $list->id)->count(),
        ]);
    }

    /**
     * POST /api/lists/{id}/report
     * Body: reason, details?
     */
    public function report(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $list = CustomList::find($id);
        if (!$list) {
            return response()->json(['success' => false, 'message' => 'List not found.'], 404);
        }

        if ((string) $list->user_id === (string) $userId) {
            return response()->json(['success' => false, 'message' => 'You cannot report your own list.'], 422);
        }

        $validated = $request->validate([
            'reason'  => ['nullable', 'string', 'max:64'],
            'details' => ['nullable', 'string', 'max:500'],
        ]);

        CustomListReport::firstOrCreate(
            ['list_id' => $list->id, 'reporter_id' => $userId],
            ['reason' => $validated['reason'] ?? 'other', 'details' => $validated['details'] ?? null]
        );

        return response()->json(['success' => true, 'message' => 'Report submitted.']);
    }

    private function formatList(CustomList $list, ?string $authId): array
    {
        $films = $list->items
            ->filter(fn ($item) => $item->title !== null)
            ->values()
            ->map(fn ($item, $index) => [
                'title_id'     => $item->title_id,
                'title'        => $item->title->title,
                'poster_url'   => $item->title->poster_url,
                'release_date' => $item->title->release_date,
                'position'     => $index + 1,
            ]);

        $liked = $authId
            ? CustomListLike::where('list_id', $list->id)->where('user_id', $authId)->exists()
            : false;

        return [
            'id'           => $list->id,
            'owner_id'     => $list->user_id,
            'owner_name'   => $list->user?->name,
            'owner_avatar' => $list->user?->avatar_url,
            'name'         => $list->name,
            'description'  => $list->description,
            'is_public'    => (bool) $list->is_public,
            'is_owner'     => $authId !== null && $list->user_id === $authId,
            'film_count'   => $films->count(),
            'likes_count'  => (int) ($list->likes_count ?? $list->likes()->count()),
            'comments_count' => (int) CustomListComment::where('list_id', $list->id)->count(),
            'is_liked'     => $liked,
            'cover_urls'   => $films->take(4)->map(fn ($f) => $f['poster_url'])->filter()->values(),
            'films'        => $films,
            'created_at'   => $list->created_at?->toIso8601String(),
            'updated_at'   => $list->updated_at?->toIso8601String(),
        ];
    }
}
