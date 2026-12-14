<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\CustomListComment;
use App\Models\ReviewComment;
use Illuminate\Http\Request;

/**
 * Moderasi komentar dari aplikasi mobile: komentar review film
 * dan komentar custom list.
 */
class CommentController extends Controller
{
    /**
     * Daftar komentar (review / list) dengan filter pencarian.
     */
    public function index(Request $request)
    {
        $type = $request->query('type') === 'list' ? 'list' : 'review';
        $search = trim((string) $request->query('search', ''));

        if ($type === 'list') {
            $query = CustomListComment::with([
                'user:id,name,email,avatar_url',
                'list:id,name,user_id,is_public',
                'list.user:id,name',
            ]);
        } else {
            $query = ReviewComment::with([
                'user:id,name,email,avatar_url',
                'review:id,content_id,rating,review_text,user_id,is_hidden',
                'review.user:id,name',
                'review.title:id,title,poster_url',
            ]);
        }

        if ($search !== '') {
            $query->where(function ($q) use ($search, $type) {
                $q->where('comment', 'like', '%' . $search . '%')
                    ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%'));

                if ($type === 'list') {
                    $q->orWhereHas('list', fn ($l) => $l->where('name', 'like', '%' . $search . '%'));
                } else {
                    $q->orWhereHas('review.title', fn ($t) => $t->where('title', 'like', '%' . $search . '%'));
                }
            });
        }

        $comments = $query->latest()->paginate(25)->withQueryString();

        $counts = [
            'review' => ReviewComment::count(),
            'list'   => CustomListComment::count(),
            'today'  => ReviewComment::whereDate('created_at', today())->count()
                + CustomListComment::whereDate('created_at', today())->count(),
        ];

        return view('admin.comments.index', compact('comments', 'counts', 'type'));
    }

    /**
     * Hapus komentar permanen (komentar hilang dari aplikasi).
     */
    public function destroy(Request $request, string $type, int $id)
    {
        $model = $type === 'list' ? CustomListComment::find($id) : ReviewComment::find($id);

        if (!$model) {
            return back()->with('error', 'Comment not found.');
        }

        $model->delete();

        return back()->with('success', 'Comment deleted permanently.');
    }
}
