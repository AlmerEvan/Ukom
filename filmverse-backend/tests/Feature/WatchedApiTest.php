<?php

namespace Tests\Feature;

use App\Models\Title;
use App\Models\User;
use App\Models\WatchedFilm;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Illuminate\Support\Str;
use Tests\TestCase;

class WatchedApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_user_can_mark_watched_and_rate_film_persistently(): void
    {
        $user = User::firstOrCreate(
            ['email' => 'testuser@filmverse.com'],
            [
                'id'       => (string) Str::uuid(),
                'name'     => 'Test Watched User',
                'password' => bcrypt('password'),
                'role'     => 'user',
            ]
        );

        $title = Title::firstOrCreate(
            ['id' => 'test_film_1'],
            [
                'title'       => 'Test Film',
                'rating'      => 8.0,
                'synopsis'    => 'Test synopsis',
                'type'        => 'film',
                'category'    => 'FILM',
                'is_favorite' => false,
                'is_watchlist'=> false,
            ]
        );

        // 1. Mark as watched with rating 4.0
        $response = $this->actingAs($user)
            ->postJson("/api/films/{$title->id}/watched", [
                'rating' => 4.0,
                'is_watched' => true,
            ]);

        $response->assertStatus(200);
        $response->assertJson([
            'is_watched'  => true,
            'user_rating' => 4.0,
        ]);

        $this->assertDatabaseHas('watched_films', [
            'user_id'    => $user->id,
            'title_id'   => $title->id,
            'is_watched' => 1,
            'rating'     => 4.0,
        ]);

        // 2. Update rating to 5.0 (must not duplicate record)
        $response2 = $this->actingAs($user)
            ->postJson("/api/films/{$title->id}/watched", [
                'rating' => 5.0,
                'is_watched' => true,
            ]);

        $response2->assertStatus(200);
        $response2->assertJson([
            'is_watched'  => true,
            'user_rating' => 5.0,
        ]);

        $count = WatchedFilm::where('user_id', $user->id)
            ->where('title_id', $title->id)
            ->count();
        $this->assertEquals(1, $count);

        // 3. Fetch watched films list
        $listResponse = $this->actingAs($user)
            ->getJson('/api/films/watched');

        $listResponse->assertStatus(200);
        $data = $listResponse->json();
        $this->assertNotEmpty($data);
        $this->assertEquals($title->id, $data[0]['id']);
        $this->assertEquals(5.0, $data[0]['user_rating']);
        $this->assertTrue($data[0]['is_watched']);

        // 4. Cancel watched status
        $cancelResponse = $this->actingAs($user)
            ->postJson("/api/films/{$title->id}/watched", [
                'is_watched' => false,
            ]);

        $cancelResponse->assertStatus(200);
        $cancelResponse->assertJson([
            'is_watched' => false,
        ]);

        $this->assertDatabaseMissing('watched_films', [
            'user_id'  => $user->id,
            'title_id' => $title->id,
        ]);
    }
}
