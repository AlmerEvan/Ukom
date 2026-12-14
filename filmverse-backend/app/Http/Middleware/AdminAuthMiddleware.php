<?php

namespace App\Http\Middleware;

use App\Models\User;
use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Symfony\Component\HttpFoundation\Response;

class AdminAuthMiddleware
{
    /**
     * Handle an incoming request.
     *
     * @param  \Closure(\Illuminate\Http\Request): (\Symfony\Component\HttpFoundation\Response)  $next
     */
    public function handle(Request $request, Closure $next): Response
    {
        if (!$request->session()->has('admin_authenticated') || !$request->session()->get('admin_authenticated')) {
            $request->session()->put('url.intended', $request->url());
            return redirect()->route('admin.login')->with('warning', 'Please sign in to access the Admin Panel.');
        }

        $user = Auth::user();
        if (!$user && $request->session()->has('admin_id')) {
            $user = User::find($request->session()->get('admin_id'));
            if ($user) {
                Auth::setUser($user);
            }
        }

        if (!$user) {
            $adminEmail = config('admin.email', 'admin@filmverse.com');
            $user = User::where('email', $adminEmail)->first();
            if ($user) {
                Auth::setUser($user);
            }
        }

        if (!$user || $user->role !== 'admin' || !$user->is_active) {
            Auth::logout();
            $request->session()->forget(['admin_authenticated', 'admin_id', 'admin_user']);
            $request->session()->invalidate();
            return redirect()->route('admin.login')->withErrors(['email' => 'Akses ditolak. Hanya admin aktif yang diizinkan.']);
        }

        return $next($request);
    }
}
