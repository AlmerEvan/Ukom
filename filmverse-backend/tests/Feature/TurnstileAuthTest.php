<?php

namespace Tests\Feature;

use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Http;
use Tests\TestCase;

class TurnstileAuthTest extends TestCase
{
    use RefreshDatabase;

    public function test_login_requires_a_turnstile_token(): void
    {
        $this->postJson('/api/auth/login', [
            'email' => 'user@example.com',
            'password' => 'password123',
        ])->assertUnprocessable()
            ->assertJsonValidationErrors(['captcha_token']);
    }

    public function test_registration_rejects_an_invalid_turnstile_token_before_sending_otp(): void
    {
        config(['services.turnstile.secret_key' => 'test-secret']);
        Http::fake([
            'https://challenges.cloudflare.com/turnstile/v0/siteverify' => Http::response([
                'success' => false,
                'error-codes' => ['invalid-input-response'],
            ]),
        ]);

        $this->postJson('/api/auth/register-otp', [
            'email' => 'user@example.com',
            'name' => 'Test User',
            'captcha_token' => 'invalid-token',
        ])->assertStatus(422)
            ->assertJsonPath('success', false);

        $this->assertDatabaseMissing('email_otps', [
            'email' => 'user@example.com',
            'purpose' => 'register',
        ]);
    }

    public function test_siteverify_unavailability_fails_closed(): void
    {
        config(['services.turnstile.secret_key' => 'test-secret']);
        Http::fake([
            'https://challenges.cloudflare.com/turnstile/v0/siteverify' => Http::response([], 503),
        ]);

        $this->postJson('/api/auth/login', [
            'email' => 'user@example.com',
            'password' => 'password123',
            'captcha_token' => 'test-token',
        ])->assertStatus(503)
            ->assertJsonPath('success', false);
    }
}
