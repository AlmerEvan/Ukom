<?php

namespace Database\Seeders;

use App\Models\Cinema;
use App\Models\Provider;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use Carbon\Carbon;
use Illuminate\Database\Seeder;

class TicketingSeeder extends Seeder
{
    // =========================================================
    // DATA CABANG BIOSKOP — ubah di sini bila perlu
    // =========================================================
    private array $cinemasData = [
        [
            'provider_key' => 'xxi',
            'name'         => 'Ciplaz Sidoarjo XXI',
            'city'         => 'Sidoarjo',
            'address'      => 'City Plaza Sidoarjo, Lantai 2, Jl. Diponegoro No. 2, Sidokumpul, Sidoarjo',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 2', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio IMAX', 'type' => 'IMAX',    'rows' => 6, 'cols' => 10],
            ],
        ],
        [
            'provider_key' => 'xxi',
            'name'         => 'Ciputra World XXI',
            'city'         => 'Surabaya',
            'address'      => 'Ciputra World, Lantai 4, Jl. Mayjen Sungkono No. 89, Dukuhpakis, Surabaya',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1',  'type' => 'REGULAR',  'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 2',  'type' => 'REGULAR',  'rows' => 6, 'cols' => 10],
                ['name' => 'Studio PREMIERE', 'type' => 'PREMIERE', 'rows' => 6, 'cols' => 10],
            ],
        ],
        [
            'provider_key' => 'cinepolis',
            'name'         => 'Cinépolis Lippo Plaza Sidoarjo',
            'city'         => 'Sidoarjo',
            'address'      => 'Lippo Plaza Sidoarjo, Lantai 1, Jl. Jati Raya No. 1, Sidoarjo',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 2', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
            ],
        ],
        [
            'provider_key' => 'cinepolis',
            'name'         => 'Cinépolis City of Tomorrow',
            'city'         => 'Surabaya',
            'address'      => 'City of Tomorrow (CITO), Jl. Ahmad Yani No. 288, Gayungan, Surabaya',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1',  'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 4DX', 'type' => '4DX',    'rows' => 6, 'cols' => 10],
            ],
        ],
        [
            'provider_key' => 'cgv',
            'name'         => 'CGV Marvell City',
            'city'         => 'Surabaya',
            'address'      => 'Marvell City Mall, Lantai 2, Jl. Ngagel No. 123, Wonokromo, Surabaya',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 2', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio IMAX', 'type' => 'IMAX',  'rows' => 6, 'cols' => 10],
            ],
        ],
        [
            'provider_key' => 'cgv',
            'name'         => 'CGV BG Junction',
            'city'         => 'Surabaya',
            'address'      => 'BG Junction Mall, Jl. Bubutan No. 1-7, Bubutan, Surabaya',
            'latitude'     => null,
            'longitude'    => null,
            'studios'      => [
                ['name' => 'Studio 1', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
                ['name' => 'Studio 2', 'type' => 'REGULAR', 'rows' => 6, 'cols' => 10],
            ],
        ],
    ];

    // Harga tiket per tipe studio (Rupiah)
    private array $prices = [
        'REGULAR'  => 50000,
        'IMAX'     => 80000,
        '4DX'      => 90000,
        'PREMIERE' => 100000,
    ];

    // Jam tayang per hari
    private array $showHours = [
        ['hour' => 10, 'minute' => 0],
        ['hour' => 13, 'minute' => 0],
        ['hour' => 16, 'minute' => 0],
        ['hour' => 19, 'minute' => 0],
        ['hour' => 21, 'minute' => 30],
    ];

    public function run(): void
    {
        // Ambil provider dari DB, jangan buat baru
        $providerMap = Provider::where('is_cinema', true)
            ->get()
            ->keyBy('key');

        // Ambil semua film NOW_PLAYING
        $nowPlayingTitles = Title::where('cinema_status', 'NOW_PLAYING')->get();

        if ($nowPlayingTitles->isEmpty()) {
            $this->command->warn('Tidak ada film NOW_PLAYING. Jalankan CinemaAndComingSoonSeeder terlebih dahulu.');
            return;
        }

        foreach ($this->cinemasData as $cinemaData) {
            $providerKey = $cinemaData['provider_key'];

            if (!isset($providerMap[$providerKey])) {
                $this->command->warn("Provider '{$providerKey}' tidak ditemukan di tabel providers. Cabang '{$cinemaData['name']}' dilewati.");
                continue;
            }

            $provider = $providerMap[$providerKey];

            // Buat / ambil cinema (idempoten berdasarkan name)
            $cinema = Cinema::firstOrCreate(
                ['name' => $cinemaData['name']],
                [
                    'provider_id' => $provider->id,
                    'city'        => $cinemaData['city'],
                    'address'     => $cinemaData['address'],
                    'latitude'    => $cinemaData['latitude'],
                    'longitude'   => $cinemaData['longitude'],
                ]
            );

            foreach ($cinemaData['studios'] as $studioIndex => $studioData) {
                // Buat / ambil studio
                $studio = Studio::firstOrCreate(
                    ['cinema_id' => $cinema->id, 'name' => $studioData['name']],
                    [
                        'type'       => $studioData['type'],
                        'total_rows' => $studioData['rows'],
                        'total_cols' => $studioData['cols'],
                    ]
                );

                // Generate/re-generate kursi (60 per studio: A–F × 10)
                $this->generateSeats($studio);

                // Generate jadwal 7 hari ke depan untuk semua film NOW_PLAYING (dengan rotasi film)
                $this->generateShowtimes($studio, $nowPlayingTitles, $studioIndex);
            }
        }

        $this->command->info('TicketingSeeder selesai.');
    }

    /**
     * Generate kursi untuk studio: 6 baris (A–F), 10 kursi per baris = 60 kursi.
     * Hapus kursi lama terlebih dahulu agar idempoten.
     */
    private function generateSeats(Studio $studio): void
    {
        // Hapus kursi lama (aman karena booking_seats di-cascade atau tidak ada booking lama)
        Seat::where('studio_id', $studio->id)->delete();

        $seats = [];
        $now   = now();

        for ($r = 0; $r < 6; $r++) {
            $rowLabel = chr(65 + $r); // A, B, C, D, E, F
            for ($c = 1; $c <= 10; $c++) {
                $seats[] = [
                    'studio_id'   => $studio->id,
                    'row_label'   => $rowLabel,
                    'seat_number' => $c,
                    'seat_type'   => 'REGULAR',
                    'created_at'  => $now,
                    'updated_at'  => $now,
                ];
            }
        }

        Seat::insert($seats);
    }

    /**
     * Generate jadwal 7 hari ke depan untuk film NOW_PLAYING di studio ini.
     * Film dirotasi per studio, hari, dan slot jam agar semua film terdistribusi rata.
     * Idempoten: cek duplikat by (studio_id, start_time).
     */
    private function generateShowtimes(Studio $studio, $titles, int $studioIndex = 0): void
    {
        $price = $this->prices[$studio->type] ?? 50000;
        $totalTitles = $titles->count();
        if ($totalTitles === 0) {
            return;
        }

        $existingStartTimes = Showtime::where('studio_id', $studio->id)
            ->pluck('start_time')
            ->map(fn ($dt) => Carbon::parse($dt)->format('Y-m-d H:i:s'))
            ->flip()
            ->toArray();

        $showtimes = [];
        $now = now();

        for ($day = 0; $day < 7; $day++) {
            $date = Carbon::today()->addDays($day);

            foreach ($this->showHours as $slotIndex => $timeSlot) {
                $startTime = $date->copy()
                    ->setHour($timeSlot['hour'])
                    ->setMinute($timeSlot['minute'])
                    ->setSecond(0);

                $startKey = $startTime->format('Y-m-d H:i:s');

                // Lewati jika sudah ada jadwal di slot ini
                if (isset($existingStartTimes[$startKey])) {
                    continue;
                }

                // Rotasi film berdasarkan hari, studio, dan slot jam tayang
                $titleIndex = ($day + ($studioIndex * 2) + $slotIndex) % $totalTitles;
                $title = $titles[$titleIndex];

                // Durasi default 120 menit jika tidak ada
                $durationMinutes = ($title->duration > 0) ? $title->duration : 120;
                $endTime = $startTime->copy()->addMinutes($durationMinutes);

                $showtimes[] = [
                    'title_id'   => $title->id,
                    'studio_id'  => $studio->id,
                    'start_time' => $startKey,
                    'end_time'   => $endTime->format('Y-m-d H:i:s'),
                    'price'      => $price,
                    'is_active'  => 1,
                    'created_at' => $now,
                    'updated_at' => $now,
                ];

                $existingStartTimes[$startKey] = true;
            }
        }

        foreach (array_chunk($showtimes, 200) as $chunk) {
            Showtime::insert($chunk);
        }
    }
}
