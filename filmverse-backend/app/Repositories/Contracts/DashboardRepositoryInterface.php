<?php

namespace App\Repositories\Contracts;

use Illuminate\Support\Collection;

interface DashboardRepositoryInterface
{
    public function getStats(): array;
    public function getMonthlyTrend(): array;
    public function getCategoryDistribution(): array;
    public function getTopGenres(): array;
}
