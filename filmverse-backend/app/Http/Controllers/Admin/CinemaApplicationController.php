<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\CinemaApplication;
use App\Models\User;
use Illuminate\Http\Request;

class CinemaApplicationController extends Controller
{
    /**
     * Tampilkan daftar pengajuan bioskop.
     */
    public function index(Request $request)
    {
        $currentStatus = $request->query('status');

        $query = CinemaApplication::with(['user', 'reviewer']);

        if ($currentStatus && in_array($currentStatus, ['pending', 'approved', 'rejected'])) {
            $query->where('status', $currentStatus);
        }

        // Pending didahulukan, lalu created_at descending
        $applications = $query
            ->orderByRaw("CASE WHEN status = 'pending' THEN 0 ELSE 1 END")
            ->orderByDesc('created_at')
            ->paginate(20)
            ->withQueryString();

        $counts = [
            'all'      => CinemaApplication::count(),
            'pending'  => CinemaApplication::where('status', 'pending')->count(),
            'approved' => CinemaApplication::where('status', 'approved')->count(),
            'rejected' => CinemaApplication::where('status', 'rejected')->count(),
        ];

        return view('admin.cinema-applications.index', compact('applications', 'counts', 'currentStatus'));
    }

    /**
     * Tampilkan detail pengajuan bioskop.
     */
    public function show($id)
    {
        $application = CinemaApplication::with(['user', 'reviewer'])->findOrFail($id);

        return view('admin.cinema-applications.show', compact('application'));
    }

    /**
     * Setujui pengajuan bioskop.
     */
    public function approve(Request $request, $id)
    {
        $application = CinemaApplication::findOrFail($id);

        if ($application->status !== 'pending') {
            return back()->with('error', 'This application has already been processed.');
        }

        $admin = auth()->user();
        if (!$admin) {
            $admin = User::where('role', 'admin')->firstOrFail();
        }

        $application->approve($admin);

        return back()->with('success', "Cinema {$application->cinema_name} has been approved and the owner account is now active.");
    }

    /**
     * Tolak pengajuan bioskop.
     */
    public function reject(Request $request, $id)
    {
        $request->validate([
            'rejection_reason' => ['required', 'string', 'min:10'],
        ], [
            'rejection_reason.required' => 'A rejection reason is required.',
            'rejection_reason.min'      => 'Alasan penolakan minimal 10 karakter.',
        ]);

        $application = CinemaApplication::findOrFail($id);

        if ($application->status !== 'pending') {
            return back()->with('error', 'This application has already been processed.');
        }

        $admin = auth()->user();
        if (!$admin) {
            $admin = User::where('role', 'admin')->firstOrFail();
        }

        $application->reject($admin, $request->rejection_reason);

        return back()->with('success', "Application for {$application->cinema_name} has been rejected.");
    }
}
