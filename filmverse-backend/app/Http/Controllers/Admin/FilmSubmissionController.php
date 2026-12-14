<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\FilmSubmission;
use App\Models\User;
use App\Support\TitleAvailability;
use Illuminate\Http\Request;

class FilmSubmissionController extends Controller
{
    /**
     * Tampilkan daftar pengajuan film.
     */
    public function index(Request $request)
    {
        $currentStatus = $request->query('status');

        $query = FilmSubmission::with(['cinema', 'title', 'reviewer'])
            // Film yang sudah dicabut dari tayang tidak lagi tampil di tabel admin
            ->where('removal_status', '!=', 'approved');

        if ($currentStatus && in_array($currentStatus, ['pending', 'approved', 'rejected'])) {
            $query->where('status', $currentStatus);
        }

        // Pending didahulukan, lalu created_at descending
        $submissions = $query
            ->orderByRaw("CASE WHEN status = 'pending' THEN 0 ELSE 1 END")
            ->orderByDesc('created_at')
            ->paginate(20)
            ->withQueryString();

        $visible = fn () => FilmSubmission::where('removal_status', '!=', 'approved');

        $counts = [
            'all'      => $visible()->count(),
            'pending'  => $visible()->where('status', 'pending')->count(),
            'approved' => $visible()->where('status', 'approved')->count(),
            'rejected' => $visible()->where('status', 'rejected')->count(),
        ];

        $pendingRemovalCount = FilmSubmission::where('removal_status', 'pending')->count();

        return view('admin.film-submissions.index', compact(
            'submissions', 'counts', 'currentStatus', 'pendingRemovalCount'
        ));
    }

    /**
     * Tampilkan detail pengajuan film.
     */
    public function show(int $id)
    {
        $submission = FilmSubmission::with(['cinema', 'title', 'reviewer'])->findOrFail($id);

        return view('admin.film-submissions.show', compact('submission'));
    }

    /**
     * Setujui pengajuan film.
     */
    public function approve(Request $request, int $id)
    {
        $submission = FilmSubmission::findOrFail($id);

        if ($submission->status !== 'pending') {
            return back()->with('error', 'This submission has already been processed.');
        }

        $admin = auth()->user() ?? User::where('role', 'admin')->firstOrFail();

        $submission->approve($admin);

        // Film yang disetujui langsung ditandai terverifikasi sehingga tampil
        // di halaman Films in Cinema dan siap dilengkapi datanya.
        $submission->title()->update([
            'is_verified' => true,
            'verified_at' => now(),
        ]);

        TitleAvailability::recalculate((string) $submission->title_id);

        // Langsung arahkan admin ke layar Edit Film untuk melengkapi data film.
        return redirect()
            ->route('admin.titles.edit', $submission->title_id)
            ->with('success', "Film \"{$submission->title?->title}\" approved and verified. Complete its details below.");
    }

    /**
     * Tolak pengajuan film.
     */
    public function reject(Request $request, int $id)
    {
        $request->validate([
            'rejection_reason' => ['required', 'string', 'min:10'],
        ], [
            'rejection_reason.required' => 'A rejection reason is required.',
            'rejection_reason.min'      => 'Alasan penolakan minimal 10 karakter.',
        ]);

        $submission = FilmSubmission::findOrFail($id);

        if ($submission->status !== 'pending') {
            return back()->with('error', 'This submission has already been processed.');
        }

        $admin = auth()->user() ?? User::where('role', 'admin')->firstOrFail();

        $submission->reject($admin, $request->rejection_reason);

        return back()->with('success', "Submission for \"{$submission->title?->title}\" has been rejected.");
    }

    /**
     * Setujui permintaan pencabutan film.
     */
    public function approveRemoval(Request $request, int $id)
    {
        $submission = FilmSubmission::findOrFail($id);

        if ($submission->removal_status !== 'pending') {
            return back()->with('error', 'There is no pending removal request for this submission.');
        }

        $admin = auth()->user() ?? User::where('role', 'admin')->firstOrFail();

        $submission->approveRemoval($admin);

        return back()->with('success', "Removal approved. Film \"{$submission->title?->title}\" is no longer scheduled at that cinema.");
    }

    /**
     * Tolak permintaan pencabutan film (film tetap tayang).
     */
    public function rejectRemoval(Request $request, int $id)
    {
        $submission = FilmSubmission::findOrFail($id);

        if ($submission->removal_status !== 'pending') {
            return back()->with('error', 'There is no pending removal request for this submission.');
        }

        $admin = auth()->user() ?? User::where('role', 'admin')->firstOrFail();

        $submission->rejectRemoval($admin, $request->input('reason'));

        return back()->with('success', 'Removal request rejected. The film stays on screen.');
    }
}
