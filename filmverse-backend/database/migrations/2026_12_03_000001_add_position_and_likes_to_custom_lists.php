<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Fitur List (daftar film buatan user):
     * - urutan entri (position)
     * - like per user (custom_list_likes)
     */
    public function up(): void
    {
        if (Schema::hasTable('custom_list_items') && !Schema::hasColumn('custom_list_items', 'position')) {
            Schema::table('custom_list_items', function (Blueprint $table) {
                $table->unsignedInteger('position')->default(0)->after('title_id');
                $table->index(['list_id', 'position']);
            });

            // Isi posisi awal mengikuti urutan penambahan (id).
            $rows = DB::table('custom_list_items')->orderBy('id')->get(['id', 'list_id']);
            $counters = [];
            foreach ($rows as $row) {
                $counters[$row->list_id] = ($counters[$row->list_id] ?? 0) + 1;
                DB::table('custom_list_items')
                    ->where('id', $row->id)
                    ->update(['position' => $counters[$row->list_id]]);
            }
        }

        if (!Schema::hasTable('custom_list_likes')) {
            Schema::create('custom_list_likes', function (Blueprint $table) {
                $table->id();
                $table->unsignedBigInteger('list_id');
                $table->string('user_id');
                $table->timestamps();

                $table->unique(['list_id', 'user_id']);
                $table->foreign('list_id')->references('id')->on('custom_lists')->cascadeOnDelete();
                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('custom_list_likes');

        if (Schema::hasTable('custom_list_items') && Schema::hasColumn('custom_list_items', 'position')) {
            Schema::table('custom_list_items', function (Blueprint $table) {
                $table->dropIndex(['list_id', 'position']);
                $table->dropColumn('position');
            });
        }
    }
};
