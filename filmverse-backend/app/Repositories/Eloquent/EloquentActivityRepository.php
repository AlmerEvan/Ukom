<?php

namespace App\Repositories\Eloquent;

use App\Models\Activity;
use App\Repositories\Contracts\ActivityRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

class EloquentActivityRepository implements ActivityRepositoryInterface
{
    private function toArray(Activity $activity): array
    {
        $arr = $activity->toArray();
        $arr['user_name']  = $activity->user?->name;
        $arr['title_name'] = $activity->title?->title;
        return $arr;
    }

    private function query(array $filters = [])
    {
        $q = Activity::with(['user', 'title']);
        if (!empty($filters['type'])) {
            $q->where('type', strtolower($filters['type']));
        }
        if (!empty($filters['user_id'])) {
            $q->where('user_id', $filters['user_id']);
        }
        if (!empty($filters['title_id'])) {
            $q->where('title_id', (string) $filters['title_id']);
        }
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->whereHas('user', fn ($u) => $u->where('name', 'like', "%{$s}%"))
              ->orWhereHas('title', fn ($t) => $t->where('title', 'like', "%{$s}%"));
        }
        return $q->orderByDesc('created_at');
    }

    public function all(array $filters = []): Collection
    {
        return $this->query($filters)->get()->map(fn ($a) => $this->toArray($a));
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $paginator = $this->query($filters)->paginate($perPage);
        $paginator->through(fn ($a) => $this->toArray($a));
        return $paginator;
    }

    public function getFavorites(): Collection
    {
        return $this->all(['type' => 'favorite']);
    }

    public function getWatchlists(): Collection
    {
        return $this->all(['type' => 'watchlist']);
    }

    public function getByUserId(string $userId): Collection
    {
        return $this->all(['user_id' => $userId]);
    }

    public function getByTitleId(string $titleId): Collection
    {
        return $this->all(['title_id' => $titleId]);
    }

    public function countFavorites(): int
    {
        return Activity::where('type', 'favorite')->count();
    }

    public function countWatchlists(): int
    {
        return Activity::where('type', 'watchlist')->count();
    }
}
