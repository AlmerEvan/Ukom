<?php

namespace App\Console\Commands;

use App\Models\BookingSeat;
use App\Models\Showtime;
use Carbon\Carbon;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class CleanExpiredShowtimes extends Command
{
    protected $signature = 'clean:expired-showtimes';

    protected $description = 'Delete showtime records that have ended more than 1 day ago';

    public function handle(): int
    {
        $cutoff = Carbon::now()->subDay();

        $count = DB::transaction(function () use ($cutoff): int {
            $showtimeIds = Showtime::query()
                ->where('end_time', '<=', $cutoff)
                ->whereDoesntHave('tickets', function ($query): void {
                    $query->where('tickets.status', 'active');
                })
                ->pluck('id');

            if ($showtimeIds->isEmpty()) {
                return 0;
            }

            BookingSeat::whereIn('showtime_id', $showtimeIds)->delete();
            Showtime::whereKey($showtimeIds)->delete();

            return $showtimeIds->count();
        });

        $message = "Deleted {$count} expired showtimes.";
        $this->info($message);
        Log::info($message);

        return self::SUCCESS;
    }
}
