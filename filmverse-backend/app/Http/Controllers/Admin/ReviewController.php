<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Review;
use Illuminate\Http\Request;

class ReviewController extends Controller
{
    /**
     * Daftar review film dari pengguna aplikasi (moderasi).
     */
    public function index(Request $request)
    {
        $status = $request->query('status');
        $search = $request->query('search');
        $rating = $request->query('rating');

        $query = Review::with(['user:id,name,email,avatar_url', 'title:id,title,poster_url'])
            ->withCount(['likes', 'reports']);

        if ($status === 'hidden') {
            $query->where('is_hidden', true);
        } elseif ($status === 'visible') {
            $query->where('is_hidden', false);
        }

        if ($rating !== null && $rating !== '' && is_numeric($rating)) {
            $query->where('rating', (float) $rating);
        }

        if ($search) {
            $query->where(function ($q) use ($search) {
                $q->where('review_text', 'like', '%' . $search . '%')
                    ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%'))
                    ->orWhereHas('title', fn ($t) => $t->where('title', 'like', '%' . $search . '%'));
            });
        }

        $reviews = $query->latest()->paginate(20)->withQueryString();

        $counts = [
            'all'     => Review::count(),
            'visible' => Review::where('is_hidden', false)->count(),
            'hidden'  => Review::where('is_hidden', true)->count(),
        ];

        return view('admin.reviews.index', compact('reviews', 'counts', 'status'));
    }

    /**
     * Sembunyikan / tampilkan kembali review di aplikasi (hidden review dihapus
     * dari daftar review publik di aplikasi mobile).
     */
    public function toggleVisibility(Request $request, int $id)
    {
        $review = Review::find($id);

        if (!$review) {
            return back()->with('error', 'Review not found.');
        }

        $reason = $request->input('reason');

        if ($review->is_hidden) {
            $review->update([
                'is_hidden'     => false,
                'hidden_at'     => null,
                'hidden_reason' => null,
            ]);

            return back()->with('success', 'Review is visible in the app again.');
        }

        $review->update([
            'is_hidden'     => true,
            'hidden_at'     => now(),
            'hidden_reason' => $reason ?: 'Hidden by administrator',
        ]);

        return back()->with('success', 'Review hidden from the app.');
    }

    /**
     * Hapus review permanen.
     */
    public function destroy(int $id)
    {
        $review = Review::find($id);

        if (!$review) {
            return back()->with('error', 'Review not found.');
        }

        $review->delete();

        return back()->with('success', 'Review deleted permanently.');
    }
}
