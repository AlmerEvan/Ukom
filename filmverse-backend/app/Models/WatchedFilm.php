<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class WatchedFilm extends Model
{
    protected $table = 'watched_films';

    protected $fillable = [
        'user_id',
        'title_id',
        'is_watched',
        'rating',
    ];

    protected function casts(): array
    {
        return [
            'is_watched' => 'boolean',
            'rating'     => 'float',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function title(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'title_id', 'id');
    }
}
