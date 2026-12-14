@extends('layouts.admin', ['title' => 'Add New Title'])

@section('content')
<div class="mx-auto max-w-4xl space-y-6">

    <!-- Header & Back Button -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.titles.index', ['category' => $defaultCategory]) }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">Add new title</h1>
            </div>
        </div>
    </div>

    <!-- Form Card -->
    <form action="{{ route('admin.titles.store') }}" method="POST" enctype="multipart/form-data" class="space-y-6">
        @csrf

        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-6">
            <h2 class="text-sm font-bold text-slate-800">Basic information</h2>

            <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <!-- Title -->
                <div class="sm:col-span-2">
                    <label for="title" class="block text-xs font-semibold text-slate-700">Title name *</label>
                    <input type="text" id="title" name="title" value="{{ old('title') }}" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition"
                           placeholder="e.g. Inception, Stranger Things, Demon Slayer">
                </div>

                <!-- Category -->
                <div>
                    <label for="category" class="block text-xs font-semibold text-slate-700">Category *</label>
                    <select id="category" name="category" required
                            class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        <option value="FILM" {{ old('category', $defaultCategory) === 'FILM' ? 'selected' : '' }}>Movies</option>
                        <option value="SERIES" {{ old('category', $defaultCategory) === 'SERIES' ? 'selected' : '' }}>Series</option>
                        <option value="ANIMATION" {{ old('category', $defaultCategory) === 'ANIMATION' ? 'selected' : '' }}>Animations</option>
                    </select>
                </div>
            </div>
            <input type="hidden" name="type" value="{{ old('type', match($defaultCategory) { 'SERIES' => 'series', 'ANIMATION' => 'animation', default => 'film' }) }}">

            <!-- Synopsis -->
            <div>
                <label for="synopsis" class="block text-xs font-semibold text-slate-700">Synopsis & storyline *</label>
                <textarea id="synopsis" name="synopsis" rows="4" required
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15"
                          placeholder="Comprehensive summary of the plot...">{{ old('synopsis') }}</textarea>
            </div>

            <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
                <!-- Release Date -->
                <div>
                    <label for="release_date" class="block text-xs font-semibold text-slate-700">Release date *</label>
                    <input type="date" id="release_date" name="release_date"
                           value="{{ old('release_date', now()->format('Y-m-d')) }}" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>

                <!-- Runtime -->
                <div>
                    <label for="duration" class="block text-xs font-semibold text-slate-700">Runtime / length (minutes) *</label>
                    <input type="number" id="duration" name="duration" value="{{ old('duration', 120) }}" min="1" required
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15"
                           placeholder="e.g. 148">
                </div>

                <!-- Rating -->
                <div>
                    <label for="rating" class="block text-xs font-semibold text-slate-700">IMDb / app rating (0.0 - 10.0) *</label>
                    <input type="number" step="0.1" min="0" max="10" id="rating" name="rating"
                           value="{{ old('rating', '8.5') }}" required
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
                            <option value="{{ $d['id'] }}" {{ old('director_id') == $d['id'] ? 'selected' : '' }}>
                                {{ $d['name'] }}
                            </option>
                        @endforeach
                    </select>
                </div>

                <!-- Trailer URL -->
                <div>
                    <label for="trailer_url" class="block text-xs font-semibold text-slate-700">YouTube trailer URL</label>
                    <input type="url" id="trailer_url" name="trailer_url" value="{{ old('trailer_url') }}"
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15"
                           placeholder="https://youtube.com/watch?v=...">
                </div>
            </div>
        </div>

        <!-- Media Assets Card -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <h2 class="text-sm font-bold text-slate-800">Media imagery</h2>

            <div class="grid grid-cols-1 gap-6 sm:grid-cols-2">
                <!-- Poster Image -->
                <div class="space-y-2">
                    <label class="block text-xs font-semibold text-slate-700">Vertical poster image</label>
                    <div class="flex items-center gap-2 pt-1">
                        <input type="file" name="poster_file" accept="image/*"
                               class="text-xs text-slate-500 file:mr-2 file:rounded-lg file:border-0 file:bg-slate-100 file:px-3 file:py-1 file:text-xs file:font-semibold file:text-slate-700 hover:file:bg-slate-200">
                    </div>
                </div>

                <!-- Backdrop Image -->
                <div class="space-y-2">
                    <label class="block text-xs font-semibold text-slate-700">Horizontal backdrop image</label>
                    <div class="flex items-center gap-2 pt-1">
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
                @foreach ($genres as $g)
                    <label class="flex items-center gap-2 rounded-xl border border-slate-100 bg-slate-50/50 p-2.5 text-xs text-slate-700 cursor-pointer hover:bg-slate-100 transition">
                        <input type="checkbox" name="genres[]" value="{{ $g['name'] }}"
                               {{ in_array($g['name'], old('genres', [])) ? 'checked' : '' }}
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
                @foreach ($providers as $p)
                    <label class="flex items-center gap-2.5 rounded-xl border border-slate-100 bg-slate-50/50 p-2.5 text-xs text-slate-700 cursor-pointer hover:bg-slate-100 transition">
                        <input type="checkbox" name="providers[]" value="{{ $p['id'] }}"
                               {{ in_array($p['id'], old('providers', [])) ? 'checked' : '' }}
                               class="rounded border-slate-300 text-slate-900 focus:ring-slate-900/15">
                        <span class="font-medium truncate">{{ $p['name'] }}</span>
                    </label>
                @endforeach
            </div>
        </div>

        <!-- Submit Buttons -->
        <div class="flex items-center justify-end gap-3 pt-2">
            <a href="{{ route('admin.titles.index', ['category' => $defaultCategory]) }}"
               class="rounded-xl border border-slate-200 bg-white px-5 py-2.5 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                Cancel
            </a>
            <button type="submit"
                    class="rounded-xl bg-red-600 px-6 py-2.5 text-xs font-semibold text-white shadow-md shadow-red-200 hover:bg-red-700 transition">
                Save title
            </button>
        </div>

    </form>
</div>
@endsection
