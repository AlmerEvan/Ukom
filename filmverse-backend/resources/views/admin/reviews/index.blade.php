@extends('layouts.admin', ['title' => 'Review Moderation'])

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
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Review Moderation</h1>
        </div>
    </div>

    <!-- Filter Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.reviews.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($status) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All reviews</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($status) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">
                {{ $counts['all'] }}
            </span>
        </a>

        <a href="{{ route('admin.reviews.index', ['status' => 'visible']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'visible' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Visible in app</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'visible' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">
                {{ $counts['visible'] }}
            </span>
        </a>

        <a href="{{ route('admin.reviews.index', ['status' => 'hidden']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'hidden' ? 'bg-slate-700 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Hidden</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'hidden' ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">
                {{ $counts['hidden'] }}
            </span>
        </a>
    </div>

    <!-- Search & Rating Filter -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.reviews.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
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
                       placeholder="Search review text, user name, or film title..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <select name="rating" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All ratings</option>
                    @foreach([5, 4.5, 4, 3.5, 3, 2.5, 2, 1.5, 1, 0.5] as $option)
                        <option value="{{ $option }}" {{ (string) request('rating') === (string) $option ? 'selected' : '' }}>
                            {{ rtrim(rtrim(number_format($option, 1), '0'), '.') }} star
                        </option>
                    @endforeach
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->filled('search') || request()->filled('rating'))
                    <a href="{{ route('admin.reviews.index', $status ? ['status' => $status] : []) }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Reviews Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Film</th>
                        <th class="py-3.5 px-3 font-semibold">Reviewer</th>
                        <th class="py-3.5 px-3 font-semibold">Rating</th>
                        <th class="py-3.5 px-3 font-semibold">Review</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Likes</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Status</th>
                        <th class="py-3.5 px-3 font-semibold">Date</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($reviews as $review)
                        <tr class="hover:bg-slate-50 transition group">
                            <!-- Film -->
                            <td class="py-3 pl-6 pr-3">
                                <p class="font-bold text-slate-900 line-clamp-1">{{ $review->title?->title ?? 'Removed film' }}</p>
                                <p class="text-[10px] text-slate-400 font-mono">{{ $review->content_id }}</p>
                            </td>

                            <!-- Reviewer -->
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $review->user?->name ?? 'Deleted user' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $review->user?->email ?? '-' }}</p>
                            </td>

                            <!-- Rating -->
                            <td class="py-3 px-3">
                                <span class="inline-flex items-center gap-1 rounded-lg bg-amber-50 px-2 py-0.5 text-[11px] font-bold text-amber-700">
                                    <svg class="h-3.5 w-3.5 text-amber-500" viewBox="0 0 20 20" fill="currentColor">
                                        <path d="M10 1.5l2.6 5.3 5.9.9-4.3 4.1 1 5.8L10 14.9l-5.2 2.7 1-5.8L1.5 7.7l5.9-.9L10 1.5z" />
                                    </svg>
                                    {{ rtrim(rtrim(number_format((float) $review->rating, 1), '0'), '.') }}
                                </span>
                            </td>

                            <!-- Review text -->
                            <td class="py-3 px-3 text-slate-600 max-w-xs">
                                <p class="line-clamp-2">{{ $review->review_text }}</p>
                                @if($review->is_hidden && $review->hidden_reason)
                                    <p class="mt-1 text-[10px] text-slate-400">Reason: {{ $review->hidden_reason }}</p>
                                @endif
                            </td>

                            <!-- Likes -->
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ $review->likes_count }}
                                @if($review->reports_count > 0)
                                    <span class="ml-1 inline-flex items-center rounded-full bg-rose-50 px-2 py-0.5 text-[10px] font-bold text-rose-700" title="Reports from users">
                                        {{ $review->reports_count }} report{{ $review->reports_count > 1 ? 's' : '' }}
                                    </span>
                                @endif
                            </td>

                            <!-- Status -->
                            <td class="py-3 px-3 text-center">
                                @if($review->is_hidden)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span>
                                        Hidden
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        Visible
                                    </span>
                                @endif
                            </td>

                            <!-- Date -->
                            <td class="py-3 px-3 text-slate-500 whitespace-nowrap">
                                {{ $review->created_at?->format('d M Y') ?? '-' }}
                            </td>

                            <!-- Actions -->
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    <form action="{{ route('admin.reviews.toggle-visibility', $review->id) }}" method="POST" class="inline">
                                        @csrf
                                        <button type="submit"
                                                title="{{ $review->is_hidden ? 'Show review in app' : 'Hide review from app' }}"
                                                class="rounded-lg p-1.5 transition {{ $review->is_hidden ? 'text-slate-400 hover:text-emerald-600 hover:bg-slate-100' : 'text-slate-400 hover:text-amber-600 hover:bg-slate-100' }}">
                                            @if($review->is_hidden)
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                                </svg>
                                            @else
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M3.98 8.223A10.477 10.477 0 001.934 12C3.226 16.338 7.244 19.5 12 19.5c.993 0 1.953-.138 2.863-.395M6.228 6.228A10.451 10.451 0 0112 4.5c4.756 0 8.773 3.162 10.065 7.498a10.523 10.523 0 01-4.293 5.774M6.228 6.228L3 3m3.228 3.228l3.65 3.65m7.894 7.894L21 21m-3.228-3.228l-3.65-3.65m0 0a3 3 0 10-4.243-4.243m4.242 4.242L9.88 9.88" />
                                                </svg>
                                            @endif
                                        </button>
                                    </form>

                                    <button type="button"
                                            onclick="openConfirmModal('{{ route('admin.reviews.destroy', $review->id) }}', 'Delete Review', 'Delete this review permanently? This cannot be undone.', 'Delete')"
                                            title="Delete review"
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
                            <td colspan="8" class="py-12 text-center text-slate-400">No reviews found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($reviews->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $reviews->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
