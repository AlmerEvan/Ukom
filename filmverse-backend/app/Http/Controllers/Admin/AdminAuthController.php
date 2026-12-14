<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Models\User;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\Hash;

class AdminAuthController extends Controller
{
    public function showLogin()
    {
        if (session('admin_authenticated')) {
            return redirect()->route('admin.dashboard');
        }

        return view('admin.auth.login');
    }

    public function login(Request $request)
    {
        $request->validate([
            'email' => 'required|email',
            'password' => 'required',
        ], [
            'email.required' => 'Email address is required.',
            'email.email' => 'Please provide a valid email address.',
            'password.required' => 'Password is required.',
        ]);

        // 1. Cek autentikasi dari tabel users
        $user = User::where('email', $request->email)->first();
        if ($user && Hash::check($request->password, $user->password)) {
            if ($user->role !== 'admin' || !$user->is_active) {
                return back()
                    ->withInput($request->only('email'))
                    ->withErrors(['email' => 'Akses ditolak. Akun bukan admin aktif.']);
            }

            Auth::login($user);
            $request->session()->regenerate();
            $request->session()->put('admin_authenticated', true);
            $request->session()->put('admin_id', $user->id);
            $request->session()->put('admin_user', [
                'name'   => $user->name,
                'email'  => $user->email,
                'role'   => 'Admin',
                'avatar' => null,
            ]);

            $intended = $request->session()->pull('url.intended', route('admin.dashboard'));
            return redirect()->to($intended);
        }

        // 2. Fallback config admin
        $adminEmail = config('admin.email', 'admin@filmverse.com');
        $adminPassword = config('admin.password', 'password');

        if ($request->email === $adminEmail && $request->password === $adminPassword) {
            $fallbackUser = User::where('email', $adminEmail)->first();
            if ($fallbackUser && ($fallbackUser->role !== 'admin' || !$fallbackUser->is_active)) {
                return back()
                    ->withInput($request->only('email'))
                    ->withErrors(['email' => 'Akses ditolak. Akun admin tidak aktif.']);
            }

            if ($fallbackUser) {
                Auth::login($fallbackUser);
                $request->session()->put('admin_id', $fallbackUser->id);
            }

            $request->session()->regenerate();
            $request->session()->put('admin_authenticated', true);
            $request->session()->put('admin_user', [
                'name'   => $fallbackUser?->name ?? config('admin.name', 'Admin'),
                'email'  => $adminEmail,
                'role'   => config('admin.role', 'Super Administrator'),
                'avatar' => null,
            ]);

            $intended = $request->session()->pull('url.intended', route('admin.dashboard'));
            return redirect()->to($intended);
        }

        return back()
            ->withInput($request->only('email'))
            ->withErrors(['email' => 'Invalid email credentials or password.']);
    }

    public function logout(Request $request)
    {
        Auth::logout();
        $request->session()->forget(['admin_authenticated', 'admin_id', 'admin_user']);
        $request->session()->invalidate();
        $request->session()->regenerateToken();

        return redirect()->route('admin.login')->with('info', 'You have been logged out safely.');
    }
}
