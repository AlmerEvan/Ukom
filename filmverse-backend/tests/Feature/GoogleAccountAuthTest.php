<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Http;
use Tests\TestCase;

/**
 * Aturan akun Google (tanpa password):
 * - form login email/password tidak boleh mengisi password akun Google
 * - change-password boleh membuat password baru tanpa current_password
 * - hapus akun dikonfirmasi dengan mengetik email (tanpa OTP)
 */
class GoogleAccountAuthTest extends TestCase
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

    private function googleUser(): User
    {
        return User::create([
            'id'                => 'google_' . bin2hex(random_bytes(4)),
            'name'              => 'Google User',
            'email'             => 'google.user@gmail.com',
            'password'          => null,
            'provider'          => 'google',
            'provider_id'       => 'g-123',
            'is_verified'       => true,
            'email_verified_at' => now(),
            'status'            => 'active',
            'is_active'         => true,
            'bio'               => 'None',
        ]);
    }

    private function tokenFor(User $user): string
    {
        $plain = bin2hex(random_bytes(20));

        ApiToken::create([
            'user_id' => $user->id,
            'name'    => 'test-token',
            'token'   => hash('sha256', $plain),
        ]);

        return $plain;
    }

    public function test_google_account_cannot_login_with_email_password(): void
    {
        $user = $this->googleUser();

        $res = $this->postJson('/api/auth/login', [
            'email'    => $user->email,
            'password' => 'any-random-password',
            'captcha_token' => 'test-token',
        ]);

        $res->assertStatus(422)
            ->assertJsonFragment(['success' => false]);

        $this->assertNull($user->fresh()->password);
    }

    public function test_google_account_can_create_password_without_current_password(): void
    {
        $user = $this->googleUser();
        $token = $this->tokenFor($user);

        $res = $this->withHeaders([
            'Authorization' => 'Bearer ' . $token,
            'Accept'        => 'application/json',
        ])->postJson('/api/auth/change-password', [
            'password'              => 'passwordbaru123',
            'password_confirmation' => 'passwordbaru123',
        ]);

        $res->assertStatus(200)
            ->assertJsonFragment(['has_password' => true]);

        $this->assertNotNull($user->fresh()->password);

        // Setelah punya password, login manual bisa dipakai
        $this->postJson('/api/auth/login', [
            'email'    => $user->email,
            'password' => 'passwordbaru123',
            'captcha_token' => 'test-token',
        ])->assertStatus(200)->assertJsonFragment(['success' => true]);
    }

    public function test_account_with_password_still_requires_current_password(): void
    {
        $user = $this->googleUser();
        $user->update(['password' => bcrypt('passwordlama')]);
        $token = $this->tokenFor($user);

        $this->withHeaders([
            'Authorization' => 'Bearer ' . $token,
            'Accept'        => 'application/json',
        ])->postJson('/api/auth/change-password', [
            'password'              => 'passwordbaru123',
            'password_confirmation' => 'passwordbaru123',
        ])->assertStatus(422);

        $this->assertTrue(password_verify('passwordlama', $user->fresh()->password));
    }

    public function test_delete_google_account_requires_matching_email(): void
    {
        $user = $this->googleUser();
        $token = $this->tokenFor($user);

        $headers = [
            'Authorization' => 'Bearer ' . $token,
            'Accept'        => 'application/json',
        ];

        // Tanpa konfirmasi
        $this->withHeaders($headers)
            ->postJson('/api/auth/delete-account', [])
            ->assertStatus(422);

        // Email salah
        $this->withHeaders($headers)
            ->postJson('/api/auth/delete-account', ['confirm_email' => 'wrong@mail.com'])
            ->assertStatus(422);

        // Email benar
        $this->withHeaders($headers)
            ->postJson('/api/auth/delete-account', ['confirm_email' => $user->email])
            ->assertStatus(200);

        $fresh = $user->fresh();
        $this->assertEquals('banned', $fresh->status);
        $this->assertFalse((bool) $fresh->is_active);
        $this->assertNotEquals($user->email, $fresh->email);
    }
}
