@extends('layouts.admin', ['title' => 'Announcement Delivery'])

@section('content')
<div class="space-y-6">

    <!-- Top Action Bar -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.announcements.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">Delivery report</h1>
            </div>
        </div>

        <button type="button"
                onclick="openConfirmModal('{{ route('admin.announcements.destroy', $announcement->id) }}', 'Revoke Announcement', 'Remove this announcement and its notification from every user app?', 'Revoke')"
                class="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
            Revoke announcement
        </button>
    </div>

    <!-- Announcement Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
            <div class="flex-1">
                <div class="flex flex-wrap items-center gap-2">
                    <h2 class="text-lg font-black text-slate-900">{{ $announcement->title }}</h2>
                    <span class="inline-flex items-center rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                        {{ $announcement->audienceLabel() }}
                    </span>
                </div>
                <p class="mt-2 text-xs font-medium leading-relaxed text-slate-600">{{ $announcement->message }}</p>
                <div class="mt-3 flex flex-wrap items-center gap-x-4 gap-y-1 text-[11px] font-medium text-slate-400">
                    <span>Sent {{ $announcement->sent_at?->format('d M Y, H:i') ?? '—' }}</span>
                    <span>By {{ $announcement->created_by ?: '—' }}</span>
                    @if($announcement->film)
                        <span>Linked film: {{ $announcement->film->title }}</span>
                    @endif
                </div>
            </div>

            @if($announcement->film?->poster_url)
                <img src="{{ $announcement->film->poster_url }}" alt=""
                     class="h-24 w-16 shrink-0 rounded-xl object-cover shadow-2xs">
            @endif
        </div>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-2 gap-4 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Delivered</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['delivered']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Opened</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-emerald-600">{{ number_format($stats['opened']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Not opened yet</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ number_format($stats['unread']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Read rate</p>
            <p class="mt-2 text-2xl font-black tracking-tight text-slate-900">{{ $stats['read_rate'] }}%</p>
            <div class="mt-3 h-1.5 w-full overflow-hidden rounded-full bg-slate-100">
                <div class="h-full rounded-full bg-red-600" style="width: {{ $stats['read_rate'] }}%"></div>
            </div>
        </div>
    </div>

    <!-- Recipients Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="border-b border-slate-100 px-6 py-4">
            <h2 class="text-sm font-bold text-slate-900">Recipients</h2>
            <p class="mt-0.5 text-[11px] font-medium text-slate-400">Opened notifications are listed first.</p>
        </div>
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Recipient</th>
                        <th class="py-3.5 px-3 font-semibold">Email</th>
                        <th class="py-3.5 px-3 font-semibold text-center">State</th>
                        <th class="py-3.5 pl-3 pr-6 font-semibold text-right">Opened at</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($readers as $reader)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                <a href="{{ $reader->user ? route('admin.users.show', $reader->user->id) : '#' }}"
                                   class="font-bold text-slate-900 hover:text-red-600 transition line-clamp-1">
                                    {{ $reader->user?->name ?? 'Deleted user' }}
                                </a>
                            </td>
                            <td class="py-3 px-3 text-slate-600 font-medium">{{ $reader->user?->email ?? '—' }}</td>
                            <td class="py-3 px-3 text-center">
                                @if($reader->is_read)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        Opened
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span>
                                        Unread
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right text-slate-500 whitespace-nowrap">
                                {{ $reader->read_at?->format('d M Y H:i') ?? '—' }}
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="4" class="py-12 text-center text-slate-400">No delivery records for this announcement.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($readers->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $readers->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
