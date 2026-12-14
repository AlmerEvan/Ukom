<?php

namespace App\Models;

use App\Models\Showtime;
use App\Support\TitleAvailability;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Support\Facades\DB;

class FilmSubmission extends Model
{
    protected $fillable = [
        'cinema_id',
        'title_id',
        'status',
        'rejection_reason',
        'removal_requested',
        'removal_status',
        'reviewed_by',
        'reviewed_at',
    ];

    protected $casts = [
        'removal_requested' => 'boolean',
        'reviewed_at'       => 'datetime',
    ];

    // ===================== Relations =====================

    public function cinema(): BelongsTo
    {
        return $this->belongsTo(Cinema::class);
    }

    public function title(): BelongsTo
    {
        return $this->belongsTo(Title::class, 'title_id', 'id');
    }

    public function reviewer(): BelongsTo
    {
        return $this->belongsTo(User::class, 'reviewed_by', 'id');
    }

    // ===================== Scopes =====================

    public function scopePending($query)
    {
        return $query->where('status', 'pending');
    }

    public function scopeApproved($query)
    {
        return $query->where('status', 'approved');
    }

    public function scopeRemovalPending($query)
    {
        return $query->where('removal_status', 'pending');
    }

    // ===================== Business Methods =====================

    public function approve(User $admin): void
    {
        DB::transaction(function () use ($admin) {
            $this->update([
                'status'      => 'approved',
                'reviewed_by' => $admin->id,
                'reviewed_at' => now(),
            ]);

            // Status tayang tidak lagi dipaksa di sini: film dianggap tayang
            // hanya jika punya jadwal aktif (lihat TitleAvailability).
            TitleAvailability::recalculate((string) $this->title_id);
        });
    }

    public function reject(User $admin, string $reason): void
    {
        DB::transaction(function () use ($admin, $reason) {
            $this->update([
                'status'           => 'rejected',
                'rejection_reason' => $reason,
                'reviewed_by'      => $admin->id,
                'reviewed_at'      => now(),
            ]);
        });
    }

    /**
     * Pemilik bioskop mengajukan pencabutan film.
     * Perubahan (menghapus jadwal mendatang + menarik film dari In Cinema) baru
     * dilakukan setelah admin menyetujui, supaya penarikan tayang tetap terkontrol.
     */
    public function requestRemoval(): void
    {
        DB::transaction(function () {
            $this->update([
                'removal_requested' => true,
                'removal_status'    => 'pending',
                'reviewed_at'       => null,
            ]);

            // Beri tahu admin bahwa ada permintaan pencabutan film.
            $admin = User::where('role', 'admin')->first();

            if ($admin) {
                Notification::firstOrCreate(
                    ['action_key' => 'film_removal_request_' . $this->id],
                    [
                        'user_id'    => $admin->id,
                        'type'       => 'film_removal',
                        'title'      => 'Film Removal Request',
                        'message'    => 'A cinema asked to remove "' . ($this->title?->title ?? $this->title_id) . '" from its schedule.',
                        'actor_id'   => $this->cinema?->owner_id,
                        'extra_data' => [
                            'submission_id' => $this->id,
                            'cinema_id'     => $this->cinema_id,
                            'title_id'      => $this->title_id,
                        ],
                    ]
                );
            }
        });
    }

    /**
     * Admin menolak permintaan pencabutan: film tetap tayang.
     */
    public function rejectRemoval(User $admin, ?string $reason = null): void
    {
        DB::transaction(function () use ($admin, $reason) {
            $this->update([
                'removal_requested' => false,
                'removal_status'    => 'rejected',
                'rejection_reason'  => $reason ?: $this->rejection_reason,
                'reviewed_by'       => $admin->id,
                'reviewed_at'       => now(),
            ]);

            TitleAvailability::recalculate((string) $this->title_id);
        });
    }

    /**
     * Admin menyetujui pencabutan: jadwal mendatang di bioskop ini dihapus
     * dan status tayang film dihitung ulang.
     */
    public function approveRemoval(User $admin): void
    {
        DB::transaction(function () use ($admin) {
            $this->update([
                'removal_requested' => false,
                'removal_status'    => 'approved',
                'reviewed_by'       => $admin->id,
                'reviewed_at'       => now(),
            ]);

            // Hapus jadwal mendatang milik bioskop ini untuk film tersebut
            Showtime::whereIn('studio_id', function ($q) {
                $q->select('id')->from('studios')->where('cinema_id', $this->cinema_id);
            })
                ->where('title_id', $this->title_id)
                ->where('start_time', '>', now())
                ->delete();

            TitleAvailability::recalculate((string) $this->title_id);
        });
    }
}
