<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;

class Genre extends Model
{
    protected $fillable = ['slug', 'name', 'description'];

    public function titles(): BelongsToMany
    {
        return $this->belongsToMany(Title::class, 'genre_title', 'genre_id', 'title_id');
    }
}
