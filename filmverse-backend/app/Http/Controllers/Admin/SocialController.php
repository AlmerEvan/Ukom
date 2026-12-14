<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\Notification;
use App\Models\User;
use App\Models\UserBlock;
use App\Models\UserFollow;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;

class SocialController extends Controller
{
    /**
     * Social graph the mobile app builds: private accounts, pending follow
     * requests and blocked pairs.
     */
    public function index(Request $request)
    {
        $tab = $request->query('tab', 'requests');
        $tab = in_array($tab, ['requests', 'private', 'blocks'], true) ? $tab : 'requests';
        $search = $request->query('search');

        $stats = [
            'private'  => User::where('profile_visibility', 'private')->count(),
            'pending'  => UserFollow::where('status', 'pending')->count(),
            'blocks'   => UserBlock::count(),
            'accepted' => UserFollow::where('status', 'accepted')->count(),
        ];

        $requests = collect();
        $privateUsers = collect();
        $blocks = collect();

        if ($tab === 'requests') {
            $query = UserFollow::with([
                'follower:id,name,email,avatar_url,profile_visibility',
                'following:id,name,email,avatar_url,profile_visibility',
            ])->where('status', 'pending')->latest();

            if ($search) {
                $query->where(function ($q) use ($search) {
                    $q->whereHas('follower', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                            ->orWhere('email', 'like', '%' . $search . '%'))
                        ->orWhereHas('following', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                            ->orWhere('email', 'like', '%' . $search . '%'));
                });
            }

            $requests = $query->paginate(20)->withQueryString();
        }

        if ($tab === 'private') {
            $query = User::query()
                ->where('profile_visibility', 'private')
                ->withCount([
                    'followers as accepted_followers_count' => fn ($q) => $q->where('status', 'accepted'),
                ])
                ->latest();

            if ($search) {
                $query->where(fn ($q) => $q->where('name', 'like', '%' . $search . '%')
                    ->orWhere('email', 'like', '%' . $search . '%'));
            }

            $privateUsers = $query->paginate(20)->withQueryString();
        }

        if ($tab === 'blocks') {
            $query = UserBlock::with([
                'user:id,name,email,avatar_url',
                'blockedUser:id,name,email,avatar_url',
            ])->latest();

            if ($search) {
                $query->where(function ($q) use ($search) {
                    $q->whereHas('user', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                            ->orWhere('email', 'like', '%' . $search . '%'))
                        ->orWhereHas('blockedUser', fn ($u) => $u->where('name', 'like', '%' . $search . '%')
                            ->orWhere('email', 'like', '%' . $search . '%'));
                });
            }

            $blocks = $query->paginate(20)->withQueryString();
        }

        return view('admin.social.index', compact('tab', 'stats', 'requests', 'privateUsers', 'blocks'));
    }

    /**
     * Accept a pending follow request on behalf of the private account.
     */
    public function accept(int $id)
    {
        $follow = UserFollow::with(['follower:id,name', 'following:id,name'])->findOrFail($id);

        if ($follow->status !== 'pending') {
            return back()->with('error', 'This request has already been resolved.');
        }

        DB::transaction(function () use ($follow) {
            $follow->update(['status' => 'accepted']);

            Notification::firstOrCreate(
                ['action_key' => 'follow_accepted_' . $follow->following_id . '_' . $follow->follower_id],
                [
                    'user_id'  => $follow->follower_id,
                    'type'     => 'follow',
                    'title'    => 'Follow Request Accepted',
                    'message'  => ($follow->following?->name ?? 'User') . ' accepted your follow request',
                    'actor_id' => $follow->following_id,
                ]
            );
        });

        return back()->with('success', 'Follow request from ' . ($follow->follower?->name ?? 'user') . ' accepted.');
    }

    /**
     * Unblock a blocked pair (undo a block from the app).
     */
    public function unblock(int $id)
    {
        $block = UserBlock::find($id);

        if (!$block) {
            return back()->with('error', 'Block record not found.');
        }

        $block->delete();

        return back()->with('success', 'Block removed. Both users can see each other again in the app.');
    }

    /**
     * Decline a pending follow request. The requester is notified in the app.
     */
    public function decline(int $id)
    {
        $follow = UserFollow::with(['follower:id,name', 'following:id,name'])->findOrFail($id);

        DB::transaction(function () use ($follow) {
            Notification::where('action_key', 'follow_request_' . $follow->follower_id . '_' . $follow->following_id)->delete();
            $follow->delete();
        });

        return back()->with('success', 'Follow request from ' . ($follow->follower?->name ?? 'user') . ' declined.');
    }
}
