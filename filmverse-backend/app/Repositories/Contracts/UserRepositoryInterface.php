<?php

namespace App\Repositories\Contracts;

use Illuminate\Support\Collection;
use Illuminate\Pagination\LengthAwarePaginator;

interface UserRepositoryInterface
{
    public function all(array $filters = []): Collection;
    public function paginate(int $perPage = 10, array $filters = []): LengthAwarePaginator;
    public function findById(string $id): ?array;
    public function create(array $data): array;
    public function update(string $id, array $data): ?array;
    public function delete(string $id): bool;
    public function toggleStatus(string $id): bool;
    public function countAll(): int;
}
