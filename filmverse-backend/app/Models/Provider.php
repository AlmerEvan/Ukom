<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Provider extends Model
{
    protected $fillable = [
        'key',
        'name',
        'tmdb_provider_id',
        'type',
        'is_cinema',
        'region',
        'logo_url',
        'search_url_template',
        'display_priority',
    ];

    protected function casts(): array
    {
        return [
            'is_cinema' => 'boolean',
            'display_priority' => 'integer',
            'tmdb_provider_id' => 'integer',
        ];
    }

    public function titles(): BelongsToMany
    {
        return $this->belongsToMany(Title::class, 'provider_title', 'provider_id', 'title_id');
    }

    public function cinemas(): HasMany
    {
        return $this->hasMany(Cinema::class);
    }
}
