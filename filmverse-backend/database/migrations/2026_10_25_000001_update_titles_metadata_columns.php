<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (Schema::hasColumn('titles', 'overview') && !Schema::hasColumn('titles', 'synopsis')) {
            Schema::table('titles', function (Blueprint $table): void {
                $table->renameColumn('overview', 'synopsis');
            });
        }

        Schema::table('titles', function (Blueprint $table): void {
            foreach (['vote_count', 'budget', 'revenue', 'tagline'] as $column) {
                if (Schema::hasColumn('titles', $column)) {
                    $table->dropColumn($column);
                }
            }
        });
    }

    public function down(): void
    {
        Schema::table('titles', function (Blueprint $table): void {
            if (Schema::hasColumn('titles', 'synopsis')) {
                $table->renameColumn('synopsis', 'overview');
            }

            $table->unsignedInteger('vote_count')->default(0);
            $table->unsignedBigInteger('budget')->nullable();
            $table->unsignedBigInteger('revenue')->nullable();
            $table->string('tagline')->nullable();
        });
    }
};
