<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\TitleRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

/**
 * DummyTitleRepository
 *
 * Persists Title / Movie / Series / Animation records to database/dummy/titles.json.
 * ponytail: will be swapped to EloquentTitleRepository in AppServiceProvider when DB is migrated.
 */
class DummyTitleRepository extends BaseDummyRepository implements TitleRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/titles.json');
    }

    public function all(array $filters = []): Collection
    {
        $items = $this->read();

        // Filter by category
        if (!empty($filters['category'])) {
            $cat = strtoupper($filters['category']);
            $items = $items->filter(fn ($item) => strtoupper($item['category'] ?? '') === $cat);
        }

        // Filter by type
        if (!empty($filters['type'])) {
            $type = strtolower($filters['type']);
            $items = $items->filter(fn ($item) => strtolower($item['type'] ?? '') === $type);
        }

        // Filter by genre
        if (!empty($filters['genre'])) {
            $genre = $filters['genre'];
            $items = $items->filter(function ($item) use ($genre) {
                $genres = $item['genres'] ?? [];
                return in_array($genre, $genres);
            });
        }

        // Search query
        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['title'] ?? ''), $query)
                    || str_contains(strtolower($item['synopsis'] ?? ''), $query)
                    || str_contains(strtolower($item['director_name'] ?? ''), $query);
            });
        }

        // Sorting
        $sort = $filters['sort'] ?? 'newest';
        $items = match ($sort) {
            'oldest' => $items->sortBy('release_date'),
            'rating_desc' => $items->sortByDesc('rating'),
            'rating_asc' => $items->sortBy('rating'),
            'title_asc' => $items->sortBy('title', SORT_NATURAL | SORT_FLAG_CASE),
            'title_desc' => $items->sortByDesc('title', SORT_NATURAL | SORT_FLAG_CASE),
            default => $items->sortByDesc('release_date'),
        };

        return $items->values();
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $items = $this->all($filters);
        return $this->paginateCollection($items, $perPage);
    }

    public function findById(string $id): ?array
    {
        return $this->read()->first(fn ($item) => (string) ($item['id'] ?? '') === (string) $id);
    }

    public function create(array $data): array
    {
        $items = $this->read();

        $maxId = $items->map(fn ($i) => (int) ($i['id'] ?? 0))->max() ?? 0;
        $newId = (string) ($maxId + 1);

        $record = array_merge([
            'id' => $newId,
            'title' => '',
            'poster_url' => null,
            'backdrop_url' => null,
            'rating' => 0.0,
            'synopsis' => '',
            'release_date' => date('Y-m-d'),
            'genres' => [],
            'duration' => 0,
            'trailer_url' => null,
            'is_favorite' => false,
            'is_watchlist' => false,
            'type' => 'film',
            'category' => 'FILM',
            'is_trending' => false,
            'director_id' => null,
            'director_name' => null,
            'cast' => [],
            'providers' => [],
            'status' => 'Ongoing',
            'created_at' => now()->toDateTimeString(),
        ], $data, ['id' => $newId]);

        $items->push($record);
        $this->write($items);

        return $record;
    }

    public function update(string $id, array $data): ?array
    {
        $items = $this->read();
        $index = $items->search(fn ($item) => (string) ($item['id'] ?? '') === (string) $id);

        if ($index === false) {
            return null;
        }

        $existing = $items->get($index);
        $updated = array_merge($existing, $data, [
            'id' => (string) $id,
            'updated_at' => now()->toDateTimeString(),
        ]);

        $items->put($index, $updated);
        $this->write($items);

        return $updated;
    }

    public function delete(string $id): bool
    {
        $items = $this->read();
        $initialCount = $items->count();
        $filtered = $items->filter(fn ($item) => (string) ($item['id'] ?? '') !== (string) $id);

        if ($filtered->count() === $initialCount) {
            return false;
        }

        return $this->write($filtered);
    }

    public function getByCategory(string $category, array $filters = []): Collection
    {
        $filters['category'] = $category;
        return $this->all($filters);
    }

    public function getTrending(?string $category = null): Collection
    {
        $items = $this->read()->filter(fn ($item) => !empty($item['is_trending']));

        if ($category) {
            $cat = strtoupper($category);
            $items = $items->filter(fn ($item) => strtoupper($item['category'] ?? '') === $cat);
        }

        return $items->sortByDesc('rating')->values();
    }

    public function toggleTrending(string $id): bool
    {
        $item = $this->findById($id);
        if (!$item) return false;

        $newState = empty($item['is_trending']);
        $this->update($id, ['is_trending' => $newState]);

        return $newState;
    }

    public function countByCategory(string $category): int
    {
        $cat = strtoupper($category);
        return $this->read()->filter(fn ($item) => strtoupper($item['category'] ?? '') === $cat)->count();
    }

    public function countAll(): int
    {
        return $this->read()->count();
    }
}
