<?php

namespace Tests\Feature;

use App\Models\RelatedMovie;
use App\Models\SimilarMovie;
use App\Models\Title;
use Illuminate\Foundation\Testing\RefreshDatabase;
use Tests\TestCase;

class RelatedAndSimilarApiTest extends TestCase
{
    use RefreshDatabase;

    public function test_related_and_similar_films_returned_correctly(): void
    {
        $m1 = Title::create([
            'id' => 'm1',
            'title' => 'Movie 1',
            'rating' => 8.0,
            'type' => 'film',
            'category' => 'FILM',
        ]);

        $m2 = Title::create([
            'id' => 'm2',
            'title' => 'Movie 2 Sequel',
            'rating' => 8.5,
            'type' => 'film',
            'category' => 'FILM',
        ]);

        $m3 = Title::create([
            'id' => 'm3',
            'title' => 'Movie 3 Similar',
            'rating' => 7.8,
            'type' => 'film',
            'category' => 'FILM',
        ]);

        RelatedMovie::create([
            'movie_id' => 'm1',
            'related_movie_id' => 'm2',
            'relation_type' => 'sequel',
        ]);

        SimilarMovie::create([
            'movie_id' => 'm1',
            'similar_movie_id' => 'm3',
            'score' => 0.9,
        ]);

        $response = $this->getJson('/api/films/m1');
        $response->assertStatus(200)
            ->assertJsonPath('related_films.0.id', 'm2')
            ->assertJsonPath('similar_films.0.id', 'm3');

        $relResp = $this->getJson('/api/films/m1/related');
        $relResp->assertStatus(200)
            ->assertJsonCount(1)
            ->assertJsonPath('0.id', 'm2');

        $simResp = $this->getJson('/api/films/m1/similar');
        $simResp->assertStatus(200)
            ->assertJsonCount(1)
            ->assertJsonPath('0.id', 'm3');
    }
}
