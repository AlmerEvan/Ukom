<?php

namespace App\Support;

use App\Models\Booking;
use App\Models\Showtime;
use Illuminate\Support\Carbon;

/**
 * Penyusun kode pesanan (booking code) yang informatif.
 *
 * Format: FV-<GENRE>-<DDMMYY>-<HHMM>-<NN>
 * Contoh: FV-ACT-011226-2000-01
 *   FV      : penanda FilmVerse
 *   ACT     : kode genre film (ACT, COM, DRA, HOR, ...)
 *   011226  : tanggal tayang (1 Desember 2026)
 *   2000    : jam tayang (20:00)
 *   01      : nomor urut pesanan pada hari itu
 *
 * Semua karakter A-Z dan 0-9 sehingga mudah dibaca dan diketik ulang.
 */
class BookingCode
{
    /** Kode 3 huruf untuk setiap nama genre. */
    private const GENRE_CODES = [
        'action'             => 'ACT',
        'action & adventure' => 'ADV',
        'adventure'          => 'ADV',
        'animation'          => 'ANI',
        'comedy'             => 'COM',
        'crime'              => 'CRI',
        'documentary'        => 'DOC',
        'drama'              => 'DRA',
        'family'             => 'FAM',
        'fantasy'            => 'FAN',
        'history'            => 'HIS',
        'horror'             => 'HOR',
        'music'              => 'MUS',
        'mystery'            => 'MYS',
        'romance'            => 'ROM',
        'sci-fi'             => 'SCI',
        'sci-fi & fantasy'   => 'SCI',
        'science fiction'    => 'SCI',
        'thriller'           => 'THR',
        'tv movie'           => 'TVM',
        'war'                => 'WAR',
        'war & politics'     => 'WAR',
        'western'            => 'WES',
    ];

    /** Kode genre dari film pada jadwal tayang. */
    public static function genreCode(?Showtime $showtime): string
    {
        $genre = $showtime?->title?->genres?->first()?->name;

        if (!$genre) {
            return 'GEN';
        }

        $key = mb_strtolower(trim($genre));

        if (isset(self::GENRE_CODES[$key])) {
            return self::GENRE_CODES[$key];
        }

        // Genre lain: ambil 3 huruf pertama dari hurufnya saja
        $letters = preg_replace('/[^A-Z]/', '', mb_strtoupper($genre));

        return is_string($letters) && $letters !== ''
            ? substr($letters, 0, 3)
            : 'GEN';
    }

    /** Kode pesanan lengkap untuk sebuah jadwal + nomor urut. */
    public static function make(?Showtime $showtime, int $sequence): string
    {
        $start = $showtime?->start_time
            ? Carbon::parse($showtime->start_time)
            : now();

        return sprintf(
            'FV-%s-%s-%s-%02d',
            self::genreCode($showtime),
            $start->format('dmy'),
            $start->format('Hi'),
            max(1, $sequence)
        );
    }

    /** Nomor urut pesanan pada hari ini (1, 2, 3, ...). */
    public static function nextSequence(): int
    {
        return Booking::whereDate('created_at', now()->toDateString())->count() + 1;
    }

    /** Kode unik yang siap dipakai untuk pesanan baru. */
    public static function forNewBooking(?Showtime $showtime): string
    {
        $sequence = self::nextSequence();
        $code = self::make($showtime, $sequence);

        // Jaga keunikan bila ada pesanan dengan genre + jadwal yang sama
        while (Booking::where('booking_code', $code)->exists()) {
            $sequence++;
            $code = self::make($showtime, $sequence);
        }

        return $code;
    }
}
