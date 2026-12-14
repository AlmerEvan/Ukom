<?php

namespace App\Models;

use Carbon\Carbon;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Builder;
use Illuminate\Support\Facades\DB;

class Ticket extends Model
{
    protected $fillable = [
        'booking_id', 'ticket_code', 'qr_payload', 'status', 'issued_at',
    ];

    protected function casts(): array
    {
        return [
            'issued_at' => 'datetime',
        ];
    }

    public function booking(): BelongsTo
    {
        return $this->belongsTo(Booking::class);
    }

    public function scopeActive(Builder $query): Builder
    {
        return $query
            ->where('status', 'active')
            ->whereHas('booking.showtime', function (Builder $showtimeQuery) {
                $showtimeQuery->where('start_time', '>', Carbon::now());
            });
    }

    public function scopeExpired(Builder $query): Builder
    {
        return $query->where(function (Builder $ticketQuery) {
            $ticketQuery
                ->whereIn('status', ['expired', 'cancelled'])
                ->orWhereHas('booking.showtime', function (Builder $showtimeQuery) {
                    $showtimeQuery->where('start_time', '<=', Carbon::now());
                });
        });
    }

    public function isExpired(): bool
    {
        return $this->booking?->showtime?->start_time?->lte(Carbon::now()) ?? false;
    }

    public function markAsExpired(): void
    {
        DB::transaction(function (): void {
            $this->update(['status' => 'expired']);
        });
    }
}
