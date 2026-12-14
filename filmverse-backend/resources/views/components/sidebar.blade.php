<aside id="admin-sidebar"
       class="fixed inset-y-0 left-0 z-40 flex w-64 flex-col border-r border-slate-200 bg-white transition-transform duration-300 ease-in-out lg:static lg:translate-x-0"
       :class="sidebarOpen ? 'translate-x-0' : '-translate-x-full lg:translate-x-0'">

    <!-- Sidebar Brand Header -->
    <div class="flex h-16 items-center justify-between border-b border-slate-100 px-6">
        <a href="{{ route('admin.dashboard') }}" class="flex w-full items-center justify-center text-center" aria-label="FilmVerse Admin">
            <x-brand-logo size="xl" />
        </a>

        <!-- Mobile close button -->
        <button @click="sidebarOpen = false" class="text-slate-400 hover:text-slate-600 lg:hidden">
            <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
            </svg>
        </button>
    </div>

    <!-- Navigation Scroll Area -->
    <div class="flex-1 overflow-y-auto px-4 py-4 space-y-5">

        <!-- Group: Main -->
        <div>
            <p class="px-3 text-sm font-semibold text-[#475569] mb-2">Main</p>
            <div class="space-y-1">
                <a href="{{ route('admin.dashboard') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.dashboard') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.dashboard') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6A2.25 2.25 0 016 3.75h2.25A2.25 2.25 0 0110.5 6v2.25a2.25 2.25 0 01-2.25 2.25H6a2.25 2.25 0 01-2.25-2.25V6zM3.75 15.75A2.25 2.25 0 016 13.5h2.25a2.25 2.25 0 012.25 2.25V18a2.25 2.25 0 01-2.25 2.25H6A2.25 2.25 0 013.75 18v-2.25zM13.5 6a2.25 2.25 0 012.25-2.25H18A2.25 2.25 0 0120.25 6v2.25A2.25 2.25 0 0118 10.5h-2.25a2.25 2.25 0 01-2.25-2.25V6zM13.5 15.75a2.25 2.25 0 012.25-2.25H18a2.25 2.25 0 012.25 2.25V18A2.25 2.25 0 0118 20.25h-2.25A2.25 2.25 0 0113.5 18v-2.25z" />
                    </svg>
                    <span>Dashboard</span>
                </a>
            </div>
        </div>

        <!-- Group: Content catalog -->
        <div>
            <p class="px-3 text-sm font-semibold text-[#475569] mb-2">Content catalog</p>
            <div class="space-y-1">

                <!-- Titles & Films — Expandable Submenu -->
                @php
                    $isTitlesActive = request()->routeIs('admin.titles.*');
                    $currentCategory = strtoupper(request()->query('category', $category ?? ($title['category'] ?? '')));
                    $titlesOpen = $isTitlesActive;
                @endphp
                <div x-data="{ open: {{ $titlesOpen ? 'true' : 'false' }} }">
                    <!-- Parent menu item -->
                    <button type="button"
                            @click="open = !open"
                            class="flex w-full items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ $isTitlesActive ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                        <div class="flex items-center gap-3">
                            <svg class="h-5 w-5 {{ $isTitlesActive ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M3.375 19.5h17.25m-17.25 0a1.125 1.125 0 01-1.125-1.125M3.375 19.5h1.5C5.474 19.5 6 18.974 6 18.375m1.5 1.125V18.375m0 0a1.125 1.125 0 011.125-1.125h3.75m-4.875 1.125H3.375m17.25 0a1.125 1.125 0 001.125-1.125M20.625 19.5h-1.5c-.6 0-1.125-.526-1.125-1.125m-1.5 1.125V18.375m0 0a1.125 1.125 0 00-1.125-1.125h-3.75m4.875 1.125h-1.5M6 18.375V5.625C6 5.004 6.526 4.5 7.125 4.5h9.75c.6 0 1.125.504 1.125 1.125v12.75" />
                            </svg>
                            <span>Titles & films</span>
                        </div>
                        <svg class="h-4 w-4 text-slate-400 transition-transform duration-200"
                             :class="open ? 'rotate-90' : ''"
                             fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
                        </svg>
                    </button>

                    <!-- Submenu items -->
                    <div x-show="open"
                         x-collapse
                         x-cloak
                         class="mt-1 space-y-0.5 pl-8">
                        <a href="{{ route('admin.titles.index', ['category' => 'FILM']) }}"
                           class="flex items-center rounded-lg px-3 py-2 text-sm font-medium transition {{ $isTitlesActive && $currentCategory === 'FILM' ? 'bg-red-50 text-red-600 font-semibold' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900' }}">
                            Movies
                        </a>
                        <a href="{{ route('admin.titles.index', ['category' => 'SERIES']) }}"
                           class="flex items-center rounded-lg px-3 py-2 text-sm font-medium transition {{ $isTitlesActive && $currentCategory === 'SERIES' ? 'bg-red-50 text-red-600 font-semibold' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900' }}">
                            Series
                        </a>
                        <a href="{{ route('admin.titles.index', ['category' => 'ANIMATION']) }}"
                           class="flex items-center rounded-lg px-3 py-2 text-sm font-medium transition {{ $isTitlesActive && $currentCategory === 'ANIMATION' ? 'bg-red-50 text-red-600 font-semibold' : 'text-slate-500 hover:bg-slate-50 hover:text-slate-900' }}">
                            Animations
                        </a>
                    </div>
                </div>

                <!-- Featured & Trending Curation -->
                <a href="{{ route('admin.featured.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.featured.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.featured.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15.362 5.214A8.252 8.252 0 0112 21 8.25 8.25 0 016.038 7.048 8.287 8.287 0 009 9.6a8.983 8.983 0 013.361-6.867 8.21 8.21 0 003 2.48z" />
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 18a3.75 3.75 0 00.495-7.467 5.99 5.99 0 00-1.925 3.546 5.974 5.974 0 01-2.133-1A3.75 3.75 0 0012 18z" />
                    </svg>
                    <span>Featured & trending</span>
                </a>

                <!-- Genres -->
                <a href="{{ route('admin.genres.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.genres.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.genres.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M9.568 3H5.25A2.25 2.25 0 003 5.25v4.318c0 .597.237 1.17.659 1.591l9.581 9.581c.699.699 1.78.872 2.607.33a18.095 18.095 0 005.223-5.223c.542-.827.369-1.908-.33-2.607L11.16 3.66A2.25 2.25 0 009.568 3z" />
                        <path stroke-linecap="round" stroke-linejoin="round" d="M6 6h.008v.008H6V6z" />
                    </svg>
                    <span>Genres</span>
                </a>

                <!-- People (Cast & Crew) -->
                <a href="{{ route('admin.people.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.people.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.people.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15 19.128a9.38 9.38 0 002.625.372 9.337 9.337 0 004.121-.952 4.125 4.125 0 00-7.533-2.493M15 19.128v-.003c0-1.113-.285-2.16-.786-3.07M15 19.128v.106A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766l-.001-.109a6.375 6.375 0 0111.964-3.07M12 6.375a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zm8.25 2.25a2.625 2.625 0 11-5.25 0 2.625 2.625 0 015.25 0z" />
                    </svg>
                    <span>Cast & directors</span>
                </a>

                <!-- Film Submissions -->
                @php
                    $pendingFilmSubCount = \App\Models\FilmSubmission::where('status', 'pending')->count()
                        + \App\Models\FilmSubmission::where('removal_status', 'pending')->count();
                @endphp
                <a href="{{ route('admin.film-submissions.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.film-submissions.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.film-submissions.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M3.375 19.5h17.25m-17.25 0a1.125 1.125 0 01-1.125-1.125M3.375 19.5h1.5C5.474 19.5 6 18.974 6 18.375m1.5 1.125V18.375m0 0a1.125 1.125 0 011.125-1.125h3.75m-4.875 1.125H3.375m17.25 0a1.125 1.125 0 001.125-1.125M20.625 19.5h-1.5c-.6 0-1.125-.526-1.125-1.125m-1.5 1.125V18.375m0 0a1.125 1.125 0 00-1.125-1.125h-3.75m4.875 1.125h-1.5M6 18.375V5.625C6 5.004 6.526 4.5 7.125 4.5h9.75c.6 0 1.125.504 1.125 1.125v12.75" />
                        </svg>
                        <span>Film Submissions</span>
                    </div>
                    @if($pendingFilmSubCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $pendingFilmSubCount }}
                        </span>
                    @endif
                </a>
            </div>
        </div>

        <!-- Group: Directory -->
        <div>
            <p class="px-3 text-sm font-semibold text-[#475569] mb-2">Directory</p>
            <div class="space-y-1">
                <!-- Cinemas & studios -->
                <a href="{{ route('admin.cinemas.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.cinemas.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.cinemas.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 21h16.5M4.5 3h15M5.25 3v18m13.5-18v18M9 6.75h1.5m-1.5 3h1.5m-1.5 3h1.5m3-6H15m-1.5 3H15m-1.5 3H15M9 21v-3.375c0-.621.504-1.125 1.125-1.125h3.75c.621 0 1.125.504 1.125 1.125V21" />
                    </svg>
                    <span>Cinemas & studios</span>
                </a>

            </div>
        </div>

                <!-- Cinema Applications -->
                @php
                    $pendingApplicationsCount = \App\Models\CinemaApplication::pending()->count();
                @endphp
                <a href="{{ route('admin.cinema-applications.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.cinema-applications.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.cinema-applications.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 002.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 00-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 00.75-.75 2.25 2.25 0 00-.1-.664m-5.8 0A2.251 2.251 0 0113.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25zM6.75 12h.008v.008H6.75V12zm0 3h.008v.008H6.75V15zm0 3h.008v.008H6.75V18z" />
                        </svg>
                        <span>Cinema Applications</span>
                    </div>
                    @if($pendingApplicationsCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $pendingApplicationsCount }}
                        </span>
                    @endif
                </a>

        <!-- Group: Audience & activity -->
        <div>
            <p class="px-3 text-sm font-semibold text-[#475569] mb-2">Audience & activity</p>
            <div class="space-y-1">
                <!-- Mobile Users -->
                <a href="{{ route('admin.users.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.users.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.users.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M18 18.72a9.094 9.094 0 003.741-.479 3 3 0 00-4.682-2.72m.94 3.198l.001.031c0 .225-.012.447-.037.666A11.944 11.944 0 0112 21c-2.17 0-4.207-.576-5.963-1.584A6.062 6.062 0 016 18.719m12 0a5.971 5.971 0 00-.941-3.197m0 0A5.995 5.995 0 0012 12.75a5.995 5.995 0 00-5.058 2.772m0 0a3 3 0 00-4.681 2.72 8.986 8.986 0 003.74.477m.94-3.197a5.971 5.971 0 00-.94 3.197M15 6.75a3 3 0 11-6 0 3 3 0 016 0zm6 3a2.25 2.25 0 11-4.5 0 2.25 2.25 0 014.5 0zm-13.5 0a2.25 2.25 0 11-4.5 0 2.25 2.25 0 014.5 0z" />
                    </svg>
                    <span>App users</span>
                </a>

                <!-- Bookings & payments -->
                @php
                    $pendingBookingsCount = \App\Models\Booking::where('status', 'PENDING')->count();
                @endphp
                <a href="{{ route('admin.bookings.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.bookings.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.bookings.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M16.5 6v.75m0 3v.75m0 3v.75m0 3V18m-9-5.25h5.25M7.5 15h3M3.375 5.25c-.621 0-1.125.504-1.125 1.125v3.026a2.999 2.999 0 010 5.198v3.026c0 .621.504 1.125 1.125 1.125h17.25c.621 0 1.125-.504 1.125-1.125v-3.026a2.999 2.999 0 010-5.198V6.375c0-.621-.504-1.125-1.125-1.125H3.375z" />
                        </svg>
                        <span>Bookings & payments</span>
                    </div>
                    @if($pendingBookingsCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $pendingBookingsCount }}
                        </span>
                    @endif
                </a>

                <!-- Films in Cinema (verifikasi film baru + kontrol tayang) -->
                @php
                    $unverifiedTitlesCount = \App\Models\Title::where('is_verified', false)->count();
                @endphp
                <a href="{{ route('admin.cinema-catalog.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.cinema-catalog.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.cinema-catalog.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 3.75v16.5M7.5 3.75v16.5M12 3.75v16.5M16.5 3.75v16.5M21 3.75v16.5M2.25 9h19.5M2.25 15h19.5" />
                        </svg>
                        <span>Films in Cinema</span>
                    </div>
                    @if($unverifiedTitlesCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $unverifiedTitlesCount }}
                        </span>
                    @endif
                </a>
                <!-- Refund requests -->
                @php
                    $pendingRefundCount = \App\Models\Booking::where('refund_status', 'requested')->count();
                @endphp
                <a href="{{ route('admin.refunds.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.refunds.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.refunds.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M9 15L3 9m0 0l6-6M3 9h12a6 6 0 010 12h-3" />
                        </svg>
                        <span>Refund requests</span>
                    </div>
                    @if($pendingRefundCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $pendingRefundCount }}
                        </span>
                    @endif
                </a>

                <!-- E-tickets -->
                <a href="{{ route('admin.tickets.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.tickets.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.tickets.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 4.5h6.75v6.75H3.75zM13.5 4.5h6.75v6.75H13.5zM3.75 12.75h6.75v6.75H3.75zM13.5 12.75h6.75v6.75H13.5z" />
                    </svg>
                    <span>E-tickets</span>
                </a>

                <!-- Review moderation -->
                @php
                    $hiddenReviewsCount = \App\Models\Review::where('is_hidden', true)->count();
                @endphp
                <a href="{{ route('admin.reviews.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.reviews.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.reviews.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M7.5 8.25h9m-9 3H12m-9.75 1.51c0 1.6 1.123 2.994 2.707 3.227 1.087.16 2.185.283 3.293.369V21l4.076-4.076a1.526 1.526 0 011.037-.443 48.282 48.282 0 005.68-.494c1.584-.233 2.707-1.626 2.707-3.228V6.741c0-1.602-1.123-2.995-2.707-3.228A48.394 48.394 0 0012 3c-2.392 0-4.744.175-7.043.513C3.373 3.746 2.25 5.14 2.25 6.741v6.018z" />
                        </svg>
                        <span>Review moderation</span>
                    </div>
                    @if($hiddenReviewsCount > 0)
                        <span class="rounded-full bg-slate-200 px-2 py-0.5 text-[11px] font-bold text-slate-600">
                            {{ $hiddenReviewsCount }}
                        </span>
                    @endif
                </a>

                <!-- Comment moderation -->
                <a href="{{ route('admin.comments.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.comments.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.comments.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M8.625 9.75h6.75m-6.75 3h4.125m8.25 3.75c0 1.243-1.008 2.25-2.25 2.25h-3.75L15 21l-3.375-2.25H6.375a2.25 2.25 0 01-2.25-2.25V6.75a2.25 2.25 0 012.25-2.25h12a2.25 2.25 0 012.25 2.25v9z" />
                    </svg>
                    <span>Comments</span>
                </a>

                <!-- Custom lists -->
                @php
                    $reportedListsCount = \App\Models\CustomList::has('reports')->count();
                @endphp
                <a href="{{ route('admin.lists.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.lists.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.lists.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 6.75h12M8.25 12h12m-12 5.25h12M3.75 6.75h.008v.008H3.75V6.75zm0 5.25h.008v.008H3.75V12zm0 5.25h.008v.008H3.75v-.008z" />
                        </svg>
                        <span>Custom lists</span>
                    </div>
                    @if($reportedListsCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $reportedListsCount }}
                        </span>
                    @endif
                </a>

                <!-- User reports moderation -->
                @php
                    $openReportsCount = \App\Models\UserReport::where('status', 'open')->count();
                @endphp
                <a href="{{ route('admin.reports.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.reports.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.reports.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                        </svg>
                        <span>User reports</span>
                    </div>
                    @if($openReportsCount > 0)
                        <span class="rounded-full bg-amber-500 px-2 py-0.5 text-[11px] font-bold text-white shadow-2xs">
                            {{ $openReportsCount }}
                        </span>
                    @endif
                </a>

                <!-- Social graph -->
                @php
                    $pendingFollowCount = \App\Models\UserFollow::where('status', 'pending')->count();
                @endphp
                <a href="{{ route('admin.social.index') }}"
                   class="flex items-center justify-between rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.social.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <div class="flex items-center gap-3">
                        <svg class="h-5 w-5 {{ request()->routeIs('admin.social.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M13.19 8.688a4.5 4.5 0 011.242 7.244l-4.5 4.5a4.5 4.5 0 01-6.364-6.364l1.757-1.757m13.35-.622l1.757-1.757a4.5 4.5 0 00-6.364-6.364l-4.5 4.5a4.5 4.5 0 001.242 7.244" />
                        </svg>
                        <span>Social graph</span>
                    </div>
                    @if($pendingFollowCount > 0)
                        <span class="rounded-full bg-slate-200 px-2 py-0.5 text-[11px] font-bold text-slate-600">
                            {{ $pendingFollowCount }}
                        </span>
                    @endif
                </a>

                <!-- Announcements -->
                <a href="{{ route('admin.announcements.index') }}"
                   class="flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition {{ request()->routeIs('admin.announcements.*') ? 'bg-red-50 text-red-600 font-semibold shadow-xs' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900' }}">
                    <svg class="h-5 w-5 {{ request()->routeIs('admin.announcements.*') ? 'text-red-600' : 'text-slate-400' }}" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M10.34 15.84c-.688-.06-1.386-.09-2.09-.09H7.5a4.5 4.5 0 110-9h.75c.704 0 1.402-.03 2.09-.09m0 9.18c.253.962.584 1.892.985 2.783.247.55.06 1.21-.463 1.511l-.657.38c-.551.318-1.26.117-1.527-.461a20.845 20.845 0 01-1.44-4.282m3.102.069a18.03 18.03 0 01-.59-4.59c0-1.586.205-3.124.59-4.59m0 9.18a23.848 23.848 0 018.835 2.535M10.34 6.66a23.847 23.847 0 008.835-2.535m0 0A23.74 23.74 0 0018.795 3m.38 1.125a23.91 23.91 0 011.014 5.395m-1.014 8.855c-.118.38-.245.754-.38 1.125m.38-1.125a23.91 23.91 0 001.014-5.395m0-3.46c.495.413.811 1.035.811 1.73 0 .695-.316 1.317-.811 1.73m0-3.46a24.347 24.347 0 010 3.46" />
                    </svg>
                    <span>Announcements</span>
                </a>

            </div>
        </div>

    </div>

</aside>
