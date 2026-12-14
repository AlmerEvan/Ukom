@extends('layouts.admin', ['title' => 'User Reports'])

@section('content')
<div class="space-y-6">

    <!-- Flash Alerts -->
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

    <!-- Header -->
    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">User Reports</h1>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Open reports</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($counts['open']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Reports today</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['today']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Users with repeat reports</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['repeat']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Blocked accounts</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['banned']) }}</p>
        </div>
    </div>

    <!-- Status Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.reports.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($status) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All reports</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($status) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['all'] }}</span>
        </a>
        <a href="{{ route('admin.reports.index', ['status' => 'open']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'open' ? 'bg-amber-500 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Open</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'open' ? 'bg-white/25 text-white' : 'bg-amber-100 text-amber-800' }}">{{ $counts['open'] }}</span>
        </a>
        <a href="{{ route('admin.reports.index', ['status' => 'handled']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'handled' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Handled</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'handled' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">{{ $counts['handled'] }}</span>
        </a>
        <a href="{{ route('admin.reports.index', ['status' => 'dismissed']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'dismissed' ? 'bg-slate-700 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Dismissed</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'dismissed' ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['dismissed'] }}</span>
        </a>
    </div>

    <!-- Search & Reason Filter -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.reports.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            @if($status)
                <input type="hidden" name="status" value="{{ $status }}">
            @endif

            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search reporter or reported user by name or email..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <select name="reason" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All reasons</option>
                    @foreach($reasons as $option)
                        <option value="{{ $option }}" {{ request('reason') === $option ? 'selected' : '' }}>
                            {{ \Illuminate\Support\Str::limit(ucfirst($option), 46) }}
                        </option>
                    @endforeach
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->filled('search') || request()->filled('reason'))
                    <a href="{{ route('admin.reports.index', $status ? ['status' => $status] : []) }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Reports Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Reported user</th>
                        <th class="py-3.5 px-3 font-semibold">Reported by</th>
                        <th class="py-3.5 px-3 font-semibold">Reason</th>
                        <th class="py-3.5 px-3 font-semibold">Details</th>
                        <th class="py-3.5 px-3 font-semibold">Reported</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Status</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($reports as $report)
                        <tr class="hover:bg-slate-50 transition">
                            <!-- Reported user -->
                            <td class="py-3 pl-6 pr-3">
                                <div class="flex items-center gap-2.5">
                                    <span class="inline-flex h-8 w-8 shrink-0 items-center justify-center overflow-hidden rounded-full bg-slate-100 text-[11px] font-bold text-slate-500">
                                        @if($report->reported?->avatar_url)
                                            <img src="{{ $report->reported->avatar_url }}" alt="" class="h-full w-full object-cover">
                                        @else
                                            {{ strtoupper(substr($report->reported?->name ?? '?', 0, 1)) }}
                                        @endif
                                    </span>
                                    <div>
                                        <a href="{{ $report->reported ? route('admin.users.show', $report->reported->id) : '#' }}"
                                           class="font-bold text-slate-900 hover:text-red-600 transition line-clamp-1">
                                            {{ $report->reported?->name ?? 'Deleted user' }}
                                        </a>
                                        <p class="text-[10px] text-slate-400 line-clamp-1">{{ $report->reported?->email ?? '-' }}</p>
                                    </div>
                                </div>
                                @if(($report->reported?->status ?? 'active') === 'banned')
                                    <span class="mt-1 inline-flex items-center gap-1.5 rounded-full bg-rose-50 px-2 py-0.5 text-[10px] font-bold text-rose-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-rose-500"></span>
                                        Blocked
                                    </span>
                                @endif
                            </td>

                            <!-- Reporter -->
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $report->reporter?->name ?? 'Deleted user' }}</p>
                                <p class="text-[10px] text-slate-400 line-clamp-1">{{ $report->reporter?->email ?? '-' }}</p>
                            </td>

                            <!-- Reason -->
                            <td class="py-3 px-3 max-w-[16rem]">
                                @php
                                    $reasonText = $report->reasonLabel();
                                    $isShortReason = mb_strlen($reasonText) <= 24;
                                @endphp
                                @if($isShortReason)
                                    <span class="inline-flex items-center rounded-lg bg-slate-100 px-2 py-0.5 text-[11px] font-semibold text-slate-700">
                                        {{ $reasonText }}
                                    </span>
                                @else
                                    <p class="text-[11px] font-medium leading-snug text-slate-600 line-clamp-3">{{ $reasonText }}</p>
                                @endif
                            </td>

                            <!-- Details -->
                            <td class="py-3 px-3 text-slate-600 max-w-xs">
                                <p class="line-clamp-2">{{ $report->details ?: '—' }}</p>
                            </td>

                            <!-- Date -->
                            <td class="py-3 px-3 text-slate-500 whitespace-nowrap">
                                {{ $report->created_at?->format('d M Y H:i') ?? '-' }}
                            </td>

                            <!-- Status -->
                            <td class="py-3 px-3 text-center">
                                @if($report->status === 'handled')
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        Handled
                                    </span>
                                @elseif($report->status === 'dismissed')
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span>
                                        Dismissed
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-amber-50 px-2.5 py-0.5 text-[10px] font-bold text-amber-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-amber-500"></span>
                                        Open
                                    </span>
                                @endif
                            </td>

                            <!-- Actions -->
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    @if($report->status === 'open')
                                        @if(($report->reported?->status ?? 'active') !== 'banned')
                                            <button type="button"
                                                    onclick="openConfirmModal('{{ route('admin.reports.block-user', $report->id) }}', 'Block {{ addslashes($report->reported?->name ?? 'user') }}', 'The account will be banned and can no longer sign in to the app.', 'Block user', true, 'POST')"
                                                    title="Block reported user"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                                                </svg>
                                            </button>
                                        @endif

                                        <form action="{{ route('admin.reports.dismiss', $report->id) }}" method="POST" class="inline">
                                            @csrf
                                            <button type="submit" title="Dismiss report"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                                                </svg>
                                            </button>
                                        </form>
                                    @else
                                        <form action="{{ route('admin.reports.reopen', $report->id) }}" method="POST" class="inline">
                                            @csrf
                                            <button type="submit" title="Reopen report"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-amber-600 hover:bg-slate-100 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M16.023 9.348h4.992V4.356m0 0L16.7 8.66a8.25 8.25 0 11-3.06-2.096" />
                                                </svg>
                                            </button>
                                        </form>
                                    @endif

                                    <a href="{{ route('admin.users.show', $report->reported_id) }}"
                                       title="View reported user"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                    </a>

                                    <button type="button"
                                            onclick="openConfirmModal('{{ route('admin.reports.destroy', $report->id) }}', 'Delete Report', 'Delete this report permanently? This cannot be undone.', 'Delete')"
                                            title="Delete report"
                                            class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                        </svg>
                                    </button>
                                </div>

                                @if($report->handled_at)
                                    <p class="mt-1 text-[10px] text-slate-400">
                                        {{ $report->handled_at->format('d M Y H:i') }}
                                    </p>
                                @endif
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="7" class="py-12 text-center text-slate-400">No reports found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($reports->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $reports->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
