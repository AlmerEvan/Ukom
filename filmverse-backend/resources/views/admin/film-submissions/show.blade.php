@extends('layouts.admin', ['title' => 'Detail Submission: ' . ($submission->title?->title ?? $submission->title_id)])

@section('content')
<div class="space-y-6" x-data="{ rejectModalOpen: false }">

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

    @if($errors->any())
        <div class="rounded-xl border border-rose-200 bg-rose-50 p-4 text-xs font-medium text-rose-800 shadow-2xs">
            <ul class="list-disc pl-5 space-y-1">
                @foreach ($errors->all() as $error)
                    <li>{{ $error }}</li>
                @endforeach
            </ul>
        </div>
    @endif

    <!-- Top Action Bar -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.film-submissions.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $submission->title?->title ?? $submission->title_id }}</h1>
            </div>
        </div>

        <!-- Action Buttons when Pending -->
        @if($submission->status === 'pending')
            <div class="flex items-center gap-2">
                <button type="button"
                        @click="rejectModalOpen = true"
                        class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition shadow-2xs">
                    Reject
                </button>

                <form action="{{ route('admin.film-submissions.approve', $submission->id) }}" method="POST"
                      onsubmit="return confirm('Approve this film submission? The film will appear on the In Cinema page.');">
                    @csrf
                    <button type="submit"
                            class="inline-flex items-center gap-1.5 rounded-xl bg-emerald-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-emerald-700 transition">
                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                        </svg>
                        <span>Approve</span>
                    </button>
                </form>
            </div>
        @endif

        <!-- Approve Removal Button -->
        @if($submission->removal_status === 'pending')
            <form action="{{ route('admin.film-submissions.approve-removal', $submission->id) }}" method="POST"
                  onsubmit="return confirm('Approve this removal request? The film will be removed from the In Cinema page.');">
                @csrf
                <button type="submit"
                        class="inline-flex items-center gap-1.5 rounded-xl bg-orange-500 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-orange-600 transition">
                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                    </svg>
                    <span>Approve removal</span>
                </button>
            </form>
        @endif
    </div>

    <!-- Main Content Grid -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">

        <!-- Left: Film Info -->
        <div class="lg:col-span-2 space-y-4">
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-xs">
                <h2 class="mb-4 text-sm font-semibold text-slate-700">Film information</h2>
                <div class="flex gap-4">
                    @if($submission->title?->poster_url)
                        <img src="{{ $submission->title->poster_url }}"
                             alt="{{ $submission->title?->title }}"
                             class="h-36 w-24 rounded-xl object-cover shadow-xs shrink-0">
                    @else
                        <div class="h-36 w-24 rounded-xl bg-slate-100 flex items-center justify-center shrink-0">
                            <svg class="h-8 w-8 text-slate-300" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M3.375 19.5h17.25m-17.25 0a1.125 1.125 0 01-1.125-1.125M3.375 19.5h1.5C5.474 19.5 6 18.974 6 18.375m1.5 1.125V18.375m0 0a1.125 1.125 0 011.125-1.125h3.75m-4.875 1.125H3.375m17.25 0a1.125 1.125 0 001.125-1.125M20.625 19.5h-1.5c-.6 0-1.125-.526-1.125-1.125m-1.5 1.125V18.375m0 0a1.125 1.125 0 00-1.125-1.125h-3.75m4.875 1.125h-1.5M6 18.375V5.625C6 5.004 6.526 4.5 7.125 4.5h9.75c.6 0 1.125.504 1.125 1.125v12.75" />
                            </svg>
                        </div>
                    @endif
                    <div class="flex flex-col gap-2">
                        <p class="text-lg font-bold text-slate-900">{{ $submission->title?->title ?? $submission->title_id }}</p>
                        @if($submission->title?->release_date)
                            <p class="text-xs text-slate-500">Rilis: {{ \Carbon\Carbon::parse($submission->title->release_date)->format('d F Y') }}</p>
                        @endif
                        @if($submission->title?->synopsis)
                            <p class="text-xs text-slate-600 leading-relaxed line-clamp-4">{{ $submission->title->synopsis }}</p>
                        @endif
                    </div>
                </div>
            </div>

            <!-- Rejection reason if rejected -->
            @if($submission->status === 'rejected' && $submission->rejection_reason)
                <div class="rounded-2xl border border-rose-200 bg-rose-50 p-5">
                    <p class="text-xs font-semibold text-rose-700 mb-1">Rejection reason</p>
                    <p class="text-sm text-rose-800">{{ $submission->rejection_reason }}</p>
                </div>
            @endif
        </div>

        <!-- Right: Status Cards -->
        <div class="space-y-4">
            <!-- Status -->
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
                <p class="text-xs font-semibold text-slate-500 mb-3">Submission status</p>
                @if($submission->status === 'pending')
                    <span class="inline-flex items-center rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-800">Pending</span>
                @elseif($submission->status === 'approved')
                    <span class="inline-flex items-center rounded-full bg-emerald-100 px-3 py-1 text-xs font-semibold text-emerald-800">Approved</span>
                @else
                    <span class="inline-flex items-center rounded-full bg-rose-100 px-3 py-1 text-xs font-semibold text-rose-800">Rejected</span>
                @endif

                @if($submission->reviewer)
                    <p class="mt-3 text-xs text-slate-500">Reviewed by: <span class="font-medium text-slate-700">{{ $submission->reviewer->name }}</span></p>
                    <p class="text-xs text-slate-400">{{ $submission->reviewed_at?->format('d M Y, H:i') }}</p>
                @endif
            </div>

            <!-- Removal Status -->
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
                <p class="text-xs font-semibold text-slate-500 mb-3">Removal status</p>
                @if($submission->removal_status === 'none')
                    <span class="text-xs text-slate-400">No request</span>
                @elseif($submission->removal_status === 'pending')
                    <span class="inline-flex items-center rounded-full bg-orange-100 px-3 py-1 text-xs font-semibold text-orange-700">Awaiting approval</span>
                @else
                    <span class="inline-flex items-center rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-600">Removed</span>
                @endif
            </div>

            <!-- Cinema Info -->
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-xs">
                <p class="text-xs font-semibold text-slate-500 mb-3">Submitting cinema</p>
                <p class="font-semibold text-slate-800">{{ $submission->cinema?->name ?? '-' }}</p>
                <p class="text-xs text-slate-500">{{ $submission->cinema?->city }}</p>
                @if($submission->cinema?->address)
                    <p class="text-xs text-slate-400 mt-1">{{ $submission->cinema->address }}</p>
                @endif
            </div>
        </div>
    </div>

    <!-- Reject Modal -->
    <div x-show="rejectModalOpen"
         x-cloak
         class="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/50 backdrop-blur-xs"
         @keydown.escape.window="rejectModalOpen = false">
        <div class="w-full max-w-md rounded-2xl bg-white p-6 shadow-2xl" @click.stop>
            <h3 class="text-base font-bold text-slate-900 mb-1">Reject film submission</h3>
            <p class="text-xs text-slate-500 mb-4">Give a clear reason that will be sent to the cinema owner.</p>
            <form action="{{ route('admin.film-submissions.reject', $submission->id) }}" method="POST">
                @csrf
                <div class="mb-4">
                    <label class="block text-xs font-semibold text-slate-700 mb-1.5">Rejection reason <span class="text-rose-500">*</span></label>
                    <textarea name="rejection_reason" rows="4"
                              class="w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-sm text-slate-800 placeholder-slate-400 focus:border-rose-400 focus:ring-2 focus:ring-rose-100 outline-none transition resize-none"
                              placeholder="Example: this film does not match the official release schedule yet."></textarea>
                </div>
                <div class="flex justify-end gap-2">
                    <button type="button"
                            @click="rejectModalOpen = false"
                            class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                        Cancel
                    </button>
                    <button type="submit"
                            class="rounded-xl bg-rose-600 px-4 py-2 text-xs font-semibold text-white hover:bg-rose-700 transition shadow-xs">
                        Confirm rejection
                    </button>
                </div>
            </form>
        </div>
    </div>

</div>
@endsection
