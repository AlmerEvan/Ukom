@extends('layouts.admin', ['title' => 'Refund Requests'])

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
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Refund Requests</h1>
            <p class="mt-1 text-sm text-slate-500">Refunds requested from the app (max. 1 hour after payment). Tickets stay valid until you approve.</p>
        </div>
        @if($counts['requested'] > 0)
            <div class="rounded-2xl border border-amber-200 bg-amber-50 px-4 py-3 text-right">
                <p class="text-[10px] font-semibold uppercase tracking-wider text-amber-700">Waiting for review</p>
                <p class="text-lg font-black text-amber-800">{{ $counts['requested'] }}</p>
                <p class="text-[10px] text-amber-600">Rp {{ number_format((float) $requestedAmount, 0, ',', '.') }} total</p>
            </div>
        @endif
    </div>

    <!-- Tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.refunds.index', ['status' => 'requested']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'requested' ? 'bg-amber-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Waiting</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'requested' ? 'bg-white/25 text-white' : 'bg-amber-100 text-amber-800' }}">{{ $counts['requested'] }}</span>
        </a>
        <a href="{{ route('admin.refunds.index', ['status' => 'approved']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'approved' ? 'bg-emerald-600 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Approved</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'approved' ? 'bg-white/25 text-white' : 'bg-emerald-100 text-emerald-800' }}">{{ $counts['approved'] }}</span>
        </a>
        <a href="{{ route('admin.refunds.index', ['status' => 'rejected']) }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === 'rejected' ? 'bg-slate-700 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>Declined</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === 'rejected' ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['rejected'] }}</span>
        </a>
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.refunds.index') }}" method="GET" class="flex gap-3">
            <input type="hidden" name="status" value="{{ $status }}">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search booking code, user name, or email..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit" class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">Search</button>
            @if(request('search'))
                <a href="{{ route('admin.refunds.index', ['status' => $status]) }}" class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50 transition">Reset</a>
            @endif
        </form>
    </div>

    <!-- Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="bg-slate-50/70 text-[10px] uppercase tracking-wider text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Booking</th>
                        <th class="py-3.5 px-3 font-semibold">Film & showtime</th>
                        <th class="py-3.5 px-3 font-semibold">User</th>
                        <th class="py-3.5 px-3 font-semibold">Reason</th>
                        <th class="py-3.5 px-3 text-right font-semibold">Amount</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Actions</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($bookings as $booking)
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                <a href="{{ route('admin.bookings.show', $booking->id) }}" class="font-mono font-bold text-slate-900 hover:text-red-600">{{ $booking->booking_code }}</a>
                                <p class="text-[10px] text-slate-400">
                                    Requested {{ $booking->refund_requested_at?->format('d M Y H:i') ?? '-' }}
                                </p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $booking->showtime?->title?->title ?? 'Removed film' }}</p>
                                <p class="text-[11px] text-slate-400">
                                    {{ $booking->showtime?->start_time?->format('d M Y H:i') ?? '-' }}
                                    · {{ $booking->showtime?->studio?->cinema?->name ?? '-' }}
                                </p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $booking->user?->name ?? 'Deleted user' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $booking->user?->email ?? '-' }}</p>
                            </td>
                            <td class="py-3 px-3 text-slate-600 max-w-xs">
                                <p class="line-clamp-2">{{ $booking->refund_reason ?: '—' }}</p>
                                <p class="mt-0.5 text-[10px] text-slate-400">
                                    {{ $booking->seat_labels ?? '-' }} · {{ $booking->total_seats ?? 0 }} seat(s)
                                </p>
                            </td>
                            <td class="py-3 px-3 text-right font-semibold text-slate-900 whitespace-nowrap">
                                Rp {{ number_format((float) $booking->total_amount, 0, ',', '.') }}
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right">
                                @if($status === 'requested')
                                    <div class="flex items-center justify-end gap-2">
                                        <button type="button"
                                                onclick="openConfirmModal('{{ route('admin.bookings.refund.reject', $booking->id) }}', 'Decline Refund', 'Decline this refund request? The booking and ticket stay valid.', 'Decline', false, 'POST')"
                                                class="rounded-lg border border-slate-200 px-2.5 py-1.5 text-[11px] font-semibold text-slate-600 hover:bg-slate-50 transition">
                                            Decline
                                        </button>
                                        <button type="button"
                                                onclick="openConfirmModal('{{ route('admin.bookings.refund.approve', $booking->id) }}', 'Approve Refund', 'Approve this refund? The booking is cancelled, seats are released, and the ticket is no longer valid.', 'Approve', true, 'POST')"
                                                class="rounded-lg bg-emerald-600 px-2.5 py-1.5 text-[11px] font-semibold text-white hover:bg-emerald-700 transition">
                                            Approve
                                        </button>
                                    </div>
                                @else
                                    <span class="text-[11px] font-semibold {{ $status === 'approved' ? 'text-emerald-600' : 'text-slate-500' }}">
                                        {{ $status === 'approved' ? 'Approved' : 'Declined' }}
                                        {{ $booking->refund_processed_at?->format('d M Y') }}
                                    </span>
                                @endif
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-12 text-center text-slate-400">
                                {{ $status === 'requested' ? 'No refund requests waiting. All clear.' : 'Nothing here yet.' }}
                            </td>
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
