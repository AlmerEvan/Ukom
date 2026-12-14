<?php

use Illuminate\Foundation\Inspiring;
use Illuminate\Support\Facades\Artisan;
use Illuminate\Support\Facades\Schedule;

Artisan::command('inspire', function () {
    $this->comment(Inspiring::quote());
})->purpose('Display an inspiring quote');

Artisan::command('film:replace-practical-magic {--force : Hapus paksa meskipun ada booking PAID}', function () {
    $force = (bool) $this->option('force');
    if ($force) {
        $this->warn('Mode --force aktif: Booking PAID untuk Practical Magic 2 akan dihapus.');
    }

    $this->info('1/2. Menjalankan CinemaAndComingSoonSeeder (hapus Practical Magic 2 & pasang Godzilla Minus Zero)...');
    $seeder = new \Database\Seeders\CinemaAndComingSoonSeeder();
    $seeder->force = $force;
    $seeder->setCommand($this);
    $seeder->run();

    $this->info('2/2. Menjalankan TicketingSeeder (generate jadwal tayang 7 hari ke depan)...');
    $ticketingSeeder = new \Database\Seeders\TicketingSeeder();
    $ticketingSeeder->setCommand($this);
    $ticketingSeeder->run();

    $this->info('Selesai! Practical Magic 2 berhasil diganti dengan Godzilla Minus Zero.');
})->purpose('Hapus Practical Magic 2 dan pasang Godzilla Minus Zero beserta showtimes');

// Expire PENDING bookings yang melewati batas waktu bayar (15 menit).
// Jalankan: php artisan schedule:run (tiap menit via cron/Windows Task Scheduler)
Schedule::call(function () {
    \App\Models\Booking::where('status', 'PENDING')
        ->where('expires_at', '<', now())
        ->each(function ($booking) {
            \App\Models\BookingSeat::where('booking_id', $booking->id)->delete();
            $booking->update(['status' => 'EXPIRED']);
        });
})->everyMinute()->name('expire-bookings')->withoutOverlapping();

Schedule::command('clean:expired-showtimes')
    ->dailyAt('00:00')
    ->withoutOverlapping()
    ->appendOutputTo(storage_path('logs/clean-showtimes.log'));
