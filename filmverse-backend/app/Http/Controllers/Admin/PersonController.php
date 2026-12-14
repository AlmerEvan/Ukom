<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Http\Requests\PersonRequest;
use App\Repositories\Contracts\PersonRepositoryInterface;
use App\Repositories\Contracts\TitleRepositoryInterface;
use Illuminate\Http\Request;

class PersonController extends Controller
{
    public function __construct(
        protected PersonRepositoryInterface $personRepo,
        protected TitleRepositoryInterface $titleRepo
    ) {}

    public function index(Request $request)
    {
        $role = $request->query('role');
        $search = $request->query('search');

        $filters = array_filter([
            'role' => $role,
            'search' => $search,
        ]);

        $people = $this->personRepo->paginate(12, $filters);

        return view('admin.people.index', compact('people', 'role'));
    }

    public function create()
    {
        return view('admin.people.create');
    }

    public function store(PersonRequest $request)
    {
        $data = $request->validated();

        $person = $this->personRepo->create($data);

        return redirect()->route('admin.people.index')
            ->with('success', "Person '{$person['name']}' added to registry.");
    }

    public function show(string $id)
    {
        $person = $this->personRepo->findById($id);

        if (!$person) {
            return redirect()->route('admin.people.index')->with('error', 'Person not found.');
        }

        // Find titles where this person is director or in cast
        $allTitles = $this->titleRepo->all();
        $filmography = $allTitles->filter(function ($title) use ($id) {
            if (($title['director_id'] ?? '') === $id) return true;
            $cast = $title['cast'] ?? [];
            return collect($cast)->contains(fn ($c) => ($c['person_id'] ?? '') === $id);
        })->values();

        return view('admin.people.show', compact('person', 'filmography'));
    }

    public function edit(string $id)
    {
        $person = $this->personRepo->findById($id);

        if (!$person) {
            return redirect()->route('admin.people.index')->with('error', 'Person not found.');
        }

        return view('admin.people.edit', compact('person'));
    }

    public function update(PersonRequest $request, string $id)
    {
        $person = $this->personRepo->findById($id);

        if (!$person) {
            return redirect()->route('admin.people.index')->with('error', 'Person not found.');
        }

        $data = $request->validated();

        $updated = $this->personRepo->update($id, $data);

        return redirect()->route('admin.people.show', $id)
            ->with('success', "Person '{$updated['name']}' updated successfully.");
    }

    public function destroy(string $id)
    {
        $person = $this->personRepo->findById($id);

        if (!$person) {
            return redirect()->route('admin.people.index')->with('error', 'Person not found.');
        }

        $name = $person['name'];
        $this->personRepo->delete($id);

        return redirect()->route('admin.people.index')
            ->with('success', "Person '{$name}' has been deleted.");
    }
}
