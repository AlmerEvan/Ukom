<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use App\Models\Genre;
use App\Models\Person;
use App\Models\Provider;
use App\Models\Title;
use App\Models\User;
use App\Models\Activity;

class FilmVerseSeeder extends Seeder
{
    public function run(): void
    {
        $this->command->info('Seeding genres...');
        $this->seedGenres();

        $this->command->info('Seeding people...');
        $this->seedPeople();

        $this->command->info('Seeding providers...');
        $this->seedProviders();

        $this->command->info('Seeding titles...');
        $this->seedTitles();
        $this->command->info('Seeding cast and crew credits...');
        $this->seedCredits();

        $this->command->info('Seeding users...');
        $this->seedUsers();

        $this->command->info('Seeding activities...');
        $this->seedActivities();

        $this->command->info('Done!');
    }

    private function readJson(string $file): array
    {
        $path = database_path("dummy/{$file}.json");
        return json_decode(file_get_contents($path), true);
    }

    private function seedGenres(): void
    {
        foreach ($this->readJson('genres') as $row) {
            Genre::updateOrCreate(
                ['slug' => $row['slug']],
                [
                    'name'        => $row['name'],
                    'description' => $row['description'] ?? null,
                ]
            );
        }
    }

    private function seedPeople(): void
    {
        foreach ($this->readJson('people') as $row) {
            Person::updateOrCreate(
                ['id' => $row['id']],
                [
                    'name'           => $row['name'],
                    'role_type'      => $row['role_type'] ?? 'actor',
                    'job'            => $row['job'] ?? null,
                    'department'     => $row['department'] ?? null,
                    'character_name' => $row['character_name'] ?? null,
                    'short_bio'      => $row['short_bio'] ?? null,
                    'birth_year'     => $row['birth_year'] ?? null,
                    'birth_place'    => $row['birth_place'] ?? null,
                ]
            );
        }
    }

    private function seedProviders(): void
    {
        foreach ($this->readJson('providers') as $row) {
            Provider::updateOrCreate(
                ['key' => $row['key']],
                [
                    'name'                => $row['name'],
                    'tmdb_provider_id'    => $row['tmdb_provider_id'] ?? null,
                    'type'                => $row['type'] ?? 'stream',
                    'is_cinema'           => $row['is_cinema'] ?? false,
                    'region'              => $row['region'] ?? 'Global',
                    'logo_url'            => $row['logo_url'] ?? null,
                    'search_url_template' => $row['search_url_template'] ?? null,
                    'display_priority'    => $row['display_priority'] ?? 1,
                ]
            );
        }
    }

    private function seedTitles(): void
    {
        // Build genre slug->id and provider id lookup maps
        $genreMap    = Genre::pluck('id', 'name')->toArray();   // name => id
        $providerMap = Provider::pluck('id', 'id')->toArray();  // id => id (original id from json)

        // Re-index providers by their original json 'id'
        // The json titles reference providers by integer id matching provider json 'id' field
        $providerIdMap = Provider::all()->keyBy('id')->pluck('id', 'id')->toArray();

        // Actually we need original provider json ids -> eloquent ids
        // Providers were inserted with auto-increment, so read back by key
        $providersByOriginalId = [];
        $rawProviders = $this->readJson('providers');
        foreach ($rawProviders as $p) {
            $dbProvider = Provider::where('key', $p['key'])->first();
            if ($dbProvider) {
                $providersByOriginalId[$p['id']] = $dbProvider->id;
            }
        }

        foreach ($this->readJson('titles') as $row) {
            // Upsert title (without relations)
            $title = Title::updateOrCreate(
                ['id' => (string) $row['id']],
                [
                    'title'         => $row['title'],
                    'poster_url'    => null,
                    'backdrop_url'  => null,
                    'rating'        => $row['rating'] ?? 0.0,
                    'synopsis'      => $row['synopsis'] ?? null,
                    'release_date'  => $row['release_date'] ?? null,
                    'duration'      => $row['duration'] ?? 0,
                    'trailer_url'   => $row['trailer_url'] ?? null,
                    'is_favorite'   => $row['is_favorite'] ?? false,
                    'is_watchlist'  => $row['is_watchlist'] ?? false,
                    'type'          => $row['type'] ?? 'film',
                    'category'      => $row['category'] ?? 'FILM',
                    'is_trending'   => $row['is_trending'] ?? false,
                    'total_seasons' => $row['total_seasons'] ?? null,
                    'episode_count' => $row['episode_count'] ?? null,
                    'status'        => $row['status'] ?? null,
                    'studio'        => $row['studio'] ?? null,
                    'director_id'   => $row['director_id'] ?? null,
                ]
            );

            // Sync genres (by name)
            $genreIds = [];
            foreach ($row['genres'] ?? [] as $genreName) {
                if (isset($genreMap[$genreName])) {
                    $genreIds[] = $genreMap[$genreName];
                }
            }
            $title->genres()->sync($genreIds);

            // Sync providers (json provider ids -> eloquent ids)
            $providerIds = [];
            foreach ($row['providers'] ?? [] as $originalProviderId) {
                if (isset($providersByOriginalId[$originalProviderId])) {
                    $providerIds[] = $providersByOriginalId[$originalProviderId];
                }
            }
            $title->providers()->sync($providerIds);

            // Sync cast
            $title->cast()->detach();
            foreach ($row['cast'] ?? [] as $castMember) {
                $person = Person::find($castMember['person_id'] ?? null);
                if ($person) {
                    $title->cast()->attach($person->id, [
                        'character_name' => $castMember['character_name'] ?? null,
                        'order'          => $castMember['order'] ?? 0,
                    ]);
                }
            }
        }
    }

    private function seedUsers(): void
    {
        foreach ($this->readJson('users') as $row) {
            User::updateOrCreate(
                ['id' => $row['id']],
                [
                    'name'          => $row['name'],
                    'email'         => $row['email'],
                    'password'      => bcrypt('password'),
                    'avatar_url'    => $row['avatar_url'] ?? null,
                    'status'        => $row['status'] ?? 'active',
                    'bio'           => $row['bio'] ?? null,
                    'registered_at' => $row['registered_at'] ?? null,
                    'last_login_at' => $row['last_login_at'] ?? null,
                    'is_admin'      => false,
                ]
            );
        }
    }

        private function seedCredits(): void
        {
            $creditsByTitle = collect($this->readJson('credits'))->keyBy('title');
            Person::where('id', 'like', 'producer_%')->delete();

            foreach (Title::orderBy('id')->get() as $title) {
                $credits = $creditsByTitle->get($title->title, ['cast' => [], 'producers' => []]);
                DB::table('cast_title')->where('title_id', $title->id)->delete();

                foreach ($credits['cast'] as $order => [$name, $character]) {
                    $person = $this->upsertCreditPerson($name, 'actor');
                    DB::table('cast_title')->insert([
                        'title_id' => $title->id,
                        'person_id' => $person->id,
                        'credit_type' => 'cast',
                        'character_name' => $character,
                        'order' => $order + 1,
                    ]);
                }

                foreach ($credits['producers'] as $order => $name) {
                    $person = $this->upsertCreditPerson($name, 'producer');
                    DB::table('cast_title')->insert([
                        'title_id' => $title->id,
                        'person_id' => $person->id,
                        'credit_type' => 'crew',
                        'character_name' => null,
                        'order' => $order + 1,
                    ]);
                }
            }
        }

        private function upsertCreditPerson(string $name, string $role): Person
        {
            $person = Person::where('name', $name)->first();
            $id = $person?->id ?? 'credit_' . substr(sha1($role . '|' . $name), 0, 20);

            return Person::updateOrCreate(
                ['id' => $id],
                [
                    'name' => $name,
                    'role_type' => $role,
                    'job' => ucfirst($role),
                    'department' => $role === 'producer' ? 'Production' : 'Acting',
                ]
            );
        }

    private function seedActivities(): void
    {
        foreach ($this->readJson('activities') as $row) {
            // Skip if user or title doesn't exist
            if (!User::find($row['user_id']) || !Title::find((string) $row['title_id'])) {
                continue;
            }

            Activity::updateOrCreate(
                ['id' => $row['id']],
                [
                    'user_id'    => $row['user_id'],
                    'title_id'   => (string) $row['title_id'],
                    'type'       => $row['type'],
                    'created_at' => $row['created_at'] ?? now(),
                    'updated_at' => $row['created_at'] ?? now(),
                ]
            );
        }
    }
}
