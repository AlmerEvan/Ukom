<?php

namespace App\Support;

use App\Models\FilmSubmission;
use App\Models\Showtime;
use App\Models\Title;
use Illuminate\Support\Collection;

/**
 * Sumber kebenaran status "sedang tayang" (In Cinema).
 *
 * Sebuah film dianggap tayang di bioskop bila:
 *  1. datanya sudah diverifikasi admin (titles.is_verified = true), dan
 *  2. punya minimal satu jadwal aktif yang belum selesai (showtimes.is_active dan end_time > sekarang), dan
 *  3. tidak semua bioskop mencabutnya (masih ada submission approved yang tidak dicabut) — pengecekan
 *     terakhir hanya dipakai jika film pernah diajukan lewat fitur pengajuan bioskop.
 *
 * Flag titles.is_now_playing / cinema_status disimpan sebagai cache yang selalu
 * disinkronkan lewat recalculate(), sehingga section In Cinema di aplikasi
 * otomatis akurat tanpa "promosi" manual.
 */
class TitleAvailability
{
    /**
     * Hitung ulang status tayang untuk satu judul.
     */
    public static function recalculate(string $titleId): bool
    {
        $title = Title::find($titleId);

        if (!$title) {
            return false;
        }

        $hasActiveShowtime = Showtime::where('title_id', $titleId)
            ->where('is_active', true)
            ->where('end_time', '>', now())
            ->exists();

        $hasSubmission = FilmSubmission::where('title_id', $titleId)->exists();

        $hasApprovedSubmission = FilmSubmission::where('title_id', $titleId)
            ->where('status', 'approved')
            ->where(function ($query) {
                $query->where('removal_status', 'none')
                    ->orWhere('removal_status', 'pending');
            })
            ->exists();

        $isLive = $hasActiveShowtime
            && $title->is_verified !== false
            && (!$hasSubmission || $hasApprovedSubmission);

        $wanted = [
            'is_now_playing' => $isLive,
            'cinema_status'  => $isLive ? 'NOW_PLAYING' : ($title->cinema_status === 'COMING_SOON' ? 'COMING_SOON' : null),
        ];

        $changed = (bool) $title->is_now_playing !== $isLive
            || (string) $title->cinema_status !== (string) $wanted['cinema_status'];

        if ($changed) {
            // Jika film tadinya COMING_SOON dan kini tayang, statusnya jadi NOW_PLAYING.
            if ($isLive) {
                $title->update(['is_now_playing' => true, 'cinema_status' => 'NOW_PLAYING']);
            } else {
                $title->update([
                    'is_now_playing' => false,
                    // Film berstatus COMING_SOON tetap COMING_SOON, film yang ditarik jadi tanpa status tayang.
                    'cinema_status'  => $title->cinema_status === 'COMING_SOON' ? 'COMING_SOON' : null,
                ]);
            }
        }

        return $isLive;
    }

    /**
     * Hitung ulang banyak judul sekaligus.
     */
    public static function recalculateMany(Collection|array $titleIds): void
    {
        foreach (collect($titleIds)->unique()->filter() as $titleId) {
            self::recalculate((string) $titleId);
        }
    }

    /**
     * Sapu semua judul: dipakai saat daftar In Cinema dibuka agar status selalu akurat.
     *
     * @return int jumlah judul yang statusnya berubah
     */
    public static function syncAll(): int
    {
        $changed = 0;

        Title::query()
            ->select('id', 'is_now_playing', 'cinema_status')
            ->chunkById(200, function ($titles) use (&$changed) {
                foreach ($titles as $title) {
                    $wasLive = (bool) $title->is_now_playing;
                    $isLive = self::recalculate((string) $title->id);

                    if ($wasLive !== $isLive) {
                        $changed++;
                    }
                }
            });

        return $changed;
    }
}
