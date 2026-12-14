<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Booking;
use App\Models\Cinema;
use App\Models\Seat;
use App\Models\Showtime;
use App\Models\Studio;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class CinemaController extends Controller
{
    /**
     * Cinemas that actually run in the app (booking flow).
     */
    public function index(Request $request)
    {
        $search = $request->query('search');
        $city = $request->query('city');

        $query = Cinema::with(['owner:id,name,email', 'provider:id,name'])
            ->withCount('studios')
            ->withSum('studios as seats_total', 'capacity');

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->where('name', 'like', '%' . $search . '%')
                    ->orWhere('city', 'like', '%' . $search . '%')
                    ->orWhere('address', 'like', '%' . $search . '%');
            });
        }

        if ($city && $city !== 'all') {
            $query->where('city', $city);
        }

        $cinemas = $query->orderBy('name')->paginate(15)->withQueryString();

        $cities = Cinema::query()
            ->whereNotNull('city')
            ->where('city', '!=', '')
            ->distinct()
            ->orderBy('city')
            ->pluck('city');

        $stats = [
            'cinemas'         => Cinema::count(),
            'studios'         => Studio::count(),
            'seats'           => (int) Studio::sum('capacity'),
            'showtimes_today' => Showtime::whereDate('start_time', now()->toDateString())->count(),
        ];

        return view('admin.cinemas.index', compact('cinemas', 'cities', 'stats'));
    }

    /**
     * Cinemas detail: studios, seat capacity and the showtime schedule.
     */
    public function show(int $id)
    {
        $cinema = Cinema::with(['owner:id,name,email', 'provider:id,name'])->findOrFail($id);

        $studios = Studio::where('cinema_id', $cinema->id)
            ->withCount(['seats', 'showtimes'])
            ->orderBy('name')
            ->get();

        $studioIds = $studios->pluck('id');

        $showtimes = Showtime::with(['title:id,title,poster_url', 'studio:id,name'])
            ->whereIn('studio_id', $studioIds)
            ->orderByDesc('start_time')
            ->limit(50)
            ->get();

        $stats = [
            'studios'      => $studios->count(),
            'seats'        => (int) $studios->sum('capacity'),
            'showtimes'    => Showtime::whereIn('studio_id', $studioIds)->count(),
            'bookings'     => Booking::whereHas('showtime', fn ($q) => $q->whereIn('studio_id', $studioIds))->count(),
        ];

        return view('admin.cinemas.show', compact('cinema', 'studios', 'showtimes', 'stats'));
    }

    /**
     * Hapus bioskop. Ditolak jika sudah ada pesanan/tiket agar data transaksi tidak hilang.
     */
    public function destroy(int $id)
    {
        $cinema = Cinema::find($id);

        if (!$cinema) {
            return back()->with('error', 'Cinema not found.');
        }

        $studioIds = Studio::where('cinema_id', $cinema->id)->pluck('id');

        $hasTransactions = Booking::whereHas('showtime', fn ($q) => $q->whereIn('studio_id', $studioIds))->exists();

        if ($hasTransactions) {
            return back()->with('error', 'This cinema already has bookings. Remove its showtimes instead of deleting the cinema.');
        }

        DB::transaction(function () use ($cinema, $studioIds) {
            Showtime::whereIn('studio_id', $studioIds)->delete();
            Seat::whereIn('studio_id', $studioIds)->delete();
            Studio::whereIn('id', $studioIds)->delete();
            $cinema->delete();
        });

        return redirect()->route('admin.cinemas.index')->with('success', 'Cinema deleted.');
    }
}
