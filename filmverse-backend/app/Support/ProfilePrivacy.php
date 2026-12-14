<?php

namespace App\Support;

use App\Models\User;
use App\Models\UserFollow;

/**
 * Helper aturan privasi profil.
 *
 * Profil dengan profile_visibility = "private" hanya bisa dilihat isinya oleh:
 * - pemilik akun sendiri, atau
 * - pengikut yang permintaannya sudah disetujui (status = accepted).
 */
class ProfilePrivacy
{
    public static function isPrivate(?User $user): bool
    {
        return $user !== null && ($user->profile_visibility ?? 'public') === 'private';
    }

    public static function isAcceptedFollower(?string $viewerId, string $targetId): bool
    {
        if (!$viewerId) {
            return false;
        }

        return UserFollow::where('follower_id', $viewerId)
            ->where('following_id', $targetId)
            ->where('status', 'accepted')
            ->exists();
    }

    public static function hasPendingRequest(?string $viewerId, string $targetId): bool
    {
        if (!$viewerId) {
            return false;
        }

        return UserFollow::where('follower_id', $viewerId)
            ->where('following_id', $targetId)
            ->where('status', 'pending')
            ->exists();
    }

    /**
     * Apakah viewer boleh melihat isi profil (koleksi, aktivitas, daftar sosial).
     */
    public static function canViewContent(?string $viewerId, ?User $target): bool
    {
        if (!$target) {
            return false;
        }

        if ($viewerId && $viewerId === (string) $target->id) {
            return true;
        }

        if (!self::isPrivate($target)) {
            return true;
        }

        return self::isAcceptedFollower($viewerId, (string) $target->id);
    }
}
