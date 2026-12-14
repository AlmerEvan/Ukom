<?php

namespace App\Http\Requests;

use Illuminate\Foundation\Http\FormRequest;

class CreateBookingRequest extends FormRequest
{
    public function authorize(): bool
    {
        return true;
    }

    public function rules(): array
    {
        return [
            'showtime_id' => 'required|integer|exists:showtimes,id',
            'seat_ids'    => 'required|array|min:1|max:6',
            'seat_ids.*'  => 'integer|exists:seats,id',
        ];
    }

    public function messages(): array
    {
        return [
            'showtime_id.required' => 'Showtime is required.',
            'showtime_id.exists'   => 'Showtime not found.',
            'seat_ids.required'    => 'Please select at least one seat.',
            'seat_ids.min'         => 'Please select at least one seat.',
            'seat_ids.max'         => 'Maximum 6 seats per booking.',
            'seat_ids.*.exists'    => 'One or more selected seats are invalid.',
        ];
    }
}
