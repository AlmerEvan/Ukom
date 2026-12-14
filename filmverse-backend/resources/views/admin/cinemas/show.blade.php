@extends('layouts.admin', ['title' => 'Cinema: ' . $cinema->name])

@section('content')
<div class="space-y-6">

    <!-- Top Action Bar -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.cinemas.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $cinema->name }}</h1>
            </div>
        </div>
    </div>

    <!-- Cinema Info Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="flex flex-col gap-6 sm:flex-row sm:items-start">
            <div class="flex h-24 w-24 shrink-0 items-center justify-center overflow-hidden rounded-2xl bg-slate-100 text-slate-400 mx-auto sm:mx-0">
                @if($cinema->photo_url)
                    <img src="{{ $cinema->photo_url }}" alt="" class="h-full w-full object-cover">
                @else
                    <svg class="h-8 w-8" fill="none" viewBox="0 0 24 24" stroke-width="1.8" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M6 20.25h12m-7.5-3v3m3-3v3m-10.125-3h17.25c.621 0 1.125-.504 1.125-1.125V4.875c0-.621-.504-1.125-1.125-1.125H4.125C3.504 3.75 3 4.254 3 4.875v11.25c0 .621.504 1.125 1.125 1.125z" />
                    </svg>
                @endif
            </div>

            <div class="grid flex-1 grid-cols-1 gap-4 sm:grid-cols-2">
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Address</p>
                    <p class="mt-1 text-xs font-medium text-slate-700">{{ $cinema->address ?: '—' }}</p>
                </div>
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Phone</p>
                    <p class="mt-1 text-xs font-medium text-slate-700">{{ $cinema->phone ?: '—' }}</p>
                </div>
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Provider</p>
                    <p class="mt-1 text-xs font-medium text-slate-700">{{ $cinema->provider?->name ?? '—' }}</p>
                </div>
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Owner account</p>
                    @if($cinema->owner)
                        <a href="{{ route('admin.users.show', $cinema->owner->id) }}"
                           class="mt-1 inline-block text-xs font-semibold text-red-600 hover:text-red-700">
                            {{ $cinema->owner->name }} · {{ $cinema->owner->email }}
                        </a>
                    @else
                        <p class="mt-1 text-xs font-medium text-slate-700">No owner linked</p>
                    @endif
                </div>
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Coordinates</p>
                    <p class="mt-1 text-xs font-medium text-slate-700">
                        @if($cinema->latitude && $cinema->longitude)
                            {{ number_format($cinema->latitude, 5) }}, {{ number_format($cinema->longitude, 5) }}
                        @else
                            —
                        @endif
                    </p>
                </div>
                <div>
                    <p class="text-[11px] font-semibold text-slate-400">Cinema ID</p>
                    <p class="mt-1 text-xs font-mono text-slate-500">{{ $cinema->id }}</p>
                </div>
            </div>
        </div>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Studios</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['studios']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Seats</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['seats']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Showtimes</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['showtimes']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Bookings</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['bookings']) }}</p>
        </div>
    </div>

    <!-- Studios -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="border-b border-slate-100 px-6 py-4">
            <h2 class="text-sm font-bold text-slate-900">Studios</h2>
        </div>
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Studio</th>
                        <th class="py-3.5 px-3 font-semibold">Type</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Capacity</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Seats configured</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Layout</th>
                        <th class="py-3.5 pl-3 pr-6 font-semibold text-center">Showtimes</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($studios as $studio)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3 font-bold text-slate-900">{{ $studio->name }}</td>
                            <td class="py-3 px-3">
                                <span class="inline-flex rounded-lg bg-slate-100 px-2 py-0.5 text-[11px] font-semibold text-slate-700">
                                    {{ ucfirst($studio->type ?: 'regular') }}
                                </span>
                            </td>
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">{{ number_format((int) $studio->capacity) }}</td>
                            <td class="py-3 px-3 text-center font-semibold {{ $studio->seats_count < (int) $studio->capacity ? 'text-amber-600' : 'text-slate-800' }}">
                                {{ number_format($studio->seats_count) }}
                            </td>
                            <td class="py-3 px-3 text-center text-slate-600">
                                {{ $studio->total_rows ? $studio->total_rows . ' × ' . $studio->total_cols : '—' }}
                            </td>
                            <td class="py-3 pl-3 pr-6 text-center font-semibold text-slate-800">{{ $studio->showtimes_count }}</td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-10 text-center text-slate-400">No studios configured for this cinema yet.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>
    </div>

    <!-- Recent Showtimes -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="border-b border-slate-100 px-6 py-4">
            <h2 class="text-sm font-bold text-slate-900">Showtime schedule</h2>
            <p class="mt-0.5 text-[11px] font-medium text-slate-400">Latest 50 showtimes created by the cinema owner.</p>
        </div>
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Film</th>
                        <th class="py-3.5 px-3 font-semibold">Studio</th>
                        <th class="py-3.5 px-3 font-semibold">Date &amp; time</th>
                        <th class="py-3.5 px-3 font-semibold">Language</th>
                        <th class="py-3.5 px-3 font-semibold">Price</th>
                        <th class="py-3.5 pl-3 pr-6 font-semibold text-center">Status</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($showtimes as $showtime)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                <div class="flex items-center gap-2.5">
                                    <span class="inline-flex h-10 w-7 shrink-0 items-center justify-center overflow-hidden rounded bg-slate-100 text-slate-400">
                                        @if($showtime->title?->poster_url)
                                            <img src="{{ $showtime->title->poster_url }}" alt="" class="h-full w-full object-cover">
                                        @endif
                                    </span>
                                    <div>
                                        <a href="{{ $showtime->title ? route('admin.titles.show', $showtime->title->id) : '#' }}"
                                           class="font-bold text-slate-900 hover:text-red-600 transition line-clamp-1">
                                            {{ $showtime->title?->title ?? 'Removed film' }}
                                        </a>
                                        <p class="text-[10px] text-slate-400 font-mono">{{ $showtime->title_id }}</p>
                                    </div>
                                </div>
                            </td>
                            <td class="py-3 px-3 text-slate-600 font-medium">{{ $showtime->studio?->name ?? '—' }}</td>
                            <td class="py-3 px-3 text-slate-600 whitespace-nowrap">
                                {{ $showtime->start_time?->format('d M Y · H:i') ?? '—' }}
                            </td>
                            <td class="py-3 px-3 text-slate-600">{{ $showtime->language ?: '—' }}</td>
                            <td class="py-3 px-3 font-semibold text-slate-800">
                                Rp {{ number_format((int) $showtime->price, 0, ',', '.') }}
                            </td>
                            <td class="py-3 pl-3 pr-6 text-center">
                                @if($showtime->is_active)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        On sale
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span>
                                        Inactive
                                    </span>
                                @endif
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-10 text-center text-slate-400">No showtimes scheduled yet.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>
    </div>

</div>
@endsection
