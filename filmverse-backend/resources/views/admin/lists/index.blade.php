@extends('layouts.admin', ['title' => 'Custom Lists'])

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

    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Custom Lists</h1>
            <p class="mt-1 text-sm text-slate-500">Lists created by app users. Public lists are visible to everyone in the app.</p>
        </div>
    </div>

    <!-- Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.lists.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($visibility) && $reported !== '1' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All lists</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($visibility) && $reported !== '1' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['all'] }}</span>
        </a>
        <a href="{{ route('admin.lists.index', ['visibility' => 'public']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $visibility === 'public' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Public</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $visibility === 'public' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">{{ $counts['public'] }}</span>
        </a>
        <a href="{{ route('admin.lists.index', ['visibility' => 'private']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $visibility === 'private' ? 'bg-slate-700 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Private</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $visibility === 'private' ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['private'] }}</span>
        </a>
        <a href="{{ route('admin.lists.index', ['reported' => '1']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $reported === '1' ? 'bg-amber-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Reported</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $reported === '1' ? 'bg-white/25 text-white' : 'bg-amber-100 text-amber-800' }}">{{ $counts['reported'] }}</span>
        </a>
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.lists.index') }}" method="GET" class="flex gap-3">
            @if($visibility)
                <input type="hidden" name="visibility" value="{{ $visibility }}">
            @endif
            @if($reported === '1')
                <input type="hidden" name="reported" value="1">
            @endif
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search list name, description, or owner name..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit" class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">Search</button>
            @if(request('search'))
                <a href="{{ route('admin.lists.index') }}" class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50 transition">Reset</a>
            @endif
        </form>
    </div>

    <!-- Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="bg-slate-50/70 text-[10px] uppercase tracking-wider text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">List</th>
                        <th class="py-3.5 px-3 font-semibold">Owner</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Films</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Likes</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Comments</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Visibility</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Reports</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($lists as $list)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3 max-w-xs">
                                <a href="{{ route('admin.lists.show', $list->id) }}" class="font-bold text-slate-900 hover:text-red-600 line-clamp-1">{{ $list->name }}</a>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $list->description ?: 'No description' }}</p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $list->user?->name ?? 'Deleted user' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $list->user?->email ?? '-' }}</p>
                            </td>
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">{{ $list->items_count }}</td>
                            <td class="py-3 px-3 text-center text-slate-600">{{ $list->likes_count }}</td>
                            <td class="py-3 px-3 text-center text-slate-600">{{ $list->comments_count }}</td>
                            <td class="py-3 px-3 text-center">
                                @if($list->is_public)
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> Public
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span> Private
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 px-3 text-center">
                                @if($list->reports_count > 0)
                                    <span class="inline-flex items-center rounded-full bg-rose-50 px-2 py-0.5 text-[10px] font-bold text-rose-700">
                                        {{ $list->reports_count }} report{{ $list->reports_count > 1 ? 's' : '' }}
                                    </span>
                                @else
                                    <span class="text-slate-300">—</span>
                                @endif
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    <a href="{{ route('admin.lists.show', $list->id) }}" title="View list detail"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-900 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                    </a>
                                    <button type="button"
                                            onclick="openConfirmModal('{{ route('admin.lists.destroy', $list->id) }}', 'Delete List', 'Delete this list permanently? Films, comments and likes inside it will be removed too.', 'Delete')"
                                            title="Delete list"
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
                            <td colspan="8" class="py-12 text-center text-slate-400">No lists found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($lists->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $lists->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
