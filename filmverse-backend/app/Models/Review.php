<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Review extends Model
{
    protected $fillable = [
        'user_id',
        'content_id',
        'rating',
        'review_text',
        'is_hidden',
        'hidden_at',
        'hidden_reason',
    ];

    protected function casts(): array
    {
        return [
            'rating'    => 'float',
            'is_hidden' => 'boolean',
            'hidden_at' => 'datetime',
        ];
    }

    /**
     * Reviews that are allowed to appear in the mobile app.
     */
    public function scopeVisible(Builder $query): Builder
    {
        return $query->where('is_hidden', false);
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'user_id');
    }

    public function title(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'content_id');
    }

    public function likes(): HasMany
    {
        return $this->hasMany(ReviewLike::class, 'review_id');
    }

    public function reports(): HasMany
    {
        return $this->hasMany(ReviewReport::class, 'review_id');
    }

    public function comments(): HasMany
    {
        return $this->hasMany(ReviewComment::class, 'review_id');
    }
}
