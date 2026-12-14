<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\ProviderRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Str;

/**
 * DummyProviderRepository
 *
 * Persists Streaming Services and Cinemas to database/dummy/providers.json.
 * ponytail: will be swapped to EloquentProviderRepository when DB is migrated.
 */
class DummyProviderRepository extends BaseDummyRepository implements ProviderRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/providers.json');
    }

    public function all(array $filters = []): Collection
    {
        $items = $this->read();

        if (!empty($filters['type'])) {
            $type = strtolower($filters['type']);
            $items = $items->filter(fn ($item) => strtolower($item['type'] ?? '') === $type);
        }

        if (isset($filters['is_cinema'])) {
            $isCinema = (bool) $filters['is_cinema'];
            $items = $items->filter(fn ($item) => (bool) ($item['is_cinema'] ?? false) === $isCinema);
        }

        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['name'] ?? ''), $query)
                    || str_contains(strtolower($item['region'] ?? ''), $query);
            });
        }

        return $items->sortBy('display_priority')->values();
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $items = $this->all($filters);
        return $this->paginateCollection($items, $perPage);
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
        $isCinema = !empty($data['is_cinema']) || ($data['type'] ?? '') === 'cinema';

        $record = [
            'id' => $newId,
            'key' => $data['key'] ?? Str::slug($name, '_'),
            'name' => $name,
            'tmdb_provider_id' => !empty($data['tmdb_provider_id']) ? (int) $data['tmdb_provider_id'] : 0,
            'type' => $data['type'] ?? ($isCinema ? 'cinema' : 'stream'),
            'is_cinema' => $isCinema,
            'region' => $data['region'] ?? 'Global',
            'logo_url' => $data['logo_url'] ?? '',
            'search_url_template' => $data['search_url_template'] ?? '',
            'display_priority' => !empty($data['display_priority']) ? (int) $data['display_priority'] : ($newId),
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
        $isCinema = isset($data['is_cinema']) ? (bool) $data['is_cinema'] : ($existing['is_cinema'] ?? false);
        if (isset($data['type']) && $data['type'] === 'cinema') {
            $isCinema = true;
        }

        $updated = array_merge($existing, $data, [
            'id' => $id,
            'is_cinema' => $isCinema,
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

    public function getStreamingServices(): Collection
    {
        return $this->read()->filter(fn ($item) => empty($item['is_cinema']))->values();
    }

    public function getCinemas(): Collection
    {
        return $this->read()->filter(fn ($item) => !empty($item['is_cinema']))->values();
    }

    public function countAll(): int
    {
        return $this->read()->count();
    }
}
