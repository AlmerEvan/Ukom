<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\NotificationPreference;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;

class NotificationPreferenceApiController extends Controller
{
    /** Pemetaan kategori -> tipe notifikasi di tabel notifications. */
    public const CATEGORY_TYPES = [
        'follow'   => ['follow'],
        'review'   => ['review_like'],
        'reminder' => ['remind_added', 'coming_soon_released', 'showtime_reminder'],
        'promo'    => ['announcement'],
    ];

    /**
     * GET /api/user/notification-preferences
     */
    public function index(): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $saved = NotificationPreference::where('user_id', $userId)->get()->keyBy('category');

        $preferences = collect(NotificationPreference::CATEGORIES)->map(fn ($category) => [
            'category' => $category,
            'enabled'  => (bool) ($saved[$category]->enabled ?? true),
        ])->values();

        return response()->json(['success' => true, 'preferences' => $preferences]);
    }

    /**
     * PUT /api/user/notification-preferences
     * Body: { preferences: [{ category, enabled }, ...] }
     */
    public function update(Request $request): JsonResponse
    {
        $userId = Auth::id();
        if (!$userId) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        $validated = $request->validate([
            'preferences'               => ['required', 'array'],
            'preferences.*.category'    => ['required', 'string', 'in:' . implode(',', NotificationPreference::CATEGORIES)],
            'preferences.*.enabled'     => ['required', 'boolean'],
        ]);

        foreach ($validated['preferences'] as $pref) {
            NotificationPreference::updateOrCreate(
                ['user_id' => $userId, 'category' => $pref['category']],
                ['enabled' => $pref['enabled']]
            );
        }

        return $this->index();
    }

    /**
     * Tipe notifikasi yang dimatikan user (dipakai saat menampilkan daftar).
     */
    public static function disabledTypes(string $userId): array
    {
        $disabled = NotificationPreference::where('user_id', $userId)
            ->where('enabled', false)
            ->pluck('category');

        $types = [];
        foreach ($disabled as $category) {
            $types = array_merge($types, self::CATEGORY_TYPES[$category] ?? []);
        }

        return array_values(array_unique($types));
    }
}
