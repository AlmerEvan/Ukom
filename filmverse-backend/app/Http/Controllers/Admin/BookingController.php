<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Booking;
use App\Models\BookingSeat;
use App\Models\Notification;
use App\Models\Payment;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class BookingController extends Controller
{
    /**
     * Daftar booking + pembayaran dari aplikasi mobile.
     */
    public function index(Request $request)
    {
        $status = $request->query('status');
        $search = $request->query('search');

        $allowed = ['PENDING', 'PAID', 'EXPIRED', 'CANCELLED', 'FAILED'];

        $query = Booking::with([
            'user:id,name,email',
            'showtime.title:id,title,poster_url',
            'showtime.studio.cinema:id,name,city',
            'payment:id,booking_id,transaction_status,payment_type,gross_amount',
            'ticket:id,booking_id,ticket_code,status',
        ]);

        if ($status && in_array(strtoupper($status), $allowed, true)) {
            $query->where('status', strtoupper($status));
        }

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->where('booking_code', 'like', '%' . $search . '%')
                    ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                        ->orWhere('email', 'like', '%' . $search . '%'))
                    ->orWhereHas('showtime.title', fn ($t) => $t->where('title', 'like', '%' . $search . '%'))
                    ->orWhereHas('showtime.studio.cinema', fn ($c) => $c->where('name', 'like', '%' . $search . '%'));
            });
        }

        $bookings = $query->latest()->paginate(20)->withQueryString();

        $paidQuery = Booking::where('status', 'PAID');

        $stats = [
            'revenue' => (int) (clone $paidQuery)->sum('total_amount'),
            'tickets_sold' => (int) (clone $paidQuery)->sum('total_seats'),
            'paid' => (clone $paidQuery)->count(),
            'pending' => Booking::where('status', 'PENDING')->count(),
        ];

        $counts = [
            'all' => Booking::count(),
            'PENDING' => Booking::where('status', 'PENDING')->count(),
            'PAID' => Booking::where('status', 'PAID')->count(),
            'EXPIRED' => Booking::where('status', 'EXPIRED')->count(),
            'CANCELLED' => Booking::where('status', 'CANCELLED')->count(),
            'FAILED' => Booking::where('status', 'FAILED')->count(),
        ];

        return view('admin.bookings.index', compact('bookings', 'counts', 'stats', 'status'));
    }

    /**
     * Detail booking, kursi, pembayaran, dan e-ticket.
     */
    public function show(int $id)
    {
        $booking = Booking::with([
            'user',
            'showtime.title',
            'showtime.studio.cinema.provider',
            'bookingSeats.seat',
            'payment',
            'ticket',
        ])->find($id);

        if (!$booking) {
            return redirect()->route('admin.bookings.index')->with('error', 'Booking not found.');
        }

        return view('admin.bookings.show', compact('booking'));
    }

    /**
     * Batalkan booking: lepas kursi + batalkan e-ticket di aplikasi.
     */
    public function cancel(Request $request, int $id)
    {
        $booking = Booking::with('ticket')->find($id);

        if (!$booking) {
            return redirect()->route('admin.bookings.index')->with('error', 'Booking not found.');
        }

        if (in_array($booking->status, ['CANCELLED', 'EXPIRED'], true)) {
            return back()->with('error', "Booking is already {$booking->status}.");
        }

        DB::transaction(function () use ($booking) {
            BookingSeat::where('booking_id', $booking->id)->delete();

            $booking->update(['status' => 'CANCELLED']);

            if ($booking->ticket) {
                $booking->ticket->update(['status' => 'cancelled']);
            }

            $payment = Payment::where('booking_id', $booking->id)->first();
            if ($payment && $payment->transaction_status !== 'refunded') {
                $payment->update(['transaction_status' => 'refunded']);
            }
        });

        return back()->with('success', "Booking {$booking->booking_code} cancelled and seats released.");
    }

    /**
     * Setujui refund: kembalikan dana + batalkan booking.
     */
    public function approveRefund(int $id)
    {
        $booking = Booking::with('ticket')->find($id);

        if (!$booking) {
            return redirect()->route('admin.bookings.index')->with('error', 'Booking not found.');
        }

        DB::transaction(function () use ($booking) {
            BookingSeat::where('booking_id', $booking->id)->delete();

            $booking->update([
                'status'               => 'CANCELLED',
                'refund_status'        => 'approved',
                'refund_processed_at'  => now(),
            ]);

            if ($booking->ticket) {
                $booking->ticket->update(['status' => 'cancelled']);
            }

            $payment = Payment::where('booking_id', $booking->id)->first();
            if ($payment && $payment->transaction_status !== 'refunded') {
                $payment->update(['transaction_status' => 'refunded']);
            }

            Notification::create([
                'user_id'    => $booking->user_id,
                'type'       => 'refund_approved',
                'title'      => 'Refund approved',
                'message'    => 'Your refund for booking ' . $booking->booking_code . ' has been approved.',
                'action_key' => 'refund_' . $booking->id,
                'extra_data' => ['booking_id' => $booking->id],
            ]);
        });

        return back()->with('success', 'Refund approved for ' . $booking->booking_code . '.');
    }

    /**
     * Tolak permintaan refund.
     */
    public function rejectRefund(int $id)
    {
        $booking = Booking::find($id);

        if (!$booking) {
            return redirect()->route('admin.bookings.index')->with('error', 'Booking not found.');
        }

        $booking->update([
            'refund_status'       => 'rejected',
            'refund_processed_at' => now(),
        ]);

        Notification::create([
            'user_id'    => $booking->user_id,
            'type'       => 'refund_rejected',
            'title'      => 'Refund request declined',
            'message'    => 'Your refund request for booking ' . $booking->booking_code . ' was declined.',
            'action_key' => 'refund_rejected_' . $booking->id,
            'extra_data' => ['booking_id' => $booking->id],
        ]);

        return back()->with('success', 'Refund request declined for ' . $booking->booking_code . '.');
    }

    /**
     * Batalkan e-ticket saja (kursi tetap terpakai, tiket tidak bisa dipakai masuk).
     */
    public function cancelTicket(int $id)
    {
        $booking = Booking::with('ticket')->find($id);

        if (!$booking) {
            return redirect()->route('admin.bookings.index')->with('error', 'Booking not found.');
        }

        if (!$booking->ticket) {
            return back()->with('error', 'This booking has no e-ticket.');
        }

        if ($booking->ticket->status === 'cancelled') {
            return back()->with('error', 'E-ticket is already cancelled.');
        }

        $booking->ticket->update(['status' => 'cancelled']);

        return back()->with('success', "E-ticket for {$booking->booking_code} cancelled.");
    }
}
