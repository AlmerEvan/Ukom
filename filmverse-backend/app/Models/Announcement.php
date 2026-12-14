<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Builder;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class Announcement extends Model
{
    protected $fillable = [
        'title',
        'message',
        'audience',
        'film_id',
        'recipients_count',
        'created_by',
        'sent_at',
    ];

    protected function casts(): array
    {
        return [
            'sent_at'           => 'datetime',
            'recipients_count'  => 'integer',
        ];
    }

    public function film(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'film_id');
    }

    /**
     * Roles that receive an announcement for the given audience.
     */
    public static function rolesForAudience(string $audience): array
    {
        return match ($audience) {
            'regular'      => ['user'],
            'cinema_owner' => ['cinema_owner'],
            default        => ['user', 'cinema_owner'],
        };
    }

    public function audienceLabel(): string
    {
        return match ($this->audience) {
            'regular'      => 'App users',
            'cinema_owner' => 'Cinema owners',
            default        => 'All users',
        };
    }

    /**
     * Notification action_key prefix used to group the fan-out rows.
     */
    public function notificationPrefix(): string
    {
        return 'announcement_' . $this->id . '_';
    }

    public function scopeLatestSent(Builder $query): Builder
    {
        return $query->orderByDesc('sent_at')->orderByDesc('id');
    }
}
