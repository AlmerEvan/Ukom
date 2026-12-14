<?php

namespace Database\Seeders;

use App\Models\ApiToken;
use App\Models\Cinema;
use App\Models\CinemaApplication;
use App\Models\FilmSubmission;
use App\Models\Title;
use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

class CinemaOwnerSeeder extends Seeder
{
    public function run(): void
    {
        // Ambil admin untuk reviewed_by
        $admin = User::where('role', 'admin')->first();
        if (!$admin) {
            $this->command->error('Admin belum ada. Jalankan DatabaseSeeder terlebih dahulu.');
            return;
        }

        // Ambil 6 cinemas berurutan berdasarkan id (konsisten tiap run)
        $cinemas = Cinema::orderBy('id')->get();
        if ($cinemas->count() < 6) {
            $this->command->error('Kurang dari 6 cinemas. Jalankan TicketingSeeder terlebih dahulu.');
            return;
        }
        $cinemas = $cinemas->take(6);

        // Ambil 6 film NOW_PLAYING berurutan
        $nowPlayingTitles = Title::where('cinema_status', 'NOW_PLAYING')
            ->orderBy('id')
            ->take(6)
            ->get();
        if ($nowPlayingTitles->count() < 6) {
            $this->command->error('Kurang dari 6 film NOW_PLAYING. Jalankan CinemaAndComingSoonSeeder terlebih dahulu.');
            return;
        }

        // Langkah 1: Hapus semua cinema_owner yang ada beserta cinema_applications mereka
        DB::transaction(function () {
            $ownerIds = User::where('role', 'cinema_owner')->pluck('id');
            if ($ownerIds->isNotEmpty()) {
                CinemaApplication::whereIn('user_id', $ownerIds)->delete();
                ApiToken::whereIn('user_id', $ownerIds)->delete();
                FilmSubmission::whereIn('cinema_id', function ($query) use ($ownerIds) {
                    $query->select('cinema_id')
                          ->from('users')
                          ->whereIn('id', $ownerIds)
                          ->whereNotNull('cinema_id');
                })->delete();
                User::whereIn('id', $ownerIds)->delete();
            }
        });

        // Data owner per cinema (index 0..5 → cinema id ascending)
        $ownerData = [
            [
                'name'     => 'Owner Ciplaz Sidoarjo XXI',
                'email'    => 'owner.ciplaz@filmverse.com',
                'password' => 'owner123',
            ],
            [
                'name'     => 'Owner Ciputra World XXI',
                'email'    => 'owner.ciputra@filmverse.com',
                'password' => 'owner123',
            ],
            [
                'name'     => 'Owner Cinépolis Lippo Sidoarjo',
                'email'    => 'owner.cinepolis.lippo@filmverse.com',
                'password' => 'owner123',
            ],
            [
                'name'     => 'Owner Cinépolis CITO',
                'email'    => 'owner.cinepolis.cito@filmverse.com',
                'password' => 'owner123',
            ],
            [
                'name'     => 'Owner CGV Marvell City',
                'email'    => 'owner.cgv.marvell@filmverse.com',
                'password' => 'owner123',
            ],
            [
                'name'     => 'Owner CGV BG Junction',
                'email'    => 'owner.cgv.bgjunction@filmverse.com',
                'password' => 'owner123',
            ],
        ];

        // Langkah 2: Buat 6 owner accounts + approved film submissions
        DB::transaction(function () use ($cinemas, $nowPlayingTitles, $ownerData, $admin) {
            foreach ($cinemas as $index => $cinema) {
                $data = $ownerData[$index];

                // Buat user cinema_owner
                $owner = User::create([
                    'id'                => (string) Str::uuid(),
                    'name'              => $data['name'],
                    'email'             => $data['email'],
                    'password'          => Hash::make($data['password']),
                    'role'              => 'cinema_owner',
                    'is_active'         => true,
                    'cinema_id'         => $cinema->id,
                    'status'            => 'active',
                    'email_verified_at' => now(),
                    'is_verified'       => true,
                ]);

                // Update cinema: set owner_id
                $cinema->update(['owner_id' => $owner->id]);

                // Buat API token untuk owner
                $rawToken = Str::random(40);
                ApiToken::create([
                    'user_id' => $owner->id,
                    'name'    => 'Default Token',
                    'token'   => hash('sha256', $rawToken),
                ]);

                // Buat FilmSubmission approved untuk seluruh film NOW_PLAYING ke bioskop ini
                foreach ($nowPlayingTitles as $title) {
                    FilmSubmission::firstOrCreate(
                        [
                            'cinema_id' => $cinema->id,
                            'title_id'  => $title->id,
                        ],
                        [
                            'status'         => 'approved',
                            'removal_status' => 'none',
                            'reviewed_by'    => $admin->id,
                            'reviewed_at'    => now(),
                        ]
                    );

                    $title->update(['is_now_playing' => true]);
                }

                $this->command->info("✓ Owner '{$data['email']}' → Cinema '{$cinema->name}' (all " . count($nowPlayingTitles) . " films approved)");
            }
        });

        $this->command->info('CinemaOwnerSeeder selesai: 6 owner, all submissions approved, all film is_now_playing=true.');
    }
}
