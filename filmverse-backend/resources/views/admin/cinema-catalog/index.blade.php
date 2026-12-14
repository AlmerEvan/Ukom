@extends('layouts.admin', ['title' => 'Films in Cinema'])

@section('content')
<div class="space-y-6">

    @if(session('success'))
        <div class="flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-xs font-medium text-emerald-800 shadow-2xs">
            <svg class="h-4 w-4 text-emerald-600 shrink-0" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <span>{{ session('success') }}</span>
        </div>
    @endif

    @if(session('error'))
        <div class="flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-xs font-medium text-rose-800 shadow-2xs">
            <svg class="h-4 w-4 text-rose-600 shrink-0" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" />
            </svg>
            <span>{{ session('error') }}</span>
        </div>
    @endif

    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">Films in Cinema</h1>
        <p class="mt-1 text-sm text-slate-500">
            A film appears in the app's <span class="font-semibold">In Cinema</span> section only when it is verified and has at least one upcoming showtime.
        </p>
    </div>

    <!-- Filter tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        @php
            $tabs = [
                ['key' => null, 'label' => 'All films', 'count' => $counts['all'], 'active' => empty($filter) ? 'bg-slate-900 text-white' : 'text-slate-600 hover:bg-slate-100'],
                ['key' => 'unverified', 'label' => 'Waiting for data', 'count' => $counts['unverified'], 'active' => $filter === 'unverified' ? 'bg-amber-600 text-white' : 'text-slate-600 hover:bg-slate-100'],
                ['key' => 'now_playing', 'label' => 'Now in cinema', 'count' => $counts['now_playing'], 'active' => $filter === 'now_playing' ? 'bg-emerald-600 text-white' : 'text-slate-600 hover:bg-slate-100'],
                ['key' => 'hidden', 'label' => 'Not showing', 'count' => $counts['hidden'], 'active' => $filter === 'hidden' ? 'bg-slate-700 text-white' : 'text-slate-600 hover:bg-slate-100'],
            ];
        @endphp

        @foreach($tabs as $tab)
            <a href="{{ route('admin.cinema-catalog.index', $tab['key'] ? ['filter' => $tab['key']] : []) }}"
               class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $tab['active'] }}">
                <span>{{ $tab['label'] }}</span>
                <span class="rounded-full bg-black/10 px-1.5 py-0.2 text-[10px]">{{ $tab['count'] }}</span>
            </a>
        @endforeach
    </div>

    <!-- Removal requests -->
    @if($removalRequests->count() > 0)
        <div class="rounded-2xl border border-amber-200 bg-amber-50/70 shadow-2xs overflow-hidden">
            <div class="border-b border-amber-200 px-6 py-4">
                <h2 class="text-sm font-bold text-amber-900">Removal requests ({{ $removalRequests->count() }})</h2>
                <p class="text-[11px] text-amber-700">A cinema asked to stop showing these films. The film stays scheduled until you approve.</p>
            </div>
            <div class="divide-y divide-amber-100">
                @foreach($removalRequests as $request_)
                    <div class="flex flex-col gap-3 px-6 py-3 sm:flex-row sm:items-center sm:justify-between">
                        <div>
                            <p class="text-xs font-bold text-slate-800">{{ $request_->title?->title ?? $request_->title_id }}</p>
                            <p class="text-[11px] text-slate-500">{{ $request_->cinema?->name ?? '-' }} · requested {{ $request_->updated_at?->format('d M Y H:i') }}</p>
                        </div>
                        <div class="flex items-center gap-2">
                            <form action="{{ route('admin.cinema-catalog.removal.reject', $request_->id) }}" method="POST">
                                @csrf
                                <button type="submit" class="rounded-lg border border-slate-200 bg-white px-3 py-1.5 text-[11px] font-semibold text-slate-600 hover:bg-slate-50 transition">
                                    Keep showing
                                </button>
                            </form>
                            <form action="{{ route('admin.cinema-catalog.removal.approve', $request_->id) }}" method="POST">
                                @csrf
                                <button type="submit" class="rounded-lg bg-rose-600 px-3 py-1.5 text-[11px] font-semibold text-white hover:bg-rose-700 transition">
                                    Approve removal
                                </button>
                            </form>
                        </div>
                    </div>
                @endforeach
            </div>
        </div>
    @endif

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.cinema-catalog.index') }}" method="GET" class="flex gap-3">
            @if($filter)
                <input type="hidden" name="filter" value="{{ $filter }}">
            @endif
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search film title..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit" class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">Search</button>
            @if(request('search'))
                <a href="{{ route('admin.cinema-catalog.index', $filter ? ['filter' => $filter] : []) }}" class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50 transition">Reset</a>
            @endif
        </form>
    </div>

    <!-- Film list -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="bg-slate-50/70 text-[10px] uppercase tracking-wider text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Film</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Cinemas</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Upcoming showtimes</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Data</th>
                        <th class="py-3.5 px-3 text-center font-semibold">In cinema</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($titles as $title)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                <div class="flex items-center gap-3">
                                    @if($title->poster_url)
                                        <img src="{{ $title->poster_url }}" alt="" class="h-12 w-8 rounded-sm object-cover bg-slate-100">
                                    @else
                                        <div class="flex h-12 w-8 items-center justify-center rounded-sm bg-slate-100 text-[9px] text-slate-400">N/A</div>
                                    @endif
                                    <div class="min-w-0">
                                        <p class="font-bold text-slate-900 line-clamp-1">{{ $title->title }}</p>
                                        <p class="text-[10px] text-slate-400 font-mono line-clamp-1">{{ $title->id }}</p>
                                    </div>
                                </div>
                            </td>
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">{{ $title->active_cinemas_count }}</td>
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">{{ $title->active_showtimes_count }}</td>
                            <td class="py-3 px-3 text-center">
                                @if($title->is_verified)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> Verified
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-amber-50 px-2.5 py-0.5 text-[10px] font-bold text-amber-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-amber-500"></span> Needs data
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 px-3 text-center">
                                @if($title->is_now_playing)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> Showing
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span> Hidden
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    @if(!$title->is_verified)
                                        <form action="{{ route('admin.cinema-catalog.verify', $title->id) }}" method="POST">
                                            @csrf
                                            <button type="submit" title="Verify film data"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-emerald-50 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                                                </svg>
                                            </button>
                                        </form>
                                    @endif

                                    <form action="{{ route('admin.cinema-catalog.toggle-status', $title->id) }}" method="POST">
                                        @csrf
                                        <button type="submit" title="{{ $title->is_now_playing ? 'Hide from In Cinema' : 'Show in In Cinema' }}"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-amber-600 hover:bg-amber-50 transition">
                                            @if($title->is_now_playing)
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M3.98 8.223A10.477 10.477 0 001.934 12C3.226 16.338 7.244 19.5 12 19.5c.993 0 1.953-.138 2.863-.395M6.228 6.228A10.451 10.451 0 0112 4.5c4.756 0 8.773 3.162 10.065 7.498a10.523 10.523 0 01-4.293 5.774M6.228 6.228L3 3m3.228 3.228l3.65 3.65m7.894 7.894L21 21m-3.228-3.228l-3.65-3.65m0 0a3 3 0 10-4.243-4.243m4.242 4.242L9.88 9.88" />
                                                </svg>
                                            @else
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                                </svg>
                                            @endif
                                        </button>
                                    </form>

                                    <a href="{{ route('admin.titles.edit', $title->id) }}" title="Edit film data"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-900 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125" />
                                        </svg>
                                    </a>

                                    <button type="button" title="Merge this film into another"
                                            onclick="document.getElementById('mergeSourceId').value='{{ $title->id }}';document.getElementById('mergeSourceName').textContent='{{ addslashes($title->title) }}';document.getElementById('mergeForm').classList.remove('hidden');document.getElementById('mergeForm').classList.add('flex');"
                                            class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M7.5 21L3 16.5m0 0L7.5 12M3 16.5h13.5m0-13.5L21 7.5m0 0L16.5 12M21 7.5H7.5" />
                                        </svg>
                                    </button>
                                </div>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-12 text-center text-slate-400">No films found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($titles->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $titles->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>

<!-- Merge duplicate film modal -->
<div id="mergeForm" class="fixed inset-0 z-50 hidden items-center justify-center bg-slate-900/50 p-4">
    <div class="w-full max-w-md rounded-2xl bg-white p-6 shadow-xl">
        <h3 class="text-lg font-semibold text-slate-900">Merge duplicate film</h3>
        <p class="mt-1 text-sm text-slate-500">
            All reviews, favourites, showtimes and cinema submissions of
            <span id="mergeSourceName" class="font-semibold text-slate-800"></span>
            will be moved into the film you choose below, then this duplicate is deleted.
        </p>

        <form id="mergeFormElement" action="" method="POST" class="mt-4 space-y-3">
            @csrf
            <input type="hidden" id="mergeSourceId" name="source_id" value="">
            <label class="block text-[11px] font-semibold uppercase tracking-wider text-slate-500">Merge into</label>
            <select id="mergeTargetSelect" required
                    class="w-full rounded-xl border border-slate-200 bg-slate-50/50 px-3 py-2 text-sm text-slate-900 focus:border-slate-900 focus:outline-hidden">
                <option value="">Choose the master film...</option>
                @foreach($mergeOptions as $option)
                    <option value="{{ $option->id }}">{{ $option->title }} ({{ $option->id }})</option>
                @endforeach
            </select>

            <div class="flex items-center justify-end gap-3 pt-2">
                <button type="button" onclick="document.getElementById('mergeForm').classList.add('hidden');document.getElementById('mergeForm').classList.remove('flex');"
                        class="rounded-xl border border-slate-200 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 transition">
                    Cancel
                </button>
                <button type="submit"
                        class="rounded-xl bg-rose-600 px-4 py-2 text-sm font-semibold text-white hover:bg-rose-700 transition">
                    Merge films
                </button>
            </div>
        </form>
    </div>
</div>

<script>
    // Arahkan form merge ke route yang benar sesuai film sumber.
    document.getElementById('mergeFormElement').addEventListener('submit', function (event) {
        const sourceId = document.getElementById('mergeSourceId').value;
        if (!sourceId) {
            event.preventDefault();
            return;
        }
        this.action = '/admin/cinema-catalog/' + sourceId + '/merge';
    });
</script>
@endsection
