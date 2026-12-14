<?php

namespace App\Repositories\Eloquent;

use App\Models\Provider;
use App\Repositories\Contracts\ProviderRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

class EloquentProviderRepository implements ProviderRepositoryInterface
{
    private function toArray(Provider $provider): array
    {
        return $provider->toArray();
    }

    private function query(array $filters = [])
    {
        $q = Provider::query();
        if (!empty($filters['type'])) {
            $q->where('type', $filters['type']);
        }
        if (!empty($filters['is_cinema'])) {
            $q->where('is_cinema', (bool) $filters['is_cinema']);
        }
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->where('name', 'like', "%{$s}%");
        }
        return $q->orderBy('display_priority');
    }

    public function all(array $filters = []): Collection
    {
        return $this->query($filters)->get()->map(fn ($p) => $this->toArray($p));
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $paginator = $this->query($filters)->paginate($perPage);
        $paginator->through(fn ($p) => $this->toArray($p));
        return $paginator;
    }

    public function findById(int $id): ?array
    {
        $provider = Provider::find($id);
        return $provider ? $this->toArray($provider) : null;
    }

    public function create(array $data): array
    {
        return $this->toArray(Provider::create($data));
    }

    public function update(int $id, array $data): ?array
    {
        $provider = Provider::find($id);
        if (!$provider) return null;
        $provider->update($data);
        return $this->toArray($provider);
    }

    public function delete(int $id): bool
    {
        return (bool) Provider::destroy($id);
    }

    public function getStreamingServices(): Collection
    {
        return $this->all(['is_cinema' => false]);
    }

    public function getCinemas(): Collection
    {
        return $this->all(['is_cinema' => true]);
    }

    public function countAll(): int
    {
        return Provider::count();
    }
}
