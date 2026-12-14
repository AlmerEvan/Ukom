<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Database\Eloquent\Relations\HasMany;

class CustomList extends Model
{
    protected $fillable = ['user_id', 'name', 'description', 'is_public'];

    protected function casts(): array
    {
        return ['is_public' => 'boolean'];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class, 'user_id');
    }

    public function items(): HasMany
    {
        return $this->hasMany(CustomListItem::class, 'list_id')->orderBy('position')->orderBy('id');
    }

    public function likes(): HasMany
    {
        return $this->hasMany(CustomListLike::class, 'list_id');
    }

    public function comments(): HasMany
    {
        return $this->hasMany(CustomListComment::class, 'list_id');
    }

    public function reports(): HasMany
    {
        return $this->hasMany(CustomListReport::class, 'list_id');
    }
}
