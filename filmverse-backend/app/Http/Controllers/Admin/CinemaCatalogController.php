<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Activity;
use App\Models\Booking;
use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Notification;
use App\Models\Review;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Support\TitleAvailability;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

/**
 * Kontrol admin atas film yang tayang di bioskop:
 * verifikasi film baru dari pemilik bioskop, menampilkan / menarik film,
 * dan menggabungkan film duplikat menjadi satu data master.
 */
class CinemaCatalogController extends Controller
{
    /**
     * Basis query: film yang tayang (now playing) atau sudah diajukan bioskop.
     */
    private function baseQuery()
    {
        return Title::query()->where(function ($query) {
            $query->where('is_now_playing', true)
                ->orWhereHas('filmSubmissions', fn ($submission) => $submission->where('status', 'approved'));
        });
    }
    /**
     * Daftar film + jumlah bioskop & jadwal aktif.
     */
    public function index(Request $request)
    {
        TitleAvailability::syncAll();

        $filter = $request->query('filter');
        $search = trim((string) $request->query('search', ''));

        // Hanya film yang tayang di bioskop atau sudah diajukan oleh minimal satu bioskop.
        // Film katalog lain (mis. Coming Soon / arsip) tidak ditampilkan di halaman ini.
        $query = $this->baseQuery()
            ->withCount([
                'filmSubmissions as active_cinemas_count' => fn ($q) => $q->where('status', 'approved')
                    ->where('removal_status', 'none'),
            ])
            ->withCount([
                'showtimes as active_showtimes_count' => fn ($q) => $q->where('is_active', true)
                    ->where('end_time', '>', now()),
            ]);

        if ($filter === 'unverified') {
            $query->where('is_verified', false);
        } elseif ($filter === 'now_playing') {
            $query->where('is_now_playing', true);
        } elseif ($filter === 'hidden') {
            $query->where('is_verified', true)->where('is_now_playing', false);
        }

        if ($search !== '') {
            $query->where('title', 'like', '%' . $search . '%');
        }

        $titles = $query->orderByRaw('is_verified asc, is_now_playing desc')
            ->orderBy('title')
            ->paginate(20)
            ->withQueryString();

        $counts = [
            'all'         => (clone $this->baseQuery())->count(),
            'unverified'  => (clone $this->baseQuery())->where('is_verified', false)->count(),
            'now_playing' => (clone $this->baseQuery())->where('is_now_playing', true)->count(),
            'hidden'      => (clone $this->baseQuery())->where('is_verified', true)->where('is_now_playing', false)->count(),
        ];

        // Pilihan film master saat menggabungkan duplikat (hanya film yang relevan).
        $mergeOptions = (clone $this->baseQuery())->orderBy('title')->get(['id', 'title']);

        // Permintaan pencabutan film yang menunggu admin
        $removalRequests = FilmSubmission::with(['cinema:id,name', 'title:id,title,poster_url'])
            ->where('removal_status', 'pending')
            ->latest()
            ->get();

        return view('admin.cinema-catalog.index', compact('titles', 'counts', 'filter', 'removalRequests', 'mergeOptions'));
    }

    /**
     * Verifikasi data film (setelah admin melengkapi data di halaman edit) dan
     * aktifkan semua pengajuan bioskop yang menunggu.
     */
    public function verify(string $id)
    {
        $title = Title::find($id);

        if (!$title) {
            return back()->with('error', 'Film not found.');
        }

        $title->update([
            'is_verified' => true,
            'verified_at' => now(),
        ]);

        FilmSubmission::where('title_id', $title->id)
            ->where('status', 'pending')
            ->update([
                'status'      => 'approved',
                'reviewed_by' => auth()->id(),
                'reviewed_at' => now(),
            ]);

        TitleAvailability::recalculate((string) $title->id);

        return back()->with('success', '"' . $title->title . '" is verified and now available to cinemas.');
    }

    /**
     * Tarik / tampilkan film secara manual.
     */
    public function toggleStatus(string $id)
    {
        $title = Title::find($id);

        if (!$title) {
            return back()->with('error', 'Film not found.');
        }

        if ($title->is_now_playing) {
            $title->update(['is_now_playing' => false, 'cinema_status' => null]);

            return back()->with('success', '"' . $title->title . '" is hidden from In Cinema.');
        }

        $hasShowtime = Showtime::where('title_id', $title->id)
            ->where('is_active', true)
            ->where('end_time', '>', now())
            ->exists();

        if (!$hasShowtime) {
            return back()->with('error', 'This film has no upcoming showtime, so it cannot appear in In Cinema yet.');
        }

        $title->update(['is_now_playing' => true, 'cinema_status' => 'NOW_PLAYING']);

        return back()->with('success', '"' . $title->title . '" now appears in In Cinema.');
    }

    /**
     * Gabungkan film duplikat: pindahkan semua relasi ke film master lalu hapus duplikat.
     */
    public function merge(Request $request, string $id)
    {
        $request->validate([
            'target_id' => ['required', 'string', 'exists:titles,id'],
        ]);

        $source = Title::find($id);
        $target = Title::find($request->input('target_id'));

        if (!$source || !$target) {
            return back()->with('error', 'Film not found.');
        }

        if ($source->id === $target->id) {
            return back()->with('error', 'Choose a different film to merge into.');
        }

        DB::transaction(function () use ($source, $target) {
            // Review & aktivitas pengguna
            Review::where('content_id', $source->id)->update(['content_id' => $target->id]);
            Activity::where('title_id', $source->id)->update(['title_id' => $target->id]);
            DB::table('watched_films')->where('title_id', $source->id)->update(['title_id' => $target->id]);

            // Pengajuan bioskop: kalau bioskop sudah punya pengajuan untuk film master, hapus yang duplikat
            $sourceSubmissions = FilmSubmission::where('title_id', $source->id)->get();

            foreach ($sourceSubmissions as $submission) {
                $exists = FilmSubmission::where('cinema_id', $submission->cinema_id)
                    ->where('title_id', $target->id)
                    ->exists();

                if ($exists) {
                    $submission->delete();
                } else {
                    $submission->update(['title_id' => $target->id]);
                }
            }

            // Jadwal tayang
            Showtime::where('title_id', $source->id)->update(['title_id' => $target->id]);

            // Data pendukung
            DB::table('cast_title')->where('title_id', $source->id)->delete();
            DB::table('genre_title')->where('title_id', $source->id)->update(['title_id' => $target->id]);
            DB::table('provider_title')->where('title_id', $source->id)->delete();

            // Notifikasi film ini tidak lagi relevan
            Notification::where('film_id', $source->id)->delete();

            $source->delete();

            TitleAvailability::recalculate((string) $target->id);
        });

        return back()->with('success', '"' . $source->title . '" merged into "' . $target->title . '".');
    }

    /**
     * Setujui permintaan pencabutan film dari bioskop.
     */
    public function approveRemoval(int $submissionId)
    {
        $submission = FilmSubmission::find($submissionId);

        if (!$submission) {
            return back()->with('error', 'Submission not found.');
        }

        $admin = auth()->user();
        $submission->approveRemoval($admin);

        return back()->with('success', 'Removal approved. Film is no longer scheduled at that cinema.');
    }

    /**
     * Tolak permintaan pencabutan film (film tetap tayang).
     */
    public function rejectRemoval(Request $request, int $submissionId)
    {
        $submission = FilmSubmission::find($submissionId);

        if (!$submission) {
            return back()->with('error', 'Submission not found.');
        }

        $submission->rejectRemoval(auth()->user(), $request->input('reason'));

        return back()->with('success', 'Removal request rejected. The film stays on screen.');
    }
}
