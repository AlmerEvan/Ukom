<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasColumn('cast_title', 'credit_type')) {
            Schema::table('cast_title', function (Blueprint $table): void {
                $table->string('credit_type')->default('cast')->after('person_id');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasColumn('cast_title', 'credit_type')) {
            Schema::table('cast_title', function (Blueprint $table): void {
                $table->dropColumn('credit_type');
            });
        }
    }
};
