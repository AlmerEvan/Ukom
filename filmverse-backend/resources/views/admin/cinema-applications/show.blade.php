@extends('layouts.admin', ['title' => 'Application: ' . $application->cinema_name])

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
            <a href="{{ route('admin.cinema-applications.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $application->cinema_name }}</h1>
            </div>
        </div>

        <!-- Action Buttons when Pending -->
        @if($application->status === 'pending')
            <div class="flex items-center gap-2">
                <!-- Reject button (opens modal) -->
                <button type="button"
                        @click="rejectModalOpen = true"
                        class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition shadow-2xs">
                    Reject application
                </button>

                <!-- Approve button -->
                <form action="{{ route('admin.cinema-applications.approve', $application->id) }}" method="POST"
                      onsubmit="return confirm('Approve the cinema application for {{ addslashes($application->cinema_name) }}? The owner account will be activated immediately.');">
                    @csrf
                    <button type="submit"
                            class="inline-flex items-center gap-1.5 rounded-xl bg-emerald-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-emerald-700 transition">
                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                        </svg>
                        <span>Approve cinema</span>
                    </button>
                </form>
            </div>
        @endif
    </div>

    <!-- Status Banner / Card -->
    <div class="rounded-2xl border bg-white p-6 shadow-2xs {{ $application->status === 'pending' ? 'border-amber-200' : ($application->status === 'approved' ? 'border-emerald-200' : 'border-rose-200') }}">
        <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <div class="flex items-center gap-3">
                @if($application->status === 'pending')
                    <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-amber-100 text-amber-600">
                        <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    </div>
                    <div>
                        <h3 class="text-sm font-bold text-amber-900">Awaiting verification</h3>
                        <p class="text-xs text-amber-700 mt-0.5">This application has not been reviewed by an administrator yet.</p>
                    </div>
                @elseif($application->status === 'approved')
                    <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-emerald-100 text-emerald-600">
                        <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
                        </svg>
                    </div>
                    <div>
                        <h3 class="text-sm font-bold text-emerald-900">Application approved</h3>
                        <p class="text-xs text-emerald-700 mt-0.5">
                            Reviewed by <span class="font-semibold">{{ $application->reviewer?->name ?? 'Admin' }}</span>
                            on {{ $application->reviewed_at ? $application->reviewed_at->format('d M Y, H:i') : '-' }}.
                        </p>
                    </div>
                @else
                    <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-rose-100 text-rose-600">
                        <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                        </svg>
                    </div>
                    <div>
                        <h3 class="text-sm font-bold text-rose-900">Application rejected</h3>
                        <p class="text-xs text-rose-700 mt-0.5">
                            Rejected by <span class="font-semibold">{{ $application->reviewer?->name ?? 'Admin' }}</span>
                            on {{ $application->reviewed_at ? $application->reviewed_at->format('d M Y, H:i') : '-' }}.
                        </p>
                    </div>
                @endif
            </div>

            <div>
                @if($application->status === 'pending')
                    <span class="rounded-full bg-amber-100 px-3 py-1 text-xs font-bold text-amber-800">Status: Pending</span>
                @elseif($application->status === 'approved')
                    <span class="rounded-full bg-emerald-100 px-3 py-1 text-xs font-bold text-emerald-800">Status: Approved</span>
                @else
                    <span class="rounded-full bg-rose-100 px-3 py-1 text-xs font-bold text-rose-800">Status: Rejected</span>
                @endif
            </div>
        </div>

        @if($application->status === 'rejected' && $application->rejection_reason)
            <div class="mt-4 rounded-xl border border-rose-200 bg-rose-50/70 p-4">
                <p class="text-xs font-semibold text-rose-900">Rejection reason:</p>
                <p class="mt-1 text-xs text-rose-700 whitespace-pre-line leading-relaxed">{{ $application->rejection_reason }}</p>
            </div>
        @endif
    </div>

    <!-- 2 Column Details Grid -->
    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">

        <!-- Column 1 & 2: Cinema information -->
        <div class="lg:col-span-2 space-y-6">
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-6">
                <div class="border-b border-slate-100 pb-4">
                    <h2 class="text-base font-bold text-slate-900">Cinema information</h2>
                    <p class="text-xs text-slate-400">Physical cinema details submitted for the FilmVerse partner network.</p>
                </div>

                <!-- Cinema photo -->
                @if($application->photo_url)
                    <div>
                        <p class="text-xs font-semibold text-slate-500 mb-2">Cinema photo / document</p>
                        <div class="overflow-hidden rounded-xl border border-slate-200 max-h-80 bg-slate-100 flex items-center justify-center">
                            <img src="{{ $application->photo_url }}" alt="{{ $application->cinema_name }}"
                                 class="w-full h-full object-cover">
                        </div>
                    </div>
                @endif

                <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
                    <div class="rounded-xl border border-slate-100 bg-slate-50/60 p-4">
                        <p class="text-slate-400 font-medium">Cinema name</p>
                        <p class="mt-1 text-sm font-bold text-slate-900">{{ $application->cinema_name }}</p>
                    </div>

                    <div class="rounded-xl border border-slate-100 bg-slate-50/60 p-4">
                        <p class="text-slate-400 font-medium">City</p>
                        <p class="mt-1 text-sm font-bold text-slate-900">{{ $application->city }}</p>
                    </div>

                    <div class="rounded-xl border border-slate-100 bg-slate-50/60 p-4 sm:col-span-2">
                        <p class="text-slate-400 font-medium">Full address</p>
                        <p class="mt-1 text-sm font-medium text-slate-800 leading-relaxed">{{ $application->address }}</p>
                    </div>

                    <div class="rounded-xl border border-slate-100 bg-slate-50/60 p-4">
                        <p class="text-slate-400 font-medium">Phone number</p>
                        <p class="mt-1 text-sm font-bold text-slate-900">{{ $application->phone ?: '-' }}</p>
                    </div>

                    <div class="rounded-xl border border-slate-100 bg-slate-50/60 p-4">
                        <p class="text-slate-400 font-medium">Submitted at</p>
                        <p class="mt-1 text-sm font-bold text-slate-900">{{ $application->created_at ? $application->created_at->format('d M Y, H:i') : '-' }}</p>
                    </div>
                </div>
            </div>
        </div>

        <!-- Column 3: Applicant (cinema owner) -->
        <div class="space-y-6">
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs space-y-5">
                <div class="border-b border-slate-100 pb-4">
                    <h2 class="text-base font-bold text-slate-900">Applicant account</h2>
                    <p class="text-xs text-slate-400">Account that submitted this cinema application.</p>
                </div>

                <div class="flex items-center gap-3">
                    <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-slate-900 text-white font-bold text-base">
                        {{ strtoupper(substr($application->user?->name ?? 'O', 0, 1)) }}
                    </div>
                    <div>
                        <h3 class="text-sm font-bold text-slate-900">{{ $application->user?->name ?? 'N/A' }}</h3>
                        <p class="text-xs text-slate-400">{{ $application->user?->email ?? '-' }}</p>
                    </div>
                </div>

                <div class="space-y-3 border-t border-slate-100 pt-4 text-xs">
                    <div>
                        <p class="text-slate-400">User ID:</p>
                        <p class="font-mono text-slate-700 font-medium break-all">{{ $application->user_id }}</p>
                    </div>

                    <div>
                        <p class="text-slate-400">Account role:</p>
                        <span class="inline-block mt-0.5 rounded-full bg-slate-100 px-2 py-0.5 font-bold text-slate-800">
                            {{ $application->user?->role ?? '-' }}
                        </span>
                    </div>

                    <div>
                        <p class="text-slate-400">Owner account status:</p>
                        @if($application->user?->is_active)
                            <span class="inline-block mt-0.5 rounded-full bg-emerald-50 px-2.5 py-0.5 font-bold text-emerald-700 border border-emerald-200">
                                Active
                            </span>
                        @else
                            <span class="inline-block mt-0.5 rounded-full bg-amber-50 px-2.5 py-0.5 font-bold text-amber-700 border border-amber-200">
                                Inactive (awaiting approval)
                            </span>
                        @endif
                    </div>

                    <div>
                        <p class="text-slate-400">Account created:</p>
                        <p class="font-semibold text-slate-800">{{ $application->user?->created_at ? $application->user->created_at->format('d F Y, H:i') : '-' }}</p>
                    </div>
                </div>
            </div>
        </div>

    </div>

    <!-- Reject modal -->
    <div x-show="rejectModalOpen"
         x-cloak
         class="fixed inset-0 z-50 flex items-center justify-center overflow-y-auto bg-slate-900/50 backdrop-blur-xs p-4">
        <div class="relative w-full max-w-lg transform overflow-hidden rounded-2xl bg-white p-6 text-left shadow-xl transition-all"
             @click.outside="rejectModalOpen = false">

            <div class="flex items-center gap-3 border-b border-slate-100 pb-4">
                <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-rose-100 text-rose-600">
                    <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126zM12 15.75h.007v.008H12v-.008z" />
                    </svg>
                </div>
                <div>
                    <h3 class="text-base font-bold text-slate-900">Reject cinema application</h3>
                    <p class="text-xs text-slate-400">Give a clear reason for {{ $application->cinema_name }}.</p>
                </div>
            </div>

            <form action="{{ route('admin.cinema-applications.reject', $application->id) }}" method="POST" class="mt-4 space-y-4">
                @csrf
                <div>
                    <label for="rejection_reason" class="block text-xs font-semibold text-slate-700 mb-1.5">
                        Rejection reason <span class="text-rose-500">*</span>
                    </label>
                    <textarea id="rejection_reason" name="rejection_reason" rows="4" required minlength="10"
                              placeholder="Write the rejection reason (at least 10 characters). Example: cinema licence document is invalid or the address could not be verified."
                              class="w-full rounded-xl border border-slate-200 bg-slate-50/50 p-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">{{ old('rejection_reason') }}</textarea>
                </div>

                <div class="flex items-center justify-end gap-2.5 pt-2">
                    <button type="button"
                            @click="rejectModalOpen = false"
                            class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-medium text-slate-700 hover:bg-slate-50 transition">
                        Cancel
                    </button>
                    <button type="submit"
                            class="rounded-xl bg-rose-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-rose-700 transition">
                        Reject application
                    </button>
                </div>
            </form>
        </div>
    </div>

</div>
@endsection
