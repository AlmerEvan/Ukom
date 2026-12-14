<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Title;
use App\Repositories\Contracts\TitleRepositoryInterface;
use Illuminate\Pagination\LengthAwarePaginator;
use Illuminate\Http\Request;

class FeaturedController extends Controller
{
    private const CATEGORIES = [
        'FILM' => 'Film',
        'SERIES' => 'Series',
        'ANIMATION' => 'Animation',
    ];

    public function __construct(
        protected TitleRepositoryInterface $titleRepo
    ) {}

    public function index(Request $request)
    {
        $categories = self::CATEGORIES;
        $allTitles = $this->titleRepo->all();
        $pinnedTrending = $allTitles
            ->filter(fn ($item) => !empty($item['is_trending']))
            ->sortByDesc('rating')
            ->values();

        $allTitles = $this->titleRepo->all();
        $trendingCategory = strtoupper((string) $request->query('trending_category', 'FILM'));
        $topCategory = strtoupper((string) $request->query('top_category', 'FILM'));
        if (!array_key_exists($trendingCategory, self::CATEGORIES)) {
            $trendingCategory = 'FILM';
        }
        if (!array_key_exists($topCategory, self::CATEGORIES)) {
            $topCategory = 'FILM';
        }

        $pinnedTrending = $allTitles
            ->filter(fn ($item) => !empty($item['is_trending']))
            ->filter(fn ($item) => ($item['category'] ?? '') === $trendingCategory)
            ->sortByDesc('rating')
            ->values();
        $trendingTitles = $pinnedTrending->take(5)->values();
        $trendingCount = $trendingTitles->count();
        $trendingSearch = trim((string) $request->query('trending_search', ''));
        $availableTrendingTitles = $allTitles
            ->reject(fn ($item) => !empty($item['is_trending']))
            ->filter(fn ($item) => ($item['category'] ?? '') === $trendingCategory)
            ->sortByDesc('rating')
            ->values();
        if ($trendingSearch === '') {
            $availableTrendingTitles = collect();
        } else {
            $availableTrendingTitles = $availableTrendingTitles
                ->filter(fn ($item) => str_contains(
                    strtolower((string) ($item['title'] ?? '')),
                    strtolower($trendingSearch)
                ))
                ->values();
        }
        $topRatedTitles = $this->paginateCollection(
            $allTitles
                ->filter(fn ($item) => ($item['category'] ?? '') === $topCategory)
                ->sortByDesc('rating')
                ->take(10)
                ->values(),
            'top_page',
            $request
        );

        $inCinemaTitles = $allTitles
            ->filter(fn ($item) => ($item['cinema_status'] ?? '') === 'NOW_PLAYING')
            ->sortBy('release_date')
            ->values();

        $comingSoonTitles = $allTitles
            ->filter(fn ($item) => ($item['cinema_status'] ?? '') === 'COMING_SOON')
            ->sortBy('release_date')
            ->values();

        $availableReplacementTitles = $allTitles
            ->map(fn ($t) => [
                'id' => (string) $t['id'],
                'title' => (string) $t['title'],
                'poster_url' => $t['poster_url'] ?? null,
                'category' => (string) ($t['category'] ?? 'FILM'),
                'cinema_status' => $t['cinema_status'] ?? null,
                'release_year' => !empty($t['release_date']) ? substr($t['release_date'], 0, 4) : '',
            ])
            ->sortBy('title')
            ->values();

        return view('admin.featured.index', compact(
            'trendingTitles',
            'topRatedTitles',
            'inCinemaTitles',
            'comingSoonTitles',
            'availableReplacementTitles',
            'trendingCount',
            'availableTrendingTitles',
            'trendingSearch',
            'trendingCategory',
            'topCategory',
            'categories'
        ));
    }

    private function paginateCollection($items, string $pageName, Request $request): LengthAwarePaginator
    {
        $perPage = 5;
        $page = max(1, (int) $request->query($pageName, 1));

        return new LengthAwarePaginator(
            $items->forPage($page, $perPage)->values(),
            $items->count(),
            $perPage,
            $page,
            [
                'path' => $request->url(),
                'pageName' => $pageName,
                'query' => $request->query(),
            ]
        );
    }

    public function toggleTrending(string $id)
    {
        $title = $this->titleRepo->findById($id);

        if (!$title) {
            return back()->with('error', 'Title not found.');
        }

        $category = strtoupper((string) ($title['category'] ?? 'FILM'));
        if (empty($title['is_trending']) && $this->titleRepo->getTrending($category)->count() >= 5) {
            return back()->with('error', 'Trending Now can contain a maximum of 5 titles.');
        }

        $newState = $this->titleRepo->toggleTrending($id);
        $statusText = $newState ? 'added to' : 'removed from';

        return back()->with('success', "'{$title['title']}' {$statusText} Trending Now.");
    }

    public function replaceStatus(Request $request)
    {
        $validated = $request->validate([
            'old_id' => 'required|string',
            'new_id' => 'required|string',
            'status' => 'required|in:NOW_PLAYING,COMING_SOON',
        ]);

        $oldId = $validated['old_id'];
        $newId = $validated['new_id'];
        $status = $validated['status'];

        // "In Cinema" is generated automatically from titles with NOW_PLAYING status,
        // so it must not be replaced manually from the admin panel.
        if ($status === 'NOW_PLAYING') {
            return back()->with('error', 'In Cinema is filled automatically from titles with NOW_PLAYING status and cannot be changed here.');
        }

        if ($oldId === $newId) {
            return back()->with('error', 'Cannot replace with the same film.');
        }

        $oldTitle = Title::find($oldId);
        $newTitle = Title::find($newId);

        if (!$oldTitle || !$newTitle) {
            return back()->with('error', 'Film not found.');
        }

        // Remove cinema_status from old title
        $oldTitle->cinema_status = null;
        $oldTitle->save();

        // Assign cinema_status to new title
        $newTitle->cinema_status = $status;
        $newTitle->save();

        $sectionLabel = $status === 'NOW_PLAYING' ? 'In Cinema' : 'Coming Soon';
        return back()->with('success', "'{$newTitle->title}' now replaces '{$oldTitle->title}' in {$sectionLabel}.");
    }

}
