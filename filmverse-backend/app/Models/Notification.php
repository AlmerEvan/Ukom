<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Notification extends Model
{
    protected $fillable = [
        'user_id',
        'type',
        'title',
        'message',
        'actor_id',
        'film_id',
        'ticket_id',
        'review_id',
        'extra_data',
        'action_key',
        'is_read',
        'read_at',
    ];

    protected function casts(): array
    {
        return [
            'extra_data' => 'array',
            'is_read'    => 'boolean',
            'read_at'    => 'datetime',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'user_id');
    }

    public function actor(): BelongsTo
    {
        return $this->belongsTo(User::class, 'actor_id');
    }

    public function film(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'film_id');
    }

    public function ticket(): BelongsTo
    {
        return $this->belongsTo(Ticket::class, 'ticket_id');
    }

    public function review(): BelongsTo
    {
        return $this->belongsTo(Review::class, 'review_id');
    }
}
