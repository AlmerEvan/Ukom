<?php

namespace Tests\Feature;

use App\Models\EmailOtp;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Mail;
use Tests\TestCase;

/**
 * Pengiriman OTP lewat email bisa gagal sesaat (DNS/SMTP).
 * - pengiriman dicoba ulang otomatis
 * - bila tetap gagal di mode debug, OTP tetap berlaku dan kodenya dikirim
 *   ke aplikasi lewat `debug_otp` supaya registrasi bisa diselesaikan
 */
class OtpMailFallbackTest extends TestCase
{
    use RefreshDatabase;

    protected function setUp(): void
    {
        parent::setUp();

        config(['services.turnstile.secret_key' => 'test-secret']);
        Http::fake([
            'https://challenges.cloudflare.com/turnstile/v0/siteverify' => Http::response([
                'success' => true,
            ]),
        ]);
    }

    public function test_otp_mail_is_retried_then_falls_back_to_debug_code(): void
    {
        config(['app.debug' => true]);

        Mail::shouldReceive('to')->andReturnSelf();
        Mail::shouldReceive('send')->andThrow(new \RuntimeException('smtp down'));

        $response = $this->postJson('/api/auth/register-otp', [
            'email' => 'fallback.user@gmail.com',
            'name'  => 'Fallback User',
            'captcha_token' => 'test-token',
        ]);

        $response->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonPath('mail_sent', false);

        $code = $response->json('debug_otp');
        $this->assertMatchesRegularExpression('/^\d{6}$/', (string) $code);

        // OTP tetap tersimpan dan belum terpakai, jadi kode bisa diverifikasi.
        $otp = EmailOtp::where('email', 'fallback.user@gmail.com')
            ->where('purpose', 'register')
            ->latest('id')
            ->first();

        $this->assertNotNull($otp);
        $this->assertFalse((bool) $otp->is_used);

        $this->postJson('/api/auth/verify-otp', [
            'email'    => 'fallback.user@gmail.com',
            'otp'      => $code,
            'name'     => 'Fallback User',
            'password' => 'rahasia123',
        ])->assertOk()->assertJsonPath('success', true);
    }

    public function test_otp_mail_failure_returns_error_when_not_debug(): void
    {
        config(['app.debug' => false]);

        Mail::shouldReceive('to')->andReturnSelf();
        Mail::shouldReceive('send')->andThrow(new \RuntimeException('smtp down'));

        $this->postJson('/api/auth/register-otp', [
            'email' => 'strict.user@gmail.com',
            'name'  => 'Strict User',
            'captcha_token' => 'test-token',
        ])->assertStatus(502)->assertJsonPath('success', false);
    }
}
