@extends('layouts.admin', ['title' => 'Comment Moderation'])

@section('content')
<div class="space-y-6">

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

    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">Comment Moderation</h1>
        <p class="mt-1 text-sm text-slate-500">Comments posted by mobile app users on film reviews and custom lists.</p>
    </div>

    <!-- Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.comments.index', ['type' => 'review']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $type === 'review' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Review comments</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $type === 'review' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['review'] }}</span>
        </a>
        <a href="{{ route('admin.comments.index', ['type' => 'list']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $type === 'list' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>List comments</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $type === 'list' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['list'] }}</span>
        </a>
        <span class="ml-auto text-[11px] text-slate-400">{{ $counts['today'] }} comments today</span>
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.comments.index') }}" method="GET" class="flex gap-3">
            <input type="hidden" name="type" value="{{ $type }}">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="{{ $type === 'list' ? 'Search comment text, user name, or list name...' : 'Search comment text, user name, or film title...' }}"
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit" class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">Search</button>
            @if(request('search'))
                <a href="{{ route('admin.comments.index', ['type' => $type]) }}" class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50 transition">Reset</a>
            @endif
        </form>
    </div>

    <!-- Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="bg-slate-50/70 text-[10px] uppercase tracking-wider text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Comment</th>
                        <th class="py-3.5 px-3 font-semibold">Author</th>
                        <th class="py-3.5 px-3 font-semibold">{{ $type === 'list' ? 'List' : 'Review' }}</th>
                        <th class="py-3.5 px-3 font-semibold">Date</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($comments as $comment)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3 max-w-sm">
                                <p class="text-slate-700 line-clamp-3">{{ $comment->comment }}</p>
                            </td>

                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $comment->user?->name ?? 'Deleted user' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $comment->user?->email ?? '-' }}</p>
                            </td>

                            <td class="py-3 px-3">
                                @if($type === 'list')
                                    @if($comment->list)
                                        <a href="{{ route('admin.lists.show', $comment->list->id) }}" class="font-semibold text-slate-800 hover:text-red-600 line-clamp-1">
                                            {{ $comment->list->name }}
                                        </a>
                                        <p class="text-[11px] text-slate-400">{{ $comment->list->is_public ? 'Public' : 'Private' }} · {{ $comment->list->user?->name ?? '-' }}</p>
                                    @else
                                        <span class="text-slate-400">List deleted</span>
                                    @endif
                                @else
                                    @if($comment->review)
                                        <p class="font-semibold text-slate-800 line-clamp-1">{{ $comment->review->title?->title ?? 'Removed film' }}</p>
                                        <p class="text-[11px] text-slate-400 line-clamp-1">
                                            {{ rtrim(rtrim(number_format((float) $comment->review->rating, 1), '0'), '.') }}/10 · {{ $comment->review->user?->name ?? '-' }}
                                            @if($comment->review->is_hidden)
                                                · <span class="font-semibold text-slate-500">review hidden</span>
                                            @endif
                                        </p>
                                    @else
                                        <span class="text-slate-400">Review deleted</span>
                                    @endif
                                @endif
                            </td>

                            <td class="py-3 px-3 text-slate-500 whitespace-nowrap">{{ $comment->created_at?->format('d M Y H:i') ?? '-' }}</td>

                            <td class="py-3 pl-3 pr-6 text-right">
                                <button type="button"
                                        onclick="openConfirmModal('{{ route('admin.comments.destroy', [$type, $comment->id]) }}', 'Delete Comment', 'Delete this comment permanently? It will disappear from the app.', 'Delete')"
                                        title="Delete comment"
                                        class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                                    <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                                    </svg>
                                </button>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="5" class="py-12 text-center text-slate-400">No comments found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($comments->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $comments->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
