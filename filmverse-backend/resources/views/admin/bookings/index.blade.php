@extends('layouts.admin', ['title' => 'Bookings & Payments'])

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
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Bookings & Payments</h1>
        </div>
    </div>

    <!-- Summary Cards -->
    <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Paid revenue</p>
            <p class="mt-2 text-2xl font-black text-slate-900">Rp {{ number_format($stats['revenue'], 0, ',', '.') }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Tickets sold</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($stats['tickets_sold']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Paid bookings</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($stats['paid']) }}</p>
        </div>
        <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs">
            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-500">Awaiting payment</p>
            <p class="mt-2 text-2xl font-black text-slate-900">{{ number_format($stats['pending']) }}</p>
        </div>
    </div>

    <!-- Status Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        @php
            $tabs = [
                ['key' => null, 'label' => 'All', 'count' => $counts['all'], 'active' => 'bg-slate-900 text-white shadow-xs'],
                ['key' => 'PENDING', 'label' => 'Pending', 'count' => $counts['PENDING'], 'active' => 'bg-amber-500 text-white shadow-xs'],
                ['key' => 'PAID', 'label' => 'Paid', 'count' => $counts['PAID'], 'active' => 'bg-emerald-600 text-white shadow-xs'],
                ['key' => 'EXPIRED', 'label' => 'Expired', 'count' => $counts['EXPIRED'], 'active' => 'bg-slate-600 text-white shadow-xs'],
                ['key' => 'CANCELLED', 'label' => 'Cancelled', 'count' => $counts['CANCELLED'], 'active' => 'bg-rose-600 text-white shadow-xs'],
                ['key' => 'FAILED', 'label' => 'Failed', 'count' => $counts['FAILED'], 'active' => 'bg-rose-600 text-white shadow-xs'],
            ];
        @endphp

        @foreach($tabs as $tab)
            @php $isActive = $tab['key'] === null ? empty($status) : strtoupper((string) $status) === $tab['key']; @endphp
            <a href="{{ route('admin.bookings.index', $tab['key'] ? ['status' => $tab['key']] : []) }}"
               class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $isActive ? $tab['active'] : 'text-slate-600 hover:bg-slate-100' }}">
                <span>{{ $tab['label'] }}</span>
                <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $isActive ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">
                    {{ $tab['count'] }}
                </span>
            </a>
        @endforeach
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.bookings.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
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
                       placeholder="Search booking code, user, film, or cinema..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Search
                </button>

                @if(request()->filled('search'))
                    <a href="{{ route('admin.bookings.index', $status ? ['status' => $status] : []) }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- Bookings Table Card -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="border-b border-slate-100 bg-slate-50/50 text-[11px] font-semibold text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Booking</th>
                        <th class="py-3.5 px-3 font-semibold">Film & cinema</th>
                        <th class="py-3.5 px-3 font-semibold">Showtime</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Seats</th>
                        <th class="py-3.5 px-3 font-semibold">Payment</th>
                        <th class="py-3.5 px-3 font-semibold">Total</th>
                        <th class="py-3.5 px-3 font-semibold text-center">Status</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($bookings as $booking)
                        @php
                            $showtime = $booking->showtime;
                            $studio = $showtime?->studio;
                            $cinema = $studio?->cinema;
                        @endphp
                        <tr class="hover:bg-slate-50 transition group">
                            <!-- Booking code & user -->
                            <td class="py-3 pl-6 pr-3">
                                <a href="{{ route('admin.bookings.show', $booking->id) }}"
                                   class="font-bold text-slate-900 group-hover:text-red-600 transition font-mono">{{ $booking->booking_code }}</a>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $booking->user?->name ?? 'Deleted user' }}</p>
                            </td>

                            <!-- Film & cinema -->
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $showtime?->title?->title ?? 'Removed film' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $cinema?->name ?? '-' }} · {{ $studio?->name ?? '-' }}</p>
                            </td>

                            <!-- Showtime -->
                            <td class="py-3 px-3 text-slate-600 whitespace-nowrap">
                                {{ $showtime?->start_time?->format('d M Y') ?? '-' }}
                                <span class="block text-[11px] text-slate-400">{{ $showtime?->start_time?->format('H:i') }}</span>
                            </td>

                            <!-- Seats -->
                            <td class="py-3 px-3 text-center">
                                <span class="font-semibold text-slate-800">{{ $booking->total_seats }}</span>
                                <span class="block text-[10px] text-slate-400 line-clamp-1">{{ $booking->seat_labels }}</span>
                            </td>

                            <!-- Payment -->
                            <td class="py-3 px-3">
                                @if($booking->payment)
                                    <p class="font-medium text-slate-700">{{ ucfirst((string) ($booking->payment->payment_type ?? '-')) }}</p>
                                    <p class="text-[11px] text-slate-400">{{ $booking->payment->transaction_status ?? '-' }}</p>
                                @else
                                    <span class="text-slate-400">No payment</span>
                                @endif
                            </td>

                            <!-- Total -->
                            <td class="py-3 px-3 font-semibold text-slate-800 whitespace-nowrap">
                                Rp {{ number_format((int) $booking->total_amount, 0, ',', '.') }}
                            </td>

                            <!-- Status -->
                            <td class="py-3 px-3 text-center">
                                @php
                                    $badge = match ($booking->status) {
                                        'PAID' => 'bg-emerald-50 text-emerald-700',
                                        'PENDING' => 'bg-amber-50 text-amber-700',
                                        'CANCELLED' => 'bg-rose-50 text-rose-700',
                                        'FAILED' => 'bg-rose-50 text-rose-700',
                                        default => 'bg-slate-100 text-slate-600',
                                    };
                                @endphp
                                <span class="inline-flex items-center rounded-full px-2.5 py-0.5 text-[10px] font-bold {{ $badge }}">
                                    {{ ucfirst(strtolower($booking->status)) }}
                                </span>
                            </td>

                            <!-- Actions -->
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    @if(!in_array($booking->status, ['CANCELLED', 'EXPIRED'], true))
                                        <button type="button" title="Cancel booking & release seats"
                                                onclick="openConfirmModal('{{ route('admin.bookings.cancel', $booking->id) }}', 'Cancel Booking', 'Cancel booking {{ $booking->booking_code }}? Seats are released and the ticket becomes invalid.', 'Cancel booking', true, 'POST')"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                                            </svg>
                                        </button>
                                    @endif

                                    <a href="{{ route('admin.bookings.show', $booking->id) }}" title="Booking detail"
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
                            <td colspan="8" class="py-12 text-center text-slate-400">No bookings found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($bookings->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $bookings->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
