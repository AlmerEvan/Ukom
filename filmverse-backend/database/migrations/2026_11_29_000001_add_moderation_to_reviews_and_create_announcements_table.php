<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Review moderation: hidden reviews are removed from the mobile app.
        if (Schema::hasTable('reviews') && !Schema::hasColumn('reviews', 'is_hidden')) {
            Schema::table('reviews', function (Blueprint $table) {
                $table->boolean('is_hidden')->default(false)->after('review_text');
                $table->timestamp('hidden_at')->nullable()->after('is_hidden');
                $table->string('hidden_reason')->nullable()->after('hidden_at');

                $table->index('is_hidden');
            });
        }

        // Admin broadcast announcements, fanned out into the notifications table.
        if (!Schema::hasTable('announcements')) {
            Schema::create('announcements', function (Blueprint $table) {
                $table->id();
                $table->string('title');
                $table->text('message');
                $table->string('audience')->default('all'); // all | regular | cinema_owner
                $table->string('film_id')->nullable();
                $table->unsignedInteger('recipients_count')->default(0);
                $table->string('created_by')->nullable();
                $table->timestamp('sent_at')->nullable();
                $table->timestamps();

                $table->index('sent_at');
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('announcements');

        if (Schema::hasTable('reviews') && Schema::hasColumn('reviews', 'is_hidden')) {
            Schema::table('reviews', function (Blueprint $table) {
                $table->dropIndex(['is_hidden']);
                $table->dropColumn(['is_hidden', 'hidden_at', 'hidden_reason']);
            });
        }
    }
};
