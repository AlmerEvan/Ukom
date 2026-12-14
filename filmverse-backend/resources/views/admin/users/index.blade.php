@extends('layouts.admin', ['title' => 'Mobile App Users'])

@section('content')
<div class="space-y-6">

    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Mobile Audience & Users</h1>
            <p class="mt-1 text-sm text-slate-500">App users and cinema owner accounts registered from the mobile app.</p>
        </div>
    </div>

    <!-- Role tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.users.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($role) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All accounts</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($role) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $roleCounts['all'] }}</span>
        </a>
        <a href="{{ route('admin.users.index', ['role' => 'user']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ request('role') === 'user' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>App users</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ request('role') === 'user' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $roleCounts['user'] }}</span>
        </a>
        <a href="{{ route('admin.users.index', ['role' => 'cinema_owner']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ request('role') === 'cinema_owner' ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Cinema owners</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ request('role') === 'cinema_owner' ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $roleCounts['cinema_owner'] }}</span>
        </a>
    </div>

    <!-- Filter & Search Bar -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.users.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search users by name or email address..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <select name="role" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All roles</option>
                    <option value="user" {{ request('role') === 'user' ? 'selected' : '' }}>App users</option>
                    <option value="cinema_owner" {{ request('role') === 'cinema_owner' ? 'selected' : '' }}>Cinema owners</option>
                </select>

                <select name="status" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All statuses</option>
                    <option value="active" {{ request('status') === 'active' ? 'selected' : '' }}>Active accounts</option>
                    <option value="banned" {{ request('status') === 'banned' ? 'selected' : '' }}>Suspended / banned</option>
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->hasAny(['search', 'status', 'role']))
                    <a href="{{ route('admin.users.index') }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Users Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">User</th>
                        <th class="py-3.5 px-3 font-semibold">Email</th>
                        <th class="py-3.5 px-3 font-semibold">Role</th>
                        <th class="py-3.5 px-3 font-semibold">Registered</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Favorites</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Reviews</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Bookings</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Status</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse ($users as $user)
                        <tr class="hover:bg-slate-50 transition group">
                            <!-- User Name & Avatar -->
                            <td class="py-3 pl-6 pr-3">
                                <div class="flex items-center gap-2.5">
                                    @if(!empty($user['avatar_url']))
                                        <img src="{{ $user['avatar_url'] }}" alt="" class="h-8 w-8 rounded-full object-cover bg-slate-100">
                                    @else
                                        <div class="flex h-8 w-8 items-center justify-center rounded-full bg-slate-100 text-[11px] font-bold text-slate-500">
                                            {{ strtoupper(substr($user['name'] ?? '?', 0, 1)) }}
                                        </div>
                                    @endif
                                    <div class="min-w-0">
                                        <a href="{{ route('admin.users.show', $user['id']) }}"
                                           class="font-bold text-slate-900 group-hover:text-red-600 transition line-clamp-1">
                                            {{ $user['name'] }}
                                        </a>
                                        <p class="text-[10px] text-slate-400 line-clamp-1">{{ $user['bio'] ?: 'No bio' }}</p>
                                    </div>
                                </div>
                            </td>

                            <!-- Email -->
                            <td class="py-3 px-3 text-slate-600 font-medium">
                                {{ $user['email'] }}
                            </td>

                            <!-- Role -->
                            <td class="py-3 px-3">
                                @if(($user['role'] ?? 'user') === 'cinema_owner')
                                    <span class="inline-flex items-center rounded-full bg-indigo-50 px-2.5 py-0.5 text-[10px] font-bold text-indigo-700">Cinema owner</span>
                                @else
                                    <span class="inline-flex items-center rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">App user</span>
                                @endif
                            </td>

                            <!-- Registration Date -->
                            <td class="py-3 px-3 text-slate-500">
                                {{ \Carbon\Carbon::parse($user['registered_at'] ?? $user['created_at'] ?? 'now')->format('M d, Y') }}
                            </td>

                            <!-- Favorites Count -->
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ $user['favorites_count'] ?? 0 }}
                            </td>

                            <!-- Reviews Count -->
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ $user['reviews_count'] ?? 0 }}
                            </td>

                            <!-- Bookings Count -->
                            <td class="py-3 px-3 text-center font-semibold text-slate-800">
                                {{ $user['bookings_count'] ?? 0 }}
                            </td>

                            <!-- Status Badge -->
                            <td class="py-3 px-3 text-center">
                                @if(($user['status'] ?? 'active') === 'active')
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span>
                                        Active
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-rose-50 px-2.5 py-0.5 text-[10px] font-bold text-rose-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-rose-500"></span>
                                        Banned
                                    </span>
                                @endif
                            </td>

                            <!-- Actions -->
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    <a href="{{ route('admin.users.show', $user['id']) }}"
                                       title="View User Details"
                                       class="rounded-lg p-1.5 text-slate-400 hover:text-slate-700 hover:bg-slate-100 transition">
                                        <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                                        </svg>
                                    </a>

                                    <!-- Status Toggle Form -->
                                    <form action="{{ route('admin.users.toggle-status', $user['id']) }}" method="POST" class="inline">
                                        @csrf
                                        <button type="submit"
                                                title="{{ ($user['status'] ?? 'active') === 'active' ? 'Suspend / Ban' : 'Activate Account' }}"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-amber-600 hover:bg-slate-100 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                                            </svg>
                                        </button>
                                    </form>

                                    <!-- Delete Button -->
                                    <button type="button"
                                            onclick="openConfirmModal('{{ route('admin.users.destroy', $user['id']) }}', 'Delete User Account', 'Are you sure you want to permanently delete user \'{{ addslashes($user['name']) }}\'?')"
                                            title="Delete User"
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
                            <td colspan="9" class="py-12 text-center text-slate-400">No users found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if ($users->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $users->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
