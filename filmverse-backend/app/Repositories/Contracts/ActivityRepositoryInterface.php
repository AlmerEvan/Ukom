<?php

namespace App\Repositories\Contracts;

use Illuminate\Support\Collection;
use Illuminate\Pagination\LengthAwarePaginator;

interface ActivityRepositoryInterface
{
    public function all(array $filters = []): Collection;
    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator;
    public function getFavorites(): Collection;
    public function getWatchlists(): Collection;
    public function getByUserId(string $userId): Collection;
    public function getByTitleId(string $titleId): Collection;
    public function countFavorites(): int;
    public function countWatchlists(): int;
}
