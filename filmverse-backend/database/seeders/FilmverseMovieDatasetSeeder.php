<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Str;
use App\Models\Title;
use App\Models\Genre;
use App\Models\Person;
use App\Models\Provider;

class FilmverseMovieDatasetSeeder extends Seeder
{
    public function run(): void
    {
        $filePath = database_path('data/filmverse_movie_dataset.txt');
        if (!file_exists($filePath)) {
            $filePath = base_path('../filmverse_movie_dataset.txt');
        }
        if (!file_exists($filePath)) {
            $filePath = 'C:/Users/User/Downloads/filmverse_movie_dataset.txt';
        }

        if (!file_exists($filePath)) {
            $this->command->error("File dataset tidak ditemukan di: {$filePath}");
            return;
        }

        $this->command->info("Membaca dataset dari: {$filePath}");
        $content = file_get_contents($filePath);

        $blocks = $this->parseDataset($content);
        $this->command->info("Ditemukan " . count($blocks) . " film untuk diproses.");

        $allGenres = Genre::all()->keyBy(function ($g) {
            return strtolower(trim($g->name));
        });

        $allProviders = Provider::all()->keyBy(function ($p) {
            return strtolower(trim($p->name));
        });

        $createdCount = 0;
        $skippedCount = 0;

        foreach ($blocks as $data) {
            $titleId = $data['id'];

            // 1. Simpan / Ambil Sutradara
            $directorIds = [];
            foreach ($data['directors'] as $dirName) {
                $dirId = $this->getOrCreatePerson($dirName, 'director', 'Director', 'Directing');
                if ($dirId) {
                    $directorIds[] = $dirId;
                }
            }
            $primaryDirectorId = !empty($directorIds) ? $directorIds[0] : null;

            // 2. Simpan / Ambil Produser
            $producerIds = [];
            foreach ($data['producers'] as $prodName) {
                $prodId = $this->getOrCreatePerson($prodName, 'producer', 'Producer', 'Production');
                if ($prodId) {
                    $producerIds[] = $prodId;
                }
            }

            // 3. Simpan / Ambil Aktor (Maks 5)
            $actors = [];
            foreach ($data['actors'] as $actor) {
                $actId = $this->getOrCreatePerson($actor['name'], 'actor', 'Actor', 'Acting');
                if ($actId) {
                    $actors[] = [
                        'person_id'      => $actId,
                        'character_name' => $actor['character'],
                    ];
                }
            }

            // 4. Periksa apakah data judul sudah ada di database (cegah duplikasi)
            $existingTitle = Title::find($titleId);
            if ($existingTitle) {
                // Bersihkan poster/backdrop jika sebelumnya tersimpan '3): null' atau '9): null'
                if ($existingTitle->poster_url === '3): null' || $existingTitle->backdrop_url === '9): null') {
                    $existingTitle->update([
                        'poster_url'   => $data['poster_url'],
                        'backdrop_url' => $data['backdrop_url'],
                    ]);
                }
                $this->command->line("Skipped (sudah ada): {$data['title']} [{$titleId}]");
                $skippedCount++;
                $title = $existingTitle;
            } else {
                $title = Title::create([
                    'id'             => $titleId,
                    'title'          => $data['title'],
                    'category'       => $data['category'],
                    'type'           => $data['type'],
                    'release_date'   => $data['release_date'],
                    'duration'       => $data['duration'],
                    'rating'         => $data['rating'],
                    'synopsis'       => $data['synopsis'],
                    'studio'         => $data['studio'],
                    'country'        => $data['country'],
                    'status'         => $data['status'],
                    'cinema_status'  => $data['cinema_status'],
                    'is_now_playing' => $data['cinema_status'] === 'NOW_PLAYING',
                    'poster_url'     => $data['poster_url'],
                    'backdrop_url'   => $data['backdrop_url'],
                    'trailer_url'    => $data['trailer_url'],
                    'director_id'    => $primaryDirectorId,
                    'is_favorite'    => false,
                    'is_watchlist'   => false,
                    'is_trending'    => false,
                ]);

                $this->command->info("Created: {$data['title']} [{$titleId}]");
                $createdCount++;
            }

            // 5. Relasi Genre (syncWithoutDetaching agar aman jika sudah ada)
            $genreIdsToSync = [];
            foreach ($data['genres'] as $genreName) {
                $key = strtolower(trim($genreName));
                if (isset($allGenres[$key])) {
                    $genreIdsToSync[] = $allGenres[$key]->id;
                }
            }
            if (!empty($genreIdsToSync)) {
                $title->genres()->syncWithoutDetaching($genreIdsToSync);
            }

            // 6. Relasi Cast (Aktor)
            foreach ($actors as $idx => $actInfo) {
                DB::table('cast_title')->updateOrInsert(
                    [
                        'title_id'    => $title->id,
                        'person_id'   => $actInfo['person_id'],
                        'credit_type' => 'cast',
                    ],
                    [
                        'character_name' => $actInfo['character_name'],
                        'order'          => $idx + 1,
                    ]
                );
            }

            // 7. Relasi Crew (Sutradara & Produser)
            foreach ($directorIds as $dId) {
                DB::table('cast_title')->updateOrInsert(
                    [
                        'title_id'    => $title->id,
                        'person_id'   => $dId,
                        'credit_type' => 'crew',
                    ],
                    [
                        'character_name' => 'Director',
                        'order'          => 1,
                    ]
                );
            }

            foreach ($producerIds as $pId) {
                DB::table('cast_title')->updateOrInsert(
                    [
                        'title_id'    => $title->id,
                        'person_id'   => $pId,
                        'credit_type' => 'crew',
                    ],
                    [
                        'character_name' => 'Producer',
                        'order'          => 2,
                    ]
                );
            }

            // 8. Relasi Provider (jika ada provider valid yang terdeteksi)
            if (!empty($data['providers'])) {
                $providerIdsToSync = [];
                foreach ($data['providers'] as $provName) {
                    $key = strtolower(trim($provName));
                    if (isset($allProviders[$key])) {
                        $providerIdsToSync[] = $allProviders[$key]->id;
                    }
                }
                if (!empty($providerIdsToSync)) {
                    $title->providers()->syncWithoutDetaching($providerIdsToSync);
                }
            }
        }

        $this->command->info("Selesai! Berhasil ditambah: {$createdCount}, Dilewati (karena sudah ada): {$skippedCount}");
    }

    /**
     * Cari person yang sudah ada berdasarkan nama (case-insensitive) untuk menghindari duplikasi.
     * Jika belum ada, buat record baru.
     */
    private function getOrCreatePerson(string $name, string $roleType, string $job, string $department): ?string
    {
        $name = trim($name);
        if ($name === '' || strtolower($name) === 'null') {
            return null;
        }

        $person = Person::whereRaw('LOWER(TRIM(name)) = ?', [strtolower($name)])->first();

        if ($person) {
            $roles = is_array($person->role_type) ? $person->role_type : [];
            if (!in_array($roleType, $roles)) {
                $roles[] = $roleType;
                $person->role_type = array_values(array_unique($roles));
                $person->save();
            }
            return $person->id;
        }

        // Buat slug ID unik
        $baseSlug = Str::slug($name, '_');
        if (empty($baseSlug)) {
            $baseSlug = 'person_' . strtolower(Str::random(6));
        }

        $slug = $baseSlug;
        $counter = 1;
        while (Person::where('id', $slug)->exists()) {
            $slug = "{$baseSlug}_{$counter}";
            $counter++;
        }

        $newPerson = Person::create([
            'id'         => $slug,
            'name'       => $name,
            'role_type'  => [$roleType],
            'job'        => $job,
            'department' => $department,
        ]);

        return $newPerson->id;
    }

    /**
     * Parse isi file teks dataset ke dalam array struktur data
     */
    private function parseDataset(string $content): array
    {
        $lines = preg_split("/\r\n|\n|\r/", $content);
        $blocks = [];
        $current = null;
        $section = null;

        foreach ($lines as $rawLine) {
            $line = trim($rawLine);

            if (str_starts_with($line, '=== 1. DATA FILM')) {
                if ($current && !empty($current['title']) && !empty($current['id'])) {
                    $blocks[] = $current;
                }
                $current = [
                    'title'         => '',
                    'id'            => '',
                    'category'      => 'FILM',
                    'type'          => 'film',
                    'release_date'  => null,
                    'duration'      => 0,
                    'rating'        => 0.0,
                    'synopsis'      => '',
                    'studio'        => '',
                    'country'       => 'United States',
                    'status'        => 'Finished',
                    'cinema_status' => null,
                    'poster_url'    => null,
                    'backdrop_url'  => null,
                    'trailer_url'   => null,
                    'genres'        => [],
                    'directors'     => [],
                    'producers'     => [],
                    'actors'        => [],
                    'providers'     => [],
                ];
                $section = '1';
                continue;
            } elseif (str_starts_with($line, '=== 2. GENRE')) {
                $section = '2';
                continue;
            } elseif (str_starts_with($line, '=== 3. SUTRADARA & PRODUSER')) {
                $section = '3';
                continue;
            } elseif (str_starts_with($line, '=== 4. AKTOR / PEMAIN')) {
                $section = '4';
                continue;
            } elseif (str_starts_with($line, '=== 5. PROVIDER')) {
                $section = '5';
                continue;
            }

            if (!$current) {
                continue;
            }

            // Parsing section 1
            if ($section === '1') {
                if (str_starts_with($line, 'Judul:')) {
                    $current['title'] = trim(substr($line, 6));
                } elseif (str_starts_with($line, 'ID / Slug:')) {
                    $current['id'] = trim(substr($line, 10));
                } elseif (str_starts_with($line, 'Kategori:')) {
                    $current['category'] = strtoupper(trim(substr($line, 9)));
                } elseif (str_starts_with($line, 'Tipe:')) {
                    $current['type'] = strtolower(trim(substr($line, 5)));
                } elseif (str_starts_with($line, 'Tahun & Tanggal Rilis:')) {
                    $dateStr = trim(substr($line, 22));
                    $current['release_date'] = ($dateStr !== 'null' && !empty($dateStr)) ? $dateStr : null;
                } elseif (str_starts_with($line, 'Durasi:')) {
                    preg_match('/(\d+)/', $line, $m);
                    $current['duration'] = isset($m[1]) ? (int)$m[1] : 0;
                } elseif (str_starts_with($line, 'Rating:')) {
                    $rateStr = trim(substr($line, 7));
                    $current['rating'] = is_numeric($rateStr) ? (float)$rateStr : 0.0;
                } elseif (str_starts_with($line, 'Sinopsis:')) {
                    $current['synopsis'] = trim(substr($line, 9));
                } elseif (str_starts_with($line, 'Studio:')) {
                    $current['studio'] = trim(substr($line, 7));
                } elseif (str_starts_with($line, 'Negara:')) {
                    $current['country'] = trim(substr($line, 7));
                } elseif (str_starts_with($line, 'Status Film:')) {
                    $current['status'] = trim(substr($line, 12));
                } elseif (str_starts_with($line, 'Status Bioskop:')) {
                    $cStatus = trim(substr($line, 15));
                    $current['cinema_status'] = ($cStatus === 'null' || empty($cStatus)) ? null : $cStatus;
                } elseif (str_starts_with($line, 'Link Poster')) {
                    $pUrl = trim(substr($line, strrpos($line, ':') + 1));
                    $current['poster_url'] = ($pUrl === 'null' || empty($pUrl)) ? null : $pUrl;
                } elseif (str_starts_with($line, 'Link Backdrop')) {
                    $bUrl = trim(substr($line, strrpos($line, ':') + 1));
                    $current['backdrop_url'] = ($bUrl === 'null' || empty($bUrl)) ? null : $bUrl;
                } elseif (str_starts_with($line, 'Link Trailer')) {
                    // Ambil setelah ')': Link Trailer (YouTube): URL
                    $colonPos = strpos($line, '):');
                    $tUrl = $colonPos !== false ? trim(substr($line, $colonPos + 2)) : trim(substr($line, strpos($line, ':') + 1));
                    $current['trailer_url'] = ($tUrl === 'null' || empty($tUrl)) ? null : $tUrl;
                }
            }

            // Parsing section 2: Genre
            if ($section === '2') {
                if (str_starts_with($line, 'Genre:')) {
                    $genreStr = trim(substr($line, 6));
                    $parts = explode(',', $genreStr);
                    foreach ($parts as $p) {
                        $p = trim($p);
                        if (!empty($p) && strtolower($p) !== 'null') {
                            $current['genres'][] = $p;
                        }
                    }
                }
            }

            // Parsing section 3: Sutradara & Produser
            if ($section === '3') {
                if (str_starts_with($line, 'Sutradara:')) {
                    $dirStr = trim(substr($line, 10));
                    $parts = explode(';', $dirStr);
                    foreach ($parts as $p) {
                        $p = trim($p);
                        if (!empty($p) && strtolower($p) !== 'null') {
                            $current['directors'][] = $p;
                        }
                    }
                } elseif (str_starts_with($line, 'Produser:')) {
                    $prodStr = trim(substr($line, 9));
                    $parts = explode(';', $prodStr);
                    foreach ($parts as $p) {
                        $p = trim($p);
                        if (!empty($p) && strtolower($p) !== 'null') {
                            $current['producers'][] = $p;
                        }
                    }
                }
            }

            // Parsing section 4: Aktor
            if ($section === '4') {
                if (preg_match('/^\d+\.\s*Nama:\s*(.+)$/i', $line, $m)) {
                    $current['actors'][] = [
                        'name'      => trim($m[1]),
                        'character' => '',
                    ];
                } elseif (str_starts_with($line, 'Karakter:')) {
                    $charName = trim(substr($line, 9));
                    $lastIdx = count($current['actors']) - 1;
                    if ($lastIdx >= 0) {
                        $current['actors'][$lastIdx]['character'] = $charName;
                    }
                }
            }

            // Parsing section 5: Provider
            if ($section === '5') {
                if (str_starts_with($line, 'Provider Tayang:')) {
                    $pStr = trim(substr($line, 16));
                    if (!empty($pStr) && !str_starts_with(strtolower($pStr), 'null')) {
                        $parts = explode(',', $pStr);
                        foreach ($parts as $p) {
                            $p = trim($p);
                            if (!empty($p)) {
                                $current['providers'][] = $p;
                            }
                        }
                    }
                }
            }
        }

        if ($current && !empty($current['title']) && !empty($current['id'])) {
            $blocks[] = $current;
        }

        return $blocks;
    }
}
