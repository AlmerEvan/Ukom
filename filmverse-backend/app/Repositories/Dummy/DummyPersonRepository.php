<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\PersonRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Str;

/**
 * DummyPersonRepository
 *
 * Persists Cast & Crew records to database/dummy/people.json.
 * ponytail: will be swapped to EloquentPersonRepository when DB is migrated.
 */
class DummyPersonRepository extends BaseDummyRepository implements PersonRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/people.json');
    }

    public function all(array $filters = []): Collection
    {
        $items = $this->read();

        if (!empty($filters['role'])) {
            $role = strtolower($filters['role']);
            $items = $items->filter(fn ($item) => strtolower($item['role_type'] ?? '') === $role);
        }

        if (!empty($filters['department'])) {
            $dept = strtolower($filters['department']);
            $items = $items->filter(fn ($item) => strtolower($item['department'] ?? '') === $dept);
        }

        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['name'] ?? ''), $query)
                    || str_contains(strtolower($item['character_name'] ?? ''), $query)
                    || str_contains(strtolower($item['job'] ?? ''), $query);
            });
        }

        return $items->sortBy('name', SORT_NATURAL | SORT_FLAG_CASE)->values();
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
        $name = trim($data['name'] ?? '');
        $newId = !empty($data['id']) ? $data['id'] : Str::slug($name) . '_' . (count($items) + 1);

        $record = [
            'id' => $newId,
            'name' => $name,
            'role_type' => strtolower($data['role_type'] ?? 'actor'),
            'job' => $data['job'] ?? ucfirst($data['role_type'] ?? 'Actor'),
            'department' => $data['department'] ?? ($data['role_type'] === 'director' ? 'Directing' : 'Acting'),
            'character_name' => $data['character_name'] ?? null,
            'short_bio' => $data['short_bio'] ?? '',
            'birth_year' => !empty($data['birth_year']) ? (int) $data['birth_year'] : null,
            'birth_place' => $data['birth_place'] ?? null,
        ];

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
        $updated = array_merge($existing, $data, ['id' => $id]);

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

    public function getDirectors(): Collection
    {
        return $this->read()->filter(fn ($item) => strtolower($item['role_type'] ?? '') === 'director')->values();
    }

    public function getActors(): Collection
    {
        return $this->read()->filter(fn ($item) => strtolower($item['role_type'] ?? '') === 'actor')->values();
    }

    public function countAll(): int
    {
        return $this->read()->count();
    }
}
