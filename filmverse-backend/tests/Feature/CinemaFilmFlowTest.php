<?php

namespace Tests\Feature;

use App\Models\ApiToken;
use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

/**
 * Alur pengajuan film oleh pemilik bioskop setelah perbaikan:
 * - film baru = judul saja, menunggu verifikasi admin
 * - film yang sudah ada dipilih dari katalog (tidak membuat duplikat)
 * - jadwal hanya untuk film terverifikasi + pengajuan aktif di bioskop itu
 * - In Cinema hanya menampilkan film yang punya jadwal aktif
 * - pencabutan film menunggu persetujuan admin
 */
class CinemaFilmFlowTest extends TestCase
{
    use RefreshDatabase;

    private Cinema $cinema;
    private User $owner;
    private string $token;

    protected function setUp(): void
    {
        parent::setUp();

        $this->cinema = Cinema::create([
            'name'    => 'Flow Cinema',
            'city'    => 'Sidoarjo',
            'address' => 'Jl. Flow No. 1',
        ]);

        $this->owner = User::create([
            'name'      => 'Flow Owner',
            'email'     => 'flow.owner@filmverse.com',
            'password'  => bcrypt('password123'),
            'role'      => 'cinema_owner',
            'is_active' => true,
            'cinema_id' => $this->cinema->id,
        ]);

        $this->cinema->update(['owner_id' => $this->owner->id]);

        $plain = bin2hex(random_bytes(20));
        ApiToken::create([
            'user_id' => $this->owner->id,
            'name'    => 'flow-token',
            'token'   => hash('sha256', $plain),
        ]);
        $this->token = $plain;
    }

    private function ownerHeaders(): array
    {
        return [
            'Authorization' => 'Bearer ' . $this->token,
            'Accept'        => 'application/json',
        ];
    }

    private function makeVerifiedTitle(string $id = 'flow_film'): Title
    {
        return Title::create([
            'id'             => $id,
            'title'          => 'Flow Film',
            'synopsis'       => 'Sinopsis',
            'type'           => 'film',
            'category'       => 'FILM',
            'cinema_status'  => null,
            'is_now_playing' => false,
            'is_verified'    => true,
            'verified_at'    => now(),
            'duration'       => 100,
            'release_date'   => now(),
        ]);
    }

    private function makeStudio(): Studio
    {
        return Studio::create([
            'cinema_id'  => $this->cinema->id,
            'name'       => 'Studio 1',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);
    }

    public function test_new_title_waits_for_admin_verification(): void
    {
        $res = $this->withHeaders($this->ownerHeaders())
            ->postJson('/api/owner/films', ['title' => 'Film Baru Sekali']);

        $res->assertStatus(201)->assertJsonFragment(['needs_verification' => true]);

        $title = Title::where('title', 'Film Baru Sekali')->first();
        $this->assertNotNull($title);
        $this->assertFalse((bool) $title->is_verified);
        $this->assertFalse((bool) $title->is_now_playing);

        $submission = FilmSubmission::where('title_id', $title->id)->first();
        $this->assertEquals('pending', $submission->status);
    }

    public function test_duplicate_title_is_rejected_with_existing_id(): void
    {
        $this->makeVerifiedTitle('flow_existing');
        Title::where('id', 'flow_existing')->update(['title' => 'Film Duplikat']);

        $res = $this->withHeaders($this->ownerHeaders())
            ->postJson('/api/owner/films', ['title' => 'film duplikat']);

        $res->assertStatus(422)
            ->assertJsonFragment(['existing_title_id' => 'flow_existing']);
    }

    public function test_catalog_film_can_be_scheduled_and_appears_in_cinema(): void
    {
        $title = $this->makeVerifiedTitle();
        $studio = $this->makeStudio();

        // Ajukan film dari katalog
        $this->withHeaders($this->ownerHeaders())
            ->postJson('/api/owner/films', ['title_id' => $title->id])
            ->assertStatus(201);

        // Belum ada jadwal → belum muncul di In Cinema
        $this->assertFalse((bool) $title->fresh()->is_now_playing);

        // Buat jadwal → film otomatis tayang
        $this->withHeaders($this->ownerHeaders())
            ->postJson('/api/owner/showtimes', [
                'film_id'    => $title->id,
                'studio_id'  => $studio->id,
                'start_time' => now()->addDay()->setTime(14, 0)->toIso8601String(),
                'price'      => 45000,
            ])
            ->assertStatus(201);

        $this->assertTrue((bool) $title->fresh()->is_now_playing);

        $list = $this->getJson('/api/films/in-cinema');
        $ids = collect($list->json('data') ?? $list->json())->pluck('id');

        $this->assertTrue($ids->contains($title->id));
    }

    public function test_unverified_film_cannot_be_scheduled(): void
    {
        $title = $this->makeVerifiedTitle('flow_unverified');
        Title::where('id', 'flow_unverified')->update(['is_verified' => false, 'verified_at' => null]);

        $studio = $this->makeStudio();

        FilmSubmission::create([
            'cinema_id'      => $this->cinema->id,
            'title_id'       => $title->id,
            'status'         => 'approved',
            'removal_status' => 'none',
        ]);

        $this->withHeaders($this->ownerHeaders())
            ->postJson('/api/owner/showtimes', [
                'film_id'    => $title->id,
                'studio_id'  => $studio->id,
                'start_time' => now()->addDay()->setTime(10, 0)->toIso8601String(),
                'price'      => 45000,
            ])
            ->assertStatus(422)
            ->assertJsonFragment(['message' => 'This film is still waiting for admin verification']);
    }

    public function test_removal_needs_admin_approval_then_film_leaves_in_cinema(): void
    {
        $title = $this->makeVerifiedTitle('flow_removal');
        $studio = $this->makeStudio();

        $submission = FilmSubmission::create([
            'cinema_id'      => $this->cinema->id,
            'title_id'       => $title->id,
            'status'         => 'approved',
            'removal_status' => 'none',
        ]);

        Showtime::create([
            'title_id'   => $title->id,
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(2),
            'price'      => 45000,
            'is_active'  => true,
        ]);

        $this->getJson('/api/films/in-cinema');
        $this->assertTrue((bool) $title->fresh()->is_now_playing);

        // Permintaan cabut → masih tayang sampai admin setuju
        $this->withHeaders($this->ownerHeaders())
            ->deleteJson('/api/owner/films/' . $submission->id)
            ->assertStatus(200);

        $this->assertEquals('pending', $submission->fresh()->removal_status);
        $this->assertTrue((bool) $title->fresh()->is_now_playing);
        $this->assertDatabaseHas('showtimes', ['title_id' => $title->id]);

        // Admin menyetujui → jadwal mendatang dihapus dan film hilang dari In Cinema
        $admin = User::create([
            'name'      => 'Admin',
            'email'     => 'flow.admin@filmverse.com',
            'password'  => bcrypt('password123'),
            'role'      => 'admin',
            'is_active' => true,
        ]);

        $submission->approveRemoval($admin);

        $this->assertEquals('approved', $submission->fresh()->removal_status);
        $this->assertFalse((bool) $title->fresh()->is_now_playing);

        $list = $this->getJson('/api/films/in-cinema');
        $ids = collect($list->json('data') ?? $list->json())->pluck('id');
        $this->assertFalse($ids->contains($title->id));
    }
}
