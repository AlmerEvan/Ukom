<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\CustomList;
use App\Models\CustomListReport;
use Illuminate\Http\Request;

/**
 * Custom list buatan pengguna aplikasi (daftar film publik/privat)
 * beserta laporan dari pengguna lain.
 */
class CustomListController extends Controller
{
    /**
     * Daftar custom list dengan filter visibilitas dan pencarian.
     */
    public function index(Request $request)
    {
        $visibility = $request->query('visibility');
        $search = trim((string) $request->query('search', ''));
        $reported = $request->query('reported');

        $query = CustomList::with('user:id,name,email,avatar_url')
            ->withCount(['items', 'likes', 'comments']);

        if ($visibility === 'public') {
            $query->where('is_public', true);
        } elseif ($visibility === 'private') {
            $query->where('is_public', false);
        }

        if ($reported === '1') {
            $query->has('reports');
        }

        if ($search !== '') {
            $query->where(function ($q) use ($search) {
                $q->where('name', 'like', '%' . $search . '%')
                    ->orWhere('description', 'like', '%' . $search . '%')
                    ->orWhereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%'));
            });
        }

        $lists = $query->withCount('reports')->latest()->paginate(20)->withQueryString();

        $counts = [
            'all'      => CustomList::count(),
            'public'   => CustomList::where('is_public', true)->count(),
            'private'  => CustomList::where('is_public', false)->count(),
            'reported' => CustomList::has('reports')->count(),
        ];

        return view('admin.lists.index', compact('lists', 'counts', 'visibility', 'reported'));
    }

    /**
     * Detail list: film di dalamnya, komentar, dan laporan pengguna.
     */
    public function show(int $id)
    {
        $list = CustomList::with([
            'user:id,name,email,avatar_url',
            'items.title:id,title,poster_url,type,release_date',
            'comments.user:id,name,avatar_url',
            'reports.reporter:id,name,email',
        ])
            ->withCount(['likes', 'items'])
            ->find($id);

        if (!$list) {
            return redirect()->route('admin.lists.index')->with('error', 'List not found.');
        }

        return view('admin.lists.show', compact('list'));
    }

    /**
     * Hapus list permanen (list hilang dari aplikasi).
     */
    public function destroy(int $id)
    {
        $list = CustomList::find($id);

        if (!$list) {
            return back()->with('error', 'List not found.');
        }

        $list->comments()->delete();
        $list->items()->delete();
        $list->likes()->delete();
        CustomListReport::where('list_id', $list->id)->delete();
        $list->delete();

        return redirect()->route('admin.lists.index')->with('success', 'List deleted permanently.');
    }

    /**
     * Tandai laporan list sudah ditangani (tanpa menghapus list).
     */
    public function dismissReports(int $id)
    {
        $list = CustomList::find($id);

        if (!$list) {
            return back()->with('error', 'List not found.');
        }

        $deleted = CustomListReport::where('list_id', $list->id)->delete();

        return back()->with('success', $deleted . ' report(s) dismissed.');
    }
}
