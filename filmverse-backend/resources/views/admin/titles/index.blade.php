@extends('layouts.admin', ['title' => $pageTitle])

@section('content')
<div class="space-y-6">

    <!-- Page Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <h1 class="text-2xl font-black tracking-tight text-slate-900">{{ $pageTitle }}</h1>
        <a href="{{ route('admin.titles.create', ['category' => $category]) }}"
           class="inline-flex items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition self-start sm:self-auto">
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
            </svg>
            <span>Add {{ $pageTitle === 'Movies' ? 'movie' : ($pageTitle === 'Series' ? 'series' : 'animation') }}</span>
        </a>
    </div>

    <!-- Filter & Search Bar -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.titles.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            @if(!empty($category))
                <input type="hidden" name="category" value="{{ $category }}">
            @endif

            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search by title, director, or synopsis..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex flex-wrap items-center gap-2">
                <!-- Genre Filter -->
                <select name="genre" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All genres</option>
                    @foreach ($genres as $g)
                        <option value="{{ $g['name'] }}" {{ request('genre') === $g['name'] ? 'selected' : '' }}>
                            {{ $g['name'] }}
                        </option>
                    @endforeach
                </select>

                <!-- Sort Filter -->
                <select name="sort" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="newest" {{ request('sort', 'newest') === 'newest' ? 'selected' : '' }}>Newest</option>
                    <option value="oldest" {{ request('sort') === 'oldest' ? 'selected' : '' }}>Oldest</option>
                    <option value="rating_desc" {{ request('sort') === 'rating_desc' ? 'selected' : '' }}>Top rated</option>
                    <option value="title_asc" {{ request('sort') === 'title_asc' ? 'selected' : '' }}>Title A–Z</option>
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-3.5 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if (request()->hasAny(['search', 'genre', 'sort']))
                    <a href="{{ route('admin.titles.index', array_filter(['category' => $category])) }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Poster Grid -->
    @if ($titles->isNotEmpty())
        <div class="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6">
            @foreach ($titles as $item)
                @php
                    $posterUrl = $item['poster_url'] ?? null;
                    $year = \Carbon\Carbon::parse($item['release_date'] ?? 'now')->format('Y');
                    $deleteRoute = route('admin.titles.destroy', $item['id']);
                    $deleteMsg = "Are you sure you want to permanently delete '{$item['title']}'? This action cannot be undone.";
                @endphp
                <div class="group relative flex flex-col"
                     x-data="{ touched: false }"
                     @touchstart.passive="touched = true">

                    <!-- Poster Card (Reusable x-poster component) -->
                    <x-poster :url="$posterUrl" :alt="$item['title']">
                        <!-- Hover/Touch Overlay -->
                        <div class="absolute inset-0 flex flex-col items-center justify-center gap-2 bg-black/50 opacity-0 transition-opacity duration-200 ease-in-out group-hover:opacity-100"
                             :class="touched ? 'opacity-100' : ''">

                            <!-- Detail Button -->
                            <a href="{{ route('admin.titles.show', $item['id']) }}"
                               aria-label="View details for {{ $item['title'] }}"
                               class="inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-white/35 focus-visible:outline focus-visible:outline-2 focus-visible:outline-white">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                </svg>
                                Detail
                            </a>

                            <!-- Edit Button -->
                            <a href="{{ route('admin.titles.edit', $item['id']) }}"
                               aria-label="Edit {{ $item['title'] }}"
                               class="inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-white/35 focus-visible:outline focus-visible:outline-2 focus-visible:outline-white">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125" />
                                </svg>
                                Edit
                            </a>

                            <!-- Delete Button -->
                            <button type="button"
                                    aria-label="Delete {{ $item['title'] }}"
                                    onclick="openConfirmModal(@js($deleteRoute), @js('Delete title'), @js($deleteMsg))"
                                    class="inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-rose-600/80 focus-visible:outline focus-visible:outline-2 focus-visible:outline-rose-400">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                </svg>
                                Delete
                            </button>
                        </div>
                    </x-poster>

                    <!-- Title & Year below poster -->
                    <div class="mt-2 px-0.5">
                        <a href="{{ route('admin.titles.show', $item['id']) }}"
                           class="block text-xs font-semibold text-slate-900 leading-snug line-clamp-2 hover:text-red-600 transition">
                            {{ $item['title'] }}
                        </a>
                        <div class="mt-0.5 flex items-center gap-1.5">
                            <span class="text-[11px] text-slate-400">{{ $year }}</span>
                            @if (!empty($item['rating']))
                                <span class="text-slate-300">•</span>
                                <span class="flex items-center gap-0.5 text-[11px] text-amber-500 font-medium">
                                    <svg class="h-2.5 w-2.5 fill-amber-500" viewBox="0 0 20 20">
                                        <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                                    </svg>
                                    {{ number_format($item['rating'], 1) }}
                                </span>
                            @endif
                        </div>
                    </div>
                </div>
            @endforeach
        </div>

        <!-- Pagination -->
        @if ($titles->hasPages())
            <div class="mt-2">
                {{ $titles->withQueryString()->links() }}
            </div>
        @endif

    @else
        <!-- Empty State -->
        <div class="flex flex-col items-center justify-center rounded-2xl border border-dashed border-slate-300 bg-white py-20 text-center">
            <p class="text-sm text-slate-400">No titles found.</p>
            <a href="{{ route('admin.titles.create', ['category' => $category]) }}"
               class="mt-6 inline-flex items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white hover:bg-red-700 transition">
                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                </svg>
                Add title
            </a>
        </div>
    @endif

</div>
@endsection
