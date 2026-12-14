<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class UserReport extends Model
{
    protected $fillable = [
        'reporter_id',
        'reported_id',
        'reason',
        'details',
        'status',
        'handled_by',
        'handled_at',
    ];

    protected function casts(): array
    {
        return [
            'handled_at' => 'datetime',
        ];
    }

    public function reporter(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reporter_id');
    }

    public function reported(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reported_id');
    }

    public function scopeOpen(Builder $query): Builder
    {
        return $query->where('status', 'open');
    }

    /**
     * Human readable reason label. The app sends either a short code or the
     * full sentence picked from its report sheet, so keep the raw text when
     * it does not match a known code.
     */
    public function reasonLabel(): string
    {
        $label = match ($this->reason) {
            'spam'          => 'Spam',
            'harassment'    => 'Harassment',
            'hate_speech'   => 'Hate speech',
            'fake_account'  => 'Fake account',
            'inappropriate' => 'Inappropriate content',
            'other'         => 'Other',
            default         => null,
        };

        return $label ?? (string) ($this->reason ?: 'Other');
    }
}
