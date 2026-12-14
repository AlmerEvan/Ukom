<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Repositories\Contracts\UserRepositoryInterface;
use App\Repositories\Contracts\ActivityRepositoryInterface;
use Illuminate\Http\Request;

class UserController extends Controller
{
    public function __construct(
        protected UserRepositoryInterface $userRepo,
        protected ActivityRepositoryInterface $activityRepo
    ) {}

    public function index(Request $request)
    {
        $status = $request->query('status');
        $search = $request->query('search');
        $role = $request->query('role');

        $filters = array_filter([
            'status' => $status,
            'search' => $search,
            'role'   => in_array($role, ['user', 'cinema_owner'], true) ? $role : null,
        ]);

        $users = $this->userRepo->paginate(10, $filters);

        $roleCounts = [
            'all'          => \App\Models\User::where('is_admin', false)->count(),
            'user'         => \App\Models\User::where('is_admin', false)->where('role', 'user')->count(),
            'cinema_owner' => \App\Models\User::where('is_admin', false)->where('role', 'cinema_owner')->count(),
        ];

        return view('admin.users.index', compact('users', 'status', 'roleCounts'));
    }

    public function show(string $id)
    {
        $user = $this->userRepo->findById($id);

        if (!$user) {
            return redirect()->route('admin.users.index')->with('error', 'User not found.');
        }

        $activities = $this->activityRepo->getByUserId($id);

        return view('admin.users.show', compact('user', 'activities'));
    }

    public function toggleStatus(string $id)
    {
        $user = $this->userRepo->findById($id);

        if (!$user) {
            return redirect()->route('admin.users.index')->with('error', 'User not found.');
        }

        $this->userRepo->toggleStatus($id);
        $updated = $this->userRepo->findById($id);
        $status = ucfirst($updated['status'] ?? 'active');

        return back()->with('success', "User '{$user['name']}' status changed to {$status}.");
    }

    public function destroy(string $id)
    {
        $user = $this->userRepo->findById($id);

        if (!$user) {
            return redirect()->route('admin.users.index')->with('error', 'User not found.');
        }

        $name = $user['name'];
        $this->userRepo->delete($id);

        return redirect()->route('admin.users.index')
            ->with('success', "User '{$name}' account deleted.");
    }
}
