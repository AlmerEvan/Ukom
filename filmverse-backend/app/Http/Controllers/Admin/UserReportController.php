<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use App\Models\UserReport;
use Illuminate\Http\Request;

class UserReportController extends Controller
{
    /**
     * Reports sent from the mobile app (Report user on another profile).
     */
    public function index(Request $request)
    {
        $status = $request->query('status');
        $reason = $request->query('reason');
        $search = $request->query('search');

        $allowed = ['open', 'handled', 'dismissed'];

        $query = UserReport::with([
            'reporter:id,name,email,avatar_url,status',
            'reported:id,name,email,avatar_url,status,profile_visibility',
        ]);

        if ($status && in_array($status, $allowed, true)) {
            $query->where('status', $status);
        }

        if ($reason && $reason !== 'all') {
            $query->where('reason', $reason);
        }

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->whereHas('reporter', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                        ->orWhere('email', 'like', '%' . $search . '%'))
                    ->orWhereHas('reported', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                        ->orWhere('email', 'like', '%' . $search . '%'));
            });
        }

        $reports = $query->latest()->paginate(20)->withQueryString();

        $reasons = UserReport::query()
            ->whereNotNull('reason')
            ->distinct()
            ->orderBy('reason')
            ->pluck('reason');

        $counts = [
            'all'       => UserReport::count(),
            'open'      => UserReport::where('status', 'open')->count(),
            'handled'   => UserReport::where('status', 'handled')->count(),
            'dismissed' => UserReport::where('status', 'dismissed')->count(),
        ];

        $stats = [
            'today'  => UserReport::whereDate('created_at', now()->toDateString())->count(),
            'banned' => User::where('status', 'banned')->count(),
            'repeat' => UserReport::open()
                ->select('reported_id')
                ->groupBy('reported_id')
                ->havingRaw('COUNT(*) > 1')
                ->get()
                ->count(),
        ];

        return view('admin.reports.index', compact('reports', 'reasons', 'counts', 'stats', 'status'));
    }

    /**
     * Block (ban) the reported user. The mobile app rejects their sign in.
     */
    public function blockUser(int $id)
    {
        $report = UserReport::with('reported:id,name')->findOrFail($id);

        if (!$report->reported) {
            return back()->with('error', 'Reported user not found.');
        }

        $report->reported->update(['status' => 'banned']);

        // Revoke active mobile sessions so the ban applies immediately.
        \App\Models\ApiToken::where('user_id', $report->reported_id)->delete();

        $this->markHandled($report, 'blocked');

        return back()->with('success', $report->reported->name . ' has been blocked and can no longer sign in to the app.');
    }

    /**
     * Close the report without any action against the reported user.
     */
    public function dismiss(int $id)
    {
        $report = UserReport::with('reported:id,name')->findOrFail($id);

        $this->markHandled($report, 'dismissed');

        return back()->with('success', 'Report about ' . ($report->reported?->name ?? 'this user') . ' has been dismissed.');
    }

    /**
     * Reopen a closed report.
     */
    public function reopen(int $id)
    {
        $report = UserReport::findOrFail($id);

        $report->update([
            'status'     => 'open',
            'handled_by' => null,
            'handled_at' => null,
        ]);

        return back()->with('success', 'Report reopened.');
    }

    /**
     * Permanent delete of the report row.
     */
    public function destroy(int $id)
    {
        UserReport::findOrFail($id)->delete();

        return back()->with('success', 'Report deleted.');
    }

    private function markHandled(UserReport $report, string $status): void
    {
        $report->update([
            'status'     => $status,
            'handled_by' => session('admin_user.email') ?? config('admin.email', 'admin@filmverse.com'),
            'handled_at' => now(),
        ]);
    }
}
