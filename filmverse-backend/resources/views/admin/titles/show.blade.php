@extends('layouts.admin', ['title' => $title['title']])

@section('content')
@php
    $catKey = strtoupper($title['category'] ?? 'FILM');
    $catLabel = match($catKey) { 'SERIES' => 'Series', 'ANIMATION' => 'Animations', default => 'Movies' };
    $catLabelSingle = match($catKey) { 'SERIES' => 'Series', 'ANIMATION' => 'Animation', default => 'Movie' };
@endphp
<div class="space-y-6">

    <!-- Top Action Bar -->
    <div class="flex items-center justify-between flex-wrap gap-3">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.titles.index', ['category' => $catKey]) }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition"
               aria-label="Back to {{ $catLabel }}">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <h1 class="text-lg font-bold tracking-tight text-slate-900 sm:text-xl">{{ $title['title'] }}</h1>
        </div>

        <div class="flex items-center gap-2">
            <a href="{{ route('admin.titles.edit', $title['id']) }}"
               class="inline-flex items-center gap-2 rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125M18 14v4.75A2.25 2.25 0 0115.75 21H5.25A2.25 2.25 0 013 18.75V8.25A2.25 2.25 0 015.25 6H10" />
                </svg>
                <span>Edit</span>
            </a>
            <button type="button"
                    onclick="openConfirmModal(@js(route('admin.titles.destroy', $title['id'])), @js('Delete title'), @js('Are you sure you want to permanently delete \'' . $title['title'] . '\'? This action cannot be undone.'))"
                    class="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
                Delete
            </button>
        </div>
    </div>

    <!-- Main Title Card (Poster on left, Information on right) -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="flex flex-col sm:flex-row gap-6">
            <!-- Poster -->
            <div class="w-44 sm:w-52 shrink-0 self-start">
                <x-poster :url="$title['poster_url'] ?? null" :alt="$title['title']" />
            </div>

            <!-- Information Details -->
            <div class="flex-1 min-w-0 space-y-4">
                <!-- Category Badge -->
                <div class="flex items-center gap-2">
                    <span class="inline-flex items-center rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-1 text-xs font-medium text-slate-800">
                        {{ $catLabelSingle }}
                    </span>
                </div>

                <h1 class="text-2xl sm:text-3xl font-black tracking-tight text-slate-900 leading-tight">
                    {{ $title['title'] }}
                </h1>

                <!-- Core Metadata -->
                <div class="flex flex-wrap items-center gap-3 text-xs font-medium text-slate-500">
                    <div class="flex items-center gap-1 font-semibold text-amber-500">
                        <svg class="h-4 w-4 fill-amber-400" viewBox="0 0 20 20">
                            <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                        </svg>
                        <span>{{ number_format($title['rating'] ?? 0, 1) }} / 10</span>
                    </div>
                    <span>•</span>
                    <span>{{ \Carbon\Carbon::parse($title['release_date'] ?? 'now')->format('Y') }}</span>
                    <span>•</span>
                    <span>
                        @if (!empty($title['duration']))
                            {{ $title['duration'] }} min
                        @else
                            N/A
                        @endif
                    </span>
                    <span>•</span>
                    <span>Director: {{ $title['director_name'] ?? 'N/A' }}</span>
                </div>

                <!-- Genres -->
                @if (!empty($title['genres']))
                    <div class="flex flex-wrap gap-1.5 pt-1">
                        @foreach ($title['genres'] as $g)
                            <span class="rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-1 text-xs font-medium text-slate-600">
                                {{ $g }}
                            </span>
                        @endforeach
                    </div>
                @endif

                <!-- Synopsis Section -->
                <div class="pt-3 border-t border-slate-100">
                    <h2 class="text-xs font-semibold text-slate-400">Synopsis</h2>
                    <p class="mt-1.5 text-xs sm:text-sm leading-relaxed text-slate-700">
                        {{ $title['synopsis'] ?? 'No synopsis recorded.' }}
                    </p>
                </div>
            </div>
        </div>
    </div>

    <!-- Bottom Grid: Featured Cast, Crew & Where to Watch -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-2">

        <!-- Featured Cast Card -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
            <h2 class="text-sm font-bold text-slate-800">Featured cast</h2>
            <div class="mt-4 grid grid-cols-1 sm:grid-cols-2 gap-3">
                @forelse ($title['cast'] ?? [] as $member)
                    <div class="rounded-xl border border-slate-100 bg-slate-50/50 p-2.5">
                        <div class="min-w-0">
                            <p class="text-xs font-bold text-slate-900 truncate">{{ $member['name'] }}</p>
                            <p class="text-[11px] text-slate-400 truncate">as <span class="italic text-slate-600">{{ $member['character_name'] ?? 'Unknown character' }}</span></p>
                        </div>
                    </div>
                @empty
                    <p class="text-xs text-slate-400 col-span-full">No specific cast members linked yet.</p>
                @endforelse
            </div>
        </div>

        <!-- Crew Card -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
            <h2 class="text-sm font-bold text-slate-800">Crew</h2>
            <div class="mt-4 space-y-3">
                @forelse ($title['crew'] ?? [] as $member)
                    <div class="flex items-center justify-between rounded-xl border border-slate-100 bg-slate-50/50 p-3">
                        <p class="text-xs font-bold text-slate-900">{{ $member['name'] }}</p>
                        <p class="text-[11px] text-slate-500">{{ $member['job'] ?? 'Crew' }}</p>
                    </div>
                @empty
                    <p class="text-xs text-slate-400">No crew members linked yet.</p>
                @endforelse
            </div>
        </div>

        <!-- Where to Watch Card -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
            <h2 class="text-sm font-bold text-slate-800">Where to watch</h2>
            <p class="mt-1 text-xs text-slate-500">Channels linked in the mobile detail screen:</p>

            <div class="mt-4 divide-y divide-slate-100">
                @forelse ($titleProviders as $p)
                    @php
                        $type = ucfirst(strtolower($p['type'] ?? 'Streaming'));
                    @endphp
                    <div class="flex items-center justify-between py-3 first:pt-0 last:pb-0">
                        <div>
                            <p class="text-xs font-semibold text-slate-900">{{ $p['name'] }}</p>
                            <p class="text-[11px] text-slate-400">{{ $type }}</p>
                        </div>
                        <span class="rounded-md border border-slate-200 bg-slate-50 px-2 py-0.5 text-[11px] font-medium text-slate-600">Available</span>
                    </div>
                @empty
                    <p class="py-3 text-xs text-slate-400">No streaming providers assigned to this title yet.</p>
                @endforelse
            </div>
        </div>

    </div>

</div>
@endsection
