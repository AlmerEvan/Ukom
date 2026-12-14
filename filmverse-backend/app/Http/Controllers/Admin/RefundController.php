<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Booking;
use Illuminate\Http\Request;

/**
 * Antrean permintaan refund dari aplikasi mobile.
 * Aksi approve / reject memakai endpoint booking yang sudah ada.
 */
class RefundController extends Controller
{
    /**
     * Daftar permintaan refund beserta riwayat yang sudah diproses.
     */
    public function index(Request $request)
    {
        $status = $request->query('status');
        $search = trim((string) $request->query('search', ''));

        if (!in_array($status, ['requested', 'approved', 'rejected'], true)) {
            $status = 'requested';
        }

        $query = Booking::with([
            'user:id,name,email',
            'showtime:id,title_id,studio_id,start_time,end_time,price',
            'showtime.title:id,title,poster_url',
            'showtime.studio:id,name,cinema_id',
            'showtime.studio.cinema:id,name,city',
        ])
            ->where('refund_status', $status);

        if ($search !== '') {
            $query->where(function ($q) use ($search) {
                $q->where('booking_code', 'like', '%' . $search . '%')
                    ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                        ->orWhere('email', 'like', '%' . $search . '%'));
            });
        }

        $bookings = $query->latest('refund_requested_at')->paginate(20)->withQueryString();

        $counts = [
            'requested' => Booking::where('refund_status', 'requested')->count(),
            'approved'  => Booking::where('refund_status', 'approved')->count(),
            'rejected'  => Booking::where('refund_status', 'rejected')->count(),
        ];

        $requestedAmount = Booking::where('refund_status', 'requested')->sum('total_amount');

        return view('admin.refunds.index', compact('bookings', 'counts', 'status', 'requestedAmount'));
    }
}
