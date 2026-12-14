<?php

namespace App\Repositories\Eloquent;

use App\Models\Genre;
use App\Repositories\Contracts\GenreRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Str;

class EloquentGenreRepository implements GenreRepositoryInterface
{
    private function toArray(Genre $genre): array
    {
        return $genre->toArray();
    }

    public function all(): Collection
    {
        return Genre::orderBy('name')->get()->map(fn ($g) => $this->toArray($g));
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $q = Genre::query();
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->where(fn ($w) => $w->where('name', 'like', "%{$s}%")
                ->orWhere('description', 'like', "%{$s}%"));
        }
        $paginator = $q->orderBy('name')->paginate($perPage);
        $paginator->through(fn ($g) => $this->toArray($g));
        return $paginator;
    }

    public function findById(int $id): ?array
    {
        $genre = Genre::find($id);
        return $genre ? $this->toArray($genre) : null;
    }

    public function create(array $data): array
    {
        $data['slug'] = $data['slug'] ?? Str::slug($data['name']);
        return $this->toArray(Genre::create($data));
    }

    public function update(int $id, array $data): ?array
    {
        $genre = Genre::find($id);
        if (!$genre) return null;
        if (isset($data['name']) && !isset($data['slug'])) {
            $data['slug'] = Str::slug($data['name']);
        }
        $genre->update($data);
        return $this->toArray($genre);
    }

    public function delete(int $id): bool
    {
        return (bool) Genre::destroy($id);
    }

    public function countAll(): int
    {
        return Genre::count();
    }
}
