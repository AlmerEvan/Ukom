<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Support\Facades\DB;

class CinemaApplication extends Model
{
    use HasFactory;

    protected $fillable = [
        'user_id',
        'cinema_name',
        'address',
        'city',
        'phone',
        'photo_url',
        'status',
        'rejection_reason',
        'reviewed_by',
        'reviewed_at',
    ];

    protected function casts(): array
    {
        return [
            'reviewed_at' => 'datetime',
        ];
    }

    public function user(): BelongsTo
    {
        return $this->belongsTo(User::class);
    }

    public function reviewer(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reviewed_by');
    }

    public function scopePending($query)
    {
        return $query->where('status', 'pending');
    }

    public function scopeApproved($query)
    {
        return $query->where('status', 'approved');
    }

    public function approve(User $admin): void
    {
        DB::transaction(function () use ($admin) {
            $this->update([
                'status'      => 'approved',
                'reviewed_by' => $admin->id,
                'reviewed_at' => now(),
            ]);

            $cinema = Cinema::create([
                'name'      => $this->cinema_name,
                'address'   => $this->address,
                'city'      => $this->city,
                'phone'     => $this->phone,
                'photo_url' => $this->photo_url,
                'owner_id'  => $this->user_id,
            ]);

            $this->user->update([
                'is_active' => true,
                'cinema_id' => $cinema->id,
            ]);
        });
    }

    public function reject(User $admin, string $reason): void
    {
        $this->update([
            'status'           => 'rejected',
            'rejection_reason' => $reason,
            'reviewed_by'      => $admin->id,
            'reviewed_at'      => now(),
        ]);
    }
}
