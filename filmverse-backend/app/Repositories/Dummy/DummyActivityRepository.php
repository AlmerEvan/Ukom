<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\ActivityRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

/**
 * DummyActivityRepository
 *
 * Persists mobile app user activities (Favorites & Watchlists) to database/dummy/activities.json.
 * ponytail: will be swapped to EloquentActivityRepository when DB is migrated.
 */
class DummyActivityRepository extends BaseDummyRepository implements ActivityRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/activities.json');
    }

    public function all(array $filters = []): Collection
    {
        $items = $this->read();

        if (!empty($filters['type'])) {
            $type = strtolower($filters['type']);
            $items = $items->filter(fn ($item) => strtolower($item['type'] ?? '') === $type);
        }

        if (!empty($filters['user_id'])) {
            $userId = (string) $filters['user_id'];
            $items = $items->filter(fn ($item) => (string) ($item['user_id'] ?? '') === $userId);
        }

        if (!empty($filters['title_id'])) {
            $titleId = (string) $filters['title_id'];
            $items = $items->filter(fn ($item) => (string) ($item['title_id'] ?? '') === $titleId);
        }

        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['user_name'] ?? ''), $query)
                    || str_contains(strtolower($item['title_name'] ?? ''), $query);
            });
        }

        return $items->sortByDesc('created_at')->values();
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $items = $this->all($filters);
        return $this->paginateCollection($items, $perPage);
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
        return $this->read()->filter(fn ($i) => ($i['type'] ?? '') === 'favorite')->count();
    }

    public function countWatchlists(): int
    {
        return $this->read()->filter(fn ($i) => ($i['type'] ?? '') === 'watchlist')->count();
    }
}
