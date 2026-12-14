<?php

namespace App\Console\Commands;

use App\Models\Person;
use Illuminate\Console\Command;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Str;

class SplitCombinedPeople extends Command
{
    protected $signature = 'people:split';

    protected $description = 'Split people records containing multiple comma-separated names';

    public function handle(): int
    {
        $combinedPeople = Person::where('name', 'like', '%,%')->get();

        foreach ($combinedPeople as $person) {
            DB::transaction(function () use ($person): void {
                $names = preg_split('/\s*,\s*/', $person->name, -1, PREG_SPLIT_NO_EMPTY);

                if (count($names) < 2) {
                    return;
                }

                $originalName = $person->name;
                $person->name = trim($names[0]);
                $person->save();

                $relations = DB::table('cast_title')
                    ->where('person_id', $person->id)
                    ->get();

                foreach (array_slice($names, 1) as $index => $name) {
                    $newId = $this->uniqueId($name, $person->id, $index + 1);
                    $newPerson = Person::create([
                        'id' => $newId,
                        'name' => trim($name),
                        'role_type' => $person->role_type,
                        'job' => $person->job,
                        'department' => $person->department,
                        'character_name' => $person->character_name,
                        'short_bio' => $person->short_bio,
                        'birth_year' => $person->birth_year,
                        'birth_place' => $person->birth_place,
                    ]);

                    foreach ($relations as $relation) {
                        DB::table('cast_title')->insert([
                            'title_id' => $relation->title_id,
                            'person_id' => $newPerson->id,
                            'credit_type' => $relation->credit_type,
                            'character_name' => $relation->character_name,
                            'order' => $relation->order,
                        ]);
                    }

                    $message = sprintf(
                        'Split %s → %s (id %s) + %s (id %s)',
                        $originalName,
                        $person->name,
                        $person->id,
                        $newPerson->name,
                        $newPerson->id
                    );
                    $this->info($message);
                    Log::info($message);
                }
            });
        }

        $this->info("Split {$combinedPeople->count()} combined people records.");

        return self::SUCCESS;
    }

    private function uniqueId(string $name, string $sourceId, int $suffix): string
    {
        $base = Str::slug($name) ?: 'person';
        $candidate = $base;

        if (Person::whereKey($candidate)->exists()) {
            $candidate = "{$sourceId}_{$suffix}";
        }

        while (Person::whereKey($candidate)->exists()) {
            $candidate .= '_1';
        }

        return $candidate;
    }
}
