@extends('layouts.admin', ['title' => 'Cinemas & Studios'])

@section('content')
<div class="space-y-6">

    <!-- Header -->
    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">Cinemas & Studios</h1>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Cinemas</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['cinemas']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Studios</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['studios']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Seats configured</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['seats']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Showtimes today</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['showtimes_today']) }}</p>
        </div>
    </div>

    <!-- Search & City Filter -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.cinemas.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search cinemas by name, city, or address..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <select name="city" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All cities</option>
                    @foreach($cities as $option)
                        <option value="{{ $option }}" {{ request('city') === $option ? 'selected' : '' }}>{{ $option }}</option>
                    @endforeach
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->filled('search') || request()->filled('city'))
                    <a href="{{ route('admin.cinemas.index') }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Cinemas Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Cinema</th>
                        <th class="py-3.5 px-3 font-semibold">Provider</th>
                        <th class="py-3.5 px-3 font-semibold">Owner</th>
                        <th class="py-3.5 px-3 font-semibold">City</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Studios</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Seats</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($cinemas as $cinema)
                        <tr class="hover:bg-slate-50 transition group">
                            <td class="py-3 pl-6 pr-3">
                                <div class="flex items-center gap-2.5">
                                    <span class="inline-flex h-10 w-10 shrink-0 items-center justify-center overflow-hidden rounded-xl bg-slate-100 text-slate-400">
                                        @if($cinema->photo_url)
                                            <img src="{{ $cinema->photo_url }}" alt="" class="h-full w-full object-cover">
                                        @else
                                            <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="1.8" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M6 20.25h12m-7.5-3v3m3-3v3m-10.125-3h17.25c.621 0 1.125-.504 1.125-1.125V4.875c0-.621-.504-1.125-1.125-1.125H4.125C3.504 3.75 3 4.254 3 4.875v11.25c0 .621.504 1.125 1.125 1.125z" />
                                            </svg>
                                        @endif
                                    </span>
                                    <div>
                                        <a href="{{ route('admin.cinemas.show', $cinema->id) }}"
                                           class="font-bold text-slate-900 group-hover:text-red-600 transition line-clamp-1">
                                            {{ $cinema->name }}
                                        </a>
                                        <p class="text-[10px] text-slate-400 line-clamp-1">{{ $cinema->address ?: 'No address on file' }}</p>
                                    </div>
                                </div>
                            </td>

                            <td class="py-3 px-3 text-slate-600 font-medium">
                                {{ $cinema->provider?->name ?? '—' }}
                            </td>

                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $cinema->owner?->name ?? 'No owner' }}</p>
                                <p class="text-[10px] text-slate-400 line-clamp-1">{{ $cinema->owner?->email ?? '—' }}</p>
                            </td>

                            <td class="py-3 px-3 text-slate-600 font-medium">
                                {{ $cinema->city ?: '—' }}
                            </td>

                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ $cinema->studios_count }}
                            </td>

                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ number_format((int) ($cinema->seats_total ?? 0)) }}
                            </td>

                            <td class="py-3 pl-3 pr-6 text-right">
                                <a href="{{ route('admin.cinemas.show', $cinema->id) }}"
                                   title="View cinema details"
                                   class="inline-flex rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                    </svg>
                                </a>

                                <button type="button"
                                        onclick="openConfirmModal('{{ route('admin.cinemas.destroy', $cinema->id) }}', 'Delete Cinema', 'Delete {{ addslashes($cinema->name) }}? Its studios, seats and showtimes will be removed. Cinemas with bookings cannot be deleted.')"
                                        title="Delete cinema"
                                        class="inline-flex rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                    </svg>
                                </button>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="7" class="py-12 text-center text-slate-400">No cinemas found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($cinemas->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $cinemas->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
