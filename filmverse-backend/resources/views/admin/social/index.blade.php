@extends('layouts.admin', ['title' => 'Social Graph'])

@section('content')
<div class="space-y-6">

    <!-- Flash Alerts -->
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

    <!-- Header -->
    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">Social Graph</h1>
    </div>

    <!-- Stat Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Private accounts</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['private']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Pending follow requests</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['pending']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Accepted follows</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['accepted']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-xs font-semibold text-slate-400">Blocked pairs</p>
            <p class="mt-2 text-3xl font-black tracking-tight text-slate-900">{{ number_format($stats['blocks']) }}</p>
        </div>
    </div>

    <!-- Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.social.index', ['tab' => 'requests']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $tab === 'requests' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Follow requests</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $tab === 'requests' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $stats['pending'] }}</span>
        </a>
        <a href="{{ route('admin.social.index', ['tab' => 'private']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $tab === 'private' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Private accounts</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $tab === 'private' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $stats['private'] }}</span>
        </a>
        <a href="{{ route('admin.social.index', ['tab' => 'blocks']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $tab === 'blocks' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Blocked pairs</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $tab === 'blocks' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $stats['blocks'] }}</span>
        </a>
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.social.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <input type="hidden" name="tab" value="{{ $tab }}">

            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search users by name or email..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->filled('search'))
                    <a href="{{ route('admin.social.index', ['tab' => $tab]) }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    @if($tab === 'requests')
                        <tr>
                            <th class="py-3.5 pl-6 pr-3 font-semibold">Requester</th>
                            <th class="py-3.5 px-3 font-semibold">Private account</th>
                            <th class="py-3.5 px-3 font-semibold">Requested</th>
                            <th class="py-3.5 pl-3 pr-6 font-semibold text-right">Actions</th>
                        </tr>
                    @elseif($tab === 'private')
                        <tr>
                            <th class="py-3.5 pl-6 pr-3 font-semibold">Account</th>
                            <th class="py-3.5 px-3 font-semibold">Email</th>
                            <th class="py-3.5 px-3 font-semibold text-center">Accepted followers</th>
                            <th class="py-3.5 px-3 font-semibold text-center">Status</th>
                            <th class="py-3.5 pl-3 pr-6 font-semibold text-right">Actions</th>
                        </tr>
                    @else
                        <tr>
                            <th class="py-3.5 pl-6 pr-3 font-semibold">User</th>
                            <th class="py-3.5 px-3 font-semibold">Blocked user</th>
                            <th class="py-3.5 pl-3 pr-6 font-semibold text-right">Blocked since</th>
                            <th class="py-3.5 pl-3 pr-6 font-semibold text-right">Action</th>
                        </tr>
                    @endif
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @if($tab === 'requests')
                        @forelse($requests as $follow)
                            <tr class="hover:bg-slate-50 transition">
                                <td class="py-3 pl-6 pr-3">
                                    <div class="flex items-center gap-2.5">
                                        <span class="inline-flex h-8 w-8 shrink-0 items-center justify-center overflow-hidden rounded-full bg-slate-100 text-[11px] font-bold text-slate-500">
                                            @if($follow->follower?->avatar_url)
                                                <img src="{{ $follow->follower->avatar_url }}" alt="" class="h-full w-full object-cover">
                                            @else
                                                {{ strtoupper(substr($follow->follower?->name ?? '?', 0, 1)) }}
                                            @endif
                                        </span>
                                        <div>
                                            <a href="{{ $follow->follower ? route('admin.users.show', $follow->follower->id) : '#' }}"
                                               class="font-bold text-slate-900 hover:text-red-600 transition line-clamp-1">
                                                {{ $follow->follower?->name ?? 'Deleted user' }}
                                            </a>
                                            <p class="text-[10px] text-slate-400 line-clamp-1">{{ $follow->follower?->email ?? '-' }}</p>
                                        </div>
                                    </div>
                                </td>

                                <td class="py-3 px-3">
                                    <a href="{{ $follow->following ? route('admin.users.show', $follow->following->id) : '#' }}"
                                       class="font-semibold text-slate-800 hover:text-red-600 transition line-clamp-1">
                                        {{ $follow->following?->name ?? 'Deleted user' }}
                                    </a>
                                    <span class="mt-1 inline-flex items-center rounded-full bg-slate-100 px-2 py-0.5 text-[10px] font-bold text-slate-600">Private</span>
                                </td>

                                <td class="py-3 px-3 text-slate-500 whitespace-nowrap">
                                    {{ $follow->created_at?->format('d M Y H:i') ?? '—' }}
                                </td>

                                <td class="py-3 pl-3 pr-6 text-right">
                                    <div class="flex items-center justify-end gap-1.5">
                                        <form action="{{ route('admin.social.accept', $follow->id) }}" method="POST" class="inline">
                                            @csrf
                                            <button type="submit" title="Accept request"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-slate-100 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M4.5 12.75l6 6 9-13.5" />
                                                </svg>
                                            </button>
                                        </form>

                                        <form action="{{ route('admin.social.decline', $follow->id) }}" method="POST" class="inline">
                                            @csrf
                                            <button type="submit" title="Decline request"
                                                    class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                                                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                    <path stroke-linecap="round" stroke-linejoin="round" d="M6 18L18 6M6 6l12 12" />
                                                </svg>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        @empty
                            <tr>
                                <td colspan="4" class="py-12 text-center text-slate-400">No pending follow requests.</td>
                            </tr>
                        @endforelse
                    @elseif($tab === 'private')
                        @forelse($privateUsers as $user)
                            <tr class="hover:bg-slate-50 transition">
                                <td class="py-3 pl-6 pr-3">
                                    <div class="flex items-center gap-2.5">
                                        <span class="inline-flex h-8 w-8 shrink-0 items-center justify-center overflow-hidden rounded-full bg-slate-100 text-[11px] font-bold text-slate-500">
                                            @if($user->avatar_url)
                                                <img src="{{ $user->avatar_url }}" alt="" class="h-full w-full object-cover">
                                            @else
                                                {{ strtoupper(substr($user->name ?? '?', 0, 1)) }}
                                            @endif
                                        </span>
                                        <a href="{{ route('admin.users.show', $user->id) }}"
                                           class="font-bold text-slate-900 hover:text-red-600 transition line-clamp-1">
                                            {{ $user->name }}
                                        </a>
                                    </div>
                                </td>

                                <td class="py-3 px-3 text-slate-600 font-medium">{{ $user->email }}</td>

                                <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                    {{ number_format((int) ($user->accepted_followers_count ?? 0)) }}
                                </td>

                                <td class="py-3 px-3 text-center">
                                    @if($user->status === 'banned')
                                        <span class="inline-flex items-center gap-1.5 rounded-full bg-rose-50 px-2.5 py-0.5 text-[10px] font-bold text-rose-700">
                                            <span class="h-1.5 w-1.5 rounded-full bg-rose-500"></span>
                                            Banned
                                        </span>
                                    @else
                                        <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                            <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                            Active
                                        </span>
                                    @endif
                                </td>

                                <td class="py-3 pl-3 pr-6 text-right">
                                    <a href="{{ route('admin.users.show', $user->id) }}"
                                       title="View account"
                                       class="inline-flex rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                    </a>
                                </td>
                            </tr>
                        @empty
                            <tr>
                                <td colspan="5" class="py-12 text-center text-slate-400">No private accounts yet.</td>
                            </tr>
                        @endforelse
                    @else
                        @forelse($blocks as $block)
                            <tr class="hover:bg-slate-50 transition">
                                <td class="py-3 pl-6 pr-3">
                                    <a href="{{ $block->user ? route('admin.users.show', $block->user->id) : '#' }}"
                                       class="font-bold text-slate-900 hover:text-red-600 transition">{{ $block->user?->name ?? 'Deleted user' }}</a>
                                    <p class="text-[10px] text-slate-400">{{ $block->user?->email ?? '—' }}</p>
                                </td>
                                <td class="py-3 px-3">
                                    <a href="{{ $block->blockedUser ? route('admin.users.show', $block->blockedUser->id) : '#' }}"
                                       class="font-semibold text-slate-800 hover:text-red-600 transition">{{ $block->blockedUser?->name ?? 'Deleted user' }}</a>
                                    <p class="text-[10px] text-slate-400">{{ $block->blockedUser?->email ?? '—' }}</p>
                                </td>
                                <td class="py-3 pl-3 pr-6 text-right text-slate-500 whitespace-nowrap">
                                    {{ $block->created_at?->format('d M Y H:i') ?? '—' }}
                                </td>
                                <td class="py-3 pl-3 pr-6 text-right">
                                    <button type="button"
                                            onclick="openConfirmModal('{{ route('admin.social.unblock', $block->id) }}', 'Remove Block', 'Remove this block? Both users will be able to see each other in the app again.', 'Unblock', false, 'POST')"
                                            title="Unblock"
                                            class="rounded-lg p-1.5 text-slate-400 hover:text-emerald-600 hover:bg-emerald-50 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M13.5 10.5V6.75a4.5 4.5 0 119 0v3.75M3.75 21.75h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H3.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z" />
                                        </svg>
                                    </button>
                                </td>
                            </tr>
                        @empty
                            <tr>
                                <td colspan="4" class="py-12 text-center text-slate-400">No blocked pairs.</td>
                            </tr>
                        @endforelse
                    @endif
                </tbody>
            </table>
        </div>

        @php
            $paginator = $tab === 'requests' ? $requests : ($tab === 'private' ? $privateUsers : $blocks);
        @endphp
        @if($paginator instanceof \Illuminate\Contracts\Pagination\LengthAwarePaginator && $paginator->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $paginator->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
