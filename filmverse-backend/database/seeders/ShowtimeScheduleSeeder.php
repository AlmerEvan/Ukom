<?php

namespace Database\Seeders;

use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Showtime;
use App\Models\Title;
use App\Support\TitleAvailability;
use Carbon\Carbon;
use Illuminate\Database\Seeder;

/**
 * Jadwal tayang demo: 7 hari ke depan (hari ini s/d hari ke-6) untuk semua
 * bioskop yang sudah punya pemilik.
 *
 * Tanggal dibuat relatif terhadap hari seeder dijalankan supaya setelah clone
 * repository aplikasi langsung menampilkan film yang sedang tayang.
 *
 * Untuk setiap studio dibuat 4 jam tayang per hari (11:00, 14:00, 17:00, 20:00)
 * dengan film yang sudah disetujui untuk bioskop tersebut.
 * Aman dijalankan berulang: memakai pengecekan (studio_id, start_time).
 */
class ShowtimeScheduleSeeder extends Seeder
{
    private const TOTAL_DAYS  = 7;
    private const SLOTS       = ['11:00', '14:00', '17:00', '20:00'];
    private const BASE_PRICE  = 45000;
    private const PREMIUM     = ['IMAX', 'PREMIERE', '4DX'];

    public function run(): void
    {
        $created = 0;
        $skipped = 0;

        // Mulai dari hari ini supaya daftar "Now Playing" tidak kosong.
        $firstDay = Carbon::today();

        $cinemas = Cinema::whereNotNull('owner_id')
            ->with('studios')
            ->orderBy('id')
            ->get();

        foreach ($cinemas as $cinema) {
            // Film yang sudah disetujui untuk bioskop ini (fallback: semua film Now Playing)
            $titles = FilmSubmission::where('cinema_id', $cinema->id)
                ->where('status', 'approved')
                ->with('title')
                ->get()
                ->pluck('title')
                ->filter()
                ->values();

            if ($titles->isEmpty()) {
                $titles = Title::where('cinema_status', 'NOW_PLAYING')->get();
            }

            if ($titles->isEmpty()) {
                continue;
            }

            foreach ($cinema->studios as $studioIndex => $studio) {
                $price = in_array(strtoupper((string) $studio->type), self::PREMIUM, true)
                    ? 60000
                    : self::BASE_PRICE;

                for ($day = 0; $day < self::TOTAL_DAYS; $day++) {
                    $date = $firstDay->copy()->addDays($day);

                    foreach (self::SLOTS as $slotIndex => $slot) {
                        // Rotasi film supaya tiap studio & jam tidak selalu film yang sama
                        $title = $titles[($day + $slotIndex + $studioIndex) % $titles->count()];

                        [$hour, $minute] = array_map('intval', explode(':', $slot));
                        $start = $date->copy()->setTime($hour, $minute);
                        $end   = $start->copy()->addMinutes((int) ($title->duration ?? 120) + 15);

                        $exists = Showtime::where('studio_id', $studio->id)
                            ->where('start_time', $start)
                            ->exists();

                        if ($exists) {
                            $skipped++;
                            continue;
                        }

                        Showtime::create([
                            'title_id'   => $title->id,
                            'studio_id'  => $studio->id,
                            'start_time' => $start,
                            'end_time'   => $end,
                            'price'      => $price,
                            'language'   => 'SUBTITLE',
                            'is_active'  => true,
                        ]);

                        $created++;
                    }
                }
            }
        }

        // Film dianggap tayang bila punya jadwal aktif (lihat TitleAvailability).
        TitleAvailability::syncAll();

        $this->command?->info("Showtime demo dibuat: {$created} jadwal, dilewati (sudah ada): {$skipped}");
    }
}
