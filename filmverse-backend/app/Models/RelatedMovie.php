<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class RelatedMovie extends Model
{
    protected $table = 'related_movies';

    protected $fillable = [
        'movie_id',
        'related_movie_id',
        'relation_type',
    ];

    public function movie(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'movie_id', 'id');
    }

    public function relatedMovie(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'related_movie_id', 'id');
    }
}
