<?php

namespace App\Console\Commands;

use App\Models\Person;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;

class MergeDuplicatePeople extends Command
{
    protected $signature = 'people:merge';

    protected $description = 'Merge duplicate people records by name';

    public function handle(): int
    {
        $duplicateNames = Person::query()
            ->select('name')
            ->groupBy('name')
            ->havingRaw('COUNT(*) > 1')
            ->pluck('name');

        foreach ($duplicateNames as $name) {
            DB::transaction(function () use ($name): void {
                $people = Person::where('name', $name)->get();
                $master = $people
                    ->sortByDesc(fn (Person $person): int => $this->completeness($person))
                    ->first();

                if (!$master) {
                    return;
                }

                $roles = $people
                    ->flatMap(fn (Person $person): array => $this->roles($person->role_type))
                    ->filter()
                    ->map(fn (string $role): string => strtolower($role))
                    ->unique()
                    ->values()
                    ->all();

                $master->role_type = $roles ?: ['actor'];
                $master->save();

                foreach ($people->where('id', '!=', $master->id) as $duplicate) {
                    $this->moveCastRelations($duplicate->id, $master->id);
                    DB::table('titles')
                        ->where('director_id', $duplicate->id)
                        ->update(['director_id' => $master->id]);
                    $duplicate->delete();

                    $message = sprintf(
                        'Merged %s: id %s → id %s, roles: %s',
                        $name,
                        $duplicate->id,
                        $master->id,
                        implode(', ', $roles)
                    );
                    $this->info($message);
                    Log::info($message);
                }
            });
        }

        $this->info("Merged {$duplicateNames->count()} duplicate name groups.");

        return self::SUCCESS;
    }

    private function moveCastRelations(string $duplicateId, string $masterId): void
    {
        $relations = DB::table('cast_title')->where('person_id', $duplicateId)->get();

        foreach ($relations as $relation) {
            $alreadyExists = DB::table('cast_title')
                ->where('person_id', $masterId)
                ->where('title_id', $relation->title_id)
                ->where('credit_type', $relation->credit_type)
                ->where('character_name', $relation->character_name)
                ->where('order', $relation->order)
                ->exists();

            if ($alreadyExists) {
                DB::table('cast_title')->where('id', $relation->id)->delete();
            } else {
                DB::table('cast_title')
                    ->where('id', $relation->id)
                    ->update(['person_id' => $masterId]);
            }
        }
    }

    private function completeness(Person $person): int
    {
        return collect([
            $person->job,
            $person->department,
            $person->character_name,
            $person->short_bio,
            $person->birth_year,
            $person->birth_place,
        ])->filter(fn ($value): bool => $value !== null && $value !== '')->count();
    }

    private function roles($value): array
    {
        if (is_array($value)) {
            return $value;
        }

        $decoded = json_decode((string) $value, true);

        return is_array($decoded) ? $decoded : [(string) $value];
    }
}
