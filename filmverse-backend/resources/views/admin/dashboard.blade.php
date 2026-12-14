@extends('layouts.admin', ['title' => 'Dashboard'])

@section('content')
<div class="space-y-6">

    <!-- Dashboard Header -->
    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">Dashboard</h1>
    </div>

    <!-- KPI Statistic Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5">
        <!-- Card 1: Total Catalog -->
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Total catalog</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ $stats['total_titles'] ?? 0 }}</p>
        </div>

        <!-- Card 2: Registered Mobile Users -->
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Mobile audience</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ $stats['total_users'] ?? 0 }}</p>
        </div>

        <!-- Card 3: Genres & Categories -->
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Taxonomy & genres</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ $stats['total_genres'] ?? 0 }}</p>
        </div>

        <!-- Card 4: Streaming & Cinemas -->
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Media providers</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ $stats['total_providers'] ?? 0 }}</p>
        </div>

        <!-- Card 5: Pending Cinema Applications -->
        @php
            $pendingApplicationsCount = \App\Models\CinemaApplication::pending()->count();
        @endphp
        <a href="{{ route('admin.cinema-applications.index', ['status' => 'pending']) }}"
           class="block rounded-2xl border p-5 shadow-2xs transition hover:shadow-md {{ $pendingApplicationsCount > 0 ? 'border-amber-300 bg-amber-50/50' : 'border-slate-200 bg-white' }}">
            <p class="text-xs font-semibold {{ $pendingApplicationsCount > 0 ? 'text-amber-700' : 'text-slate-400' }}">Pending applications</p>
            <p class="mt-2 text-3xl font-black tracking-tight {{ $pendingApplicationsCount > 0 ? 'text-amber-900' : 'text-slate-900' }}">{{ $pendingApplicationsCount }}</p>
            <p class="mt-1 text-[11px] {{ $pendingApplicationsCount > 0 ? 'text-amber-600 font-medium' : 'text-slate-400' }}">Awaiting approval</p>
        </a>
    </div>

    <!-- Pending Work Queue -->
    @php
        $queue = [
            [
                'label' => 'Film submissions',
                'count' => \App\Models\FilmSubmission::where('status', 'pending')->count()
                    + \App\Models\FilmSubmission::where('removal_status', 'pending')->count(),
                'route' => route('admin.film-submissions.index'),
                'hint'  => 'New films & removal requests',
            ],
            [
                'label' => 'Reports to review',
                'count' => \App\Models\UserReport::where('status', 'open')->count(),
                'route' => route('admin.reports.index', ['status' => 'open']),
                'hint'  => 'Reports from the app profile screen',
            ],
            [
                'label' => 'Follow requests',
                'count' => \App\Models\UserFollow::where('status', 'pending')->count(),
                'route' => route('admin.social.index', ['tab' => 'requests']),
                'hint'  => 'Waiting on private accounts',
            ],
            [
                'label' => 'Pending bookings',
                'count' => \App\Models\Booking::where('status', 'PENDING')->count(),
                'route' => route('admin.bookings.index', ['status' => 'PENDING']),
                'hint'  => 'Unpaid e-ticket orders',
            ],
            [
                'label' => 'Hidden reviews',
                'count' => \App\Models\Review::where('is_hidden', true)->count(),
                'route' => route('admin.reviews.index', ['status' => 'hidden']),
                'hint'  => 'Moderated out of the app',
            ],
            [
                'label' => 'Showtimes today',
                'count' => \App\Models\Showtime::whereDate('start_time', now()->toDateString())->count(),
                'route' => route('admin.cinemas.index'),
                'hint'  => 'Across all cinemas',
            ],
        ];
    @endphp
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="flex flex-col gap-1 sm:flex-row sm:items-center sm:justify-between mb-4">
            <div>
                <h2 class="text-base font-bold text-slate-900">Pending work queue</h2>
                <p class="text-xs text-slate-400">What needs an admin decision right now</p>
            </div>
        </div>

        <div class="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-3">
            @foreach($queue as $item)
                <a href="{{ $item['route'] }}"
                   class="flex items-center justify-between gap-3 rounded-xl border p-4 transition hover:shadow-xs {{ $item['count'] > 0 ? 'border-amber-200 bg-amber-50/40' : 'border-slate-200 bg-white' }}">
                    <div>
                        <p class="text-xs font-semibold {{ $item['count'] > 0 ? 'text-amber-800' : 'text-slate-600' }}">{{ $item['label'] }}</p>
                        <p class="mt-0.5 text-[11px] {{ $item['count'] > 0 ? 'text-amber-600' : 'text-slate-400' }}">{{ $item['hint'] }}</p>
                    </div>
                    <span class="shrink-0 rounded-full px-2.5 py-0.5 text-sm font-black {{ $item['count'] > 0 ? 'bg-amber-500 text-white' : 'bg-slate-100 text-slate-500' }}">
                        {{ number_format($item['count']) }}
                    </span>
                </a>
            @endforeach
        </div>
    </div>

    <!-- Charts Section (Grid: 2 Columns) -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <!-- Monthly Ingestion Trend (Line Chart) -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
            <div class="flex flex-col gap-1 sm:flex-row sm:items-center sm:justify-between mb-4">
                <div>
                    <h2 class="text-base font-bold text-slate-900">Catalog growth trend</h2>
                    <p class="text-xs text-slate-400">Monthly film & series additions over time</p>
                </div>
                <span class="self-start rounded-lg bg-slate-100 px-2.5 py-1 text-[11px] font-semibold text-slate-600">
                    Recent months
                </span>
            </div>
            <div class="relative h-64 w-full">
                <canvas id="trendChart"></canvas>
            </div>
        </div>

        <!-- Category Distribution (Doughnut Chart) -->
        <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
            <div class="mb-4">
                <h2 class="text-base font-bold text-slate-900">Category share</h2>
                <p class="text-xs text-slate-400">Distribution between Movies, TV Series, and Anime</p>
            </div>
            <div class="relative h-56 w-full flex items-center justify-center">
                <canvas id="categoryChart"></canvas>
            </div>
            <div class="mt-4 grid grid-cols-3 gap-2 border-t border-slate-100 pt-3 text-center text-xs">
                <div>
                    <p class="font-bold text-red-600">{{ $stats['total_movies'] }}</p>
                    <p class="text-[11px] text-slate-400">Movies</p>
                </div>
                <div>
                    <p class="font-bold text-blue-600">{{ $stats['total_series'] }}</p>
                    <p class="text-[11px] text-slate-400">Series</p>
                </div>
                <div>
                    <p class="font-bold text-emerald-600">{{ $stats['total_animations'] }}</p>
                    <p class="text-[11px] text-slate-400">Animations</p>
                </div>
            </div>
        </div>
    </div>

</div>

@push('scripts')
<script>
    document.addEventListener('DOMContentLoaded', function () {
        // Line Trend Chart
        const trendCtx = document.getElementById('trendChart');
        if (trendCtx) {
            new Chart(trendCtx, {
                type: 'line',
                data: {
                    labels: {!! json_encode($monthlyTrend['labels']) !!},
                    datasets: [{
                        label: 'Titles Added',
                        data: {!! json_encode($monthlyTrend['data']) !!},
                        borderColor: '#E50914',
                        backgroundColor: 'rgba(229, 9, 20, 0.08)',
                        fill: true,
                        tension: 0.35,
                        pointBackgroundColor: '#E50914',
                        pointBorderColor: '#FFFFFF',
                        pointBorderWidth: 2,
                        pointRadius: 4,
                        borderWidth: 2.5
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { display: false }
                    },
                    scales: {
                        x: {
                            grid: { display: false },
                            ticks: { font: { size: 11, family: 'Inter' }, color: '#94A3B8' }
                        },
                        y: {
                            grid: { color: '#F1F5F9' },
                            ticks: { font: { size: 11, family: 'Inter' }, color: '#94A3B8', stepSize: 2 },
                            beginAtZero: true
                        }
                    }
                }
            });
        }

        // Doughnut Category Chart
        const catCtx = document.getElementById('categoryChart');
        if (catCtx) {
            new Chart(catCtx, {
                type: 'doughnut',
                data: {
                    labels: {!! json_encode($categoryDistribution['labels']) !!},
                    datasets: [{
                        data: {!! json_encode($categoryDistribution['data']) !!},
                        backgroundColor: {!! json_encode($categoryDistribution['colors']) !!},
                        borderWidth: 0,
                        hoverOffset: 4
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    cutout: '70%',
                    plugins: {
                        legend: {
                            position: 'bottom',
                            labels: {
                                font: { size: 11, family: 'Inter' },
                                boxWidth: 10,
                                usePointStyle: true,
                                padding: 16
                            }
                        }
                    }
                }
            });
        }
    });
</script>
@endpush
@endsection
