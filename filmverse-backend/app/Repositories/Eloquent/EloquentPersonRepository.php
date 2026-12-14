<?php

namespace App\Repositories\Eloquent;

use App\Models\Person;
use App\Repositories\Contracts\PersonRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

class EloquentPersonRepository implements PersonRepositoryInterface
{
    private function toArray(Person $person): array
    {
        return $person->toArray();
    }

    private function query(array $filters = [])
    {
        $q = Person::query();
        if (!empty($filters['role_type'])) {
            $q->whereJsonContains('role_type', strtolower($filters['role_type']));
        }
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->where('name', 'like', "%{$s}%");
        }
        return $q->orderBy('name');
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

    public function findById(string $id): ?array
    {
        $person = Person::find($id);
        return $person ? $this->toArray($person) : null;
    }

    public function create(array $data): array
    {
        $data = $this->normalizeRoleType($data);
        return $this->toArray(Person::create($data));
    }

    public function update(string $id, array $data): ?array
    {
        $person = Person::find($id);
        if (!$person) return null;
        $person->update($this->normalizeRoleType($data));
        return $this->toArray($person);
    }

    public function delete(string $id): bool
    {
        return (bool) Person::destroy($id);
    }

    public function getDirectors(): Collection
    {
        return $this->all(['role_type' => 'director']);
    }

    public function getActors(): Collection
    {
        return $this->all(['role_type' => 'actor']);
    }

    public function countAll(): int
    {
        return Person::count();
    }

    private function normalizeRoleType(array $data): array
    {
        if (array_key_exists('role_type', $data) && !is_array($data['role_type'])) {
            $data['role_type'] = [strtolower((string) $data['role_type'])];
        }

        return $data;
    }
}
