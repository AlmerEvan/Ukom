<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;

class CustomListItem extends Model
{
    protected $fillable = ['list_id', 'title_id', 'position'];

    protected function casts(): array
    {
        return ['position' => 'integer'];
    }

    public function list(): BelongsTo
    {
        return $this->belongsTo(CustomList::class, 'list_id');
    }

    public function title(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'title_id');
    }
}
