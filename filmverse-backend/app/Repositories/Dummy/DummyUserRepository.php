<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\UserRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Str;

/**
 * DummyUserRepository
 *
 * Persists mobile app user accounts to database/dummy/users.json.
 * ponytail: will be swapped to EloquentUserRepository when DB is migrated.
 */
class DummyUserRepository extends BaseDummyRepository implements UserRepositoryInterface
{
    protected function getFilePath(): string
    {
        return database_path('dummy/users.json');
    }

    public function all(array $filters = []): Collection
    {
        $items = $this->read();

        if (!empty($filters['status'])) {
            $status = strtolower($filters['status']);
            $items = $items->filter(fn ($item) => strtolower($item['status'] ?? '') === $status);
        }

        if (!empty($filters['search'])) {
            $query = strtolower(trim($filters['search']));
            $items = $items->filter(function ($item) use ($query) {
                return str_contains(strtolower($item['name'] ?? ''), $query)
                    || str_contains(strtolower($item['email'] ?? ''), $query)
                    || str_contains(strtolower($item['bio'] ?? ''), $query);
            });
        }

        return $items->sortByDesc('registered_at')->values();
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
        $newId = !empty($data['id']) ? $data['id'] : 'user_' . Str::random(8);

        $record = [
            'id' => $newId,
            'name' => trim($data['name'] ?? 'New User'),
            'email' => strtolower(trim($data['email'] ?? '')),
            'avatar_url' => $data['avatar_url'] ?? 'https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80',
            'status' => $data['status'] ?? 'active',
            'bio' => $data['bio'] ?? '',
            'registered_at' => now()->toDateTimeString(),
            'last_login_at' => null,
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

    public function toggleStatus(string $id): bool
    {
        $user = $this->findById($id);
        if (!$user) return false;

        $newStatus = ($user['status'] ?? 'active') === 'active' ? 'banned' : 'active';
        $this->update($id, ['status' => $newStatus]);

        return true;
    }

    public function countAll(): int
    {
        return $this->read()->count();
    }
}
