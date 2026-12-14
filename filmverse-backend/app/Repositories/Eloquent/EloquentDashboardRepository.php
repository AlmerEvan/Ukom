<?php

namespace App\Repositories\Eloquent;

use App\Models\Title;
use App\Models\Genre;
use App\Models\Person;
use App\Models\Provider;
use App\Models\User;
use App\Models\Activity;
use App\Repositories\Contracts\DashboardRepositoryInterface;
use Illuminate\Support\Collection;

class EloquentDashboardRepository implements DashboardRepositoryInterface
{
    public function getStats(): array
    {
        return [
            'total_titles'      => Title::count(),
            'total_movies'      => Title::where('category', 'FILM')->count(),
            'total_series'      => Title::where('category', 'SERIES')->count(),
            'total_animations'  => Title::where('category', 'ANIMATION')->count(),
            'total_people'      => Person::count(),
            'total_users'       => User::where('is_admin', false)->count(),
            'total_genres'      => Genre::count(),
            'total_providers'   => Provider::count(),
            'total_favorites'   => Activity::where('type', 'favorite')->count(),
            'total_watchlists'  => Activity::where('type', 'watchlist')->count(),
        ];
    }

    public function getMonthlyTrend(): array
    {
        // Group titles by month of created_at for last 7 months
        $rows = Title::selectRaw("DATE_FORMAT(created_at, '%b %Y') as month, DATE_FORMAT(created_at, '%Y-%m') as sort_key, COUNT(*) as total")
            ->where('created_at', '>=', now()->subMonths(6)->startOfMonth())
            ->groupByRaw("DATE_FORMAT(created_at, '%Y-%m'), DATE_FORMAT(created_at, '%b %Y')")
            ->orderByRaw("DATE_FORMAT(created_at, '%Y-%m')")
            ->get()
            ->pluck('total', 'month');

        return [
            'labels' => $rows->keys()->toArray(),
            'data'   => $rows->values()->toArray(),
        ];
    }

    public function getCategoryDistribution(): array
    {
        return [
            'labels' => ['Movies', 'Series', 'Animations'],
            'data'   => [
                Title::where('category', 'FILM')->count(),
                Title::where('category', 'SERIES')->count(),
                Title::where('category', 'ANIMATION')->count(),
            ],
            'colors' => ['#E50914', '#3B82F6', '#8B5CF6'],
        ];
    }

    public function getTopGenres(): array
    {
        $rows = Genre::withCount('titles')
            ->orderByDesc('titles_count')
            ->limit(5)
            ->pluck('titles_count', 'name');

        return [
            'labels' => $rows->keys()->toArray(),
            'data'   => $rows->values()->toArray(),
        ];
    }
}
