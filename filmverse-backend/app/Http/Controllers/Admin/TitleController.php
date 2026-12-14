<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Http\Requests\TitleRequest;
use App\Repositories\Contracts\TitleRepositoryInterface;
use App\Repositories\Contracts\GenreRepositoryInterface;
use App\Repositories\Contracts\PersonRepositoryInterface;
use App\Repositories\Contracts\ProviderRepositoryInterface;
use Illuminate\Http\Request;

class TitleController extends Controller
{
    public function __construct(
        protected TitleRepositoryInterface $titleRepo,
        protected GenreRepositoryInterface $genreRepo,
        protected PersonRepositoryInterface $personRepo,
        protected ProviderRepositoryInterface $providerRepo
    ) {}

    public function index(Request $request)
    {
        $category = strtoupper($request->query('category', 'FILM'));

        // Redirect bare /titles to Movies
        if (!in_array($category, ['FILM', 'SERIES', 'ANIMATION'])) {
            return redirect()->route('admin.titles.index', ['category' => 'FILM']);
        }

        $genre  = $request->query('genre');
        $search = $request->query('search');
        $sort   = $request->query('sort', 'newest');

        $filters = array_filter([
            'category' => $category,
            'genre'    => $genre,
            'search'   => $search,
            'sort'     => $sort,
        ]);

        $titles = $this->titleRepo->paginate(20, $filters);
        $genres = $this->genreRepo->all();

        $pageTitle = match ($category) {
            'SERIES'    => 'Series',
            'ANIMATION' => 'Animations',
            default     => 'Movies',
        };

        return view('admin.titles.index', compact(
            'titles',
            'genres',
            'category',
            'pageTitle'
        ));
    }

    public function create(Request $request)
    {
        $defaultCategory = strtoupper($request->query('category', 'FILM'));
        $genres = $this->genreRepo->all();
        $directors = $this->personRepo->getDirectors();
        $actors = $this->personRepo->getActors();
        $providers = $this->providerRepo->all();

        return view('admin.titles.create', compact(
            'defaultCategory',
            'genres',
            'directors',
            'actors',
            'providers'
        ));
    }

    public function store(TitleRequest $request)
    {
        $data = $request->validated();

        // Handle poster file upload
        if ($request->hasFile('poster_file')) {
            $path = $request->file('poster_file')->store('uploads/posters', 'public');
            $data['poster_url'] = \App\Support\MediaUrl::toRelative('storage/' . $path);
            \App\Support\PosterThumbs::make($path);
        }

        // Handle backdrop file upload
        if ($request->hasFile('backdrop_file')) {
            $path = $request->file('backdrop_file')->store('uploads/backdrops', 'public');
            $data['backdrop_url'] = \App\Support\MediaUrl::toRelative('storage/' . $path);
            \App\Support\PosterThumbs::make($path);
        }

        // Convert provider IDs to integers
        if (!empty($data['providers'])) {
            $data['providers'] = array_map('intval', $data['providers']);
        }

        // Fill director name if director_id selected
        if (!empty($data['director_id'])) {
            $person = $this->personRepo->findById($data['director_id']);
            if ($person) {
                $data['director_name'] = $person['name'];
            }
        }

        $title = $this->titleRepo->create($data);

        $category = strtolower($title['category'] ?? 'film');
        return redirect()->route('admin.titles.index', ['category' => strtoupper($title['category'] ?? 'FILM')])
            ->with('success', "Title '{$title['title']}' created successfully.");
    }

    public function show(string $id)
    {
        $title = $this->titleRepo->findById($id);

        if (!$title) {
            return redirect()->route('admin.titles.index')
                ->with('error', 'Title not found.');
        }

        // Resolve providers
        $allProviders = $this->providerRepo->all();
        $titleProviders = $allProviders->filter(function ($p) use ($title) {
            return in_array((int) $p['id'], array_map('intval', $title['providers'] ?? []));
        })->values();

        return view('admin.titles.show', compact('title', 'titleProviders'));
    }

    public function edit(string $id)
    {
        $title = $this->titleRepo->findById($id);

        if (!$title) {
            return redirect()->route('admin.titles.index')
                ->with('error', 'Title not found.');
        }

        $genres = $this->genreRepo->all();
        $directors = $this->personRepo->getDirectors();
        $actors = $this->personRepo->getActors();
        $providers = $this->providerRepo->all();

        return view('admin.titles.edit', compact(
            'title',
            'genres',
            'directors',
            'actors',
            'providers'
        ));
    }

    public function update(TitleRequest $request, string $id)
    {
        $title = $this->titleRepo->findById($id);

        if (!$title) {
            return redirect()->route('admin.titles.index')
                ->with('error', 'Title not found.');
        }

        $data = $request->validated();

        if ($request->hasFile('poster_file')) {
            $path = $request->file('poster_file')->store('uploads/posters', 'public');
            $data['poster_url'] = \App\Support\MediaUrl::toRelative('storage/' . $path);
            \App\Support\PosterThumbs::make($path);
        }

        if ($request->hasFile('backdrop_file')) {
            $path = $request->file('backdrop_file')->store('uploads/backdrops', 'public');
            $data['backdrop_url'] = \App\Support\MediaUrl::toRelative('storage/' . $path);
            \App\Support\PosterThumbs::make($path);
        }

        if (!empty($data['providers'])) {
            $data['providers'] = array_map('intval', $data['providers']);
        }

        if (!empty($data['director_id'])) {
            $person = $this->personRepo->findById($data['director_id']);
            if ($person) {
                $data['director_name'] = $person['name'];
            }
        }

        $updated = $this->titleRepo->update($id, $data);

        return redirect()->route('admin.titles.show', $id)
            ->with('success', "Title '{$updated['title']}' updated successfully.");
    }

    public function destroy(string $id)
    {
        $title = $this->titleRepo->findById($id);

        if (!$title) {
            return redirect()->route('admin.titles.index')
                ->with('error', 'Title not found.');
        }

        $name = $title['title'] ?? 'Title';
        $category = $title['category'] ?? 'FILM';
        $this->titleRepo->delete($id);

        return redirect()->route('admin.titles.index', ['category' => $category])
            ->with('success', "Title '{$name}' has been permanently deleted.");
    }
}
