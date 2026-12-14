<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Casts\Attribute;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Title extends Model
{
    public $incrementing = false;
    protected $keyType = 'string';

    protected $fillable = [
        'id',
        'title',
        'poster_url',
        'backdrop_url',
        'rating',
        'synopsis',
        'release_date',
        'announced_at',
        'duration',
        'trailer_url',
        'is_favorite',
        'is_watchlist',
        'type',
        'category',
        'is_trending',
        'cinema_status',
        'is_now_playing',
        'is_verified',
        'verified_at',
        'total_seasons',
        'episode_count',
        'status',
        'studio',
        'country',
        'director_id',
    ];

    protected function casts(): array
    {
        return [
            'rating'       => 'float',
            'duration'     => 'integer',
            'is_favorite'  => 'boolean',
            'is_watchlist' => 'boolean',
            'is_trending'  => 'boolean',
            'is_now_playing' => 'boolean',
            'total_seasons'=> 'integer',
            'episode_count'=> 'integer',
            'release_date' => 'date',
            'announced_at' => 'date',
        ];
    }

    public function scopeInCinema($query)
    {
        return $query->where('cinema_status', 'NOW_PLAYING');
    }

    public function scopeComingSoon($query)
    {
        return $query->where('cinema_status', 'COMING_SOON');
    }

    /**
     * URL poster & backdrop dinormalkan ke host yang sedang aktif,
     * supaya gambar tetap tampil di web admin maupun di aplikasi.
     */
    protected function posterUrl(): Attribute
    {
        return Attribute::make(
            get: fn ($value) => \App\Support\MediaUrl::normalize($value),
        );
    }

    protected function backdropUrl(): Attribute
    {
        return Attribute::make(
            get: fn ($value) => \App\Support\MediaUrl::normalize($value),
        );
    }

    public function director(): BelongsTo
    {
        return $this->belongsTo(Person::class, 'director_id');
    }

    public function genres(): BelongsToMany
    {
        return $this->belongsToMany(Genre::class, 'genre_title', 'title_id', 'genre_id');
    }

    public function providers(): BelongsToMany
    {
        return $this->belongsToMany(Provider::class, 'provider_title', 'title_id', 'provider_id');
    }

    public function cast(): BelongsToMany
    {
        return $this->belongsToMany(Person::class, 'cast_title', 'title_id', 'person_id')
            ->wherePivot('credit_type', 'cast')
            ->withPivot('credit_type', 'character_name', 'order')
            ->orderBy('cast_title.order');
    }

    public function crew(): BelongsToMany
    {
        return $this->belongsToMany(Person::class, 'cast_title', 'title_id', 'person_id')
            ->wherePivot('credit_type', 'crew')
            ->withPivot('credit_type', 'character_name', 'order')
            ->orderBy('cast_title.order');
    }

    public function activities(): HasMany
    {
        return $this->hasMany(Activity::class, 'title_id');
    }

    public function reviews(): HasMany
    {
        return $this->hasMany(Review::class, 'content_id')->latest();
    }

    public function showtimes(): HasMany
    {
        return $this->hasMany(Showtime::class, 'title_id');
    }

    public function filmSubmissions(): HasMany
    {
        return $this->hasMany(FilmSubmission::class, 'title_id');
    }

    public function watchedFilms(): HasMany
    {
        return $this->hasMany(WatchedFilm::class, 'title_id');
    }

    public function relatedMovies(): HasMany
    {
        return $this->hasMany(RelatedMovie::class, 'movie_id');
    }

    public function similarMovies(): HasMany
    {
        return $this->hasMany(SimilarMovie::class, 'movie_id')->orderByDesc('score');
    }
}
