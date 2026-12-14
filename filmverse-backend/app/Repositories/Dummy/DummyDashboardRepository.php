<?php

namespace App\Repositories\Dummy;

use App\Repositories\Contracts\DashboardRepositoryInterface;
use App\Repositories\Contracts\TitleRepositoryInterface;
use App\Repositories\Contracts\GenreRepositoryInterface;
use App\Repositories\Contracts\PersonRepositoryInterface;
use App\Repositories\Contracts\ProviderRepositoryInterface;
use App\Repositories\Contracts\UserRepositoryInterface;
use App\Repositories\Contracts\ActivityRepositoryInterface;
use Illuminate\Support\Collection;

/**
 * DummyDashboardRepository
 *
 * Computes live metrics from the dummy JSON repositories.
 * ponytail: will query Eloquent aggregate queries when DB is migrated.
 */
class DummyDashboardRepository implements DashboardRepositoryInterface
{
    public function __construct(
        protected TitleRepositoryInterface $titleRepo,
        protected GenreRepositoryInterface $genreRepo,
        protected PersonRepositoryInterface $personRepo,
        protected ProviderRepositoryInterface $providerRepo,
        protected UserRepositoryInterface $userRepo,
        protected ActivityRepositoryInterface $activityRepo
    ) {}

    public function getStats(): array
    {
        $allTitles = $this->titleRepo->all();
        $totalMovies = $allTitles->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'FILM')->count();
        $totalSeries = $allTitles->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'SERIES')->count();
        $totalAnimations = $allTitles->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'ANIMATION')->count();

        return [
            'total_titles' => $allTitles->count(),
            'total_movies' => $totalMovies,
            'total_series' => $totalSeries,
            'total_animations' => $totalAnimations,
            'total_people' => $this->personRepo->countAll(),
            'total_users' => $this->userRepo->countAll(),
            'total_genres' => $this->genreRepo->countAll(),
            'total_providers' => $this->providerRepo->countAll(),
            'total_favorites' => $this->activityRepo->countFavorites(),
            'total_watchlists' => $this->activityRepo->countWatchlists(),
        ];
    }

    public function getMonthlyTrend(): array
    {
        // Monthly added distribution over 7 timeline intervals (similar to screenshot)
        return [
            'labels' => ['May 2024', 'Jun 2024', 'Jul 2024', 'Aug 2024', 'Sep 2024', 'Oct 2024', 'Nov 2024'],
            'data' => [4, 7, 5, 9, 8, 12, 10],
        ];
    }

    public function getCategoryDistribution(): array
    {
        $all = $this->titleRepo->all();
        $movies = $all->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'FILM')->count();
        $series = $all->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'SERIES')->count();
        $animations = $all->filter(fn ($t) => strtoupper($t['category'] ?? '') === 'ANIMATION')->count();

        return [
            'labels' => ['Movies', 'Series', 'Animations'],
            'data' => [$movies, $series, $animations],
            'colors' => ['#E50914', '#3B82F6', '#10B981'],
        ];
    }

    public function getTopGenres(): array
    {
        $genresCount = [];
        foreach ($this->titleRepo->all() as $title) {
            foreach ($title['genres'] ?? [] as $genre) {
                $genresCount[$genre] = ($genresCount[$genre] ?? 0) + 1;
            }
        }
        arsort($genresCount);

        $top = array_slice($genresCount, 0, 6, true);

        return [
            'labels' => array_keys($top),
            'data' => array_values($top),
        ];
    }
}
