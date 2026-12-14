@extends('layouts.admin', ['title' => 'List Detail'])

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

    <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <div>
            <a href="{{ route('admin.lists.index') }}" class="text-[11px] font-semibold text-slate-400 hover:text-slate-700">&larr; Back to custom lists</a>
            <h1 class="mt-1 text-2xl font-black tracking-tight text-slate-900">{{ $list->name }}</h1>
            <p class="mt-1 max-w-2xl text-sm text-slate-500">{{ $list->description ?: 'No description' }}</p>
        </div>
        <button type="button"
                onclick="openConfirmModal('{{ route('admin.lists.destroy', $list->id) }}', 'Delete List', 'Delete this list permanently? Films, comments and likes inside it will be removed too.', 'Delete')"
                class="inline-flex items-center gap-2 rounded-xl border border-rose-200 bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
            </svg>
            Delete list
        </button>
    </div>

    <!-- Summary -->
    <div class="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-[10px] font-semibold uppercase tracking-wider text-slate-400">Owner</p>
            <p class="mt-1 font-bold text-slate-900 line-clamp-1">{{ $list->user?->name ?? 'Deleted user' }}</p>
            <p class="text-[11px] text-slate-400 line-clamp-1">{{ $list->user?->email ?? '-' }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-[10px] font-semibold uppercase tracking-wider text-slate-400">Visibility</p>
            <p class="mt-1 font-bold {{ $list->is_public ? 'text-emerald-600' : 'text-slate-700' }}">{{ $list->is_public ? 'Public' : 'Private' }}</p>
            <p class="text-[11px] text-slate-400">Created {{ $list->created_at?->format('d M Y') ?? '-' }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-[10px] font-semibold uppercase tracking-wider text-slate-400">Films</p>
            <p class="mt-1 font-bold text-slate-900">{{ $list->items->count() }}</p>
            <p class="text-[11px] text-slate-400">{{ $list->likes_count }} likes</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
            <p class="text-[10px] font-semibold uppercase tracking-wider text-slate-400">Reports</p>
            <p class="mt-1 font-bold {{ $list->reports->count() > 0 ? 'text-rose-600' : 'text-slate-900' }}">{{ $list->reports->count() }}</p>
            <p class="text-[11px] text-slate-400">{{ $list->comments->count() }} comments</p>
        </div>
    </div>

    <!-- Reports -->
    @if($list->reports->count() > 0)
        <div class="rounded-2xl border border-rose-200 bg-rose-50/60 shadow-2xs overflow-hidden">
            <div class="flex items-center justify-between border-b border-rose-200 px-6 py-4">
                <div>
                    <h2 class="text-sm font-bold text-rose-800">User reports</h2>
                    <p class="text-[11px] text-rose-600">Reported by app users. Hide the list, delete it, or dismiss the reports.</p>
                </div>
                <form action="{{ route('admin.lists.reports.dismiss', $list->id) }}" method="POST">
                    @csrf
                    @method('DELETE')
                    <button type="submit" class="rounded-xl border border-rose-300 bg-white px-3 py-2 text-[11px] font-semibold text-rose-700 hover:bg-rose-100 transition">
                        Dismiss all reports
                    </button>
                </form>
            </div>
            <div class="divide-y divide-rose-100">
                @foreach($list->reports as $report)
                    <div class="px-6 py-3">
                        <p class="text-xs font-semibold text-slate-800">
                            {{ $report->reporter?->name ?? 'Deleted user' }}
                            <span class="ml-1 rounded-full bg-rose-100 px-2 py-0.5 text-[10px] font-bold text-rose-700">{{ $report->reason }}</span>
                        </p>
                        @if($report->details)
                            <p class="mt-0.5 text-[11px] text-slate-600">{{ $report->details }}</p>
                        @endif
                        <p class="mt-0.5 text-[10px] text-slate-400">{{ $report->created_at?->format('d M Y H:i') }}</p>
                    </div>
                @endforeach
            </div>
        </div>
    @endif

    <!-- Films -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="border-b border-slate-100 px-6 py-4">
            <h2 class="text-sm font-bold text-slate-900">Films in this list</h2>
            <p class="text-[11px] text-slate-400">Order as shown in the app.</p>
        </div>

        @forelse($list->items as $index => $item)
            <div class="flex items-center gap-3 border-b border-slate-100 px-6 py-3 last:border-b-0">
                <span class="w-6 text-center text-[11px] font-bold text-slate-400">{{ $index + 1 }}</span>
                @if($item->title?->poster_url)
                    <img src="{{ $item->title->poster_url }}" alt="" class="h-14 w-10 rounded-md object-cover bg-slate-100">
                @else
                    <div class="h-14 w-10 rounded-md bg-slate-100"></div>
                @endif
                <div class="min-w-0 flex-1">
                    <p class="font-semibold text-slate-900 line-clamp-1">{{ $item->title?->title ?? 'Removed film' }}</p>
                    <p class="text-[11px] text-slate-400">{{ $item->title?->type ?? '-' }} · {{ $item->title?->release_date ?? '-' }}</p>
                </div>
            </div>
        @empty
            <p class="px-6 py-10 text-center text-xs text-slate-400">This list has no films yet.</p>
        @endforelse
    </div>

    <!-- Comments -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="border-b border-slate-100 px-6 py-4">
            <h2 class="text-sm font-bold text-slate-900">Comments ({{ $list->comments->count() }})</h2>
            <p class="text-[11px] text-slate-400">Delete a comment from the <a href="{{ route('admin.comments.index', ['type' => 'list']) }}" class="font-semibold text-slate-600 hover:text-red-600">Comment moderation</a> page.</p>
        </div>

        @forelse($list->comments as $comment)
            <div class="border-b border-slate-100 px-6 py-3 last:border-b-0">
                <p class="text-xs font-semibold text-slate-800">
                    {{ $comment->user?->name ?? 'Deleted user' }}
                    <span class="ml-1 text-[10px] font-normal text-slate-400">{{ $comment->created_at?->format('d M Y H:i') }}</span>
                </p>
                <p class="mt-1 text-xs text-slate-600">{{ $comment->comment }}</p>
            </div>
        @empty
            <p class="px-6 py-10 text-center text-xs text-slate-400">No comments yet.</p>
        @endforelse
    </div>

</div>
@endsection
