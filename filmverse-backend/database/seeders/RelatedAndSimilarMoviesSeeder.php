<?php

namespace Database\Seeders;

use App\Models\RelatedMovie;
use App\Models\SimilarMovie;
use App\Models\Title;
use Illuminate\Database\Seeder;

class RelatedAndSimilarMoviesSeeder extends Seeder
{
    public function run(): void
    {
        $existingTitleIds = Title::pluck('id')->flip()->toArray();

        // ─────────────────────────────────────────────────────────────────
        // 1. FRANCHISE GROUPS (RELATED FILMS - BIAKSIS / BIDIRECTIONAL)
        // ─────────────────────────────────────────────────────────────────
        $franchises = [
            // The Hunger Games
            [
                'type'   => 'sequel',
                'titles' => [
                    'the_hunger_games_2012',
                    'the_hunger_games_catching_fire_2013',
                    'the_hunger_games_mockingjay_part_1_2014',
                    'the_hunger_games_mockingjay_part_2_2015',
                    'the_hunger_games_ballad_of_songbirds_and_snakes_2023',
                    'hunger_games_sunrise_2026',
                ],
            ],
            // The Maze Runner
            [
                'type'   => 'sequel',
                'titles' => [
                    '7', // The Maze Runner
                    'maze_runner_the_scorch_trials_2015',
                    'maze_runner_the_death_cure_2018',
                ],
            ],
            // Dune
            [
                'type'   => 'sequel',
                'titles' => [
                    'dune_2021',
                    '6', // Dune: Part Two
                    'dune_part_three_2026',
                ],
            ],
            // MCU Spider-Man
            [
                'type'   => 'sequel',
                'titles' => [
                    'spider_man_homecoming_2017',
                    'spider_man_far_from_home_2019',
                    '8', // Spider-Man: No Way Home
                    'spider_man_brand_new_day_2026',
                ],
            ],
            // Spider-Verse (Animated)
            [
                'type'   => 'sequel',
                'titles' => [
                    '34', // Spider-Man: Into the Spider-Verse
                    '42', // Spider-Man: Across the Spider-Verse
                ],
            ],
            // Avengers
            [
                'type'   => 'sequel',
                'titles' => [
                    'the_avengers_2012',
                    'avengers_age_of_ultron_2015',
                    '12', // Avengers: Infinity War
                    'avengers_endgame_2019',
                    'avengers_doomsday_2026',
                ],
            ],
            // Avatar
            [
                'type'   => 'sequel',
                'titles' => [
                    'avatar_2009',
                    '9', // Avatar: The Way of Water
                    'avatar_fire_and_ash_2025',
                ],
            ],
            // Joker & Gotham Universe
            [
                'type'   => 'sequel',
                'titles' => [
                    '4', // Joker
                    'joker_folie_a_deux_2024',
                    'clayface_2026',
                ],
            ],
            // Godzilla
            [
                'type'   => 'sequel',
                'titles' => [
                    'godzilla_minus_one_2023',
                    'godzilla_minus_zero_2026',
                ],
            ],
            // Toy Story
            [
                'type'   => 'sequel',
                'titles' => [
                    '33', // Toy Story
                    'toy_story_2_1999',
                    'toy_story_3_2010',
                    'toy_story_4_2019',
                    'toy_story_5_2026',
                ],
            ],
            // Finding Nemo & Finding Dory
            [
                'type'   => 'sequel',
                'titles' => [
                    '37', // Finding Nemo
                    'finding_dory_2016',
                ],
            ],
            // Inside Out
            [
                'type'   => 'sequel',
                'titles' => [
                    '38', // Inside Out
                    'inside_out_2_2024',
                ],
            ],
            // Zootopia
            [
                'type'   => 'sequel',
                'titles' => [
                    '40', // Zootopia
                    'zootopia_2_2025',
                ],
            ],
            // Breaking Bad & Better Call Saul
            [
                'type'   => 'prequel',
                'titles' => [
                    '13', // Breaking Bad
                    'better_call_saul',
                ],
            ],
            // Game of Thrones & House of the Dragon
            [
                'type'   => 'prequel',
                'titles' => [
                    '14', // Game of Thrones
                    '22', // House of the Dragon
                ],
            ],
            // The Boys & Gen V
            [
                'type'   => 'spin_off',
                'titles' => [
                    '17', // The Boys
                    'gen_v',
                ],
            ],
            // The Mandalorian
            [
                'type'   => 'sequel',
                'titles' => [
                    '21', // The Mandalorian
                    'the_mandalorian_and_grogu_2026',
                ],
            ],
            // Demon Slayer
            [
                'type'   => 'sequel',
                'titles' => [
                    '27', // Demon Slayer TV
                    'demon_slayer_mugen_train_2020',
                    'demon_slayer_infinity_castle_2025',
                ],
            ],
        ];

        // Cross-franchise Same Universe: MCU (Avengers <-> MCU Spider-Man)
        $mcuSpider = ['spider_man_homecoming_2017', 'spider_man_far_from_home_2019', '8', 'spider_man_brand_new_day_2026'];
        $mcuAvengers = ['the_avengers_2012', 'avengers_age_of_ultron_2015', '12', 'avengers_endgame_2019', 'avengers_doomsday_2026'];

        $relatedPairs = [];

        foreach ($franchises as $grp) {
            $tList = array_values(array_filter($grp['titles'], fn ($id) => isset($existingTitleIds[$id])));
            $count = count($tList);
            for ($i = 0; $i < $count; $i++) {
                for ($j = 0; $j < $count; $j++) {
                    if ($i !== $j) {
                        $relatedPairs[$tList[$i]][$tList[$j]] = $grp['type'];
                    }
                }
            }
        }

        // Add MCU Same Universe connections
        foreach ($mcuSpider as $spId) {
            if (!isset($existingTitleIds[$spId])) continue;
            foreach ($mcuAvengers as $avId) {
                if (!isset($existingTitleIds[$avId])) continue;
                $relatedPairs[$spId][$avId] = 'same_universe';
                $relatedPairs[$avId][$spId] = 'same_universe';
            }
        }

        $insertedRelated = 0;
        foreach ($relatedPairs as $movieId => $relatedMap) {
            foreach ($relatedMap as $relId => $type) {
                RelatedMovie::updateOrCreate(
                    [
                        'movie_id'         => $movieId,
                        'related_movie_id' => $relId,
                    ],
                    [
                        'relation_type'    => $type,
                    ]
                );
                $insertedRelated++;
            }
        }

        $this->command->info("Seeded {$insertedRelated} related movie records.");

        // ─────────────────────────────────────────────────────────────────
        // 2. SIMILAR FILMS (THEMATIC / GENRE / STORY SIMILARITY)
        // ─────────────────────────────────────────────────────────────────
        // ATURAN WAJIB:
        // - Bukan bagian dari franchise / related
        // - Bukan film itu sendiri
        // - Tanpa duplikat

        $similarityClusters = [
            // Dystopian / Survival / High Stakes Competition
            [
                'score'  => 0.95,
                'titles' => [
                    'the_hunger_games_2012', 'the_hunger_games_catching_fire_2013', 'the_hunger_games_mockingjay_part_1_2014',
                    '7', 'maze_runner_the_scorch_trials_2015', 'maze_runner_the_death_cure_2018',
                    '24', // Attack on Titan
                ],
            ],
            // Sci-Fi / Hard Space / Gravity / Nolan Epic
            [
                'score'  => 0.92,
                'titles' => [
                    '1', // Inception
                    '3', // Interstellar
                    '11', // Gravity
                    'dune_2021', '6', // Dune
                    'avatar_2009', '9', // Avatar
                ],
            ],
            // Dark Psychological Thriller / Anti-Hero / Downfall
            [
                'score'  => 0.90,
                'titles' => [
                    '2', // Parasite
                    '4', // Joker
                    '19', // Chernobyl
                    '13', // Breaking Bad
                    'better_call_saul',
                ],
            ],
            // Multiverse / Reality Distortion / Mind-bending
            [
                'score'  => 0.88,
                'titles' => [
                    '1', // Inception
                    '5', // Everything Everywhere All at Once
                    '34', // Spider-Man: Into the Spider-Verse
                    '42', // Spider-Man: Across the Spider-Verse
                    '28', // Steins;Gate
                ],
            ],
            // Pixar & High Emotional Animated Masterpieces
            [
                'score'  => 0.95,
                'titles' => [
                    '33', // Toy Story
                    'toy_story_2_1999', 'toy_story_3_2010', 'toy_story_4_2019',
                    '35', // WALL-E
                    '36', // The Lion King
                    '37', // Finding Nemo
                    'finding_dory_2016',
                    '38', // Inside Out
                    'inside_out_2_2024',
                    '39', // Coco
                    '40', // Zootopia
                    '41', // Ratatouille
                ],
            ],
            // Dark Fantasy / Battle Shonen Anime
            [
                'score'  => 0.94,
                'titles' => [
                    '23', // Fullmetal Alchemist: Brotherhood
                    '24', // Attack on Titan
                    '25', // Death Note
                    '27', // Demon Slayer
                    'demon_slayer_mugen_train_2020',
                    '29', // My Hero Academia
                    '31', // Hunter x Hunter (2011)
                    '32', // Jujutsu Kaisen
                ],
            ],
            // Classic Cult Anime & Space Western
            [
                'score'  => 0.89,
                'titles' => [
                    '30', // Cowboy Bebop
                    '26', // One Piece
                    '28', // Steins;Gate
                ],
            ],
            // Epic Political Fantasy & Dynastic Intrigue
            [
                'score'  => 0.93,
                'titles' => [
                    '14', // Game of Thrones
                    '22', // House of the Dragon
                    'dune_2021', '6', // Dune
                    '20', // Succession
                ],
            ],
            // Gritty Superhero Subversion
            [
                'score'  => 0.87,
                'titles' => [
                    '17', // The Boys
                    'gen_v',
                    '4', // Joker
                    'the_avengers_2012',
                ],
            ],
            // Post-Apocalyptic / Viral Pandemic / Survival Horror
            [
                'score'  => 0.91,
                'titles' => [
                    '16', // The Last of Us
                    'resident_evil_2026',
                    '7', // The Maze Runner
                    '19', // Chernobyl
                ],
            ],
            // Kaiju / Giant Monster & Cataclysm
            [
                'score'  => 0.90,
                'titles' => [
                    'godzilla_minus_one_2023',
                    'godzilla_minus_zero_2026',
                    '24', // Attack on Titan (Giant titans destroying civilization)
                    'avatar_2009',
                ],
            ],
        ];

        $insertedSimilar = 0;

        foreach ($similarityClusters as $cluster) {
            $score = $cluster['score'];
            $cTitles = array_values(array_filter($cluster['titles'], fn ($id) => isset($existingTitleIds[$id])));
            $count = count($cTitles);

            for ($i = 0; $i < $count; $i++) {
                $mId = $cTitles[$i];
                for ($j = 0; $j < $count; $j++) {
                    if ($i === $j) continue;
                    $sId = $cTitles[$j];

                    // VALIDASI 1: Tidak boleh ada di Related Films
                    if (isset($relatedPairs[$mId][$sId])) {
                        continue;
                    }

                    // VALIDASI 2: Tidak boleh diri sendiri
                    if ($mId === $sId) {
                        continue;
                    }

                    SimilarMovie::updateOrCreate(
                        [
                            'movie_id'         => $mId,
                            'similar_movie_id' => $sId,
                        ],
                        [
                            'score'            => $score,
                        ]
                    );
                    $insertedSimilar++;
                }
            }
        }

        $this->command->info("Seeded {$insertedSimilar} similar movie records.");
    }
}
