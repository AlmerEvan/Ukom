@extends('layouts.admin', ['title' => 'Featured & Trending Curation'])

@section('content')
<div class="space-y-6" x-data="{
    modalOpen: false,
    targetFilm: null,
    targetStatus: '',
    searchQuery: '',
    titles: {{ Js::from($availableReplacementTitles) }},
    openModal(id, title, status) {
        this.targetFilm = { id: id, title: title };
        this.targetStatus = status;
        this.searchQuery = '';
        this.modalOpen = true;
    },
    closeModal() {
        this.modalOpen = false;
        this.targetFilm = null;
        this.targetStatus = '';
    },
    get filteredTitles() {
        let q = this.searchQuery.toLowerCase().trim();
        return this.titles.filter(t => {
            if (this.targetFilm && String(t.id) === String(this.targetFilm.id)) return false;
            if (!q) return true;
            return t.title.toLowerCase().includes(q);
        });
    },
    selectFilm(newId) {
        this.$refs.newIdInput.value = newId;
        this.$refs.replaceForm.submit();
    }
}">

    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Featured & Trending Curation</h1>
        </div>
    </div>

    <!-- Curated Sections Grid (2 Columns: Trending vs Top 10) -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-2">

        <!-- Column 1: Currently Trending Now -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                    <h2 class="text-base font-bold text-slate-900">Trending Now</h2>
                </div>
                <span class="rounded-full bg-amber-50 px-2.5 py-0.5 text-xs font-bold text-amber-700">
                    {{ $trendingCount }} Pinned
                </span>
            </div>

            <div class="flex flex-wrap gap-2 border-b border-slate-100 pb-3">
                @foreach ($categories as $key => $label)
                    <a href="{{ route('admin.featured.index', array_merge(request()->query(), ['trending_category' => $key, 'trending_search' => null, 'trending_page' => null])) }}"
                       class="rounded-lg border px-3 py-1.5 text-[11px] font-semibold transition {{ $trendingCategory === $key ? 'border-slate-900 bg-slate-900 text-white' : 'border-slate-200 bg-white text-slate-600 hover:border-slate-400' }}">
                        {{ $label }}
                    </a>
                @endforeach
            </div>

            <div class="space-y-3 pt-2">
                @forelse ($trendingTitles as $item)
                    <div class="flex items-center justify-between rounded-xl border border-slate-100 bg-slate-50/60 p-3 hover:bg-slate-50 transition">
                        <div class="flex items-center gap-3">
                            <div>
                                <p class="text-xs font-bold text-slate-900">{{ $item['title'] }}</p>
                                <p class="text-[11px] text-slate-400">
                                    Rating: {{ $item['rating'] ?? 'N/A' }} •
                                    {{ ($item['duration'] ?? 0) > 0 ? $item['duration'] . ' min' : 'N/A' }}
                                </p>
                            </div>
                        </div>

                        <form action="{{ route('admin.featured.toggle-trending', $item['id']) }}" method="POST">
                            @csrf
                            <button type="submit"
                                    class="rounded-lg border border-rose-200 bg-white px-2.5 py-1 text-[11px] font-semibold text-rose-600 hover:bg-rose-50 transition">
                                Unpin
                            </button>
                        </form>
                    </div>
                @empty
                    <div class="rounded-xl border border-dashed border-slate-200 p-6 text-center text-xs text-slate-400">
                        No titles available for Trending Now.
                    </div>
                @endforelse
            </div>

            @if ($trendingCount < 5)
                <div class="border-t border-slate-100 pt-4">
                    <h2 class="mb-3 text-base font-bold text-slate-900">Add</h2>
                    <form action="{{ route('admin.featured.index') }}" method="GET" class="flex gap-2">
                        <input type="search"
                               name="trending_search"
                               value="{{ $trendingSearch }}"
                               placeholder="Search film title..."
                               class="min-w-0 flex-1 rounded-lg border border-slate-200 bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        <button type="submit"
                                class="rounded-lg bg-slate-900 px-3 py-2 text-[11px] font-semibold text-white hover:bg-slate-800 transition">
                            Search
                        </button>
                    </form>
                    @if ($trendingSearch !== '' && $availableTrendingTitles->isNotEmpty())
                        <div class="mt-3 space-y-2">
                            @foreach ($availableTrendingTitles as $item)
                                <div class="flex items-center justify-between rounded-xl border border-slate-100 p-3">
                                    <span class="text-xs font-semibold text-slate-700">{{ $item['title'] }}</span>
                                    <form action="{{ route('admin.featured.toggle-trending', $item['id']) }}" method="POST">
                                        @csrf
                                        <button type="submit"
                                                class="rounded-lg border border-emerald-200 bg-white px-2.5 py-1 text-[11px] font-semibold text-emerald-700 hover:bg-emerald-50 transition">
                                            Add
                                        </button>
                                    </form>
                                </div>
                            @endforeach
                        </div>
                    @elseif ($trendingSearch !== '')
                        <p class="mt-3 text-xs text-slate-400">No matching titles found.</p>
                    @endif
                </div>
            @endif
        </div>

        <!-- Column 2: Currently Top 10 -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                    <h2 class="text-base font-bold text-slate-900">Top 10 Rated</h2>
                </div>
                <span class="rounded-full bg-purple-50 px-2.5 py-0.5 text-xs font-bold text-purple-700">
                    {{ $topRatedTitles->total() }} Titles
                </span>
            </div>

            <div class="flex flex-wrap gap-2 border-b border-slate-100 pb-3">
                @foreach ($categories as $key => $label)
                    <a href="{{ route('admin.featured.index', array_merge(request()->query(), ['top_category' => $key, 'top_page' => null])) }}"
                       class="rounded-lg border px-3 py-1.5 text-[11px] font-semibold transition {{ $topCategory === $key ? 'border-slate-900 bg-slate-900 text-white' : 'border-slate-200 bg-white text-slate-600 hover:border-slate-400' }}">
                        {{ $label }}
                    </a>
                @endforeach
            </div>

            <div class="space-y-3 pt-2">
                @forelse ($topRatedTitles as $item)
                    <div class="flex items-center justify-between rounded-xl border border-slate-100 bg-slate-50/60 p-3 hover:bg-slate-50 transition">
                        <div class="flex items-center gap-3">
                            <div>
                                <p class="text-xs font-bold text-slate-900">{{ $item['title'] }}</p>
                                <p class="text-[11px] text-slate-400">
                                    Rating: {{ $item['rating'] ?? 'N/A' }} •
                                    {{ ($item['duration'] ?? 0) > 0 ? $item['duration'] . ' min' : 'N/A' }}
                                </p>
                            </div>
                        </div>

                    </div>
                @empty
                    <div class="rounded-xl border border-dashed border-slate-200 p-6 text-center text-xs text-slate-400">
                        No titles available for Top 10 Rated.
                    </div>
                @endforelse
            </div>
            @if ($topRatedTitles->hasPages())
                <div class="border-t border-slate-100 pt-4">
                    {{ $topRatedTitles->links() }}
                </div>
            @endif
        </div>

        <!-- Column 3: In Cinema (NOW_PLAYING) -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                    <h2 class="text-base font-bold text-slate-900">In Cinema</h2>
                </div>
                <span class="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-bold text-emerald-700">
                    {{ $inCinemaTitles->count() }} Playing
                </span>
            </div>

            <div class="space-y-3 pt-2">
                @forelse ($inCinemaTitles as $item)
                    <div class="flex items-center justify-between rounded-xl border border-slate-100 bg-slate-50/60 p-3 hover:bg-slate-50 transition">
                        <div class="flex items-center gap-3">
                            <div>
                                <p class="text-xs font-bold text-slate-900">{{ $item['title'] }}</p>
                                <p class="text-[11px] text-slate-500 mt-0.5">
                                    Cinemas: XXI, CGV, Cinépolis
                                </p>
                            </div>
                        </div>

                        <span class="rounded-lg border border-slate-200 bg-slate-100 px-2.5 py-1 text-[11px] font-semibold text-slate-500">
                            Auto
                        </span>
                    </div>
                @empty
                    <div class="rounded-xl border border-dashed border-slate-200 p-6 text-center text-xs text-slate-400">
                        No titles currently playing in cinema.
                    </div>
                @endforelse
            </div>

            <p class="border-t border-slate-100 pt-3 text-[11px] leading-relaxed text-slate-400">
                This section is filled automatically from titles with status <span class="font-semibold text-slate-500">NOW_PLAYING</span>, so it cannot be changed here.
            </p>
        </div>

        <!-- Column 4: Coming Soon (COMING_SOON) -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-4">
            <div class="flex items-center justify-between">
                <div class="flex items-center gap-2">
                    <h2 class="text-base font-bold text-slate-900">Coming Soon</h2>
                </div>
                <span class="rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-bold text-blue-700">
                    {{ $comingSoonTitles->count() }} Upcoming
                </span>
            </div>

            <div class="space-y-3 pt-2">
                @forelse ($comingSoonTitles as $item)
                    <div class="flex items-center justify-between rounded-xl border border-slate-100 bg-slate-50/60 p-3 hover:bg-slate-50 transition">
                        <div class="flex items-center gap-3">
                            <div>
                                <p class="text-xs font-bold text-slate-900">{{ $item['title'] }}</p>
                                <p class="text-[11px] text-slate-400 mt-0.5">
                                    Release: {{ !empty($item['release_date']) ? \Carbon\Carbon::parse($item['release_date'])->format('d M Y') : 'N/A' }}
                                    @if (!empty($item['announced_at']))
                                        • Announced: {{ \Carbon\Carbon::parse($item['announced_at'])->format('d M Y') }}
                                    @endif
                                </p>
                            </div>
                        </div>

                        <button type="button"
                                @click="openModal('{{ $item['id'] }}', '{{ addslashes($item['title']) }}', 'COMING_SOON')"
                                class="rounded-lg border border-slate-200 bg-white px-2.5 py-1 text-[11px] font-semibold text-slate-700 hover:bg-slate-50 transition">
                            Change
                        </button>
                    </div>
                @empty
                    <div class="rounded-xl border border-dashed border-slate-200 p-6 text-center text-xs text-slate-400">
                        No upcoming titles found.
                    </div>
                @endforelse
            </div>
        </div>

    </div>

    <!-- Hidden Replacement Form -->
    <form method="POST" action="{{ route('admin.featured.replace-status') }}" x-ref="replaceForm">
        @csrf
        <input type="hidden" name="old_id" :value="targetFilm ? targetFilm.id : ''">
        <input type="hidden" name="new_id" x-ref="newIdInput">
        <input type="hidden" name="status" :value="targetStatus">
    </form>

    <!-- Replacement Search Modal -->
    <div x-show="modalOpen"
         x-cloak
         @keydown.escape.window="closeModal()"
         class="fixed inset-0 z-50 flex items-center justify-center p-4">
        <!-- Backdrop -->
        <div class="fixed inset-0 bg-slate-900/60 backdrop-blur-xs transition-opacity"
             @click="closeModal()"></div>

        <!-- Modal Dialog -->
        <div class="relative w-full max-w-3xl rounded-2xl bg-white p-6 shadow-2xl z-10 flex flex-col max-h-[85vh]">
            <!-- Header -->
            <div class="flex items-start justify-between border-b border-slate-100 pb-4">
                <div>
                    <h3 class="text-lg font-bold text-slate-900">Change Film</h3>
                    <p class="text-xs text-slate-500 mt-1">
                        Select replacement film for
                        <span class="font-bold text-slate-800" x-text="targetFilm ? targetFilm.title : ''"></span>
                        in
                        <span class="font-bold text-slate-800" x-text="targetStatus === 'NOW_PLAYING' ? 'In Cinema' : 'Coming Soon'"></span>
                    </p>
                </div>
                <button type="button"
                        @click="closeModal()"
                        class="rounded-lg p-1.5 text-slate-400 hover:bg-slate-100 hover:text-slate-600 transition">
                    <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                </button>
            </div>

            <!-- Search Bar -->
            <div class="pt-4 pb-3">
                <div class="relative">
                    <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                        <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                        </svg>
                    </div>
                    <input type="search"
                           x-model="searchQuery"
                           placeholder="Search film title..."
                           class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2.5 pl-9 pr-4 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
                </div>
            </div>

            <!-- Poster Grid -->
            <div class="flex-1 overflow-y-auto pr-1 py-1">
                <div class="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 gap-4" x-show="filteredTitles.length > 0">
                    <template x-for="film in filteredTitles" :key="film.id">
                        <div @click="selectFilm(film.id)"
                             class="group relative flex flex-col cursor-pointer overflow-hidden rounded-xl border border-slate-200 bg-white transition">
                            <!-- 2:3 Aspect Ratio Poster Box -->
                            <div class="relative w-full aspect-[2/3] bg-slate-100 overflow-hidden">
                                <template x-if="film.poster_url">
                                    <img :src="film.poster_url"
                                         :alt="film.title"
                                         class="h-full w-full object-cover">
                                </template>
                                <template x-if="!film.poster_url">
                                    <div class="flex h-full w-full flex-col items-center justify-center p-3 text-slate-300">
                                        <svg class="h-10 w-10 text-slate-300" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="m15.75 10.5 4.72-4.72a.75.75 0 0 1 1.28.53v11.38a.75.75 0 0 1-1.28.53l-4.72-4.72M4.5 18.75h9a2.25 2.25 0 0 0 2.25-2.25v-9A2.25 2.25 0 0 0 13.5 5.25h-9A2.25 2.25 0 0 0 2.25 7.5v9a2.25 2.25 0 0 0 2.25 2.25Z" />
                                        </svg>
                                        <span class="mt-2 text-[10px] font-medium text-slate-400">No Poster</span>
                                    </div>
                                </template>

                                <!-- Current Status Tag if assigned -->
                                <template x-if="film.cinema_status">
                                    <div class="absolute bottom-2 left-2">
                                        <span class="rounded-md px-1.5 py-0.5 text-[9px] font-semibold text-white"
                                              :class="film.cinema_status === 'NOW_PLAYING' ? 'bg-emerald-600/90' : 'bg-blue-600/90'"
                                              x-text="film.cinema_status === 'NOW_PLAYING' ? 'In Cinema' : 'Coming Soon'"></span>
                                    </div>
                                </template>

                                <!-- Hover Action Overlay -->
                                <div class="absolute inset-0 bg-slate-900/40 opacity-0 transition-opacity duration-200 group-hover:opacity-100 flex items-center justify-center">
                                    <span class="rounded-lg bg-white px-3 py-1.5 text-xs font-bold text-slate-900 shadow">
                                        Select
                                    </span>
                                </div>
                            </div>

                            <!-- Title & Year Meta -->
                            <div class="p-2.5">
                                <p class="truncate text-xs font-bold text-slate-900" x-text="film.title" :title="film.title"></p>
                                <p class="text-[10px] text-slate-400 mt-0.5" x-text="film.release_year || 'Year N/A'"></p>
                            </div>
                        </div>
                    </template>
                </div>

                <div x-show="filteredTitles.length === 0" class="py-12 text-center text-xs text-slate-400">
                    No matching films found.
                </div>
            </div>
        </div>
    </div>

</div>
@endsection
