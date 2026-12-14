<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Activity;
use App\Models\Notification;
use App\Models\Review;
use App\Models\User;
use App\Models\UserBlock;
use App\Models\UserFollow;
use App\Models\UserReport;
use App\Models\WatchedFilm;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Str;
use App\Support\ProfilePrivacy;

class SocialApiController extends Controller
{
    /**
     * Get user profile details
     */
    public function profile(Request $request, string $userId): JsonResponse
    {
        $user = User::find($userId);
        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'User not found.',
            ], 404);
        }

        $authId = Auth::id();
        $isSelf = $authId === $userId;
        $isPrivate = ProfilePrivacy::isPrivate($user);
        $isFollowing = false;
        $isRequested = false;
        $isReported = false;
        if ($authId && !$isSelf) {
            $isFollowing = UserFollow::where('follower_id', $authId)
                ->where('following_id', $userId)
                ->where('status', 'accepted')
                ->exists();
            $isRequested = UserFollow::where('follower_id', $authId)
                ->where('following_id', $userId)
                ->where('status', 'pending')
                ->exists();
            $isReported = UserReport::where('reporter_id', $authId)
                ->where('reported_id', $userId)
                ->exists();
        }

        $username = $user->username ?? Str::slug($user->name, '_');

        // Profil private: isi profil hanya terlihat oleh pemilik akun dan
        // pengikut yang permintaannya sudah disetujui.
        $isLocked = $isPrivate && !$isSelf && !$isFollowing;

        if ($isLocked) {
            return response()->json([
                'success' => true,
                'user' => [
                    'id'              => (string) $user->id,
                    'name'            => (string) ($user->name ?? 'Filmverse User'),
                    'username'        => (string) $username,
                    'avatar_url'      => $this->normalizeMediaUrl($user->avatar_url),
                    'bio'             => '',
                    'favorite_count'  => 0,
                    'watchlist_count' => 0,
                    'watched_count'   => 0,
                    'review_count'    => 0,
                    'following_count' => 0,
                    'follower_count'  => 0,
                    'is_following'    => false,
                    'is_requested'    => $isRequested,
                    'is_reported'     => $isReported,
                    'is_self'         => false,
                    'is_private'      => true,
                    'is_locked'       => true,
                ],
            ]);
        }

        $favCount = Activity::where('user_id', $userId)->where('type', 'favorite')->count();
        $watchCount = Activity::where('user_id', $userId)->where('type', 'watchlist')->count();
        $watchedCount = WatchedFilm::where('user_id', $userId)->where('is_watched', true)->count();
        $reviewCount = Review::where('user_id', $userId)->count();
        $blockedIds = $this->getBlockedUserIds($authId);
        $followingCount = UserFollow::where('follower_id', $userId)
            ->where('status', 'accepted')
            ->whereNotIn('following_id', $blockedIds)->count();
        $followerCount = UserFollow::where('following_id', $userId)
            ->where('status', 'accepted')
            ->whereNotIn('follower_id', $blockedIds)->count();

        return response()->json([
            'success' => true,
            'user' => [
                'id'              => (string) $user->id,
                'name'            => (string) ($user->name ?? 'Filmverse User'),
                'username'        => (string) $username,
                'avatar_url'      => $this->normalizeMediaUrl($user->avatar_url),
                'bio'             => (string) ($user->bio ?? ''),
                'favorite_count'  => $favCount,
                'watchlist_count' => $watchCount,
                'watched_count'   => $watchedCount,
                'review_count'    => $reviewCount,
                'following_count' => $followingCount,
                'follower_count'  => $followerCount,
                'is_following'    => $isFollowing,
                'is_requested'    => $isRequested,
                'is_reported'     => $isReported,
                'is_self'         => $isSelf,
                'is_private'      => $isPrivate,
                'is_locked'       => false,
            ],
        ]);
    }

    /**
     * Get list of accounts followed by target user
     */
    public function following(Request $request, ?string $userId = null): JsonResponse
    {
        $targetId = $userId ?: ($request->query('user_id') ?: Auth::id());
        if (!$targetId) {
            return response()->json(['success' => true, 'users' => []]);
        }

        $authId = Auth::id();

        // Profil private: hanya pemilik & pengikut yang disetujui yang boleh melihat
        $targetUser = User::find($targetId);
        if ($targetUser && !ProfilePrivacy::canViewContent($authId, $targetUser)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
                'users'     => [],
            ], 403);
        }

        // Exclude blocked
        $blockedIds = $this->getBlockedUserIds($authId);

        $follows = UserFollow::where('follower_id', $targetId)
            ->where('status', 'accepted')
            ->whereNotIn('following_id', $blockedIds)
            ->with('following')
            ->latest()
            ->get();

        $authFollowingIds = $authId
            ? UserFollow::where('follower_id', $authId)->pluck('following_id')->toArray()
            : [];
        $authReportedIds = $authId
            ? UserReport::where('reporter_id', $authId)->pluck('reported_id')->toArray()
            : [];

        $users = $follows->map(function ($f) use ($authId, $authFollowingIds, $authReportedIds) {
            $u = $f->following;
            if (!$u) return null;
            return [
                'id'           => (string) $u->id,
                'name'         => (string) ($u->name ?? 'Filmverse User'),
                'username'     => (string) ($u->username ?? Str::slug($u->name, '_')),
                'avatar_url'   => $this->normalizeMediaUrl($u->avatar_url),
                'bio'          => (string) ($u->bio ?? ''),
                'is_following' => in_array($u->id, $authFollowingIds),
                'is_reported'  => in_array($u->id, $authReportedIds),
                'is_self'      => $authId === $u->id,
            ];
        })->filter()->values();

        return response()->json([
            'success' => true,
            'users'   => $users,
        ]);
    }

    /**
     * Get list of accounts following target user
     */
    public function followers(Request $request, ?string $userId = null): JsonResponse
    {
        $targetId = $userId ?: ($request->query('user_id') ?: Auth::id());
        if (!$targetId) {
            return response()->json(['success' => true, 'users' => []]);
        }

        $authId = Auth::id();

        // Profil private: hanya pemilik & pengikut yang disetujui yang boleh melihat
        $targetUser = User::find($targetId);
        if ($targetUser && !ProfilePrivacy::canViewContent($authId, $targetUser)) {
            return response()->json([
                'success'   => false,
                'is_locked' => true,
                'message'   => 'This profile is private.',
                'users'     => [],
            ], 403);
        }

        // Exclude blocked
        $blockedIds = $this->getBlockedUserIds($authId);

        $follows = UserFollow::where('following_id', $targetId)
            ->where('status', 'accepted')
            ->whereNotIn('follower_id', $blockedIds)
            ->with('follower')
            ->latest()
            ->get();

        $authFollowingIds = $authId
            ? UserFollow::where('follower_id', $authId)->pluck('following_id')->toArray()
            : [];
        $authReportedIds = $authId
            ? UserReport::where('reporter_id', $authId)->pluck('reported_id')->toArray()
            : [];

        $users = $follows->map(function ($f) use ($authId, $authFollowingIds, $authReportedIds) {
            $u = $f->follower;
            if (!$u) return null;
            return [
                'id'           => (string) $u->id,
                'name'         => (string) ($u->name ?? 'Filmverse User'),
                'username'     => (string) ($u->username ?? Str::slug($u->name, '_')),
                'avatar_url'   => $this->normalizeMediaUrl($u->avatar_url),
                'bio'          => (string) ($u->bio ?? ''),
                'is_following' => in_array($u->id, $authFollowingIds),
                'is_reported'  => in_array($u->id, $authReportedIds),
                'is_self'      => $authId === $u->id,
            ];
        })->filter()->values();

        return response()->json([
            'success' => true,
            'users'   => $users,
        ]);
    }

    /**
     * Follow a user
     */
    public function follow(Request $request, string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }
        if ($authId === $userId) {
            return response()->json(['success' => false, 'message' => 'Cannot follow yourself.'], 400);
        }

        $targetUser = User::find($userId);
        if (!$targetUser) {
            return response()->json(['success' => false, 'message' => 'User not found.'], 404);
        }

        // Cannot follow if blocked
        $isBlocked = UserBlock::where(function ($q) use ($authId, $userId) {
            $q->where('user_id', $authId)->where('blocked_user_id', $userId);
        })->orWhere(function ($q) use ($authId, $userId) {
            $q->where('user_id', $userId)->where('blocked_user_id', $authId);
        })->exists();

        if ($isBlocked) {
            return response()->json(['success' => false, 'message' => 'Cannot follow a blocked user.'], 403);
        }

        $isPrivate = ProfilePrivacy::isPrivate($targetUser);

        UserFollow::firstOrCreate(
            [
                'follower_id'  => $authId,
                'following_id' => $userId,
            ],
            [
                // Akun private: permintaan menunggu konfirmasi pemilik profil
                'status' => $isPrivate ? 'pending' : 'accepted',
            ]
        );

        // Kirim notifikasi ke user yang diikuti (bukan ke diri sendiri)
        if ($authId !== $userId) {
            $authUser = Auth::user();
            $actorName = $authUser?->name ?? 'Someone';
            $actionKey = ($isPrivate ? 'follow_request_' : 'follow_') . $authId . '_' . $userId;

            Notification::firstOrCreate(
                [
                    'action_key' => $actionKey,
                ],
                [
                    'user_id'    => $userId,
                    'type'       => $isPrivate ? 'follow_request' : 'follow',
                    'title'      => $isPrivate ? 'New Follow Request' : 'New Follower',
                    'message'    => $isPrivate
                        ? "{$actorName} requested to follow you"
                        : "{$actorName} started following you",
                    'actor_id'   => $authId,
                    'extra_data' => [
                        'actor_name'     => $actorName,
                        'actor_avatar'   => $authUser?->avatar_url,
                        'actor_username' => $authUser?->username,
                    ],
                ]
            );
        }

        return response()->json([
            'success'      => true,
            'is_following' => !$isPrivate,
            'is_requested' => $isPrivate,
            'message'      => $isPrivate ? 'Follow request sent' : 'Following ' . $targetUser->name,
        ]);
    }

    /**
     * Unfollow a user
     */
    public function unfollow(Request $request, string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        UserFollow::where('follower_id', $authId)
            ->where('following_id', $userId)
            ->delete();

        // Hapus notifikasi follow / permintaan follow yang dibatalkan
        Notification::where('action_key', 'follow_' . $authId . '_' . $userId)->delete();
        Notification::where('action_key', 'follow_request_' . $authId . '_' . $userId)->delete();

        return response()->json([
            'success'      => true,
            'is_following' => false,
            'message'      => 'Unfollowed successfully.',
        ]);
    }

    /**
     * Daftar permintaan follow yang masuk (akun private).
     */
    public function followRequests(Request $request): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $requests = UserFollow::where('following_id', $authId)
            ->where('status', 'pending')
            ->with('follower')
            ->latest()
            ->get();

        $users = $requests->map(function ($f) {
            $u = $f->follower;
            if (!$u) return null;
            return [
                'id'           => (string) $u->id,
                'name'         => (string) ($u->name ?? 'Filmverse User'),
                'username'     => (string) ($u->username ?? Str::slug($u->name, '_')),
                'avatar_url'   => $this->normalizeMediaUrl($u->avatar_url),
                'bio'          => (string) ($u->bio ?? ''),
                'is_following' => false,
                'is_requested' => true,
                'is_reported'  => false,
                'is_self'      => false,
            ];
        })->filter()->values();

        return response()->json([
            'success' => true,
            'users'   => $users,
        ]);
    }

    /**
     * Setujui atau tolak permintaan follow (akun private).
     * Body: { action: "accept" | "decline" }
     */
    public function respondFollowRequest(Request $request, string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $action = strtolower((string) $request->input('action', 'accept'));

        $follow = UserFollow::where('follower_id', $userId)
            ->where('following_id', $authId)
            ->where('status', 'pending')
            ->first();

        if (!$follow) {
            return response()->json(['success' => false, 'message' => 'Follow request not found.'], 404);
        }

        $requestKey = 'follow_request_' . $userId . '_' . $authId;

        if ($action === 'decline' || $action === 'reject') {
            $follow->delete();
            Notification::where('action_key', $requestKey)->delete();

            return response()->json([
                'success' => true,
                'message' => 'Follow request declined.',
            ]);
        }

        $follow->update(['status' => 'accepted']);

        // Beri tahu pemohon bahwa permintaannya diterima
        $authUser = Auth::user();
        Notification::firstOrCreate(
            ['action_key' => 'follow_accepted_' . $authId . '_' . $userId],
            [
                'user_id'    => $userId,
                'type'       => 'follow',
                'title'      => 'Follow Request Accepted',
                'message'    => ($authUser?->name ?? 'User') . ' accepted your follow request',
                'actor_id'   => $authId,
                'extra_data' => [
                    'actor_name'     => $authUser?->name,
                    'actor_avatar'   => $authUser?->avatar_url,
                    'actor_username' => $authUser?->username,
                ],
            ]
        );

        return response()->json([
            'success' => true,
            'message' => 'Follow request accepted.',
        ]);
    }

    /**
     * Block a user
     */
    public function block(Request $request, string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }
        if ($authId === $userId) {
            return response()->json(['success' => false, 'message' => 'Cannot block yourself.'], 400);
        }

        // Record block
        UserBlock::firstOrCreate([
            'user_id'         => $authId,
            'blocked_user_id' => $userId,
        ]);

        // Remove follow in both directions
        UserFollow::where(function ($q) use ($authId, $userId) {
            $q->where('follower_id', $authId)->where('following_id', $userId);
        })->orWhere(function ($q) use ($authId, $userId) {
            $q->where('follower_id', $userId)->where('following_id', $authId);
        })->delete();

        return response()->json([
            'success' => true,
            'message' => 'User blocked successfully.',
        ]);
    }

    /**
     * GET /api/user/blocked
     * Daftar akun yang diblokir oleh user yang login.
     */
    public function blockedUsers(): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $blockedIds = UserBlock::where('user_id', $authId)->pluck('blocked_user_id');

        $users = User::whereIn('id', $blockedIds)
            ->get()
            ->map(fn ($u) => [
                'id'         => $u->id,
                'name'       => $u->name,
                'avatar_url' => $u->avatar_url,
            ]);

        return response()->json(['success' => true, 'users' => $users]);
    }

    /**
     * DELETE /api/users/{userId}/block
     */
    public function unblock(string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        UserBlock::where('user_id', $authId)->where('blocked_user_id', $userId)->delete();

        return response()->json([
            'success' => true,
            'message' => 'User unblocked.',
        ]);
    }

    /**
     * Report a user
     */
    public function report(Request $request, string $userId): JsonResponse
    {
        $authId = Auth::id();
        if (!$authId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $reason = $request->input('reason', 'other');
        $details = $request->input('details', '');

        UserReport::create([
            'reporter_id' => $authId,
            'reported_id' => $userId,
            'reason'      => $reason,
            'details'     => $details,
        ]);

        return response()->json([
            'success' => true,
            'message' => 'Report submitted.',
        ]);
    }

    /**
     * Search users
     */
    public function searchUsers(Request $request): JsonResponse
    {
        $query = trim($request->query('query', ''));
        if (empty($query) || mb_strlen($query) < 2) {
            return response()->json(['success' => true, 'users' => []]);
        }

        $authId = Auth::id();
        $blockedIds = $this->getBlockedUserIds($authId);
        if ($authId) {
            $blockedIds[] = $authId;
        }

        $users = User::where(function ($q) use ($query) {
                $q->where('name', 'like', "%{$query}%");
            })
            ->whereNotIn('id', $blockedIds)
            ->limit(30)
            ->get();

        $authFollowingIds = $authId
            ? UserFollow::where('follower_id', $authId)->pluck('following_id')->toArray()
            : [];
        $authReportedIds = $authId
            ? UserReport::where('reporter_id', $authId)->pluck('reported_id')->toArray()
            : [];

        $formatted = $users->map(function ($u) use ($authId, $authFollowingIds, $authReportedIds) {
            return [
                'id'           => (string) $u->id,
                'name'         => (string) ($u->name ?? 'Filmverse User'),
                'username'     => (string) ($u->username ?? Str::slug($u->name, '_')),
                'avatar_url'   => $this->normalizeMediaUrl($u->avatar_url),
                'bio'          => (string) ($u->bio ?? ''),
                'is_following' => in_array($u->id, $authFollowingIds),
                'is_reported'  => in_array($u->id, $authReportedIds),
                'is_self'      => $authId === $u->id,
            ];
        })->values()->all();

        // Sort by relevance
        usort($formatted, function ($a, $b) use ($query) {
            $qa = strtolower($a['name']);
            $qb = strtolower($b['name']);
            $q = strtolower($query);

            $aExact = ($qa === $q || strtolower($a['username']) === $q);
            $bExact = ($qb === $q || strtolower($b['username']) === $q);
            if ($aExact !== $bExact) return $bExact <=> $aExact;

            $aPrefix = str_starts_with($qa, $q) || str_starts_with(strtolower($a['username']), $q);
            $bPrefix = str_starts_with($qb, $q) || str_starts_with(strtolower($b['username']), $q);
            if ($aPrefix !== $bPrefix) return $bPrefix <=> $aPrefix;

            return strcasecmp($a['name'], $b['name']);
        });

        return response()->json([
            'success' => true,
            'users'   => array_values($formatted),
        ]);
    }

    private function getBlockedUserIds(?string $userId): array
    {
        if (!$userId) return [];
        $blockedByMe = UserBlock::where('user_id', $userId)->pluck('blocked_user_id')->toArray();
        $blockedMe = UserBlock::where('blocked_user_id', $userId)->pluck('user_id')->toArray();
        return array_unique(array_merge($blockedByMe, $blockedMe));
    }

    private function normalizeMediaUrl(?string $url): ?string
    {
        if (empty($url)) return null;
        if (str_starts_with($url, '/')) return url($url);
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
