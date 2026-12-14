<?php

namespace Tests\Feature;

use App\Models\Cinema;
use App\Models\CinemaApplication;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Facades\Hash;
use Tests\TestCase;

class AdminCinemaApplicationTest extends TestCase
{
    use RefreshDatabase;

    private User $admin;
    private User $owner;
    private CinemaApplication $application;

    protected function setUp(): void
    {
        parent::setUp();

        $this->admin = User::create([
            'name'      => 'Super Admin',
            'email'     => 'admin@filmverse.com',
            'password'  => Hash::make('admin123'),
            'role'      => 'admin',
            'is_active' => true,
        ]);

        $this->owner = User::create([
            'name'      => 'Cinema Owner',
            'email'     => 'owner@filmverse.com',
            'password'  => Hash::make('password123'),
            'role'      => 'cinema_owner',
            'is_active' => false,
        ]);

        $this->application = CinemaApplication::create([
            'user_id'     => $this->owner->id,
            'cinema_name' => 'CGV Grand Indonesia',
            'address'     => 'Jl. M.H. Thamrin No. 1',
            'city'        => 'Jakarta Pusat',
            'phone'       => '021-23580001',
            'photo_url'   => 'https://example.com/cgv.jpg',
            'status'      => 'pending',
        ]);
    }

    private function actingAsAdmin(): self
    {
        return $this->actingAs($this->admin)
            ->withSession([
                'admin_authenticated' => true,
                'admin_id'            => $this->admin->id,
                'admin_user'          => [
                    'name'  => $this->admin->name,
                    'email' => $this->admin->email,
                    'role'  => 'Admin',
                ],
            ]);
    }

    public function test_guest_is_redirected_to_admin_login(): void
    {
        $response = $this->get('/admin/cinema-applications');
        $response->assertRedirect(route('admin.login'));
    }

    public function test_regular_user_cannot_access_admin_cinema_applications(): void
    {
        $regularUser = User::create([
            'name'      => 'Regular User',
            'email'     => 'user@filmverse.com',
            'password'  => Hash::make('password123'),
            'role'      => 'user',
            'is_active' => true,
        ]);

        $response = $this->actingAs($regularUser)
            ->withSession([
                'admin_authenticated' => true,
                'admin_id'            => $regularUser->id,
            ])
            ->get('/admin/cinema-applications');

        $response->assertRedirect(route('admin.login'));
    }

    public function test_admin_can_view_cinema_applications_list_and_tabs(): void
    {
        $response = $this->actingAsAdmin()->get('/admin/cinema-applications');

        $response->assertStatus(200)
            ->assertSee('Cinema Applications')
            ->assertSee('CGV Grand Indonesia')
            ->assertSee('Jakarta Pusat')
            ->assertSee('Cinema Owner');

        // Filter tab: approved (seharusnya kosong)
        $approvedResponse = $this->actingAsAdmin()->get('/admin/cinema-applications?status=approved');
        $approvedResponse->assertStatus(200)
            ->assertDontSee('CGV Grand Indonesia');

        // Filter tab: pending (seharusnya muncul)
        $pendingResponse = $this->actingAsAdmin()->get('/admin/cinema-applications?status=pending');
        $pendingResponse->assertStatus(200)
            ->assertSee('CGV Grand Indonesia');
    }

    public function test_admin_can_view_cinema_application_detail(): void
    {
        $response = $this->actingAsAdmin()->get("/admin/cinema-applications/{$this->application->id}");

        $response->assertStatus(200)
            ->assertSee('CGV Grand Indonesia')
            ->assertSee('Jl. M.H. Thamrin No. 1')
            ->assertSee('021-23580001')
            ->assertSee('Cinema Owner')
            ->assertSee('Approve cinema')
            ->assertSee('Reject application');
    }

    public function test_admin_can_approve_cinema_application(): void
    {
        $response = $this->actingAsAdmin()
            ->post("/admin/cinema-applications/{$this->application->id}/approve");

        $response->assertRedirect()
            ->assertSessionHas('success');

        $this->assertEquals('approved', $this->application->fresh()->status);
        $this->assertEquals($this->admin->id, $this->application->fresh()->reviewed_by);
        $this->assertNotNull($this->application->fresh()->reviewed_at);

        // Cinema baru dibuat
        $cinema = Cinema::where('name', 'CGV Grand Indonesia')->first();
        $this->assertNotNull($cinema);
        $this->assertEquals($this->owner->id, $cinema->owner_id);

        // User owner diaktifkan dan cinema_id terpasang
        $this->owner->refresh();
        $this->assertTrue($this->owner->is_active);
        $this->assertEquals($cinema->id, $this->owner->cinema_id);

        // Tidak dapat disetujui ulang
        $repeatRes = $this->actingAsAdmin()
            ->post("/admin/cinema-applications/{$this->application->id}/approve");
        $repeatRes->assertSessionHas('error');
    }

    public function test_admin_can_reject_cinema_application(): void
    {
        $payload = [
            'rejection_reason' => 'Dokumen perizinan bioskop tidak dapat diverifikasi dan nomor telepon tidak aktif.',
        ];

        $response = $this->actingAsAdmin()
            ->post("/admin/cinema-applications/{$this->application->id}/reject", $payload);

        $response->assertRedirect()
            ->assertSessionHas('success');

        $fresh = $this->application->fresh();
        $this->assertEquals('rejected', $fresh->status);
        $this->assertEquals($this->admin->id, $fresh->reviewed_by);
        $this->assertEquals($payload['rejection_reason'], $fresh->rejection_reason);

        // Akun owner tetap belum aktif
        $this->owner->refresh();
        $this->assertFalse($this->owner->is_active);
    }

    public function test_reject_validation_requires_minimum_10_characters(): void
    {
        $response = $this->actingAsAdmin()
            ->post("/admin/cinema-applications/{$this->application->id}/reject", [
                'rejection_reason' => 'Pendek',
            ]);

        $response->assertSessionHasErrors('rejection_reason');
        $this->assertEquals('pending', $this->application->fresh()->status);
    }
}
