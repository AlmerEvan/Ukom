<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Support\Facades\DB;

return new class extends Migration
{
    public function up(): void
    {
        // Series 13-22: add episode_count + fix studio/seasons/status
        $updates = [
            // id => [total_seasons, episode_count, status, studio]
            13 => [5,  62,   'Finished', 'Sony Pictures Television'],
            14 => [8,  73,   'Finished', 'HBO'],
            15 => [5,  42,   'Finished', 'Upside Down Pictures, 21 Laps Entertainment'],
            16 => [2,  16,   'Ongoing',  'HBO'],
            17 => [5,  40,   'Finished', 'Amazon MGM Studios, Sony Pictures Television'],
            18 => [6,  60,   'Finished', 'Left Bank Pictures, Sony Pictures Television'],
            19 => [1,  5,    'Finished', 'Sister Pictures, The Mighty Mint, Word Games'],
            20 => [4,  39,   'Finished', 'HBO'],
            21 => [3,  24,   'Finished', 'Lucasfilm, Golem Creations'],
            22 => [3,  26,   'Ongoing',  'HBO'],

            // Anime 23-32: fix episode_count + studio/seasons/status
            23 => [1,  64,   'Finished', 'Bones'],
            24 => [4,  89,   'Finished', 'Wit Studio, MAPPA'],
            25 => [1,  37,   'Finished', 'Madhouse'],
            26 => [23, 1180, 'Ongoing',  'Toei Animation'],
            27 => [4,  63,   'Ongoing',  'ufotable'],
            28 => [1,  24,   'Finished', 'White Fox'],
            29 => [8,  170,  'Finished', 'Bones, Bones Film'],
            30 => [1,  26,   'Finished', 'Sunrise'],
            31 => [1,  148,  'Finished', 'Madhouse'],
            32 => [3,  59,   'Ongoing',  'MAPPA'],
        ];

        foreach ($updates as $id => [$seasons, $episodes, $status, $studio]) {
            DB::table('titles')->where('id', (string) $id)->update([
                'total_seasons' => $seasons,
                'episode_count' => $episodes,
                'status'        => $status,
                'studio'        => $studio,
            ]);
        }
    }

    public function down(): void
    {
        // ponytail: no rollback needed — data correction only
    }
};
