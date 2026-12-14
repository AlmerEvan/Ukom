@extends('layouts.admin', ['title' => 'Edit ' . $title['title']])

@section('content')
<div class="mx-auto max-w-4xl space-y-6">

    <!-- Header & Back Button -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.titles.show', $title['id']) }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">Edit title</h1>
                <p class="text-xs text-slate-500">Updating metadata for <span class="font-semibold text-slate-800">{{ $title['title'] }}</span></p>
            </div>
        </div>
        <div class="flex items-center gap-2">
            <button type="button"
                    onclick="openConfirmModal(@js(route('admin.titles.destroy', $title['id'])), @js('Delete title'), @js('Are you sure you want to permanently delete \'' . $title['title'] . '\'? This action cannot be undone.'))"
                    class="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
                Delete
            </button>
        </div>
    </div>

    <!-- Form Card -->
    <form action="{{ route('admin.titles.update', $title['id']) }}" method="POST" enctype="multipart/form-data" class="space-y-6">
        @csrf
        @method('PUT')

        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-6">
            <h2 class="text-sm font-bold text-slate-800">Basic information</h2>

            <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <!-- Title -->
                <div class="sm:col-span-2">
                    <label for="title" class="block text-xs font-semibold text-slate-700">Title name *</label>
                    <input type="text" id="title" name="title" value="{{ old('title', $title['title']) }}" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
                </div>

                <!-- Category -->
                <div>
                    <label for="category" class="block text-xs font-semibold text-slate-700">Category *</label>
                    <select id="category" name="category" required
                            class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        <option value="FILM" {{ old('category', $title['category']) === 'FILM' ? 'selected' : '' }}>Movies</option>
                        <option value="SERIES" {{ old('category', $title['category']) === 'SERIES' ? 'selected' : '' }}>Series</option>
                        <option value="ANIMATION" {{ old('category', $title['category']) === 'ANIMATION' ? 'selected' : '' }}>Animations</option>
                    </select>
                </div>
            </div>
            <input type="hidden" name="type" value="{{ old('type', $title['type'] ?? match(strtoupper($title['category'] ?? 'FILM')) { 'SERIES' => 'series', 'ANIMATION' => 'animation', default => 'film' }) }}">

            <!-- Synopsis -->
            <div>
                <label for="synopsis" class="block text-xs font-semibold text-slate-700">Synopsis & storyline *</label>
                <textarea id="synopsis" name="synopsis" rows="4" required
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">{{ old('synopsis', $title['synopsis'] ?? '') }}</textarea>
            </div>

            <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <!-- Release Date -->
                <div>
                    <label for="release_date" class="block text-xs font-semibold text-slate-700">Release date *</label>
                    <input type="date" id="release_date" name="release_date"
                           value="{{ old('release_date', \Carbon\Carbon::parse($title['release_date'] ?? now())->format('Y-m-d')) }}" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>

                <!-- Runtime -->
                <div>
                    <label for="duration" class="block text-xs font-semibold text-slate-700">Runtime / length (minutes) *</label>
                    <input type="number" id="duration" name="duration" value="{{ old('duration', $title['duration'] ?? '') }}" min="1" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>

                <!-- Rating -->
                <div>
                    <label for="rating" class="block text-xs font-semibold text-slate-700">Rating (0.0 - 10.0) *</label>
                    <input type="number" step="0.1" min="0" max="10" id="rating" name="rating"
                           value="{{ old('rating', $title['rating'] ?? 8.0) }}" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>
            </div>

            <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <!-- Director Selection -->
                <div class="sm:col-span-2">
                    <label for="director_id" class="block text-xs font-semibold text-slate-700">Director</label>
                    <select id="director_id" name="director_id"
                            class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        <option value="">-- Choose from registered directors --</option>
                        @foreach ($directors as $d)
                            <option value="{{ $d['id'] }}" {{ old('director_id', $title['director_id'] ?? '') == $d['id'] ? 'selected' : '' }}>
                                {{ $d['name'] }}
                            </option>
                        @endforeach
                    </select>
                </div>

                <!-- Trailer URL -->
                <div>
                    <label for="trailer_url" class="block text-xs font-semibold text-slate-700">Trailer URL</label>
                    <input type="url" id="trailer_url" name="trailer_url" value="{{ old('trailer_url', $title['trailer_url'] ?? '') }}"
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>
            </div>
        </div>

        <!-- Media Assets Card -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <h2 class="text-sm font-bold text-slate-800">Media imagery</h2>

            <div class="grid grid-cols-1 gap-6 sm:grid-cols-2">
                <!-- Poster Image -->
                <div class="space-y-2">
                    <div class="pt-2">
                        <input type="file" name="poster_file" accept="image/*"
                               class="text-xs text-slate-500 file:mr-2 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-1 file:text-xs file:font-semibold file:text-slate-700 hover:file:bg-slate-200">
                    </div>
                </div>

                <!-- Backdrop Image -->
                <div class="space-y-2">
                    <div class="pt-2">
                        <input type="file" name="backdrop_file" accept="image/*"
                               class="text-xs text-slate-500 file:mr-2 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-1 file:text-xs file:font-semibold file:text-slate-700 hover:file:bg-slate-200">
                    </div>
                </div>
            </div>
        </div>

        <!-- Genres Selection -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <h2 class="text-sm font-bold text-slate-800">Genres</h2>
            <div class="grid grid-cols-2 sm:grid-cols-4 gap-2.5">
                @php
                    $selectedGenres = old('genres', $title['genres'] ?? []);
                @endphp
                @foreach ($genres as $g)
                    <label class="flex items-center gap-2 rounded-xl border border-slate-100 bg-slate-50/50 p-2.5 text-xs text-slate-700 cursor-pointer hover:bg-slate-100 transition">
                        <input type="checkbox" name="genres[]" value="{{ $g['name'] }}"
                               {{ in_array($g['name'], $selectedGenres) ? 'checked' : '' }}
                               class="rounded border-slate-300 text-slate-900 focus:ring-slate-900/15">
                        <span class="font-medium truncate">{{ $g['name'] }}</span>
                    </label>
                @endforeach
            </div>
        </div>

        <!-- Streaming Providers Availability -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <h2 class="text-sm font-bold text-slate-800">Where to watch</h2>
            <div class="grid grid-cols-2 sm:grid-cols-3 gap-2.5">
                @php
                    $selectedProviders = array_map('intval', old('providers', $title['providers'] ?? []));
                @endphp
                @foreach ($providers as $p)
                    <label class="flex items-center gap-2.5 rounded-xl border border-slate-100 bg-slate-50/50 p-2.5 text-xs text-slate-700 cursor-pointer hover:bg-slate-100 transition">
                        <input type="checkbox" name="providers[]" value="{{ $p['id'] }}"
                               {{ in_array((int)$p['id'], $selectedProviders) ? 'checked' : '' }}
                               class="rounded border-slate-300 text-slate-900 focus:ring-slate-900/15">
                        <span class="font-medium truncate">{{ $p['name'] }}</span>
                    </label>
                @endforeach
            </div>
        </div>

        <!-- Submit Buttons -->
        <div class="flex items-center justify-end gap-3 pt-2">
            <a href="{{ route('admin.titles.show', $title['id']) }}"
               class="rounded-xl border border-slate-200 bg-white px-5 py-2.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                Cancel
            </a>
            <button type="submit"
                    class="rounded-xl bg-red-600 px-6 py-2.5 text-xs font-semibold text-white shadow-md shadow-red-200 hover:bg-red-700 transition">
                Update title
            </button>
        </div>

    </form>
</div>
@endsection
