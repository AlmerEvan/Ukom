@extends('layouts.admin', ['title' => 'Announcements'])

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
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Announcements</h1>
        </div>
        <a href="{{ route('admin.announcements.create') }}"
           class="inline-flex items-center justify-center gap-2 rounded-xl bg-red-600 px-4 py-2.5 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
            </svg>
            New announcement
        </a>
    </div>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Announcements sent</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($totalSent) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Total reach</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($totalReach) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Active recipients</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($audienceCounts['all']) }}</p>
            <p class="mt-1 text-[11px] text-slate-400">
                {{ number_format($audienceCounts['regular']) }} app users · {{ number_format($audienceCounts['cinema_owner']) }} cinema owners
            </p>
        </div>
    </div>

    <!-- Announcements Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Announcement</th>
                        <th class="py-3.5 px-3 font-semibold">Audience</th>
                        <th class="py-3.5 px-3 font-semibold">Linked film</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Recipients</th>
                        <th class="py-3.5 px-3 font-semibold">Sent</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($announcements as $announcement)
                        <tr class="hover:bg-slate-50 transition group">
                            <td class="py-3.5 pl-6 pr-3 max-w-md">
                                <p class="font-bold text-slate-900 line-clamp-1">{{ $announcement->title }}</p>
                                <p class="text-[11px] text-slate-500 line-clamp-2">{{ $announcement->message }}</p>
                            </td>
                            <td class="py-3.5 px-3">
                                <span class="inline-flex items-center rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                    {{ $announcement->audienceLabel() }}
                                </span>
                            </td>
                            <td class="py-3.5 px-3 text-slate-600">
                                {{ $announcement->film?->title ?? '—' }}
                            </td>
                            <td class="py-3.5 px-3 text-center font-semibold text-slate-800">
                                {{ number_format($announcement->recipients_count) }}
                            </td>
                            <td class="py-3.5 px-3 text-slate-500 whitespace-nowrap">
                                {{ $announcement->sent_at?->format('d M Y, H:i') ?? $announcement->created_at?->format('d M Y, H:i') }}
                            </td>
                            <td class="py-3.5 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    <a href="{{ route('admin.announcements.show', $announcement->id) }}"
                                       title="View delivery report"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M3 13.125C3 12.504 3.504 12 4.125 12h2.25c.621 0 1.125.504 1.125 1.125v6.75C7.5 20.496 6.996 21 6.375 21h-2.25A1.125 1.125 0 013 19.875v-6.75zM9.75 8.625c0-.621.504-1.125 1.125-1.125h2.25c.621 0 1.125.504 1.125 1.125v11.25c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 01-1.125-1.125V8.625zM16.5 4.125c0-.621.504-1.125 1.125-1.125h2.25C20.496 3 21 3.504 21 4.125v15.75c0 .621-.504 1.125-1.125 1.125h-2.25a1.125 1.125 0 01-1.125-1.125V4.125z" />
                                        </svg>
                                    </a>

                                    <button type="button"
                                        onclick="openConfirmModal('{{ route('admin.announcements.destroy', $announcement->id) }}', 'Revoke Announcement', 'Remove this announcement and its notification from every user app?', 'Revoke')"
                                        title="Revoke announcement"
                                        class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                    </svg>
                                    </button>
                                </div>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-12 text-center text-slate-400">No announcements sent yet.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($announcements->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $announcements->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
