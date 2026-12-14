<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\BelongsToMany;

class Person extends Model
{
    public $incrementing = false;
    protected $keyType = 'string';

    protected $fillable = [
        'id',
        'name',
        'role_type',
        'job',
        'department',
        'character_name',
        'short_bio',
        'birth_year',
        'birth_place',
    ];

    protected function casts(): array
    {
        return [
            'role_type' => 'array',
            'birth_year' => 'integer',
        ];
    }

    public function directedTitles(): HasMany
    {
        return $this->hasMany(Title::class, 'director_id');
    }

    public function castIn(): BelongsToMany
    {
        return $this->belongsToMany(Title::class, 'cast_title', 'person_id', 'title_id')
            ->withPivot('credit_type', 'character_name', 'order');
    }
}
