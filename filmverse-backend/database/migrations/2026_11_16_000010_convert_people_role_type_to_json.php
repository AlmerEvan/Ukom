<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('people', function (Blueprint $table) {
            $table->string('role_type_backup')->nullable()->after('role_type');
            $table->json('roles')->nullable()->after('role_type_backup');
        });

        DB::table('people')->select(['id', 'role_type'])->orderBy('id')->each(function ($person): void {
            DB::table('people')
                ->where('id', $person->id)
                ->update([
                    'role_type_backup' => $person->role_type,
                    'roles' => json_encode([$person->role_type ?: 'actor']),
                ]);
        });

        Schema::table('people', function (Blueprint $table) {
            $table->dropColumn('role_type');
        });

        Schema::table('people', function (Blueprint $table) {
            $table->renameColumn('roles', 'role_type');
        });

        Schema::table('people', function (Blueprint $table) {
            $table->dropColumn('role_type_backup');
        });
    }

    public function down(): void
    {
        Schema::table('people', function (Blueprint $table) {
            $table->string('role_type_backup')->nullable()->after('role_type');
        });

        DB::table('people')->select(['id', 'role_type'])->orderBy('id')->each(function ($person): void {
            $roles = json_decode($person->role_type, true);
            $primaryRole = is_array($roles) && $roles !== [] ? $roles[0] : 'actor';

            DB::table('people')
                ->where('id', $person->id)
                ->update(['role_type_backup' => $primaryRole]);
        });

        Schema::table('people', function (Blueprint $table) {
            $table->dropColumn('role_type');
        });

        Schema::table('people', function (Blueprint $table) {
            $table->renameColumn('role_type_backup', 'role_type');
        });
    }
};
