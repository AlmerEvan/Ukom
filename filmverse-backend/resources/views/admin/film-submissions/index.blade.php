@extends('layouts.admin', ['title' => 'Film Submissions'])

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
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Film Submissions</h1>
        </div>
    </div>

    <!-- Filter Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.film-submissions.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($currentStatus) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All submissions</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($currentStatus) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">
                {{ $counts['all'] }}
            </span>
        </a>

        <a href="{{ route('admin.film-submissions.index', ['status' => 'pending']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'pending' ? 'bg-amber-500 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Pending</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'pending' ? 'bg-white/25 text-white' : 'bg-amber-100 text-amber-800' }}">
                {{ $counts['pending'] }}
            </span>
        </a>

        <a href="{{ route('admin.film-submissions.index', ['status' => 'approved']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'approved' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Approved</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'approved' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">
                {{ $counts['approved'] }}
            </span>
        </a>

        <a href="{{ route('admin.film-submissions.index', ['status' => 'rejected']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $currentStatus === 'rejected' ? 'bg-rose-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Rejected</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $currentStatus === 'rejected' ? 'bg-white/25 text-white' : 'bg-rose-100 text-rose-800' }}">
                {{ $counts['rejected'] }}
            </span>
        </a>

        @if($pendingRemovalCount > 0)
            <span class="ml-2 inline-flex items-center gap-1.5 rounded-xl bg-orange-100 px-3 py-2 text-xs font-semibold text-orange-700">
                <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                </svg>
                {{ $pendingRemovalCount }} permintaan cabut
            </span>
        @endif
    </div>

    <!-- Table -->
    <div class="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-xs">
        <table class="min-w-full divide-y divide-slate-100 text-sm">
            <thead class="bg-slate-50">
                <tr>
                    <th class="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">Judul Film</th>
                    <th class="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">Cinema</th>
                    <th class="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">Status</th>
                    <th class="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">Cabut</th>
                    <th class="px-5 py-3 text-left text-xs font-semibold uppercase tracking-wide text-slate-500">Submitted</th>
                    <th class="px-5 py-3 text-right text-xs font-semibold uppercase tracking-wide text-slate-500">Aksi</th>
                </tr>
            </thead>
            <tbody class="divide-y divide-slate-100">
                @forelse($submissions as $sub)
                    <tr class="hover:bg-slate-50 transition">
                        <td class="px-5 py-3.5">
                            <div>
                                <p class="font-medium text-slate-800">{{ $sub->title?->title ?? $sub->title_id }}</p>
                                <p class="text-[11px] text-slate-400">{{ $sub->title?->type ?? 'film' }} · {{ $sub->title?->release_date ?? '-' }}</p>
                            </div>
                        </td>
                        <td class="px-5 py-3.5 text-slate-700">{{ $sub->cinema?->name ?? '-' }}</td>
                        <td class="px-5 py-3.5">
                            @if($sub->status === 'pending')
                                <span class="inline-flex items-center rounded-full bg-amber-100 px-2.5 py-0.5 text-[11px] font-semibold text-amber-800">Pending</span>
                            @elseif($sub->status === 'approved')
                                <span class="inline-flex items-center rounded-full bg-emerald-100 px-2.5 py-0.5 text-[11px] font-semibold text-emerald-800">Approved</span>
                            @else
                                <span class="inline-flex items-center rounded-full bg-rose-100 px-2.5 py-0.5 text-[11px] font-semibold text-rose-800">Rejected</span>
                            @endif
                        </td>
                        <td class="px-5 py-3.5">
                            @if($sub->removal_status === 'pending')
                                <span class="inline-flex items-center rounded-full bg-orange-100 px-2.5 py-0.5 text-[11px] font-semibold text-orange-700">Minta Cabut</span>
                            @elseif($sub->removal_status === 'approved')
                                <span class="inline-flex items-center rounded-full bg-slate-100 px-2.5 py-0.5 text-[11px] font-semibold text-slate-600">Removed</span>
                            @else
                                <span class="text-slate-400 text-[11px]">—</span>
                            @endif
                        </td>
                        <td class="px-5 py-3.5 text-xs text-slate-500">
                            {{ $sub->created_at?->format('d M Y') }}
                        </td>
                        <td class="px-5 py-3.5 text-right">
                            <div class="flex items-center justify-end gap-1.5">
                                @if($sub->removal_status === 'pending')
                                    <form action="{{ route('admin.film-submissions.approve-removal', $sub->id) }}" method="POST">
                                        @csrf
                                        <button type="submit" title="Approve removal request"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-orange-600 hover:bg-orange-50 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M9 15L3 9m0 0l6-6M3 9h12a6 6 0 010 12h-3" />
                                            </svg>
                                        </button>
                                    </form>
                                @endif

                                @if($sub->status === 'pending')
                                    <form action="{{ route('admin.film-submissions.approve', $sub->id) }}" method="POST">
                                        @csrf
                                        <button type="submit" title="Approve submission"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-emerald-50 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                                            </svg>
                                        </button>
                                    </form>

                                    <button type="button" title="Reject submission"
                                            onclick="openReasonModal('{{ route('admin.film-submissions.reject', $sub->id) }}', 'Reject Submission', 'Tell the cinema owner why this film submission is rejected.')"
                                            class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                                        </svg>
                                    </button>
                                @endif

                                <a href="{{ route('admin.film-submissions.show', $sub->id) }}" title="View details"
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
                        <td colspan="6" class="py-16 text-center text-sm text-slate-400">
                            No film submissions found.
                        </td>
                    </tr>
                @endforelse
            </tbody>
        </table>
    </div>

    <!-- Pagination -->
    @if($submissions->hasPages())
        <div class="flex justify-end">
            {{ $submissions->links() }}
        </div>
    @endif

</div>
@endsection
