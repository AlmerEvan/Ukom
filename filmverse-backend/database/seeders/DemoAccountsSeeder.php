<?php

namespace Database\Seeders;

use App\Models\User;
use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\Hash;

/**
 * Akun demo yang dipakai untuk mencoba aplikasi.
 *
 * - admin@filmverse.com / admin123  → panel admin (website)
 * - user@filmverse.com  / user123   → pengguna aplikasi Android
 *
 * Akun pemilik bioskop dibuat oleh CinemaOwnerSeeder
 * (mis. owner.ciplaz@filmverse.com / owner123).
 */
class DemoAccountsSeeder extends Seeder
{
    public function run(): void
    {
        $accounts = [
            [
                'email'    => 'admin@filmverse.com',
                'name'     => 'Admin FilmVerse',
                'password' => 'admin123',
                'role'     => 'admin',
            ],
            [
                'email'    => 'user@filmverse.com',
                'name'     => 'Demo User',
                'password' => 'user123',
                'role'     => 'user',
            ],
        ];

        foreach ($accounts as $account) {
            $user = User::firstOrNew(['email' => $account['email']]);

            if (!$user->exists) {
                $user->id = 'user_' . substr(bin2hex(random_bytes(8)), 0, 16);
            }

            $user->name = $account['name'];
            $user->password = Hash::make($account['password']);
            $user->role = $account['role'];
            $user->status = 'active';
            $user->is_active = true;
            $user->is_verified = true;
            $user->email_verified_at = now();
            $user->registered_at = $user->registered_at ?? now();
            $user->bio = $user->bio ?: 'None';
            $user->provider = $user->provider ?: 'email';
            $user->save();

            $this->command?->info("Akun demo siap: {$account['email']} / {$account['password']}");
        }
    }
}
