<?php

namespace App\Http\Middleware;

use Closure;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use App\Models\ApiToken;
use Symfony\Component\HttpFoundation\Response;

class ApiTokenMiddleware
{
    public function handle(Request $request, Closure $next, bool|string $required = true): Response
    {
        $isRequired = is_bool($required) ? $required : filter_var($required, FILTER_VALIDATE_BOOLEAN);
        $header = $request->header('Authorization');

        if ($header && preg_match('/Bearer\s+(\S+)/i', $header, $matches)) {
            $plainToken = $matches[1];
            $hashed = hash('sha256', $plainToken);

            try {
                $token = ApiToken::with('user')
                    ->where('token', $hashed)
                    ->where(function ($q) {
                        $q->whereNull('expires_at')->orWhere('expires_at', '>', now());
                    })
                    ->first();

                if ($token && $token->user) {
                    $token->update(['last_used_at' => now()]);
                    Auth::setUser($token->user);
                }
            } catch (\Throwable $e) {
                \Illuminate\Support\Facades\Log::warning('ApiTokenMiddleware error: ' . $e->getMessage());
            }
        }

        if ($isRequired && !Auth::check()) {
            return response()->json([
                'success' => false,
                'message' => 'Unauthenticated. Invalid or expired token.',
            ], 401);
        }

        return $next($request);
    }
}
