<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Symfony\Component\HttpFoundation\Response;

class RoleMiddleware
{
    /**
     * Handle an incoming request.
     */
    public function handle(Request $request, Closure $next, string $role): Response
    {
        if (!$request->user() || $request->user()->role !== $role) {
            return response()->json([
                'message' => 'Unauthorized. Required role: ' . $role,
            ], 403);
        }

        if (!$request->user()->is_active) {
            return response()->json([
                'message' => 'Account is not active yet. Waiting for admin approval.',
            ], 403);
        }

        return $next($request);
    }
}
