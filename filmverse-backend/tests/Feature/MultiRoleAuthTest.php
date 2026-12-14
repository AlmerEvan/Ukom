<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Cinema;
use App\Models\CinemaApplication;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Http;
use Illuminate\Support\Facades\Route;
use Tests\TestCase;

class MultiRoleAuthTest extends TestCase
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

        // Register dummy routes with role middleware for testing
        Route::middleware(['api.auth', 'role:cinema_owner'])->get('/api/test/owner-only', function () {
            return response()->json(['message' => 'welcome owner']);
        });

        Route::middleware(['api.auth', 'role:admin'])->get('/api/test/admin-only', function () {
            return response()->json(['message' => 'welcome admin']);
        });
    }

    public function test_can_register_as_cinema_owner(): void
    {
        $payload = [
            'name'                  => 'Cinema Boss',
            'email'                 => 'boss@cinema.com',
            'password'              => 'secret1234',
            'password_confirmation' => 'secret1234',
            'cinema_name'           => 'Grand Cineplex',
            'address'               => 'Jl. Pahlawan No. 45',
            'city'                  => 'Surabaya',
            'phone'                 => '08123456789',
            'photo_url'             => 'https://example.com/cineplex.jpg',
            'captcha_token'         => 'test-token',
        ];

        $response = $this->postJson('/api/auth/register/cinema-owner', $payload);

        $response->assertStatus(201)
            ->assertJson([
                'application_status' => 'pending',
                'user' => [
                    'name'  => 'Cinema Boss',
                    'email' => 'boss@cinema.com',
                    'role'  => 'cinema_owner',
                ],
            ]);

        $this->assertDatabaseHas('users', [
            'email'     => 'boss@cinema.com',
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);

        $this->assertDatabaseHas('cinema_applications', [
            'cinema_name' => 'Grand Cineplex',
            'city'        => 'Surabaya',
            'status'      => 'pending',
        ]);
    }

    public function test_login_as_pending_cinema_owner_returns_pending_approval_status(): void
    {
        $user = User::create([
            'name'      => 'Pending Owner',
            'email'     => 'pending@cinema.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);

        CinemaApplication::create([
            'user_id'     => $user->id,
            'cinema_name' => 'Future Cinema',
            'address'     => 'Jl. Raya No. 1',
            'city'        => 'Malang',
            'status'      => 'pending',
        ]);

        $response = $this->postJson('/api/auth/login', [
            'email'    => 'pending@cinema.com',
            'password' => 'password123',
            'captcha_token' => 'test-token',
        ]);

        $response->assertStatus(200)
            ->assertJson([
                'success'            => true,
                'role'               => 'cinema_owner',
                'is_active'          => false,
                'application_status' => 'pending',
                'account_status'     => 'pending_approval',
            ]);
    }

    public function test_admin_can_approve_cinema_application(): void
    {
        $admin = User::create([
            'name'      => 'Admin User',
            'email'     => 'admin@filmverse.com',
            'password'  => Hash::make('admin123'),
            'role'      => 'admin',
            'is_active' => true,
        ]);

        $owner = User::create([
            'name'      => 'Applicant Owner',
            'email'     => 'applicant@cinema.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);

        $application = CinemaApplication::create([
            'user_id'     => $owner->id,
            'cinema_name' => 'Sunset Cinema',
            'address'     => 'Jl. Pantai No. 10',
            'city'        => 'Denpasar',
            'phone'       => '081999888777',
            'photo_url'   => 'https://example.com/sunset.jpg',
            'status'      => 'pending',
        ]);

        $application->approve($admin);

        $this->assertEquals('approved', $application->fresh()->status);
        $this->assertEquals($admin->id, $application->fresh()->reviewed_by);
        $this->assertNotNull($application->fresh()->reviewed_at);

        // Check Cinema created
        $cinema = Cinema::where('name', 'Sunset Cinema')->first();
        $this->assertNotNull($cinema);
        $this->assertEquals($owner->id, $cinema->owner_id);
        $this->assertEquals('Denpasar', $cinema->city);

        // Check User activated & linked
        $owner = $owner->fresh();
        $this->assertTrue($owner->is_active);
        $this->assertEquals($cinema->id, $owner->cinema_id);
    }

    public function test_admin_can_reject_cinema_application(): void
    {
        $admin = User::create([
            'name'      => 'Admin User',
            'email'     => 'admin@filmverse.com',
            'password'  => Hash::make('admin123'),
            'role'      => 'admin',
            'is_active' => true,
        ]);

        $owner = User::create([
            'name'      => 'Rejected Owner',
            'email'     => 'reject@cinema.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);

        $application = CinemaApplication::create([
            'user_id'     => $owner->id,
            'cinema_name' => 'Fake Cinema',
            'address'     => 'Unknown',
            'city'        => 'Unknown',
            'status'      => 'pending',
        ]);

        $application->reject($admin, 'Dokumen bioskop tidak valid');

        $fresh = $application->fresh();
        $this->assertEquals('rejected', $fresh->status);
        $this->assertEquals('Dokumen bioskop tidak valid', $fresh->rejection_reason);
        $this->assertEquals($admin->id, $fresh->reviewed_by);
    }

    public function test_role_middleware_blocks_unauthorized_and_inactive_users(): void
    {
        // 1. Regular user accessing owner route -> 403
        $regularUser = User::create([
            'name'      => 'Regular User',
            'email'     => 'reg@filmverse.com',
            'password'  => Hash::make('password123'),
            'role'      => 'user',
            'is_active' => true,
        ]);
        $token1 = $regularUser->createToken();

        $res1 = $this->withHeader('Authorization', 'Bearer ' . $token1)
            ->getJson('/api/test/owner-only');
        $res1->assertStatus(403)
            ->assertJson(['message' => 'Unauthorized. Required role: cinema_owner']);

        // 2. Cinema owner but inactive -> 403
        $inactiveOwner = User::create([
            'name'      => 'Inactive Owner',
            'email'     => 'inactive@cinema.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);
        $token2 = $inactiveOwner->createToken();

        $res2 = $this->withHeader('Authorization', 'Bearer ' . $token2)
            ->getJson('/api/test/owner-only');
        $res2->assertStatus(403)
            ->assertJson(['message' => 'Account is not active yet. Waiting for admin approval.']);

        // 3. Active cinema owner -> 200
        $activeOwner = User::create([
            'name'      => 'Active Owner',
            'email'     => 'active@cinema.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => true,
        ]);
        $token3 = $activeOwner->createToken();

        $res3 = $this->withHeader('Authorization', 'Bearer ' . $token3)
            ->getJson('/api/test/owner-only');
        $res3->assertStatus(200)
            ->assertJson(['message' => 'welcome owner']);
    }

    public function test_user_model_role_helper_methods(): void
    {
        $admin = new User(['role' => 'admin', 'is_active' => true]);
        $this->assertTrue($admin->isAdmin());
        $this->assertFalse($admin->isCinemaOwner());
        $this->assertFalse($admin->isUser());
        $this->assertTrue($admin->canAccessPanel());

        $owner = new User(['role' => 'cinema_owner', 'is_active' => false]);
        $this->assertFalse($owner->isAdmin());
        $this->assertTrue($owner->isCinemaOwner());
        $this->assertFalse($owner->isUser());
        $this->assertFalse($owner->canAccessPanel());

        $user = new User(['role' => 'user', 'is_active' => true]);
        $this->assertTrue($user->isUser());
        $this->assertFalse($user->isAdmin());
    }
}
