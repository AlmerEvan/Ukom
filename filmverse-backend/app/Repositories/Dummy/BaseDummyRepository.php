<?php

namespace App\Repositories\Dummy;

use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Pagination\Paginator;
use Illuminate\Support\Collection;
use Illuminate\Support\Facades\File;

abstract class BaseDummyRepository
{
    abstract protected function getFilePath(): string;

    /**
     * Read data from JSON file into Collection
     */
    protected function read(): Collection
    {
        $path = $this->getFilePath();

        if (!File::exists($path)) {
            File::ensureDirectoryExists(dirname($path));
            File::put($path, json_encode([], JSON_PRETTY_PRINT));
            return collect();
        }

        $content = File::get($path);
        $data = json_decode($content, true);

        return collect(is_array($data) ? $data : []);
    }

    /**
     * Write Collection back to JSON file
     */
    protected function write(Collection $data): bool
    {
        $path = $this->getFilePath();
        File::ensureDirectoryExists(dirname($path));

        return File::put($path, json_encode($data->values()->all(), JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES)) !== false;
    }

    /**
     * Paginate collection manual helper
     */
    protected function paginateCollection(Collection $items, int $perPage = 10, ?int $page = null, array $options = []): LengthAwarePaginator
    {
        $page = $page ?: (Paginator::resolveCurrentPage() ?: 1);
        $total = $items->count();
        $results = $items->forPage($page, $perPage)->values();

        $paginator = new LengthAwarePaginator($results, $total, $perPage, $page, [
            'path' => Paginator::resolveCurrentPath(),
            'pageName' => 'page',
        ]);

        return $paginator->withQueryString();
    }
}
