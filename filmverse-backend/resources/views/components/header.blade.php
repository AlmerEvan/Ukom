<header class="sticky top-0 z-30 flex h-16 w-full items-center justify-between border-b border-slate-200 bg-white/95 px-4 sm:px-6 backdrop-blur-md">
    <!-- Left: Hamburger (mobile) and Breadcrumb -->
    <div class="flex items-center gap-3 sm:gap-4">
        <!-- Sidebar Toggle (Mobile Drawer) -->
        <button type="button"
                @click="sidebarOpen = !sidebarOpen"
                class="rounded-lg p-2 text-slate-500 hover:bg-slate-100 hover:text-slate-700 focus:outline-hidden lg:hidden"
                aria-label="Toggle navigation menu">
            <svg class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5" />
            </svg>
        </button>

        <!-- Breadcrumb / Page Context -->
        <nav aria-label="Breadcrumb" class="hidden sm:flex items-center gap-2 text-sm text-slate-500">
            <a href="{{ route('admin.dashboard') }}" class="font-medium text-slate-400 hover:text-slate-700 transition">
                FilmVerse
            </a>
            <svg class="h-4 w-4 text-slate-300 shrink-0" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
            </svg>
            <span class="font-semibold text-slate-900">{{ $title ?? 'Dashboard' }}</span>
        </nav>
    </div>

    <!-- Right: Admin Profile Avatar & Interactive Dropdown Popup -->
    <div class="relative" x-data="{ open: false }">
        <!-- Avatar Button (Circle ±40px, Initial 'A', Dark background, Thin hover/focus ring) -->
        <button type="button"
                @click="open = !open"
                @keydown.escape.window="open = false"
                :aria-expanded="open"
                aria-haspopup="true"
                aria-label="Open account menu"
                class="flex h-10 w-10 items-center justify-center rounded-full bg-slate-900 text-sm font-bold text-white shadow-xs transition hover:ring-2 hover:ring-slate-400/40 focus:outline-none focus:ring-0 focus:ring-offset-0 cursor-pointer">
            A
        </button>

        <!-- Profile Dropdown Popup -->
        <div x-show="open"
             @click.outside="open = false"
             x-cloak
             class="absolute right-0 mt-2 w-60 rounded-xl border border-slate-200 bg-white p-4 shadow-lg z-50">
            <!-- User Information -->
            <div class="text-left">
                <p class="text-sm font-semibold text-slate-900">Admin</p>
                <p class="mt-0.5 text-xs text-slate-500 truncate" title="{{ session('admin_user.email', config('admin.email', 'admin@filmverse.com')) }}">
                    {{ session('admin_user.email', config('admin.email', 'admin@filmverse.com')) }}
                </p>
            </div>

            <!-- Thin Divider -->
            <div class="my-3 border-t border-slate-200"></div>

            <!-- Logout Button Form -->
            <form action="{{ route('admin.logout') }}" method="POST" class="w-full">
                @csrf
                <button type="submit"
                        class="group flex w-full items-center gap-2.5 rounded-lg px-2.5 py-2 text-xs font-semibold text-slate-700 transition hover:bg-rose-50 hover:text-rose-600 focus:outline-hidden focus:bg-rose-50 focus:text-rose-600">
                    <svg class="h-4 w-4 text-slate-400 group-hover:text-rose-600 transition" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 9V5.25A2.25 2.25 0 0013.5 3h-6a2.25 2.25 0 00-2.25 2.25v13.5A2.25 2.25 0 007.5 21h6a2.25 2.25 0 002.25-2.25V15m3 0l3-3m0 0l-3-3m3 3H9" />
                    </svg>
                    <span>Logout</span>
                </button>
            </form>
        </div>
    </div>
</header>
