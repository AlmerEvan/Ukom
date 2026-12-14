@extends('layouts.admin', ['title' => 'Booking ' . $booking->booking_code])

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

    @php
        $showtime = $booking->showtime;
        $studio = $showtime?->studio;
        $cinema = $studio?->cinema;
        $ticket = $booking->ticket;
        $payment = $booking->payment;

        $statusBadge = match ($booking->status) {
            'PAID' => 'bg-emerald-50 text-emerald-700 border-emerald-200',
            'PENDING' => 'bg-amber-50 text-amber-700 border-amber-200',
            'CANCELLED', 'FAILED' => 'bg-rose-50 text-rose-700 border-rose-200',
            default => 'bg-slate-100 text-slate-600 border-slate-200',
        };
    @endphp

    <!-- Top Action Bar -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.bookings.index') }}"
               class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
                <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
                </svg>
            </a>
            <div>
                <h1 class="text-xl font-bold tracking-tight text-slate-900 font-mono">{{ $booking->booking_code }}</h1>
            </div>
            <span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-[11px] font-bold {{ $statusBadge }}">
                {{ ucfirst(strtolower($booking->status)) }}
            </span>
        </div>

        <div class="flex items-center gap-2">
            @if(!in_array($booking->status, ['CANCELLED', 'EXPIRED'], true))
                <button type="button"
                        onclick="openConfirmModal('{{ route('admin.bookings.cancel', $booking->id) }}', 'Cancel Booking', 'Cancel this booking, release its seats and invalidate the e-ticket in the app?', 'Cancel booking', true, 'POST')"
                        class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 hover:bg-rose-100 transition shadow-2xs">
                    Cancel booking
                </button>
            @endif

            @if($ticket && $ticket->status !== 'cancelled')
                <button type="button"
                        onclick="openConfirmModal('{{ route('admin.bookings.cancel-ticket', $booking->id) }}', 'Cancel E-Ticket', 'Invalidate this e-ticket? The seat stays booked but the ticket moves to history in the app.', 'Cancel e-ticket', true, 'POST')"
                        class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition shadow-2xs">
                    Cancel e-ticket
                </button>
            @endif
            @if($booking->refund_status === 'requested')
                <button type="button"
                        onclick="openConfirmModal('{{ route('admin.bookings.refund.approve', $booking->id) }}', 'Approve Refund', 'Refund this booking, release the seats and invalidate the e-ticket?', 'Approve refund', true, 'POST')"
                        class="rounded-xl border border-amber-200 bg-amber-50 px-4 py-2 text-xs font-semibold text-amber-700 hover:bg-amber-100 transition shadow-2xs">
                    Approve refund
                </button>
                <button type="button"
                        onclick="openConfirmModal('{{ route('admin.bookings.refund.reject', $booking->id) }}', 'Decline Refund', 'Decline this refund request? The booking stays paid and the ticket stays valid.', 'Decline refund', false, 'POST')"
                        class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition shadow-2xs">
                    Decline refund
                </button>
            @endif
        </div>

        @if($booking->refund_status !== 'none')
            <div class="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-xs text-slate-600 shadow-2xs">
                <span class="font-bold uppercase tracking-wide text-[10px] text-slate-400">Refund</span>
                <span class="ml-2 inline-flex items-center rounded-full border px-2.5 py-0.5 text-[11px] font-bold {{ $booking->refund_status === 'approved' ? 'border-emerald-200 bg-emerald-50 text-emerald-700' : ($booking->refund_status === 'rejected' ? 'border-rose-200 bg-rose-50 text-rose-700' : 'border-amber-200 bg-amber-50 text-amber-700') }}">
                    {{ ucfirst($booking->refund_status) }}
                </span>
                @if($booking->refund_reason)
                    <p class="mt-2 text-slate-500">Reason: {{ $booking->refund_reason }}</p>
                @endif
                @if($booking->refund_requested_at)
                    <p class="mt-1 text-slate-400">Requested {{ $booking->refund_requested_at->format('d M Y H:i') }}</p>
                @endif
            </div>
        @endif
    </div>

    <div class="grid grid-cols-1 gap-6 lg:grid-cols-3">

        <!-- Left: show & seats -->
        <div class="space-y-6 lg:col-span-2">

            <!-- Show details -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <h2 class="text-sm font-bold text-slate-900">Show details</h2>

                <div class="mt-4 flex gap-4">
                    @if($showtime?->title?->poster_url)
                        <img src="{{ $showtime->title->poster_url }}" alt="{{ $showtime->title->title }}"
                             class="h-28 w-20 rounded-lg object-cover shrink-0 border border-slate-200">
                    @endif

                    <div class="grid flex-1 grid-cols-1 gap-x-6 gap-y-3 text-xs sm:grid-cols-2">
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Film</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $showtime?->title?->title ?? 'Removed film' }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Cinema</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $cinema?->name ?? '-' }}</p>
                            <p class="text-[11px] text-slate-400">{{ $cinema?->city ?? '' }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Studio</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $studio?->name ?? '-' }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Showtime</p>
                            <p class="mt-0.5 font-semibold text-slate-800">
                                {{ $showtime?->start_time?->format('d M Y, H:i') ?? '-' }}
                            </p>
                            <p class="text-[11px] text-slate-400">until {{ $showtime?->end_time?->format('H:i') ?? '-' }}</p>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Seats -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <div class="flex items-center justify-between">
                    <h2 class="text-sm font-bold text-slate-900">Seats</h2>
                    <span class="text-[11px] font-semibold text-slate-500">{{ $booking->total_seats }} seat(s)</span>
                </div>

                <div class="mt-4 flex flex-wrap gap-2">
                    @forelse($booking->bookingSeats as $bookingSeat)
                        <span class="inline-flex items-center rounded-lg border border-slate-200 bg-slate-50 px-2.5 py-1 text-[11px] font-bold text-slate-700">
                            {{ $bookingSeat->seat?->row_label }}{{ $bookingSeat->seat?->seat_number }}
                            <span class="ml-1.5 font-medium text-slate-400">
                                Rp {{ number_format((int) $bookingSeat->price, 0, ',', '.') }}
                            </span>
                        </span>
                    @empty
                        <span class="text-xs text-slate-400">No seats attached (released or expired).</span>
                    @endforelse
                </div>
            </div>

            <!-- Payment -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <h2 class="text-sm font-bold text-slate-900">Payment</h2>

                @if($payment)
                    <div class="mt-4 grid grid-cols-1 gap-x-6 gap-y-3 text-xs sm:grid-cols-2">
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Method</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $payment->payment_type ?? '-' }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Transaction status</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $payment->transaction_status ?? '-' }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Midtrans order ID</p>
                            <p class="mt-0.5 font-mono text-[11px] text-slate-700 break-all">{{ $payment->midtrans_order_id }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Gross amount</p>
                            <p class="mt-0.5 font-semibold text-slate-800">Rp {{ number_format((int) $payment->gross_amount, 0, ',', '.') }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Paid at</p>
                            <p class="mt-0.5 font-semibold text-slate-800">{{ $payment->paid_at?->format('d M Y, H:i') ?? '-' }}</p>
                        </div>
                    </div>
                @else
                    <p class="mt-3 text-xs text-slate-400">No payment record for this booking.</p>
                @endif
            </div>
        </div>

        <!-- Right: user, totals, e-ticket -->
        <div class="space-y-6">

            <!-- User -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <h2 class="text-sm font-bold text-slate-900">Booked by</h2>
                <p class="mt-3 text-xs font-semibold text-slate-800">{{ $booking->user?->name ?? 'Deleted user' }}</p>
                <p class="text-[11px] text-slate-400">{{ $booking->user?->email ?? '-' }}</p>
                <p class="mt-1 font-mono text-[10px] text-slate-300">{{ $booking->user_id }}</p>

                @if($booking->user)
                    <a href="{{ route('admin.users.show', $booking->user_id) }}"
                       class="mt-4 inline-flex items-center gap-1.5 rounded-xl border border-slate-200 bg-white px-3 py-1.5 text-[11px] font-semibold text-slate-700 hover:bg-slate-50 transition">
                        <svg class="h-3.5 w-3.5 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                            <path stroke-linecap="round" stroke-linejoin="round" d="M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z" />
                            <path stroke-linecap="round" stroke-linejoin="round" d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" />
                        </svg>
                        View user profile
                    </a>
                @endif
            </div>

            <!-- Totals -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <h2 class="text-sm font-bold text-slate-900">Amount</h2>

                <div class="mt-3 space-y-2 text-xs">
                    <div class="flex items-center justify-between">
                        <span class="text-slate-500">Subtotal</span>
                        <span class="font-medium text-slate-800">Rp {{ number_format((int) $booking->subtotal, 0, ',', '.') }}</span>
                    </div>
                    <div class="flex items-center justify-between">
                        <span class="text-slate-500">Service fee</span>
                        <span class="font-medium text-slate-800">Rp {{ number_format((int) $booking->service_fee, 0, ',', '.') }}</span>
                    </div>
                    <div class="flex items-center justify-between border-t border-slate-100 pt-2">
                        <span class="font-semibold text-slate-700">Total</span>
                        <span class="font-black text-slate-900">Rp {{ number_format((int) $booking->total_amount, 0, ',', '.') }}</span>
                    </div>
                </div>
            </div>

            <!-- E-ticket -->
            <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
                <h2 class="text-sm font-bold text-slate-900">E-ticket</h2>

                @if($ticket)
                    <div class="mt-3 space-y-2 text-xs">
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Ticket code</p>
                            <p class="mt-0.5 font-mono font-semibold text-slate-800">{{ $ticket->ticket_code }}</p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Status</p>
                            <p class="mt-0.5">
                                <span class="inline-flex items-center rounded-full px-2.5 py-0.5 text-[10px] font-bold {{ $ticket->status === 'active' ? 'bg-emerald-50 text-emerald-700' : 'bg-slate-100 text-slate-600' }}">
                                    {{ ucfirst($ticket->status) }}
                                </span>
                            </p>
                        </div>
                        <div>
                            <p class="text-[11px] font-semibold uppercase tracking-wide text-slate-400">Issued</p>
                            <p class="mt-0.5 font-medium text-slate-700">{{ $ticket->issued_at?->format('d M Y, H:i') ?? '-' }}</p>
                        </div>
                    </div>
                @else
                    <p class="mt-3 text-xs text-slate-400">No e-ticket issued yet.</p>
                @endif
            </div>
        </div>
    </div>

</div>
@endsection
