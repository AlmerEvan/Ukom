<?php

namespace App\Services;

use Illuminate\Http\Client\ConnectionException;
use Illuminate\Support\Facades\Http;

class TurnstileService
{
    public function verify(string $token): bool
    {
        // Captcha bisa dimatikan (mis. demo di jaringan tanpa internet).
        if (!config('services.turnstile.enabled', true)) {
            return true;
        }

        $secret = config('services.turnstile.secret_key');
        if (! is_string($secret) || trim($secret) === '') {
            throw new TurnstileUnavailableException('Turnstile secret key is not configured.');
        }

        try {
            $response = Http::asForm()
                ->timeout(8)
                ->post('https://challenges.cloudflare.com/turnstile/v0/siteverify', [
                    'secret' => $secret,
                    'response' => $token,
                ]);
        } catch (ConnectionException $exception) {
            throw new TurnstileUnavailableException(
                'Cloudflare Siteverify could not be reached.',
                previous: $exception
            );
        }

        if (! $response->successful()) {
            throw new TurnstileUnavailableException(
                'Cloudflare Siteverify returned HTTP '.$response->status().'.'
            );
        }

        return $response->json('success') === true;
    }
}
