<?php

namespace Database\Seeders;

use App\Models\Genre;
use App\Models\Person;
use App\Models\Provider;
use App\Models\Title;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

class CinemaAndComingSoonSeeder extends Seeder
{
    public bool $force = false;

    public function run(): void
    {
        // 0. Hapus film lama Practical Magic 2 jika ada secara aman sebelum insert baru
        $this->removeOldFilm('practical_magic_2_2026');

        // 1. Ensure Cinema Providers exist
        $cinemaProviders = [
            [
                'key' => 'xxi',
                'name' => 'Cinema XXI',
                'tmdb_provider_id' => 0,
                'type' => 'cinema',
                'is_cinema' => true,
                'region' => 'Indonesia',
                'logo_url' => 'https://upload.wikimedia.org/wikipedia/commons/4/4b/Cinema_XXI_2019.svg',
                'search_url_template' => 'https://www.21cinema.id/',
                'display_priority' => 7,
            ],
            [
                'key' => 'cgv',
                'name' => 'CGV Cinemas',
                'tmdb_provider_id' => 0,
                'type' => 'cinema',
                'is_cinema' => true,
                'region' => 'Indonesia',
                'logo_url' => 'https://upload.wikimedia.org/wikipedia/commons/e/e7/CGV_Cinemas_logo.svg',
                'search_url_template' => 'https://www.cgvcinemas.com/',
                'display_priority' => 8,
            ],
            [
                'key' => 'cinepolis',
                'name' => 'Cinépolis',
                'tmdb_provider_id' => 0,
                'type' => 'cinema',
                'is_cinema' => true,
                'region' => 'Indonesia',
                'logo_url' => 'https://upload.wikimedia.org/wikipedia/commons/8/87/Cin%C3%A9polis_logo.svg',
                'search_url_template' => 'https://www.cinepolis.co.id/',
                'display_priority' => 9,
            ],
        ];

        $cinemaProviderIds = [];
        foreach ($cinemaProviders as $prov) {
            $p = Provider::updateOrCreate(['key' => $prov['key']], $prov);
            $cinemaProviderIds[] = $p->id;
        }

        // 2. Ensure Required Genres exist
        $requiredGenres = [
            ['slug' => 'action', 'name' => 'Action'],
            ['slug' => 'adventure', 'name' => 'Adventure'],
            ['slug' => 'science-fiction', 'name' => 'Science Fiction'],
            ['slug' => 'drama', 'name' => 'Drama'],
            ['slug' => 'thriller', 'name' => 'Thriller'],
            ['slug' => 'comedy', 'name' => 'Comedy'],
            ['slug' => 'mystery', 'name' => 'Mystery'],
            ['slug' => 'fantasy', 'name' => 'Fantasy'],
            ['slug' => 'horror', 'name' => 'Horror', 'description' => 'Frightening experiences, suspense, and dark themes.'],
        ];

        foreach ($requiredGenres as $g) {
            Genre::firstOrCreate(['slug' => $g['slug']], $g);
        }

        $genreMap = Genre::pluck('id', 'name')->toArray();

        // 3. Define the 6 NOW_PLAYING Films
        $nowPlayingFilms = [
            [
                'id' => 'digger_2026',
                'title' => 'Digger',
                'release_date' => '2026-10-02',
                'duration' => 129,
                'studio' => 'Warner Bros. Pictures, Legendary Pictures',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 0.0,
                'synopsis' => "The most powerful man in the world embarks on a frantic mission to prove he is humanity's savior before the disaster he has unleashed destroys everything.",
                'trailer_url' => 'https://www.youtube.com/watch?v=SdaTRvmndu8',
                'director' => ['id' => 'dir_inarritu', 'name' => 'Alejandro G. Iñárritu'],
                'genres' => ['Comedy', 'Drama'],
                'cast' => [
                    ['id' => 'actor_tom_cruise', 'name' => 'Tom Cruise', 'character' => 'Digger Rockwell', 'order' => 1],
                    ['id' => 'actor_riz_ahmed', 'name' => 'Riz Ahmed', 'character' => null, 'order' => 2],
                    ['id' => 'actor_john_goodman', 'name' => 'John Goodman', 'character' => null, 'order' => 3],
                    ['id' => 'actor_sandra_huller', 'name' => 'Sandra Hüller', 'character' => null, 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'dir_inarritu', 'name' => 'Alejandro G. Iñárritu', 'job' => 'Director / Producer', 'order' => 1],
                    ['id' => 'crew_mary_parent', 'name' => 'Mary Parent', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'actor_tom_cruise', 'name' => 'Tom Cruise', 'job' => 'Producer', 'order' => 3],
                ],
            ],
            [
                'id' => 'resident_evil_2026',
                'title' => 'Resident Evil',
                'release_date' => '2026-09-18',
                'duration' => 94,
                'studio' => 'Columbia Pictures, Constantin Film, TriStar Pictures',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 0.0,
                'synopsis' => 'Bryan, a medical courier, finds himself in an action-packed race for survival as one fateful and horrifying night descends into chaos.',
                'trailer_url' => 'https://www.youtube.com/watch?v=9Aiv1cqmH4w',
                'director' => ['id' => 'dir_cregger', 'name' => 'Zach Cregger'],
                'genres' => ['Horror', 'Action'],
                'cast' => [
                    ['id' => 'actor_austin_abrams', 'name' => 'Austin Abrams', 'character' => 'Bryan', 'order' => 1],
                    ['id' => 'actor_zach_cherry', 'name' => 'Zach Cherry', 'character' => null, 'order' => 2],
                    ['id' => 'actor_kali_reis', 'name' => 'Kali Reis', 'character' => null, 'order' => 3],
                    ['id' => 'actor_paul_walter_hauser', 'name' => 'Paul Walter Hauser', 'character' => null, 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_robert_kulzer', 'name' => 'Robert Kulzer', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'dir_cregger', 'name' => 'Zach Cregger', 'job' => 'Director / Producer', 'order' => 2],
                    ['id' => 'crew_roy_lee', 'name' => 'Roy Lee', 'job' => 'Producer', 'order' => 3],
                    ['id' => 'crew_miri_yoon', 'name' => 'Miri Yoon', 'job' => 'Producer', 'order' => 4],
                    ['id' => 'crew_carter_swan', 'name' => 'Carter Swan', 'job' => 'Producer', 'order' => 5],
                    ['id' => 'crew_asad_qizilbash', 'name' => 'Asad Qizilbash', 'job' => 'Producer', 'order' => 6],
                ],
            ],
            [
                'id' => 'street_fighter_2026',
                'title' => 'Street Fighter',
                'release_date' => '2026-10-16',
                'duration' => 119,
                'studio' => 'Legendary Pictures, Paramount Pictures',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 0.0,
                'synopsis' => 'Set in 1993, estranged fighters Ryu and Ken Masters are drawn back into combat when Chun-Li recruits them for the World Warrior Tournament; behind the competition lies a deadly conspiracy.',
                'trailer_url' => null, // Belum ada trailer resmi dari studio
                'director' => ['id' => 'dir_sakurai', 'name' => 'Kitao Sakurai'],
                'genres' => ['Action', 'Adventure'],
                'cast' => [
                    ['id' => 'actor_andrew_koji', 'name' => 'Andrew Koji', 'character' => 'Ryu', 'order' => 1],
                    ['id' => 'actor_noah_centineo', 'name' => 'Noah Centineo', 'character' => 'Ken Masters', 'order' => 2],
                    ['id' => 'actor_callina_liang', 'name' => 'Callina Liang', 'character' => 'Chun-Li', 'order' => 3],
                    ['id' => 'actor_joe_anoai', 'name' => 'Joe Anoaʻi', 'character' => 'Akuma', 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_mary_parent', 'name' => 'Mary Parent', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_cale_boyter', 'name' => 'Cale Boyter', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'crew_jason_momoa', 'name' => 'Jason Momoa', 'job' => 'Producer', 'order' => 3],
                    ['id' => 'crew_takayuki_nakayama', 'name' => 'Takayuki Nakayama', 'job' => 'Producer', 'order' => 4],
                    ['id' => 'crew_stefan_makhoul', 'name' => 'Stefan Makhoul', 'job' => 'Producer', 'order' => 5],
                ],
            ],
            [
                'id' => 'clayface_2026',
                'title' => 'Clayface',
                'release_date' => '2026-10-23',
                'duration' => 108,
                'studio' => 'DC Studios, 6th & Idaho',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 0.0,
                'synopsis' => "Matt Hagen's rise from Gotham street kid to Hollywood leading man is cut short when a crime boss disfigures him; an experimental treatment restores his looks but threatens his grip on reality, leading to revenge.",
                'trailer_url' => 'https://www.youtube.com/watch?v=OGO4Mqvo3jI',
                'director' => ['id' => 'dir_watkins', 'name' => 'James Watkins'],
                'genres' => ['Horror', 'Thriller'],
                'cast' => [
                    ['id' => 'actor_tom_rhys_harries', 'name' => 'Tom Rhys Harries', 'character' => 'Matt Hagen / Clayface', 'order' => 1],
                    ['id' => 'actor_naomi_ackie', 'name' => 'Naomi Ackie', 'character' => null, 'order' => 2],
                    ['id' => 'actor_david_dencik', 'name' => 'David Dencik', 'character' => null, 'order' => 3],
                    ['id' => 'actor_max_minghella', 'name' => 'Max Minghella', 'character' => null, 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_matt_reeves', 'name' => 'Matt Reeves', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_lynn_harris', 'name' => 'Lynn Harris', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'crew_james_gunn', 'name' => 'James Gunn', 'job' => 'Producer', 'order' => 3],
                    ['id' => 'crew_peter_safran', 'name' => 'Peter Safran', 'job' => 'Producer', 'order' => 4],
                ],
            ],
            [
                'id' => 'godzilla_minus_zero_2026',
                'title' => 'Godzilla Minus Zero',
                'release_date' => '2026-11-03',
                'duration' => 119,
                'studio' => 'Toho Studios, Robot Communications, SHIROGUMI Inc.',
                'country' => 'Japan',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 8.0,
                'synopsis' => 'War reduced Japan to zero, and Godzilla plunged it into minus. Two years have passed since then, and the country has faced agonizing struggles to achieve recovery and finally reclaim its daily life. Just as humanity managed to cling to the hard-won peace, a new threat strikes and shatters that hope in an instant.',
                'trailer_url' => 'https://www.youtube.com/watch?v=4yYPMlwBFXM',
                'director' => ['id' => 'dir_takashi_yamazaki', 'name' => 'Takashi Yamazaki'],
                'genres' => ['Action', 'Science Fiction', 'Drama'],
                'cast' => [
                    ['id' => 'actor_ryunosuke_kamiki', 'name' => 'Ryunosuke Kamiki', 'character' => 'Koichi Shikishima', 'order' => 1],
                    ['id' => 'actor_minami_hamabe', 'name' => 'Minami Hamabe', 'character' => 'Noriko Shikishima', 'order' => 2],
                    ['id' => 'actor_yuki_yamada', 'name' => 'Yuki Yamada', 'character' => 'Shiro Mizushima', 'order' => 3],
                    ['id' => 'actor_munetaka_aoki', 'name' => 'Munetaka Aoki', 'character' => 'Sosaku Tachibana', 'order' => 4],
                    ['id' => 'actor_masami_nagasawa', 'name' => 'Masami Nagasawa', 'character' => 'Makoto Aoyama', 'order' => 5],
                ],
                'crew' => [
                    ['id' => 'crew_kazuaki_kishida', 'name' => 'Kazuaki Kishida', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_hirofumi_sakurai', 'name' => 'Hirofumi Sakurai', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'crew_keichiiro_moriya', 'name' => 'Keichiiro Moriya', 'job' => 'Producer', 'order' => 3],
                ],
            ],
            [
                'id' => 'verity_2026',
                'title' => 'Verity',
                'release_date' => '2026-10-02',
                'duration' => 117,
                'studio' => 'Amazon MGM Studios',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'NOW_PLAYING',
                'rating' => 0.0,
                'synopsis' => 'Struggling writer Lowen Ashleigh ghostwrites for bestselling author Verity Crawford and discovers a disturbing autobiographical manuscript revealing dark family secrets.',
                'trailer_url' => 'https://www.youtube.com/watch?v=2l3rfJVPjRY',
                'director' => ['id' => 'dir_showalter', 'name' => 'Michael Showalter'],
                'genres' => ['Thriller', 'Drama', 'Mystery'],
                'cast' => [
                    ['id' => 'actor_anne_hathaway', 'name' => 'Anne Hathaway', 'character' => 'Verity Crawford', 'order' => 1],
                    ['id' => 'actor_dakota_johnson', 'name' => 'Dakota Johnson', 'character' => 'Lowen Ashleigh', 'order' => 2],
                    ['id' => 'actor_josh_hartnett', 'name' => 'Josh Hartnett', 'character' => 'Jeremy Crawford', 'order' => 3],
                    ['id' => 'actor_ismael_cruz_cordova', 'name' => 'Ismael Cruz Córdova', 'character' => null, 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_nick_antosca', 'name' => 'Nick Antosca', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'actor_anne_hathaway', 'name' => 'Anne Hathaway', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'crew_alex_hedlund', 'name' => 'Alex Hedlund', 'job' => 'Producer', 'order' => 3],
                ],
            ],
        ];

        // 4. Define the 3 COMING_SOON Films
        $comingSoonFilms = [
            [
                'id' => 'hunger_games_sunrise_2026',
                'title' => 'The Hunger Games: Sunrise on the Reaping',
                'release_date' => '2026-11-20',
                'announced_at' => '2024-06-06', // Pengumuman resmi novel & film Lionsgate
                'duration' => 158,
                'studio' => 'Lionsgate, Color Force',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'COMING_SOON',
                'rating' => 0.0,
                'synopsis' => 'Set 24 years before the original, follows young Haymitch Abernathy on the morning of the 50th Hunger Games (Second Quarter Quell).',
                'trailer_url' => 'https://www.youtube.com/watch?v=fS35YSjopjE',
                'director' => ['id' => 'dir_lawrence', 'name' => 'Francis Lawrence'],
                'genres' => ['Action', 'Adventure', 'Science Fiction'],
                'cast' => [
                    ['id' => 'actor_joseph_zada', 'name' => 'Joseph Zada', 'character' => 'Haymitch Abernathy', 'order' => 1],
                    ['id' => 'actor_whitney_peak', 'name' => 'Whitney Peak', 'character' => 'Lenore Dove Baird', 'order' => 2],
                    ['id' => 'actor_mckenna_grace', 'name' => 'Mckenna Grace', 'character' => 'Maysilee Donner', 'order' => 3],
                    ['id' => 'actor_ralph_fiennes', 'name' => 'Ralph Fiennes', 'character' => 'President Snow', 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_nina_jacobson', 'name' => 'Nina Jacobson', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_brad_simpson', 'name' => 'Brad Simpson', 'job' => 'Producer', 'order' => 2],
                ],
            ],
            [
                'id' => 'avengers_doomsday_2026',
                'title' => 'Avengers: Doomsday',
                'release_date' => '2026-12-18',
                'announced_at' => '2024-07-27', // Marvel San Diego Comic-Con 2024
                'duration' => 165,
                'studio' => 'Marvel Studios',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'COMING_SOON',
                'rating' => 0.0,
                'synopsis' => 'Heroes from three universes collide as they face an existential multiverse threat and must unite against a powerful enemy.',
                'trailer_url' => 'https://www.youtube.com/watch?v=fxNh27fRdYA',
                'director' => ['id' => 'dir_russo_brothers', 'name' => 'Anthony Russo, Joe Russo'],
                'genres' => ['Action', 'Adventure', 'Science Fiction'],
                'cast' => [
                    ['id' => 'actor_rdj', 'name' => 'Robert Downey Jr.', 'character' => 'Victor von Doom / Doctor Doom', 'order' => 1],
                    ['id' => 'actor_hemsworth', 'name' => 'Chris Hemsworth', 'character' => 'Thor', 'order' => 2],
                    ['id' => 'actor_pedro_pascal', 'name' => 'Pedro Pascal', 'character' => 'Reed Richards / Mister Fantastic', 'order' => 3],
                    ['id' => 'actor_vanessa_kirby', 'name' => 'Vanessa Kirby', 'character' => 'Sue Storm / Invisible Woman', 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_kevin_feige', 'name' => 'Kevin Feige', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_louis_desposito', 'name' => 'Louis D\'Esposito', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'crew_jonathan_schwartz', 'name' => 'Jonathan Schwartz', 'job' => 'Producer', 'order' => 3],
                ],
            ],
            [
                'id' => 'dune_part_three_2026',
                'title' => 'Dune: Part Three',
                'release_date' => '2026-12-18',
                'announced_at' => '2024-04-04', // Konfirmasi resmi Legendary & Denis Villeneuve
                'duration' => 140,
                'studio' => 'Warner Bros. Pictures, Legendary Pictures',
                'country' => 'United States',
                'type' => 'film',
                'category' => 'FILM',
                'cinema_status' => 'COMING_SOON',
                'rating' => 0.0,
                'synopsis' => 'Nearly two decades after Paul Atreides seized the Imperium, Paul rules as Emperor as old allies return, new threats emerge, and a dangerous conspiracy forms with Chani at its heart.',
                'trailer_url' => 'https://www.youtube.com/watch?v=NdvqHc56lE0',
                'director' => ['id' => 'dir_villeneuve', 'name' => 'Denis Villeneuve'],
                'genres' => ['Science Fiction', 'Adventure', 'Action', 'Fantasy'],
                'cast' => [
                    ['id' => 'actor_timothee_chalamet', 'name' => 'Timothée Chalamet', 'character' => 'Paul Atreides', 'order' => 1],
                    ['id' => 'actor_zendaya', 'name' => 'Zendaya', 'character' => 'Chani', 'order' => 2],
                    ['id' => 'actor_jason_momoa', 'name' => 'Jason Momoa', 'character' => 'Duncan Idaho', 'order' => 3],
                    ['id' => 'actor_florence_pugh', 'name' => 'Florence Pugh', 'character' => 'Princess Irulan', 'order' => 4],
                ],
                'crew' => [
                    ['id' => 'crew_mary_parent', 'name' => 'Mary Parent', 'job' => 'Producer', 'order' => 1],
                    ['id' => 'crew_cale_boyter', 'name' => 'Cale Boyter', 'job' => 'Producer', 'order' => 2],
                    ['id' => 'dir_villeneuve', 'name' => 'Denis Villeneuve', 'job' => 'Producer', 'order' => 3],
                    ['id' => 'crew_tanya_lapointe', 'name' => 'Tanya Lapointe', 'job' => 'Producer', 'order' => 4],
                    ['id' => 'crew_joe_caracciolo', 'name' => 'Joe Caracciolo Jr.', 'job' => 'Producer', 'order' => 5],
                ],
            ],
        ];

        // 5. Seed all titles
        $allCinemaFilms = array_merge($nowPlayingFilms, $comingSoonFilms);

        foreach ($allCinemaFilms as $filmData) {
            // Seed director Person
            $directorId = null;
            if (!empty($filmData['director'])) {
                $dir = Person::firstOrCreate(
                    ['id' => $filmData['director']['id']],
                    [
                        'name' => $filmData['director']['name'],
                        'role_type' => 'director',
                        'job' => 'Director',
                        'department' => 'Directing',
                    ]
                );
                $directorId = $dir->id;
            }

            // Upsert Title (preserve existing poster & backdrop if present)
            $existing = Title::find($filmData['id']);
            $posterUrl = $existing?->poster_url;
            $backdropUrl = $existing?->backdrop_url;

            // Default local poster for Hunger Games if file exists and poster_url is empty
            if (empty($posterUrl) && $filmData['id'] === 'hunger_games_sunrise_2026') {
                $knownPoster = 'uploads/posters/YYv0BeRewAGicTNd3KqksEzmgWGOwLbs27prRI2K.jpg';
                if (file_exists(storage_path('app/public/' . $knownPoster))) {
                    $posterUrl = asset('storage/' . $knownPoster);
                }
            }

            $title = Title::updateOrCreate(
                ['id' => $filmData['id']],
                [
                    'title' => $filmData['title'],
                    'poster_url' => $posterUrl,
                    'backdrop_url' => $backdropUrl,
                    'rating' => $filmData['rating'] ?? 0.0,
                    'synopsis' => $filmData['synopsis'] ?? null,
                    'release_date' => $filmData['release_date'] ?? null,
                    'announced_at' => $filmData['announced_at'] ?? null,
                    'duration' => $filmData['duration'] ?? 0,
                    'trailer_url' => $filmData['trailer_url'] ?? null,
                    'is_favorite' => false,
                    'is_watchlist' => false,
                    'type' => $filmData['type'] ?? 'film',
                    'category' => $filmData['category'] ?? 'FILM',
                    'is_trending' => false,
                    'cinema_status'  => $filmData['cinema_status'] ?? null,
                    'is_now_playing' => ($filmData['cinema_status'] ?? '') === 'NOW_PLAYING',
                    'studio' => $filmData['studio'] ?? null,
                    'country' => $filmData['country'] ?? 'United States',
                    'director_id' => $directorId,
                ]
            );

            // Sync Genres
            $genreIds = [];
            foreach ($filmData['genres'] ?? [] as $genreName) {
                if (isset($genreMap[$genreName])) {
                    $genreIds[] = $genreMap[$genreName];
                }
            }
            $title->genres()->sync($genreIds);

            // Sync Providers (only for NOW_PLAYING in cinemas)
            if (($filmData['cinema_status'] ?? '') === 'NOW_PLAYING') {
                $title->providers()->sync($cinemaProviderIds);
            } else {
                $title->providers()->sync([]);
            }

            // Sync Cast
            $title->cast()->detach();
            foreach ($filmData['cast'] ?? [] as $castItem) {
                $person = Person::firstOrCreate(
                    ['id' => $castItem['id']],
                    [
                        'name' => $castItem['name'],
                        'role_type' => 'actor',
                        'job' => 'Actor',
                        'department' => 'Acting',
                    ]
                );

                $title->cast()->attach($person->id, [
                    'credit_type' => 'cast',
                    'character_name' => $castItem['character'] ?? null,
                    'order' => $castItem['order'] ?? 0,
                ]);
            }

            // Sync Crew
            $title->crew()->detach();
            foreach ($filmData['crew'] ?? [] as $crewItem) {
                $person = Person::firstOrCreate(
                    ['id' => $crewItem['id']],
                    [
                        'name' => $crewItem['name'],
                        'role_type' => 'crew',
                        'job' => $crewItem['job'] ?? 'Producer',
                        'department' => $crewItem['department'] ?? 'Production',
                    ]
                );

                $title->crew()->attach($person->id, [
                    'credit_type' => 'crew',
                    'character_name' => $crewItem['job'] ?? null,
                    'order' => $crewItem['order'] ?? 0,
                ]);
            }
        }
    }

    /**
     * Hapus film lama secara aman dan atomik sesuai aturan relasi database.
     */
    private function removeOldFilm(string $titleId): void
    {
        // 1. Check for PAID bookings first — DO NOT delete if any exist:
        $paidCount = DB::table('bookings as b')
            ->join('showtimes as s', 'b.showtime_id', '=', 's.id')
            ->where('s.title_id', $titleId)
            ->where('b.status', 'PAID')
            ->count();

        if ($paidCount > 0 && !$this->force) {
            if ($this->command) {
                $this->command->warn("Film {$titleId} memiliki {$paidCount} pesanan berstatus PAID. Melewati penghapusan demi menjaga riwayat transaksi. (Gunakan flag --force untuk hapus paksa)");
            }
            return;
        }

        // 3. If no PAID bookings (or forced), delete in exact order inside DB::transaction():
        DB::transaction(function () use ($titleId) {
            $showtimeIds = DB::table('showtimes')->where('title_id', $titleId)->pluck('id');
            $bookingIds = DB::table('bookings as b')
                ->join('showtimes as s', 'b.showtime_id', '=', 's.id')
                ->where('s.title_id', $titleId)
                ->pluck('b.id');

            // a. DELETE booking_seats WHERE booking_id IN (...) or showtime_id IN (...)
            if (Schema::hasTable('booking_seats')) {
                DB::table('booking_seats')
                    ->whereIn('booking_id', $bookingIds)
                    ->orWhereIn('showtime_id', $showtimeIds)
                    ->delete();
            }

            // b. DELETE payments WHERE booking_id IN (...)
            if (Schema::hasTable('payments')) {
                DB::table('payments')->whereIn('booking_id', $bookingIds)->delete();
            }

            // c. DELETE tickets WHERE booking_id IN (...)
            if (Schema::hasTable('tickets')) {
                DB::table('tickets')->whereIn('booking_id', $bookingIds)->delete();
            }

            // d. DELETE bookings WHERE showtime_id IN (SELECT id FROM showtimes WHERE title_id = ...)
            $showtimeIds = DB::table('showtimes')->where('title_id', $titleId)->pluck('id');
            if (Schema::hasTable('bookings')) {
                DB::table('bookings')->whereIn('showtime_id', $showtimeIds)->delete();
            }

            // e. DELETE showtimes WHERE title_id = ...
            if (Schema::hasTable('showtimes')) {
                DB::table('showtimes')->where('title_id', $titleId)->delete();
            }

            // f. DELETE from title_genres / genre_title WHERE title_id = ...
            if (Schema::hasTable('title_genres')) {
                DB::table('title_genres')->where('title_id', $titleId)->delete();
            }
            if (Schema::hasTable('genre_title')) {
                DB::table('genre_title')->where('title_id', $titleId)->delete();
            }

            // g. DELETE from title_cast / cast_title WHERE title_id = ...
            if (Schema::hasTable('title_cast')) {
                DB::table('title_cast')->where('title_id', $titleId)->delete();
            }

            // h. DELETE from title_crew / cast_title WHERE title_id = ...
            if (Schema::hasTable('title_crew')) {
                DB::table('title_crew')->where('title_id', $titleId)->delete();
            }

            if (Schema::hasTable('cast_title')) {
                DB::table('cast_title')->where('title_id', $titleId)->delete();
            }

            if (Schema::hasTable('provider_title')) {
                DB::table('provider_title')->where('title_id', $titleId)->delete();
            }

            // i. DELETE from activities WHERE title_id = ...
            if (Schema::hasTable('activities')) {
                DB::table('activities')->where('title_id', $titleId)->delete();
            }

            // j. DELETE from reviews WHERE content_id = ...
            if (Schema::hasTable('reviews')) {
                DB::table('reviews')->where('content_id', $titleId)->delete();
                if (Schema::hasColumn('reviews', 'title_id')) {
                    DB::table('reviews')->where('title_id', $titleId)->delete();
                }
            }

            // k. DELETE from titles WHERE id = ...
            DB::table('titles')->where('id', $titleId)->delete();
        });
    }
}
