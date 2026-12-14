@extends('layouts.admin', ['title' => 'Genre: ' . $genre['name']])

@section('content')
<div class="space-y-6">

    <!-- Header -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.genres.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $genre['name'] }}</h1>
            </div>
        </div>

        <div class="flex items-center gap-2">
            <a href="{{ route('admin.genres.edit', $genre['id']) }}"
               class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                Edit genre
            </a>
        </div>
    </div>

    <!-- Titles with this Genre -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="mb-5 flex items-center justify-between">
            <h2 class="text-sm font-bold text-slate-900">Titles in {{ $genre['name'] }}</h2>
            <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-700">
                {{ count($titles) }} titles found
            </span>
        </div>

        <div class="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6">
            @forelse ($titles as $t)
                @php
                    $posterUrl = $t['poster_url'] ?? null;
                    $year = \Carbon\Carbon::parse($t['release_date'] ?? 'now')->format('Y');
                    $deleteRoute = route('admin.titles.destroy', $t['id']);
                    $deleteMsg = "Are you sure you want to delete '" . addslashes($t['title']) . "'? This removes it from the mobile app catalog.";
                @endphp
                <div class="group relative flex flex-col"
                     x-data="{ touched: false }"
                     @touchstart.passive="touched = true">
                    <x-poster :url="$posterUrl" :alt="$t['title']">
                        <div class="absolute inset-0 flex flex-col items-center justify-center gap-2 bg-black/50 opacity-0 transition-opacity duration-200 ease-in-out group-hover:opacity-100"
                             :class="touched ? 'opacity-100' : ''">
                            <a href="{{ route('admin.titles.show', $t['id']) }}"
                               aria-label="View details for {{ $t['title'] }}"
                               class="inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-white/35 focus-visible:outline focus-visible:outline-2 focus-visible:outline-white">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                </svg>
                                Detail
                            </a>
                            <a href="{{ route('admin.titles.edit', $t['id']) }}"
                               aria-label="Edit {{ $t['title'] }}"
                               class="hidden inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-white/35 focus-visible:outline focus-visible:outline-2 focus-visible:outline-white">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125" />
                                </svg>
                                Edit
                            </a>
                            <button type="button"
                                    aria-label="Delete {{ $t['title'] }}"
                                    onclick="openConfirmModal('{{ $deleteRoute }}', 'Delete title', '{{ $deleteMsg }}')"
                                    class="hidden inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-rose-600/80 focus-visible:outline focus-visible:outline-2 focus-visible:outline-rose-400">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                </svg>
                                Delete
                            </button>
                        </div>
                    </x-poster>
                    <div class="mt-2 px-0.5">
                        <a href="{{ route('admin.titles.show', $t['id']) }}"
                           class="block text-xs font-semibold leading-snug text-slate-900 line-clamp-2 hover:text-red-600 transition">
                            {{ $t['title'] }}
                        </a>
                        <div class="mt-0.5 flex items-center gap-1.5">
                            <span class="text-[11px] text-slate-400">{{ $year }}</span>
                            @if (!empty($t['rating']))
                                <span class="text-slate-300">•</span>
                                <span class="flex items-center gap-0.5 text-[11px] font-medium text-amber-500">
                                    <svg class="h-2.5 w-2.5 fill-amber-500" viewBox="0 0 20 20">
                                        <path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" />
                                    </svg>
                                    {{ number_format($t['rating'], 1) }}
                                </span>
                            @endif
                        </div>
                    </div>
                </div>
            @empty
                <p class="col-span-full py-12 text-center text-xs text-slate-400">No titles currently tagged with this genre.</p>
            @endforelse
        </div>
    </div>

</div>
@endsection
