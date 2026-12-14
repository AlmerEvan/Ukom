<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Payment extends Model
{
    protected $fillable = [
        'booking_id', 'midtrans_order_id', 'snap_token', 'redirect_url',
        'payment_type', 'transaction_status', 'gross_amount',
        'raw_notification', 'paid_at',
    ];

    protected function casts(): array
    {
        return [
            'raw_notification' => 'array',
            'paid_at'          => 'datetime',
        ];
    }

    public function booking(): BelongsTo
    {
        return $this->belongsTo(Booking::class);
    }
}
