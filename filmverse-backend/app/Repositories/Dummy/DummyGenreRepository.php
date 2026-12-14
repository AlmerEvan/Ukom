<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\GenreRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Str;

/**
 * DummyGenreRepository
 *
 * Persists Genre records to database/dummy/genres.json.
 * ponytail: will be swapped to EloquentGenreRepository when DB is migrated.
 */
class DummyGenreRepository extends BaseDummyRepository implements GenreRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/genres.json');
    }

    public function all(): Collection
    {
        return $this->read()->sortBy('name', SORT_NATURAL | SORT_FLAG_CASE)->values();
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $items = $this->all();

        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['name'] ?? ''), $query)
                    || str_contains(strtolower($item['description'] ?? ''), $query);
            });
        }

        return $this->paginateCollection($items->values(), $perPage);
    }

    public function findById(int $id): ?array
    {
        return $this->read()->first(fn ($item) => (int) ($item['id'] ?? 0) === (int) $id);
    }

    public function create(array $data): array
    {
        $items = $this->read();
        $maxId = $items->map(fn ($i) => (int) ($i['id'] ?? 0))->max() ?? 0;
        $newId = $maxId + 1;

        $name = trim($data['name'] ?? '');
        $record = [
            'id' => $newId,
            'slug' => $data['slug'] ?? Str::slug($name),
            'name' => $name,
            'description' => $data['description'] ?? '',
        ];

        $items->push($record);
        $this->write($items);

        return $record;
    }

    public function update(int $id, array $data): ?array
    {
        $items = $this->read();
        $index = $items->search(fn ($item) => (int) ($item['id'] ?? 0) === (int) $id);

        if ($index === false) {
            return null;
        }

        $existing = $items->get($index);
        $name = $data['name'] ?? $existing['name'];

        $updated = array_merge($existing, $data, [
            'id' => $id,
            'slug' => $data['slug'] ?? Str::slug($name),
            'name' => $name,
        ]);

        $items->put($index, $updated);
        $this->write($items);

        return $updated;
    }

    public function delete(int $id): bool
    {
        $items = $this->read();
        $initialCount = $items->count();
        $filtered = $items->filter(fn ($item) => (int) ($item['id'] ?? 0) !== (int) $id);

        if ($filtered->count() === $initialCount) {
            return false;
        }

        return $this->write($filtered);
    }

    public function countAll(): int
    {
        return $this->read()->count();
    }
}
