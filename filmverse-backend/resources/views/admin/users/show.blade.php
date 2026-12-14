@extends('layouts.admin', ['title' => 'User: ' . $user['name']])

@section('content')
<div class="space-y-6">

    <!-- Top Action Bar -->
    <div class="flex items-center justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.users.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900">{{ $user['name'] }}</h1>
            </div>
        </div>

        <div class="flex items-center gap-2">
            <form action="{{ route('admin.users.toggle-status', $user['id']) }}" method="POST">
                @csrf
                <button type="submit"
                        class="rounded-xl border px-3.5 py-2 text-xs font-semibold transition {{ ($user['status'] ?? 'active') === 'active' ? 'border-amber-200 bg-amber-50 text-amber-700 hover:bg-amber-100' : 'border-emerald-200 bg-emerald-50 text-emerald-700 hover:bg-emerald-100' }}">
                    {{ ($user['status'] ?? 'active') === 'active' ? 'Suspend Account' : 'Activate Account' }}
                </button>
            </form>

            <button type="button"
                    onclick="openConfirmModal('{{ route('admin.users.destroy', $user['id']) }}', 'Delete User Account', 'Are you sure you want to permanently delete \'{{ addslashes($user['name']) }}\'?')"
                    class="rounded-xl border border-rose-200 bg-rose-50 px-3.5 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition">
                Delete
            </button>
        </div>
    </div>

    <!-- User Profile Header Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <div class="flex flex-col sm:flex-row items-center sm:items-start gap-6">
            <div class="space-y-2 text-center sm:text-left flex-1">
                <div class="flex flex-wrap items-center justify-center sm:justify-start gap-2">
                    <h2 class="text-xl font-black text-slate-900">{{ $user['name'] }}</h2>
                    @if(($user['status'] ?? 'active') === 'active')
                        <span class="rounded-full bg-emerald-50 px-2.5 py-0.5 text-xs font-bold text-emerald-700">Active</span>
                    @else
                        <span class="rounded-full bg-rose-50 px-2.5 py-0.5 text-xs font-bold text-rose-700">Banned</span>
                    @endif
                </div>

                <p class="text-xs text-slate-500 font-medium">{{ $user['email'] }}</p>
                <p class="text-xs text-slate-400">
                    Member since: <span class="text-slate-700 font-medium">{{ \Carbon\Carbon::parse($user['registered_at'] ?? 'now')->format('F d, Y') }}</span>
                </p>
            </div>

            <!-- Stats badges -->
            <div class="flex flex-row gap-3 text-center">
                <div class="rounded-xl bg-slate-50 p-3 border border-slate-100 min-w-[100px]">
                    <p class="text-lg font-black text-slate-900">{{ $user['favorites_count'] ?? 0 }}</p>
                    <p class="text-[11px] text-slate-400">Favorites</p>
                </div>
                <div class="rounded-xl bg-slate-50 p-3 border border-slate-100 min-w-[100px]">
                    <p class="text-lg font-black text-slate-900">{{ $user['watchlist_count'] ?? 0 }}</p>
                    <p class="text-[11px] text-slate-400">In watchlist</p>
                </div>
            </div>
        </div>
    </div>

    <!-- User Activities List (Favorites & Watchlists) -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="p-5 border-b border-slate-100 flex items-center justify-between">
            <div>
                <h3 class="text-sm font-bold text-slate-900">History User</h3>
            </div>
            <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-xs font-medium text-slate-700">
                {{ count($activities) }} interactions
            </span>
        </div>

        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Action</th>
                        <th class="py-3.5 px-3 font-semibold">Title</th>
                        <th class="py-3.5 px-3 font-semibold">Timestamp</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Action</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse ($activities as $act)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                @if(($act['type'] ?? '') === 'favorite')
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-rose-50 px-2.5 py-0.5 text-[10px] font-bold text-rose-700">
                                        <svg class="h-3 w-3 fill-rose-600" viewBox="0 0 20 20"><path d="M9.653 16.915l-.005-.003-.019-.01a20.759 20.759 0 01-4.736-3.665C3.332 11.536 2 9.57 2 7.243 2 4.347 4.347 2 7.243 2c1.396 0 2.735.549 3.73 1.523C11.97 2.549 13.308 2 14.704 2 17.6 2 20 4.347 20 7.243c0 2.327-1.332 4.293-2.909 6.012a20.758 20.758 0 01-4.736 3.665l-.019.01-.005.003h-.002a.75.75 0 01-.676 0h-.002z"/></svg>
                                        Favorited
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-blue-50 px-2.5 py-0.5 text-[10px] font-bold text-blue-700">
                                        <svg class="h-3 w-3 fill-blue-600" viewBox="0 0 20 20"><path d="M5 4a2 2 0 012-2h6a2 2 0 012 2v14l-5-2.5L5 18V4z"/></svg>
                                        Watchlist
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 px-3 font-bold text-slate-900">
                                {{ $act['title_name'] ?? 'Title' }}
                            </td>
                            <td class="py-3 px-3 text-slate-500">
                                {{ \Carbon\Carbon::parse($act['created_at'] ?? 'now')->diffForHumans() }}
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right">
                                <a href="{{ route('admin.titles.show', $act['title_id'] ?? '') }}" class="text-xs font-semibold text-red-600 hover:text-red-700">
                                    View Media &rarr;
                                </a>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="4" class="py-8 text-center text-slate-400">No activity logged for this user yet.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>
    </div>

</div>
@endsection
