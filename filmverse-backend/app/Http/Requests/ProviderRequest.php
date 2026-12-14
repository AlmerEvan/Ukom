<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class ProviderRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'name' => 'required|string|max:100',
            'type' => 'required|in:stream,rent,buy,cinema',
            'is_cinema' => 'nullable|boolean',
            'region' => 'required|string|max:100',
            'tmdb_provider_id' => 'nullable|integer|min:0',
            'logo_url' => 'nullable|string',
            'logo_file' => 'nullable|image|max:2048',
            'search_url_template' => 'nullable|string|max:500',
            'display_priority' => 'nullable|integer|min:1',
        ];
    }

    public function messages(): array
    {
        return [
            'name.required' => 'Provider name is required.',
            'type.required' => 'Please select an availability type.',
            'region.required' => 'Region / Country coverage is required.',
            'logo_file.image' => 'Provider logo must be a valid image file.',
        ];
    }
}
