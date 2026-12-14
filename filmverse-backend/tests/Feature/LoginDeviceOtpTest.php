<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\EmailOtp;
use App\Models\TrustedDevice;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Http;
use Tests\TestCase;

/**
 * Login boleh memakai OTP bila datang dari perangkat baru atau perangkat
 * yang sudah lama tidak dipakai, dan nama akun harus unik.
 */
class LoginDeviceOtpTest extends TestCase
{
    use RefreshDatabase;

    private string $captchaToken = 'test-token';

    protected function setUp(): void
    {
        parent::setUp();

        // Turnstile dianggap lolos di lingkungan test.
        config(['services.turnstile.secret_key' => 'test-secret']);
        Http::fake([
            'https://challenges.cloudflare.com/turnstile/v0/siteverify' => Http::response([
                'success' => true,
            ]),
        ]);
    }

    private function user(string $name = 'Vann Player', string $email = 'vann@filmverse.test'): User
    {
        return User::create([
            'id'                => 'u_' . bin2hex(random_bytes(4)),
            'name'              => $name,
            'email'             => $email,
            'password'          => 'secret123',
            'role'              => 'user',
            'status'            => 'active',
            'is_active'         => true,
            'is_verified'       => true,
            'email_verified_at' => now(),
        ]);
    }

    private function login(User $user, ?string $deviceId)
    {
        return $this->postJson('/api/auth/login', [
            'email'       => $user->email,
            'password'    => 'secret123',
            'captcha_token' => $this->captchaToken,
            'device_id'   => $deviceId,
        ]);
    }

    public function test_login_from_new_device_requires_otp_instead_of_token(): void
    {
        $user = $this->user();

        $response = $this->login($user, 'device-abc-123');

        $response->assertOk()
            ->assertJsonPath('otp_required', true)
            ->assertJsonPath('email', $user->email)
            ->assertJsonMissingPath('token');

        $this->assertDatabaseHas('email_otps', [
            'email'   => $user->email,
            'purpose' => 'login',
        ]);
        $this->assertSame(0, TrustedDevice::count());
    }

    public function test_verifying_otp_issues_token_and_trusts_device(): void
    {
        $user = $this->user();

        $code = $this->login($user, 'device-abc-123')->json('debug_otp');
        $this->assertMatchesRegularExpression('/^\d{6}$/', (string) $code);

        $verify = $this->postJson('/api/auth/verify-otp', [
            'email'     => $user->email,
            'otp'       => $code,
            'device_id' => 'device-abc-123',
        ]);

        $verify->assertOk()->assertJsonPath('success', true);
        $this->assertNotEmpty($verify->json('token'));

        $this->assertDatabaseHas('trusted_devices', [
            'user_id'   => $user->id,
            'device_id' => 'device-abc-123',
        ]);
    }

    public function test_known_device_logs_in_without_otp(): void
    {
        $user = $this->user('Kevin Known', 'kevin@filmverse.test');

        TrustedDevice::create([
            'user_id'      => $user->id,
            'device_id'    => 'device-abc-123',
            'last_used_at' => now()->subDays(2),
        ]);

        $this->login($user, 'device-abc-123')
            ->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonMissingPath('otp_required');
    }

    public function test_device_unused_for_long_time_requires_otp_again(): void
    {
        $user = $this->user('Old Device', 'old.device@filmverse.test');

        TrustedDevice::create([
            'user_id'      => $user->id,
            'device_id'    => 'device-lama-999',
            'last_used_at' => now()->subDays(45),
        ]);

        $this->login($user, 'device-lama-999')
            ->assertOk()
            ->assertJsonPath('otp_required', true);

        $this->assertDatabaseHas('email_otps', [
            'email'   => $user->email,
            'purpose' => 'login',
        ]);
    }

    public function test_login_without_device_id_keeps_old_behaviour(): void
    {
        $user = $this->user('No Device', 'no.device@filmverse.test');

        $this->login($user, null)
            ->assertOk()
            ->assertJsonPath('success', true)
            ->assertJsonMissingPath('otp_required');
    }

    public function test_registration_rejects_name_that_is_already_used(): void
    {
        $this->user('Nama Dipakai', 'pemilik.nama@filmverse.test');

        $this->postJson('/api/auth/register-otp', [
            'email'         => 'baru@filmverse.test',
            'name'          => 'nama dipakai',
            'captcha_token' => $this->captchaToken,
        ])->assertStatus(422)
            ->assertJsonPath('message', 'This name is already taken. Please choose another name.');

        // Nama berbeda tetap boleh.
        $this->postJson('/api/auth/register-otp', [
            'email'         => 'baru@filmverse.test',
            'name'          => 'Nama Baru',
            'captcha_token' => $this->captchaToken,
        ])->assertOk();
    }

    public function test_verify_otp_rejects_name_used_by_another_account(): void
    {
        $this->user('Nama Dipakai', 'pemilik.lain@filmverse.test');

        $code = $this->postJson('/api/auth/register-otp', [
            'email'         => 'pendaftar@filmverse.test',
            'name'          => 'Nama Sementara',
            'captcha_token' => $this->captchaToken,
        ])->assertOk()->json('debug_otp');

        $this->postJson('/api/auth/verify-otp', [
            'email'    => 'pendaftar@filmverse.test',
            'otp'      => $code,
            'name'     => 'NAMA DIPAKAI',
            'password' => 'rahasia123',
        ])->assertStatus(422)
            ->assertJsonPath('message', 'This name is already taken. Please choose another name.');
    }

    public function test_cinema_owner_registration_rejects_duplicate_name(): void
    {
        $this->user('Owner Lama', 'owner.lama@filmverse.test');

        $this->postJson('/api/auth/register/cinema-owner', [
            'name'                  => 'owner lama',
            'email'                 => 'owner.baru@filmverse.test',
            'password'              => 'rahasia123',
            'password_confirmation' => 'rahasia123',
            'cinema_name'           => 'Cinema Baru',
            'address'               => 'Jl. Baru No. 1',
            'city'                  => 'Bandung',
            'captcha_token'         => $this->captchaToken,
        ])->assertStatus(422)
            ->assertJsonPath('message', 'This name is already taken. Please choose another name.');
    }
}
