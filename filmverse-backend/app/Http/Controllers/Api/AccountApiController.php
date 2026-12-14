<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\ApiToken;
use App\Models\Booking;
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
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;

class AccountApiController extends Controller
{
    /**
     * POST /api/auth/change-password
     * Ganti password untuk akun yang sedang login.
     */
    public function changePassword(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'current_password' => ['nullable', 'string'],
            'password'         => ['required', 'string', 'min:6', 'confirmed'],
        ], [
            'password.confirmed' => 'Password confirmation does not match.',
        ]);

        /** @var User $user */
        $user = Auth::user();

        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthenticated.',
            ], 401);
        }

        // Akun Google tidak punya password: izinkan langsung membuat password baru.
        $hasPassword = !empty($user->password);

        if ($hasPassword) {
            if (empty($validated['current_password'])) {
                return response()->json([
                    'success' => false,
                    'message' => 'Enter your current password.',
                ], 422);
            }

            if (!Hash::check($validated['current_password'], $user->password)) {
                return response()->json([
                    'success' => false,
                    'message' => 'Your current password is incorrect.',
                ], 422);
            }

            if (Hash::check($validated['password'], $user->password)) {
                return response()->json([
                    'success' => false,
                    'message' => 'The new password must be different from the current one.',
                ], 422);
            }
        }

        $user->update(['password' => Hash::make($validated['password'])]);

        // Cabut token lama, kecuali sesi yang sedang dipakai.
        $header = $request->header('Authorization');
        $currentHash = $header && preg_match('/Bearer\s+(\S+)/i', $header, $m)
            ? hash('sha256', $m[1])
            : null;

        ApiToken::where('user_id', $user->id)
            ->when($currentHash, fn ($q) => $q->where('token', '!=', $currentHash))
            ->delete();

        return response()->json([
            'success' => true,
            'message' => $hasPassword
                ? 'Password updated. Other devices have been signed out.'
                : 'Password created. Other devices have been signed out.',
            'has_password' => true,
        ]);
    }

    /**
     * POST /api/auth/delete-account
     * Hapus akun: data pribadi dibersihkan, riwayat transaksi tetap tersimpan.
     */
    public function deleteAccount(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'password'      => ['nullable', 'string'],
            'confirm_email' => ['nullable', 'string', 'max:255'],
        ]);

        /** @var User $user */
        $user = Auth::user();

        if (!$user) {
            return response()->json(['success' => false, 'message' => 'Unauthenticated.'], 401);
        }

        if (!empty($user->password)) {
            if (empty($validated['password'])) {
                return response()->json([
                    'success' => false,
                    'message' => 'Enter your password to confirm.',
                ], 422);
            }

            if (!Hash::check($validated['password'], $user->password)) {
                return response()->json([
                    'success' => false,
                    'message' => 'Your password is incorrect.',
                ], 422);
            }
        } else {
            // Akun Google tidak punya password: konfirmasi dengan mengetik email akun.
            $confirmEmail = strtolower(trim((string) ($validated['confirm_email'] ?? '')));

            if ($confirmEmail === '') {
                return response()->json([
                    'success' => false,
                    'message' => 'Type your account email to confirm deletion.',
                ], 422);
            }

            if ($confirmEmail !== strtolower(trim((string) $user->email))) {
                return response()->json([
                    'success' => false,
                    'message' => 'The email you typed does not match your account email.',
                ], 422);
            }
        }

        $userId = $user->id;

        DB::transaction(function () use ($userId, $user) {
            UserBlock::where('user_id', $userId)->orWhere('blocked_user_id', $userId)->delete();
            UserFollow::where('follower_id', $userId)->orWhere('following_id', $userId)->delete();
            UserReport::where('reporter_id', $userId)->orWhere('reported_id', $userId)->delete();
            Notification::where('user_id', $userId)->delete();
            WatchedFilm::where('user_id', $userId)->delete();
            Review::where('user_id', $userId)->delete();
            DB::table('activities')->where('user_id', $userId)->delete();
            DB::table('notification_preferences')->where('user_id', $userId)->delete();
            DB::table('custom_lists')->where('user_id', $userId)->delete();
            ApiToken::where('user_id', $userId)->delete();

            $user->update([
                'name'               => 'Deleted User',
                'email'              => 'deleted_' . $userId . '@filmverse.local',
                'password'           => Hash::make(bin2hex(random_bytes(16))),
                'bio'                => 'None',
                'avatar_url'         => null,
                'status'             => 'banned',
                'is_active'          => false,
                'profile_visibility' => 'private',
            ]);
        });

        return response()->json([
            'success' => true,
            'message' => 'Your account has been deleted.',
        ]);
    }
}
