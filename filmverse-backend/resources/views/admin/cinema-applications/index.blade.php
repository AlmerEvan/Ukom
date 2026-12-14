@extends('layouts.admin', ['title' => 'Cinema Applications'])

@section('content')
<div class="space-y-6">

    <!-- Flash Alert -->
    @if(session('success'))
        <div class="flex items-center justify-between rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-xs font-medium text-emerald-800 shadow-2xs">
            <div class="flex items-center gap-2">
                <svg class="h-4 w-4 text-emerald-600 shrink-0" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
                <span>{{ session('success') }}</span>
            </div>
        </div>
    @endif

    @if(session('error'))
        <div class="flex items-center justify-between rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-xs font-medium text-rose-800 shadow-2xs">
            <div class="flex items-center gap-2">
                <svg class="h-4 w-4 text-rose-600 shrink-0" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z" />
                </svg>
                <span>{{ session('error') }}</span>
            </div>
        </div>
    @endif

    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Cinema Applications</h1>
        </div>
    </div>

    <!-- Filter Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.cinema-applications.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($currentStatus) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All applications</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($currentStatus) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">
                {{ $counts['all'] }}
            </span>
        </a>

        <a href="{{ route('admin.cinema-applications.index', ['status' => 'pending']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'pending' ? 'bg-amber-500 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Pending</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'pending' ? 'bg-white/25 text-white' : 'bg-amber-100 text-amber-800' }}">
                {{ $counts['pending'] }}
            </span>
        </a>

        <a href="{{ route('admin.cinema-applications.index', ['status' => 'approved']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'approved' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Approved</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'approved' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">
                {{ $counts['approved'] }}
            </span>
        </a>

        <a href="{{ route('admin.cinema-applications.index', ['status' => 'rejected']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'rejected' ? 'bg-rose-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Rejected</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'rejected' ? 'bg-white/25 text-white' : 'bg-rose-100 text-rose-800' }}">
                {{ $counts['rejected'] }}
            </span>
        </a>
    </div>

    <!-- Applications Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3">Cinema name</th>
                        <th class="py-3.5 px-3">Owner</th>
                        <th class="py-3.5 px-3">City</th>
                        <th class="py-3.5 px-3 text-center">Status</th>
                        <th class="py-3.5 px-3">Submitted at</th>
                        <th class="py-3.5 pl-3 pr-6 text-right">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse ($applications as $app)
                        <tr class="hover:bg-slate-50/80 transition group">
                            <!-- Cinema name -->
                            <td class="py-3.5 pl-6 pr-3">
                                <div class="flex items-center gap-3">
                                    <div class="flex h-9 w-9 shrink-0 items-center justify-center rounded-xl bg-slate-100 text-slate-600 font-bold">
                                        <svg class="h-5 w-5 text-slate-500" fill="none" viewBox="0 0 24 24" stroke-width="1.8" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M3.75 21h16.5M4.5 3h15M5.25 3v18m13.5-18v18M9 6.75h1.5m-1.5 3h1.5m-1.5 3h1.5m3-6H15m-1.5 3H15m-1.5 3H15M9 21v-3.375c0-.621.504-1.125 1.125-1.125h3.75c.621 0 1.125.504 1.125 1.125V21" />
                                        </svg>
                                    </div>
                                    <div>
                                        <a href="{{ route('admin.cinema-applications.show', $app->id) }}"
                                           class="font-bold text-slate-900 group-hover:text-red-600 transition">
                                            {{ $app->cinema_name }}
                                        </a>
                                        <p class="text-[11px] text-slate-400 line-clamp-1">{{ $app->address }}</p>
                                    </div>
                                </div>
                            </td>

                            <!-- Owner -->
                            <td class="py-3.5 px-3">
                                <p class="font-semibold text-slate-800">{{ $app->user?->name ?? 'N/A' }}</p>
                                <p class="text-[11px] text-slate-400">{{ $app->user?->email ?? '-' }}</p>
                            </td>

                            <!-- City -->
                            <td class="py-3.5 px-3 font-medium text-slate-600">
                                {{ $app->city }}
                            </td>

                            <!-- Status Badge -->
                            <td class="py-3.5 px-3 text-center">
                                @if($app->status === 'pending')
                                    <span class="inline-flex items-center gap-1.5 rounded-full border border-amber-200 bg-amber-50 px-2.5 py-0.5 text-[11px] font-bold text-amber-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-amber-500"></span>
                                        Pending
                                    </span>
                                @elseif($app->status === 'approved')
                                    <span class="inline-flex items-center gap-1.5 rounded-full border border-emerald-200 bg-emerald-50 px-2.5 py-0.5 text-[11px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        Approved
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full border border-rose-200 bg-rose-50 px-2.5 py-0.5 text-[11px] font-bold text-rose-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-rose-500"></span>
                                        Rejected
                                    </span>
                                @endif
                            </td>

                            <!-- Submitted at -->
                            <td class="py-3.5 px-3 text-slate-500">
                                {{ $app->created_at ? $app->created_at->format('d M Y, H:i') : '-' }}
                            </td>

                            <!-- Actions -->
                            <td class="py-3.5 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    @if($app->status === 'pending')
                                        <form action="{{ route('admin.cinema-applications.approve', $app->id) }}" method="POST">
                                            @csrf
                                            <button type="submit" title="Approve application"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-emerald-50 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                                                </svg>
                                            </button>
                                        </form>

                                        <button type="button" title="Reject application"
                                                onclick="openReasonModal('{{ route('admin.cinema-applications.reject', $app->id) }}', 'Reject Application', 'Tell the applicant why the cinema application is rejected.')"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                                            </svg>
                                        </button>
                                    @endif

                                    <a href="{{ route('admin.cinema-applications.show', $app->id) }}" title="View details"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-900 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                    </a>
                                </div>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-12 text-center text-slate-400">No cinema applications found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($applications->hasPages())
            <div class="border-t border-slate-100 p-4">
                {{ $applications->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
