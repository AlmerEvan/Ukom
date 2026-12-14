<?php

namespace App\Repositories\Eloquent;

use App\Models\Title;
use App\Repositories\Contracts\TitleRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Support\Collection;

class EloquentTitleRepository implements TitleRepositoryInterface
{
    private function toArray(Title $title): array
    {
        $arr = $title->toArray();
        $arr['genres']       = $title->genres->pluck('name')->toArray();
        $arr['providers']    = $title->providers->pluck('id')->toArray();
        $arr['cast']         = $title->cast->map(fn ($p) => [
            'person_id'      => $p->id,
            'name'           => $p->name,
            'character_name' => $p->pivot->character_name,
            'order'          => $p->pivot->order,
        ])->toArray();
        $arr['crew']         = $title->crew->map(fn ($p) => [
            'person_id' => $p->id,
            'name' => $p->name,
            'job' => $p->job,
            'order' => $p->pivot->order,
        ])->toArray();
        $arr['director_name'] = $title->director?->name;
        return $arr;
    }

    private function query(array $filters = [])
    {
        $q = Title::with(['genres', 'providers', 'cast', 'crew', 'director']);

        if (!empty($filters['category'])) {
            $q->where('category', strtoupper($filters['category']));
        }
        if (!empty($filters['type'])) {
            $q->where('type', strtolower($filters['type']));
        }
        if (!empty($filters['genre'])) {
            $q->whereHas('genres', fn ($g) => $g->where('name', $filters['genre']));
        }
        if (!empty($filters['search'])) {
            $s = $filters['search'];
            $q->where(fn ($w) => $w->where('title', 'like', "%{$s}%")
                ->orWhere('synopsis', 'like', "%{$s}%"));
        }

        $sort = $filters['sort'] ?? 'newest';
        match ($sort) {
            'oldest'      => $q->orderBy('release_date'),
            'rating_desc' => $q->orderByDesc('rating'),
            'rating_asc'  => $q->orderBy('rating'),
            'title_asc'   => $q->orderBy('title'),
            'title_desc'  => $q->orderByDesc('title'),
            default       => $q->orderByDesc('release_date'),
        };

        return $q;
    }

    public function all(array $filters = []): Collection
    {
        return $this->query($filters)->get()->map(fn ($t) => $this->toArray($t));
    }

    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator
    {
        $paginator = $this->query($filters)->paginate($perPage);
        $paginator->through(fn ($t) => $this->toArray($t));
        return $paginator;
    }

    public function findById(string $id): ?array
    {
        $title = Title::with(['genres', 'providers', 'cast', 'crew', 'director'])->find($id);
        return $title ? $this->toArray($title) : null;
    }

    public function create(array $data): array
    {
        $title = Title::create($this->prepareData($data));
        $this->syncRelations($title, $data);
        $title->load(['genres', 'providers', 'cast', 'crew', 'director']);
        return $this->toArray($title);
    }

    public function update(string $id, array $data): ?array
    {
        $title = Title::find($id);
        if (!$title) return null;
        $title->update($this->prepareData($data));
        $this->syncRelations($title, $data);
        $title->load(['genres', 'providers', 'cast', 'crew', 'director']);
        return $this->toArray($title);
    }

    public function delete(string $id): bool
    {
        return (bool) Title::destroy($id);
    }

    public function getByCategory(string $category, array $filters = []): Collection
    {
        $filters['category'] = $category;
        return $this->all($filters);
    }

    public function getTrending(?string $category = null): Collection
    {
        $q = Title::with(['genres', 'providers', 'cast', 'director'])
            ->where('is_trending', true)
            ->orderByDesc('rating');
        if ($category) {
            $q->where('category', strtoupper($category));
        }
        return $q->get()->map(fn ($t) => $this->toArray($t));
    }

    public function toggleTrending(string $id): bool
    {
        $title = Title::find($id);
        if (!$title) return false;
        $title->is_trending = !$title->is_trending;
        $title->save();
        return $title->is_trending;
    }

    public function countByCategory(string $category): int
    {
        return Title::where('category', strtoupper($category))->count();
    }

    public function countAll(): int
    {
        return Title::count();
    }

    private function prepareData(array $data): array
    {
        // Remove relation keys before mass assignment
        return collect($data)->except(['genres', 'providers', 'cast', 'cast_members'])->toArray();
    }

    private function syncRelations(Title $title, array $data): void
    {
        // Sync genres by name array
        if (isset($data['genres'])) {
            $genreIds = \App\Models\Genre::whereIn('name', $data['genres'])->pluck('id');
            $title->genres()->sync($genreIds);
        }
        // Sync genre_ids (from admin form)
        if (isset($data['genre_ids'])) {
            $title->genres()->sync($data['genre_ids']);
        }
        // Sync providers
        if (isset($data['provider_ids'])) {
            $title->providers()->sync($data['provider_ids']);
        }
        // Sync cast
        if (isset($data['cast_members'])) {
            $title->cast()->detach();
            foreach ($data['cast_members'] as $member) {
                $title->cast()->attach($member['person_id'], [
                        'credit_type' => 'cast',
                    'character_name' => $member['character_name'] ?? null,
                    'order'          => $member['order'] ?? 0,
                ]);
            }
        }
    }
}
