<?php

namespace App\Repositories\Eloquent;

use App\Models\Activity;
use App\Models\Booking;
use App\Models\Review;
use App\Models\User;
use App\Repositories\Contracts\UserRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

class EloquentUserRepository implements UserRepositoryInterface
{
    private function toArray(User $user): array
    {
        return $user->toArray();
    }

    private function query(array $filters = [])
    {
        // Statistik nyata per user (favorit, review, booking) agar tabel admin tidak menampilkan angka 0.
        $q = User::query()
            ->where('is_admin', false)
            ->where('role', '!=', 'admin')
            ->select('users.*')
            ->selectSub(
                Activity::query()->selectRaw('count(*)')->whereColumn('activities.user_id', 'users.id')->where('type', 'favorite'),
                'favorites_count'
            )
            ->selectSub(
                Review::query()->selectRaw('count(*)')->whereColumn('reviews.user_id', 'users.id'),
                'reviews_count'
            )
            ->selectSub(
                Booking::query()->selectRaw('count(*)')->whereColumn('bookings.user_id', 'users.id'),
                'bookings_count'
            );

        if (!empty($filters['role'])) {
            $q->where('role', $filters['role']);
        }

        if (!empty($filters['status'])) {
            $q->where('status', strtolower($filters['status']));
        }
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->where(fn ($w) => $w->where('name', 'like', "%{$s}%")
                ->orWhere('email', 'like', "%{$s}%")
                ->orWhere('bio', 'like', "%{$s}%"));
        }
        return $q->orderByDesc('registered_at');
    }

    public function all(array $filters = []): Collection
    {
        return $this->query($filters)->get()->map(fn ($u) => $this->toArray($u));
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $paginator = $this->query($filters)->paginate($perPage);
        $paginator->through(fn ($u) => $this->toArray($u));
        return $paginator;
    }

    public function findById(string $id): ?array
    {
        $user = User::find($id);
        return $user ? $this->toArray($user) : null;
    }

    public function create(array $data): array
    {
        return $this->toArray(User::create($data));
    }

    public function update(string $id, array $data): ?array
    {
        $user = User::find($id);
        if (!$user) return null;
        $user->update($data);
        return $this->toArray($user);
    }

    public function delete(string $id): bool
    {
        return (bool) User::destroy($id);
    }

    public function toggleStatus(string $id): bool
    {
        $user = User::find($id);
        if (!$user) return false;
        $user->status = $user->status === 'active' ? 'banned' : 'active';
        $user->save();
        return true;
    }

    public function countAll(): int
    {
        return User::where('is_admin', false)->count();
    }
}
