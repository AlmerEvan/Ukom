<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Http\Requests\GenreRequest;
use App\Repositories\Contracts\GenreRepositoryInterface;
use App\Repositories\Contracts\TitleRepositoryInterface;
use Illuminate\Http\Request;

class GenreController extends Controller
{
    public function __construct(
        protected GenreRepositoryInterface $genreRepo,
        protected TitleRepositoryInterface $titleRepo
    ) {}

    public function index(Request $request)
    {
        $search = $request->query('search');
        $genres = $this->genreRepo->paginate(12, ['search' => $search]);

        // Calculate count of titles per genre
        $allTitles = $this->titleRepo->all();
        $genreCounts = [];
        foreach ($allTitles as $title) {
            foreach ($title['genres'] ?? [] as $g) {
                $genreCounts[$g] = ($genreCounts[$g] ?? 0) + 1;
            }
        }

        return view('admin.genres.index', compact('genres', 'genreCounts'));
    }

    public function create()
    {
        return view('admin.genres.create');
    }

    public function store(GenreRequest $request)
    {
        $genre = $this->genreRepo->create($request->validated());

        return redirect()->route('admin.genres.index')
            ->with('success', "Genre '{$genre['name']}' created successfully.");
    }

    public function show(int $id)
    {
        $genre = $this->genreRepo->findById($id);

        if (!$genre) {
            return redirect()->route('admin.genres.index')->with('error', 'Genre not found.');
        }

        $titles = $this->titleRepo->all(['genre' => $genre['name']]);

        return view('admin.genres.show', compact('genre', 'titles'));
    }

    public function edit(int $id)
    {
        $genre = $this->genreRepo->findById($id);

        if (!$genre) {
            return redirect()->route('admin.genres.index')->with('error', 'Genre not found.');
        }

        return view('admin.genres.edit', compact('genre'));
    }

    public function update(GenreRequest $request, int $id)
    {
        $genre = $this->genreRepo->findById($id);

        if (!$genre) {
            return redirect()->route('admin.genres.index')->with('error', 'Genre not found.');
        }

        $updated = $this->genreRepo->update($id, $request->validated());

        return redirect()->route('admin.genres.index')
            ->with('success', "Genre '{$updated['name']}' updated successfully.");
    }

    public function destroy(int $id)
    {
        $genre = $this->genreRepo->findById($id);

        if (!$genre) {
            return redirect()->route('admin.genres.index')->with('error', 'Genre not found.');
        }

        $name = $genre['name'];
        $this->genreRepo->delete($id);

        return redirect()->route('admin.genres.index')
            ->with('success', "Genre '{$name}' has been deleted.");
    }
}
