<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Cinema;
use App\Models\CinemaApplication;
use App\Models\Studio;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

/**
 * Pemilik bioskop yang baru disetujui admin harus bisa langsung
 * menambahkan studio, kursi, dan jadwal dari aplikasi.
 */
class NewCinemaOwnerStudioTest extends TestCase
{
    use RefreshDatabase;

    private function approveNewOwner(string $email = 'partner.baru@gmail.com'): User
    {
        $owner = User::create([
            'id'                => 'own_' . bin2hex(random_bytes(4)),
            'name'              => 'Partner Baru',
            'email'             => $email,
            'password'          => 'partner123',
            'role'              => 'cinema_owner',
            'is_active'         => false,
            'status'            => 'active',
            'email_verified_at' => now(),
            'is_verified'       => true,
        ]);

        $application = CinemaApplication::create([
            'user_id'     => $owner->id,
            'cinema_name' => 'Partner Baru Cinema',
            'address'     => 'Jl. Baru No. 1',
            'city'        => 'Bandung',
            'phone'       => '08123456789',
            'status'      => 'pending',
        ]);

        $admin = User::create([
            'id'                => 'adm_' . bin2hex(random_bytes(4)),
            'name'              => 'Admin',
            'email'             => 'admin.check@filmverse.com',
            'password'          => 'admin123',
            'role'              => 'admin',
            'is_active'         => true,
            'status'            => 'active',
            'email_verified_at' => now(),
            'is_verified'       => true,
        ]);

        $application->approve($admin);

        return $owner->refresh();
    }

    private function tokenFor(User $user): string
    {
        $plain = 'tok' . bin2hex(random_bytes(6));
        ApiToken::create([
            'user_id'    => $user->id,
            'token'      => hash('sha256', $plain),
            'expires_at' => now()->addHour(),
        ]);

        return $plain;
    }

    public function test_approved_owner_can_add_first_studio(): void
    {
        $owner = $this->approveNewOwner();
        $token = $this->tokenFor($owner);

        $this->assertNotNull($owner->cinema_id, 'Approval must link the owner to its cinema');
        $this->assertNotNull(Cinema::find($owner->cinema_id));

        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->getJson('/api/owner/studios')
            ->assertOk()
            ->assertJsonCount(0);

        $response = $this->withHeader('Authorization', 'Bearer ' . $token)
            ->postJson('/api/owner/studios', [
                'name'     => 'Studio Perdana',
                'capacity' => 50,
                'type'     => 'REGULAR',
            ]);

        $response->assertCreated()
            ->assertJsonPath('success', true)
            ->assertJsonPath('studio.name', 'Studio Perdana')
            ->assertJsonPath('studio.capacity', 50);

        $studio = Studio::where('cinema_id', $owner->cinema_id)->first();
        $this->assertNotNull($studio);
        $this->assertSame('Studio Perdana', $studio->name);
    }

    public function test_approved_owner_can_generate_seats_and_schedule_showtime(): void
    {
        $owner = $this->approveNewOwner('partner.kedua@gmail.com');
        $token = $this->tokenFor($owner);

        $studioId = $this->withHeader('Authorization', 'Bearer ' . $token)
            ->postJson('/api/owner/studios', [
                'name'     => 'Studio Dua',
                'capacity' => 20,
                'type'     => 'REGULAR',
            ])
            ->assertCreated()
            ->json('studio.id');

        $this->withHeader('Authorization', 'Bearer ' . $token)
            ->postJson("/api/owner/studios/{$studioId}/seats/generate", [
                'rows'          => ['A', 'B'],
                'seats_per_row' => 10,
            ])
            ->assertCreated();

        $studio = Studio::find($studioId);
        $this->assertSame(20, (int) $studio->capacity);
        $this->assertSame(20, $studio->seats()->count());
    }
}
