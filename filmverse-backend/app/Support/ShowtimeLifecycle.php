<?php

namespace App\Support;

use App\Models\Showtime;
use App\Support\TitleAvailability;

/**
 * Siklus hidup jadwal tayang.
 *
 * Jadwal yang jam tayangnya sudah lewat otomatis dinonaktifkan (is_active = false)
 * agar tidak muncul lagi di aplikasi. Data TIDAK dihapus supaya riwayat
 * booking / kursi / e-ticket tetap utuh.
 *
 * Dijalankan "lazy" (saat ada yang membuka daftar jadwal), jadi tidak butuh cron.
 */
class ShowtimeLifecycle
{
    /** Agar hanya sekali dijalankan per request. */
    private static bool $ran = false;

    /**
     * Nonaktifkan jadwal yang sudah lewat. Mengembalikan jumlah jadwal yang berubah.
     */
    public static function deactivateExpired(): int
    {
        if (self::$ran) {
            return 0;
        }

        self::$ran = true;

        $expiredTitleIds = Showtime::where('is_active', true)
            ->where('end_time', '<=', now())
            ->pluck('title_id')
            ->unique()
            ->all();

        $updated = Showtime::where('is_active', true)
            ->where('end_time', '<=', now())
            ->update(['is_active' => false]);

        // Status "In Cinema" ikut dihitung ulang untuk film yang jadwalnya sudah habis.
        if (!empty($expiredTitleIds)) {
            TitleAvailability::recalculateMany($expiredTitleIds);
        }

        return $updated;
    }

    /**
     * Reset penanda (dipakai pada test).
     */
    public static function reset(): void
    {
        self::$ran = false;
    }
}
