<?php

namespace Tests\Feature;

use App\Models\Cinema;
use App\Models\FilmSubmission;
use App\Models\Showtime;
use App\Models\Studio;
use App\Models\Title;
use App\Models\User;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

/**
 * Setelah admin menyetujui pengajuan film:
 * - film otomatis terverifikasi,
 * - admin langsung diarahkan ke layar Edit Film,
 * - halaman Films in Cinema hanya memuat film yang tayang / diajukan bioskop.
 */
class AdminFilmApprovalFlowTest extends TestCase
{
    use RefreshDatabase;

    private User $admin;

    protected function setUp(): void
    {
        parent::setUp();

        $this->admin = User::create([
            'name'      => 'Admin',
            'email'     => 'admin.flow@filmverse.com',
            'password'  => bcrypt('password123'),
            'role'      => 'admin',
            'is_active' => true,
        ]);
    }

    private function actingAsAdmin(): self
    {
        return $this->actingAs($this->admin)->withSession([
            'admin_authenticated' => true,
            'admin_id'            => $this->admin->id,
            'admin_user'          => [
                'name'  => $this->admin->name,
                'email' => $this->admin->email,
                'role'  => 'Admin',
            ],
        ]);
    }

    private function cinemaWithOwner(): Cinema
    {
        $cinema = Cinema::create([
            'name'    => 'Flow Cinema',
            'city'    => 'Sidoarjo',
            'address' => 'Jl. Flow',
        ]);

        $owner = User::create([
            'name'      => 'Owner',
            'email'     => 'flow.owner2@filmverse.com',
            'password'  => bcrypt('password123'),
            'role'      => 'cinema_owner',
            'is_active' => true,
            'cinema_id' => $cinema->id,
        ]);

        $cinema->update(['owner_id' => $owner->id]);

        return $cinema;
    }

    private function makeTitle(string $id, string $name, bool $verified, bool $nowPlaying): Title
    {
        return Title::create([
            'id'             => $id,
            'title'          => $name,
            'synopsis'       => 'Sinopsis',
            'type'           => 'film',
            'category'       => 'FILM',
            'duration'       => 100,
            'release_date'   => now(),
            'is_verified'    => $verified,
            'verified_at'    => $verified ? now() : null,
            'is_now_playing' => $nowPlaying,
            'cinema_status'  => $nowPlaying ? 'NOW_PLAYING' : null,
        ]);
    }

    public function test_approving_submission_verifies_film_and_redirects_to_edit_screen(): void
    {
        $cinema = $this->cinemaWithOwner();
        $title = $this->makeTitle('flow_new_film', 'Flow New Film', false, false);

        $submission = FilmSubmission::create([
            'cinema_id'      => $cinema->id,
            'title_id'       => $title->id,
            'status'         => 'pending',
            'removal_status' => 'none',
        ]);

        $res = $this->actingAsAdmin()
            ->post('/admin/film-submissions/' . $submission->id . '/approve');

        $res->assertRedirect(route('admin.titles.edit', $title->id));

        $this->assertEquals('approved', $submission->fresh()->status);
        $this->assertTrue((bool) $title->fresh()->is_verified);
        $this->assertNotNull($title->fresh()->verified_at);
    }

    public function test_films_in_cinema_only_lists_cinema_films(): void
    {
        $cinema = $this->cinemaWithOwner();

        // Film yang tidak tayang dan tidak pernah diajukan bioskop
        $this->makeTitle('flow_catalog_only', 'Flow Catalog Only', true, false);

        // Film yang diajukan bioskop (approved)
        $submitted = $this->makeTitle('flow_submitted_film', 'Flow Submitted Film', true, false);
        FilmSubmission::create([
            'cinema_id'      => $cinema->id,
            'title_id'       => $submitted->id,
            'status'         => 'approved',
            'removal_status' => 'none',
        ]);

        // Film yang sedang tayang (punya jadwal aktif)
        $playing = $this->makeTitle('flow_playing_film', 'Flow Playing Film', true, false);
        $studio = Studio::create([
            'cinema_id'  => $cinema->id,
            'name'       => 'Studio 1',
            'type'       => 'REGULAR',
            'total_rows' => 5,
            'total_cols' => 5,
        ]);
        Showtime::create([
            'title_id'   => $playing->id,
            'studio_id'  => $studio->id,
            'start_time' => now()->addDay(),
            'end_time'   => now()->addDay()->addHours(2),
            'price'      => 45000,
            'is_active'  => true,
        ]);

        $res = $this->actingAsAdmin()->get('/admin/cinema-catalog');

        $res->assertStatus(200)
            ->assertSee('Flow Submitted Film')
            ->assertSee('Flow Playing Film')
            ->assertDontSee('Flow Catalog Only');
    }
}
