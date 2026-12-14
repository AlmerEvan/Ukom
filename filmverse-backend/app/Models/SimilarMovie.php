<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class SimilarMovie extends Model
{
    protected $table = 'similar_movies';

    protected $fillable = [
        'movie_id',
        'similar_movie_id',
        'score',
    ];

    protected function casts(): array
    {
        return [
            'score' => 'float',
        ];
    }

    public function movie(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'movie_id', 'id');
    }

    public function similarMovie(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'similar_movie_id', 'id');
    }
}
