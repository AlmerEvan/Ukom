<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Moderation state for reports sent from the mobile app (Report user).
     */
    public function up(): void
    {
        if (Schema::hasTable('user_reports') && !Schema::hasColumn('user_reports', 'status')) {
            Schema::table('user_reports', function (Blueprint $table) {
                $table->string('status', 16)->default('open')->after('details');
                $table->string('handled_by')->nullable()->after('status');
                $table->timestamp('handled_at')->nullable()->after('handled_by');

                $table->index('status');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('user_reports') && Schema::hasColumn('user_reports', 'status')) {
            Schema::table('user_reports', function (Blueprint $table) {
                $table->dropIndex(['status']);
                $table->dropColumn(['status', 'handled_by', 'handled_at']);
            });
        }
    }
};
