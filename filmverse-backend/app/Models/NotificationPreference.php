<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class NotificationPreference extends Model
{
    protected $fillable = ['user_id', 'category', 'enabled'];

    protected function casts(): array
    {
        return ['enabled' => 'boolean'];
    }

    /** Kategori yang bisa diatur dari app. */
    public const CATEGORIES = ['follow', 'review', 'reminder', 'promo'];
}
