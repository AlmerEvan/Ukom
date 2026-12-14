<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class PersonRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'name' => 'required|string|max:255',
            'role_type' => 'required|array|min:1',
            'role_type.*' => 'in:director,actor,producer,writer,cinematographer,crew',
            'job' => 'nullable|string|max:100',
            'department' => 'nullable|string|max:100',
            'character_name' => 'nullable|string|max:255',
            'short_bio' => 'nullable|string|max:1000',
            'birth_year' => 'nullable|integer|min:1900|max:' . (date('Y') + 1),
            'birth_place' => 'nullable|string|max:255',
        ];
    }

    public function messages(): array
    {
        return [
            'name.required' => 'Person name is required.',
            'role_type.required' => 'Please select a primary role.',
        ];
    }
}
