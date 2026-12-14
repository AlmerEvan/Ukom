@extends('layouts.admin', ['title' => 'E-Tickets'])

@section('content')
<div class="space-y-6">

    <div>
        <h1 class="text-2xl font-black tracking-tight text-slate-900">E-Tickets</h1>
        <p class="mt-1 text-sm text-slate-500">Tickets issued from app bookings. Each ticket carries a unique code shown as a QR in the app.</p>
    </div>

    <!-- Status tabs -->
    <div class="flex items-center gap-2 border-b border-slate-200 pb-3 overflow-x-auto">
        <a href="{{ route('admin.tickets.index') }}"
           class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ empty($status) ? 'bg-slate-900 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
            <span>All tickets</span>
            <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ empty($status) ? 'bg-white/20 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts['all'] }}</span>
        </a>
        @foreach($statuses as $s)
            <a href="{{ route('admin.tickets.index', ['status' => $s]) }}"
               class="inline-flex items-center gap-2 rounded-xl px-3.5 py-2 text-xs font-semibold transition {{ $status === $s ? 'bg-slate-700 text-white shadow-xs' : 'text-slate-600 hover:bg-slate-100' }}">
                <span>{{ ucfirst(strtolower($s)) }}</span>
                <span class="rounded-full px-1.5 py-0.2 text-[10px] {{ $status === $s ? 'bg-white/25 text-white' : 'bg-slate-200 text-slate-700' }}">{{ $counts[$s] ?? 0 }}</span>
            </a>
        @endforeach
    </div>

    <!-- Search -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.tickets.index') }}" method="GET" class="flex gap-3">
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
                       placeholder="Search ticket code, booking code, user name, or email..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit" class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">Search</button>
            @if(request('search'))
                <a href="{{ route('admin.tickets.index') }}" class="rounded-xl border border-slate-200 px-4 py-2 text-xs font-semibold text-slate-600 hover:bg-slate-50 transition">Reset</a>
            @endif
        </form>
    </div>

    <!-- Table -->
    <div class="rounded-2xl border border-slate-200 bg-white shadow-2xs overflow-hidden">
        <div class="overflow-x-auto">
            <table class="w-full text-left text-xs">
                <thead class="bg-slate-50/70 text-[10px] uppercase tracking-wider text-slate-500">
                    <tr>
                        <th class="py-3.5 pl-6 pr-3 font-semibold">Ticket</th>
                        <th class="py-3.5 px-3 font-semibold">Film & showtime</th>
                        <th class="py-3.5 px-3 font-semibold">Cinema</th>
                        <th class="py-3.5 px-3 font-semibold">Holder</th>
                        <th class="py-3.5 px-3 text-center font-semibold">Status</th>
                        <th class="py-3.5 pl-3 pr-6 text-right font-semibold">Booking</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-slate-100">
                    @forelse($tickets as $ticket)
                        @php
                            $booking = $ticket->booking;
                            $showtime = $booking?->showtime;
                            $studio = $showtime?->studio;
                        @endphp
                        <tr class="hover:bg-slate-50 transition">
                            <td class="py-3 pl-6 pr-3">
                                <p class="font-mono font-bold text-slate-900">{{ $ticket->ticket_code }}</p>
                                <p class="text-[10px] text-slate-400">Issued {{ $ticket->issued_at?->format('d M Y H:i') ?? '-' }}</p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $showtime?->title?->title ?? 'Removed film' }}</p>
                                <p class="text-[11px] text-slate-400">
                                    {{ $showtime?->start_time?->format('d M Y H:i') ?? '-' }}
                                    @if($booking?->seat_labels) · {{ $booking->seat_labels }} @endif
                                </p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="text-slate-700 line-clamp-1">{{ $studio?->cinema?->name ?? '-' }}</p>
                                <p class="text-[11px] text-slate-400">{{ $studio?->name ?? '-' }}</p>
                            </td>
                            <td class="py-3 px-3">
                                <p class="font-semibold text-slate-800 line-clamp-1">{{ $booking?->user?->name ?? '-' }}</p>
                                <p class="text-[11px] text-slate-400 line-clamp-1">{{ $booking?->user?->email ?? '-' }}</p>
                            </td>
                            <td class="py-3 px-3 text-center">
                                @if(strtoupper((string) $ticket->status) === 'ACTIVE')
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-0.5 text-[10px] font-bold text-emerald-700">
                                        <span class="h-1.5 w-1.5 rounded-full bg-emerald-500"></span> Active
                                    </span>
                                @else
                                    <span class="inline-flex items-center gap-1.5 rounded-full bg-slate-100 px-2.5 py-0.5 text-[10px] font-bold text-slate-600">
                                        <span class="h-1.5 w-1.5 rounded-full bg-slate-400"></span> {{ ucfirst(strtolower((string) $ticket->status)) }}
                                    </span>
                                @endif
                            </td>
                            <td class="py-3 pl-3 pr-6 text-right">
                                <div class="flex items-center justify-end gap-1.5">
                                    @if(strtolower((string) $ticket->status) === 'active' && $booking)
                                        <button type="button" title="Cancel this e-ticket"
                                                onclick="openConfirmModal('{{ route('admin.bookings.cancel-ticket', $booking->id) }}', 'Cancel E-Ticket', 'Cancel this e-ticket? The ticket can no longer be used in the app.', 'Cancel ticket', true, 'POST')"
                                                class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 transition">
                                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636" />
                                            </svg>
                                        </button>
                                    @endif

                                    @if($booking)
                                        <a href="{{ route('admin.bookings.show', $booking->id) }}"
                                           title="Open booking"
                                           class="inline-flex items-center gap-1 rounded-lg px-2 py-1 text-[11px] font-semibold text-slate-500 hover:text-slate-900 hover:bg-slate-100 transition">
                                            {{ $booking->booking_code }}
                                            <svg class="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                                <path stroke-linecap="round" stroke-linejoin="round" d="M8.25 4.5l7.5 7.5-7.5 7.5" />
                                            </svg>
                                        </a>
                                    @else
                                        <span class="text-slate-300">—</span>
                                    @endif
                                </div>
                            </td>
                        </tr>
                    @empty
                        <tr>
                            <td colspan="6" class="py-12 text-center text-slate-400">No tickets found.</td>
                        </tr>
                    @endforelse
                </tbody>
            </table>
        </div>

        @if($tickets->hasPages())
            <div class="border-t border-slate-100 px-6 py-4">
                {{ $tickets->withQueryString()->links() }}
            </div>
        @endif
    </div>

</div>
@endsection
