<?php

namespace App\Support;

use App\Models\TrustedDevice;
use App\Models\User;

/**
 * Aturan kapan login email + password masih perlu kode OTP.
 *
 * Tujuannya: password yang benar saja tidak cukup bila login datang dari
 * perangkat yang belum pernah dipakai, atau dari perangkat yang sudah lama
 * tidak dipakai.
 */
class LoginDeviceGuard
{
    /** Perangkat dianggap perlu verifikasi ulang setelah sekian hari. */
    public const TRUST_WINDOW_DAYS = 30;

    /**
     * Apakah login ini memerlukan kode OTP?
     *
     * @param  string|null  $deviceId  ID perangkat dari aplikasi (boleh kosong)
     */
    public static function requiresVerification(User $user, ?string $deviceId): bool
    {
        $deviceId = trim((string) $deviceId);

        // Aplikasi lama tidak mengirim device_id → perilaku lama dipertahankan.
        if ($deviceId === '') {
            return false;
        }

        $device = TrustedDevice::where('user_id', $user->id)
            ->where('device_id', $deviceId)
            ->first();

        // Perangkat baru sama sekali.
        if (!$device) {
            return true;
        }

        // Perangkat dikenal tetapi sudah lama tidak dipakai.
        if (!$device->last_used_at) {
            return true;
        }

        return $device->last_used_at->lt(now()->subDays(self::TRUST_WINDOW_DAYS));
    }

    /** Catat perangkat sebagai dipercaya (atau perbarui waktu pakainya). */
    public static function remember(User $user, ?string $deviceId, ?string $label = null): void
    {
        $deviceId = trim((string) $deviceId);

        if ($deviceId === '') {
            return;
        }

        TrustedDevice::updateOrCreate(
            ['user_id' => $user->id, 'device_id' => $deviceId],
            [
                'label'        => $label !== null && trim($label) !== ''
                    ? mb_substr(trim($label), 0, 100)
                    : null,
                'last_used_at' => now(),
            ]
        );
    }

    /** Alasan verifikasi, untuk pesan ke pengguna. */
    public static function reason(User $user, ?string $deviceId): string
    {
        $deviceId = trim((string) $deviceId);

        $device = $deviceId === '' ? null : TrustedDevice::where('user_id', $user->id)
            ->where('device_id', $deviceId)
            ->first();

        if (!$device) {
            return 'You are signing in from a device we do not recognise yet.';
        }

        return 'It has been a while since you signed in from this device.';
    }
}
