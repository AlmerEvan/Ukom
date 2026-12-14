<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Ticket;
use Illuminate\Http\Request;

/**
 * E-ticket yang terbit dari pemesanan di aplikasi mobile.
 */
class TicketController extends Controller
{
    /**
     * Daftar tiket dengan filter status & pencarian kode tiket.
     */
    public function index(Request $request)
    {
        $status = $request->query('status');
        $search = trim((string) $request->query('search', ''));

        $query = Ticket::with([
            'booking:id,booking_code,user_id,showtime_id,status,refund_status,total_amount,seat_labels,paid_at',
            'booking.user:id,name,email',
            'booking.showtime:id,title_id,studio_id,start_time,end_time,price',
            'booking.showtime.title:id,title,poster_url',
            'booking.showtime.studio:id,name,cinema_id',
            'booking.showtime.studio.cinema:id,name,city',
        ]);

        if ($status) {
            $query->where('status', $status);
        }

        if ($search !== '') {
            $query->where(function ($q) use ($search) {
                $q->where('ticket_code', 'like', '%' . $search . '%')
                    ->orWhereHas('booking', fn ($b) => $b->where('booking_code', 'like', '%' . $search . '%')
                        ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                            ->orWhere('email', 'like', '%' . $search . '%')));
            });
        }

        $tickets = $query->latest('issued_at')->paginate(20)->withQueryString();

        $counts = [
            'all' => Ticket::count(),
        ];

        $statuses = Ticket::query()
            ->select('status')
            ->distinct()
            ->pluck('status')
            ->filter()
            ->values();

        foreach ($statuses as $s) {
            $counts[$s] = Ticket::where('status', $s)->count();
        }

        return view('admin.tickets.index', compact('tickets', 'counts', 'statuses', 'status'));
    }
}
