<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Announcement;
use App\Models\Notification;
use App\Models\Title;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Validation\Rule;

class AnnouncementController extends Controller
{
    /**
     * Daftar announcement yang sudah dikirim ke aplikasi mobile.
     */
    public function index()
    {
        $announcements = Announcement::with('film:id,title,poster_url')
            ->latestSent()
            ->paginate(15);

        $audienceCounts = [
            'all'          => $this->recipientQuery('all')->count(),
            'regular'      => $this->recipientQuery('regular')->count(),
            'cinema_owner' => $this->recipientQuery('cinema_owner')->count(),
        ];

        $totalSent = Announcement::count();
        $totalReach = (int) Announcement::sum('recipients_count');

        return view('admin.announcements.index', compact(
            'announcements', 'audienceCounts', 'totalSent', 'totalReach'
        ));
    }

    /**
     * Delivery report: how many recipients already opened the announcement in the app.
     */
    public function show(int $id)
    {
        $announcement = Announcement::with('film:id,title,poster_url')->findOrFail($id);

        $prefix = $announcement->notificationPrefix();

        $notifications = Notification::query()
            ->where('type', 'announcement')
            ->where('action_key', 'like', $prefix . '%');

        $delivered = (clone $notifications)->count();
        $opened = (clone $notifications)->where('is_read', true)->count();

        $readRate = $delivered > 0 ? round(($opened / $delivered) * 100) : 0;

        $audiences = [
            'all'          => $announcement->audience === 'all',
            'regular'      => $announcement->audience === 'regular',
            'cinema_owner' => $announcement->audience === 'cinema_owner',
        ];

        $readers = Notification::with('user:id,name,email,avatar_url')
            ->where('type', 'announcement')
            ->where('action_key', 'like', $prefix . '%')
            ->orderByDesc('is_read')
            ->orderByDesc('read_at')
            ->paginate(20);

        $stats = [
            'delivered' => $delivered,
            'opened'    => $opened,
            'unread'    => $delivered - $opened,
            'read_rate' => $readRate,
        ];

        return view('admin.announcements.show', compact(
            'announcement', 'readers', 'stats', 'audiences'
        ));
    }

    /**
     * Form untuk menyusun announcement baru.
     */
    public function create()
    {
        $films = Title::orderBy('title')->get(['id', 'title']);

        $audienceCounts = [
            'all'          => $this->recipientQuery('all')->count(),
            'regular'      => $this->recipientQuery('regular')->count(),
            'cinema_owner' => $this->recipientQuery('cinema_owner')->count(),
        ];

        return view('admin.announcements.create', compact('films', 'audienceCounts'));
    }

    /**
     * Kirim announcement ke notifikasi aplikasi mobile.
     */
    public function store(Request $request)
    {
        $validated = $request->validate([
            'title'    => ['required', 'string', 'max:120'],
            'message'  => ['required', 'string', 'max:500'],
            'audience' => ['required', Rule::in(['all', 'regular', 'cinema_owner'])],
            'film_id'  => ['nullable', 'string', 'exists:titles,id'],
        ], [
            'title.required'    => 'Announcement title is required.',
            'message.required'  => 'Message cannot be empty.',
            'film_id.exists'    => 'The selected film no longer exists.',
        ]);

        $film = !empty($validated['film_id']) ? Title::find($validated['film_id']) : null;

        $announcement = DB::transaction(function () use ($validated, $film) {
            $announcement = Announcement::create([
                'title'            => $validated['title'],
                'message'          => $validated['message'],
                'audience'         => $validated['audience'],
                'film_id'          => $film?->id,
                'recipients_count' => 0,
                'created_by'       => session('admin_user.email') ?? config('admin.email', 'admin@filmverse.com'),
                'sent_at'          => now(),
            ]);

            $prefix = $announcement->notificationPrefix();
            $recipients = 0;

            $this->recipientQuery($validated['audience'])
                ->select(['id'])
                ->chunkById(500, function ($users) use ($announcement, $film, $prefix, &$recipients) {
                    $rows = [];

                    foreach ($users as $user) {
                        $rows[] = [
                            'user_id'    => $user->id,
                            'type'       => 'announcement',
                            'title'      => $announcement->title,
                            'message'    => $announcement->message,
                            'film_id'    => $film?->id,
                            'extra_data' => json_encode([
                                'announcement_id' => $announcement->id,
                                'film_title'      => $film?->title,
                                'film_poster'     => $film?->poster_url,
                            ]),
                            'action_key' => $prefix . $user->id,
                            'is_read'    => false,
                            'created_at' => now(),
                            'updated_at' => now(),
                        ];
                    }

                    if (!empty($rows)) {
                        Notification::insert($rows);
                        $recipients += count($rows);
                    }
                });

            $announcement->update(['recipients_count' => $recipients]);

            return $announcement;
        });

        if ($announcement->recipients_count === 0) {
            return redirect()->route('admin.announcements.index')
                ->with('error', "Announcement saved but no active recipients matched \"{$announcement->audienceLabel()}\".");
        }

        return redirect()->route('admin.announcements.index')
            ->with('success', "Announcement sent to {$announcement->recipients_count} users.");
    }

    /**
     * Tarik announcement: hapus riwayat dan notifikasinya di aplikasi.
     */
    public function destroy(int $id)
    {
        $announcement = Announcement::find($id);

        if (!$announcement) {
            return back()->with('error', 'Announcement not found.');
        }

        DB::transaction(function () use ($announcement) {
            Notification::where('type', 'announcement')
                ->where('action_key', 'like', $announcement->notificationPrefix() . '%')
                ->delete();

            $announcement->delete();
        });

        return redirect()->route('admin.announcements.index')
            ->with('success', 'Announcement revoked and removed from the app.');
    }

    /**
     * Query penerima berdasarkan audience (hanya akun aktif yang belum diblokir).
     */
    private function recipientQuery(string $audience)
    {
        return User::query()
            ->whereIn('role', Announcement::rolesForAudience($audience))
            ->where('is_active', true)
            ->where('status', '!=', 'banned');
    }
}
