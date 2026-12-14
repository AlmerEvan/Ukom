<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Activity;
use App\Models\Notification;
use App\Models\Ticket;
use App\Models\Title;
use App\Models\User;
use App\Models\UserFollow;
use Carbon\Carbon;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class NotificationApiController extends Controller
{
    /**
     * Get paginated notifications for authenticated user
     */
    public function index(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json([
                'success'        => false,
                'message'        => 'Unauthenticated.',
                'notifications'  => [],
                'unread_count'   => 0,
            ], 401);
        }

        // Auto-generate notifications based on real data (reminded films now released, today's tickets)
        $this->syncAutomatedNotifications($userId);

        $perPage = (int) $request->query('per_page', 20);
        $perPage = max(1, min($perPage, 50));

        $query = Notification::with(['actor:id,name,avatar_url', 'film:id,title,poster_url', 'ticket.booking.showtime.studio.cinema'])
            ->where('user_id', $userId);

        // Hormati preferensi notifikasi user (kategori yang dimatikan tidak ditampilkan)
        $disabledTypes = \App\Http\Controllers\Api\NotificationPreferenceApiController::disabledTypes($userId);
        if (!empty($disabledTypes)) {
            $query->whereNotIn('type', $disabledTypes);
        }

        $query->latest();

        $unreadCount = Notification::where('user_id', $userId)
            ->where('is_read', false)
            ->count();

        $paginated = $query->paginate($perPage);

        // Pre-fetch following IDs to determine if user followed back
        $followingIds = UserFollow::where('follower_id', $userId)->pluck('following_id')->toArray();

        $items = collect($paginated->items())->map(function ($notif) use ($followingIds) {
            return $this->formatNotification($notif, $followingIds);
        });

        return response()->json([
            'success'       => true,
            'total'         => $paginated->total(),
            'current_page'  => $paginated->currentPage(),
            'last_page'     => $paginated->lastPage(),
            'per_page'      => $paginated->perPage(),
            'unread_count'  => $unreadCount,
            'notifications' => $items,
        ]);
    }

    /**
     * Get unread notifications count
     */
    public function unreadCount(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => true, 'unread_count' => 0]);
        }

        $count = Notification::where('user_id', $userId)
            ->where('is_read', false)
            ->count();

        return response()->json([
            'success'      => true,
            'unread_count' => $count,
        ]);
    }

    /**
     * Mark single notification as read
     */
    public function markAsRead(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $notification = Notification::where('id', $id)
            ->where('user_id', $userId)
            ->first();

        if ($notification && !$notification->is_read) {
            $notification->update([
                'is_read' => true,
                'read_at' => now(),
            ]);
        }

        $count = Notification::where('user_id', $userId)
            ->where('is_read', false)
            ->count();

        return response()->json([
            'success'      => true,
            'unread_count' => $count,
        ]);
    }

    /**
     * Mark all notifications as read
     */
    public function markAllAsRead(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        Notification::where('user_id', $userId)
            ->where('is_read', false)
            ->update([
                'is_read' => true,
                'read_at' => now(),
            ]);

        return response()->json([
            'success'      => true,
            'unread_count' => 0,
        ]);
    }

    /**
     * Delete notification (swipe to dismiss)
     */
    public function destroy(Request $request, int $id): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $notification = Notification::where('id', $id)
            ->where('user_id', $userId)
            ->first();

        if ($notification) {
            $notification->delete();
        }

        return response()->json([
            'success' => true,
            'message' => 'Notification deleted.',
        ]);
    }

    /**
     * Delete all notifications for authenticated user
     */
    public function deleteAll(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        Notification::where('user_id', $userId)->delete();

        return response()->json([
            'success'      => true,
            'message'      => 'All notifications deleted.',
            'unread_count' => 0,
        ]);
    }

    /**
     * Sync real-data automated notifications:
     * 1. Reminded films that are now playing or release date has arrived
     * 2. Active tickets for today
     */
    private function syncAutomatedNotifications(string $userId): void
    {
        // 1. Reminded films that are now playing or reached release date
        $remindedTitleIds = Activity::where('user_id', $userId)
            ->where('type', 'reminder')
            ->pluck('title_id');

        if ($remindedTitleIds->isNotEmpty()) {
            $releasedFilms = Title::whereIn('id', $remindedTitleIds)
                ->where(function ($q) {
                    $q->where('is_now_playing', true)
                      ->orWhereDate('release_date', '<=', now()->toDateString());
                })
                ->get();

            foreach ($releasedFilms as $film) {
                $actionKey = 'remind_released_' . $userId . '_' . $film->id;
                Notification::firstOrCreate(
                    [
                        'action_key' => $actionKey,
                    ],
                    [
                        'user_id'    => $userId,
                        'type'       => 'coming_soon_released',
                        'title'      => 'Film Now Showing',
                        'message'    => "{$film->title} is now showing in cinemas",
                        'film_id'    => $film->id,
                        'extra_data' => [
                            'film_title'  => $film->title,
                            'film_poster' => $film->poster_url,
                        ],
                    ]
                );
            }
        }

        // 2. Active tickets for today
        $todayTickets = Ticket::with(['booking.showtime.title', 'booking.showtime.studio.cinema'])
            ->whereHas('booking', function ($q) use ($userId) {
                $q->where('user_id', $userId);
            })
            ->where('status', 'active')
            ->whereHas('booking.showtime', function ($q) {
                $q->whereDate('start_time', now()->toDateString());
            })
            ->get();

        foreach ($todayTickets as $ticket) {
            $showtime = $ticket->booking?->showtime;
            $film = $showtime?->title;
            $cinema = $showtime?->studio?->cinema;
            $startTime = $showtime?->start_time;

            if ($film && $cinema && $startTime) {
                $timeStr = Carbon::parse($startTime)->format('H:i');
                $dateKey = Carbon::parse($startTime)->format('Y-m-d');
                $actionKey = 'showtime_' . $ticket->id . '_' . $dateKey;

                Notification::firstOrCreate(
                    [
                        'action_key' => $actionKey,
                    ],
                    [
                        'user_id'    => $userId,
                        'type'       => 'showtime_reminder',
                        'title'      => 'Showtime Reminder',
                        'message'    => "{$film->title} is showing today at {$timeStr} in {$cinema->name}",
                        'film_id'    => $film->id,
                        'ticket_id'  => $ticket->id,
                        'extra_data' => [
                            'film_title'  => $film->title,
                            'film_poster' => $film->poster_url,
                            'cinema_name' => $cinema->name,
                            'start_time'  => $startTime,
                        ],
                    ]
                );
            }
        }
    }

    private function formatNotification(Notification $notif, array $followingIds): array
    {
        $actor = $notif->actor;
        $film = $notif->film;
        $extra = (array) ($notif->extra_data ?? []);

        $actorAvatar = $actor ? $this->normalizeMediaUrl($actor->avatar_url) : ($extra['actor_avatar'] ?? null);
        $filmPoster = $film ? $this->normalizeMediaUrl($film->poster_url) : ($extra['film_poster'] ?? null);
        $filmTitle = $film ? $film->title : ($extra['film_title'] ?? null);

        $isFollowingBack = false;
        if ($notif->type === 'follow' && $notif->actor_id) {
            $isFollowingBack = in_array($notif->actor_id, $followingIds);
        }

        // Relative time in Indonesian
        $diff = $notif->created_at ? $this->formatRelativeTime($notif->created_at) : '';

        return [
            'id'                => $notif->id,
            'type'              => $notif->type,
            'title'             => $notif->title,
            'message'           => $notif->message,
            'actor_id'          => $notif->actor_id,
            'actor_name'        => $actor?->name ?? ($extra['actor_name'] ?? null),
            'actor_avatar'      => $actorAvatar,
            'film_id'           => $notif->film_id,
            'film_title'        => $filmTitle,
            'film_poster'       => $filmPoster,
            'ticket_id'         => $notif->ticket_id,
            'review_id'         => $notif->review_id,
            'is_read'           => (bool) $notif->is_read,
            'is_following_back' => $isFollowingBack,
            'created_at'        => $notif->created_at ? $notif->created_at->toIso8601String() : '',
            'time_ago'          => $diff,
            'date_group'        => $notif->created_at ? $this->getDateGroup($notif->created_at) : 'Earlier',
        ];
    }

    private function getDateGroup(Carbon $date): string
    {
        if ($date->isToday()) {
            return 'Today';
        }
        if ($date->isYesterday()) {
            return 'Yesterday';
        }
        if ($date->isCurrentWeek()) {
            return 'This week';
        }
        return 'Earlier';
    }

    private function formatRelativeTime(Carbon $date): string
    {
        $now = now();
        $diffSeconds = $now->diffInSeconds($date);
        if ($diffSeconds < 60) {
            return 'Just now';
        }
        $diffMinutes = $now->diffInMinutes($date);
        if ($diffMinutes < 60) {
            return $diffMinutes . ' min ago';
        }
        $diffHours = $now->diffInHours($date);
        if ($diffHours < 24 && $date->isToday()) {
            return $diffHours . ' hours ago';
        }
        if ($date->isYesterday()) {
            return 'Yesterday';
        }
        $diffDays = $now->diffInDays($date);
        if ($diffDays < 7) {
            return $diffDays . ' days ago';
        }
        if ($diffDays < 30) {
            $weeks = (int) floor($diffDays / 7);
            return $weeks . ' weeks ago';
        }
        return $date->format('d M Y');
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
}
