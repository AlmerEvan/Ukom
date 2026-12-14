<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class TitleRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'title' => 'required|string|max:255',
            'category' => 'required|in:FILM,SERIES,ANIMATION',
            'type' => 'required|in:film,series,animation,anime',
            'rating' => 'required|numeric|min:0|max:10',
            'release_date' => 'required|date',
            'duration' => 'nullable|integer|min:0',
            'synopsis' => 'required|string|min:50',
            'genres' => 'required|array|min:1',
            'genres.*' => 'string',
            'poster_file' => 'nullable|image|max:4096',
            'backdrop_file' => 'nullable|image|max:6144',
            'trailer_url' => 'nullable|url',
            'status' => 'nullable|string|in:Ongoing,Finished',
            'total_seasons' => 'nullable|integer|min:1',
            'episode_count' => 'nullable|integer|min:1',
            'studio' => 'nullable|string|max:255',
            'director_name' => 'nullable|string|max:255',
            'director_id' => 'nullable|string|max:255',
            'providers' => 'nullable|array',
        ];
    }

    public function messages(): array
    {
        return [
            'title.required' => 'Title is required.',
            'category.required' => 'Please select a content category.',
            'category.in' => 'Category must be one of Movie (FILM), Series, or Animation.',
            'rating.required' => 'Rating score is required.',
            'rating.min' => 'Rating must be at least 0.0.',
            'rating.max' => 'Rating cannot exceed 10.0.',
            'release_date.required' => 'Release date is required.',
            'synopsis.required' => 'Synopsis is required.',
            'synopsis.min' => 'Synopsis must be at least 50 characters long.',
            'genres.required' => 'Please select at least one genre.',
            'genres.min' => 'Please select at least one genre.',
            'poster_file.image' => 'Poster must be a valid image file.',
            'backdrop_file.image' => 'Backdrop must be a valid image file.',
            'trailer_url.url' => 'Trailer must be a valid URL.',
        ];
    }
}
