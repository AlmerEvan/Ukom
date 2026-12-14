@extends('layouts.admin', ['title' => $person['name']])

@section('content')
<div class="space-y-6">

    <!-- Top Action Bar -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.people.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $person['name'] }}</h1>
            </div>
        </div>

        <div class="flex items-center gap-2">
            <a href="{{ route('admin.people.edit', $person['id']) }}"
               class="inline-flex items-center gap-2 rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                Edit
            </a>
            <button type="button"
                    onclick="openConfirmModal('{{ route('admin.people.destroy', $person['id']) }}', 'Delete Person', 'Are you sure you want to delete \'{{ addslashes($person['name']) }}\'?')"
                    class="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
                Delete
            </button>
        </div>
    </div>

    <!-- Profile Information Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="space-y-4">
            <div class="flex flex-wrap items-center gap-2">
                <h2 class="text-2xl font-black text-slate-900">{{ $person['name'] }}</h2>
                <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-700 capitalize">
                    {{ ucfirst(implode(', ', (array) ($person['role_type'] ?? ['actor']))) }}
                </span>
            </div>

            @if(!empty($person['birth_year']))
                <p class="text-xs text-slate-500">
                    Birth year: <span class="font-semibold text-slate-700">{{ $person['birth_year'] }}</span>
                </p>
            @endif

            <div class="border-t border-slate-100 pt-4">
                <p class="text-sm leading-relaxed text-slate-600">
                    {{ $person['short_bio'] ?? 'No extended biography provided.' }}
                </p>
            </div>
        </div>
    </div>

    <!-- Filmography -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="mb-5 flex items-center justify-between">
            <h3 class="text-sm font-bold text-slate-900">Filmography</h3>
            <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-700">
                {{ count($filmography) }} credits
            </span>
        </div>

        <div class="grid grid-cols-2 gap-4 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-5 xl:grid-cols-6">
            @forelse ($filmography as $film)
                @php
                    $year = \Carbon\Carbon::parse($film['release_date'] ?? 'now')->format('Y');
                @endphp
                <div class="group relative flex flex-col"
                     x-data="{ touched: false }"
                     @touchstart.passive="touched = true">
                    <x-poster :url="$film['poster_url'] ?? null" :alt="$film['title']">
                        <div class="absolute inset-0 flex items-center justify-center bg-black/50 opacity-0 transition-opacity duration-200 ease-in-out group-hover:opacity-100"
                             :class="touched ? 'opacity-100' : ''">
                            <a href="{{ route('admin.titles.show', $film['id']) }}"
                               aria-label="View details for {{ $film['title'] }}"
                               class="inline-flex items-center gap-1.5 rounded-full bg-white/20 px-3 py-1.5 text-xs font-semibold text-white backdrop-blur-sm transition hover:bg-white/35 focus-visible:outline focus-visible:outline-2 focus-visible:outline-white">
                                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                </svg>
                                Detail
                            </a>
                        </div>
                    </x-poster>
                    <div class="mt-2 px-0.5">
                        <a href="{{ route('admin.titles.show', $film['id']) }}"
                           class="block text-xs font-semibold leading-snug text-slate-900 line-clamp-2 hover:text-red-600 transition">
                            {{ $film['title'] }}
                        </a>
                        <div class="mt-0.5 flex items-center gap-1.5">
                            <span class="text-[11px] text-slate-400">{{ $year }}</span>
                            @if (!empty($film['rating']))
                                <span class="text-slate-300">•</span>
                                <span class="text-[11px] font-medium text-amber-500">{{ number_format($film['rating'], 1) }}</span>
                            @endif
                        </div>
                    </div>
                </div>
            @empty
                <p class="col-span-full py-12 text-center text-xs text-slate-400">No active titles associated with this talent yet.</p>
            @endforelse
        </div>
    </div>

</div>
@endsection
