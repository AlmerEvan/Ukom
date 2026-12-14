@extends('layouts.admin', ['title' => 'Edit ' . $person['name']])

@section('content')
<div class="mx-auto max-w-xl space-y-6">

    <!-- Header -->
    <div class="flex items-center gap-3">
        <a href="{{ route('admin.people.show', $person['id']) }}"
           class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
            <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
            </svg>
        </a>
        <div>
            <h1 class="text-xl font-bold tracking-tight text-slate-900">Edit Person</h1>
        </div>
    </div>

    <!-- Form Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <form action="{{ route('admin.people.update', $person['id']) }}" method="POST" class="space-y-4">
            @csrf
            @method('PUT')

            <!-- Name -->
            <div>
                <label for="name" class="block text-xs font-semibold text-slate-700">Full name *</label>
                <input type="text" id="name" name="name" value="{{ old('name', $person['name']) }}" required
                       class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <!-- Role -->
                <div>
                    <label for="role_type" class="block text-xs font-semibold text-slate-700">Roles *</label>
                    <select id="role_type" name="role_type[]" multiple required
                            class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        @php($currentRoles = (array) ($person['role_type'] ?? ['actor']))
                        @php($selectedRoles = old('role_type', $currentRoles))
                        @php($selectedRoles = is_array($selectedRoles) ? $selectedRoles : [$selectedRoles])
                        <option value="actor" {{ in_array('actor', $selectedRoles, true) ? 'selected' : '' }}>Actor / actress</option>
                        <option value="director" {{ in_array('director', $selectedRoles, true) ? 'selected' : '' }}>Director</option>
                        <option value="producer" {{ in_array('producer', $selectedRoles, true) ? 'selected' : '' }}>Producer</option>
                        <option value="writer" {{ in_array('writer', $selectedRoles, true) ? 'selected' : '' }}>Writer</option>
                        <option value="cinematographer" {{ in_array('cinematographer', $selectedRoles, true) ? 'selected' : '' }}>Cinematographer</option>
                        <option value="crew" {{ in_array('crew', $selectedRoles, true) ? 'selected' : '' }}>Crew</option>
                    </select>
                </div>

                <!-- Birth Date -->
                <div>
                    <label for="birth_date" class="block text-xs font-semibold text-slate-700">Birth date</label>
                    <input type="number" id="birth_year" name="birth_year" value="{{ old('birth_year', $person['birth_year'] ?? '') }}"
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>
            </div>

            <!-- Bio -->
            <div>
                <label for="short_bio" class="block text-xs font-semibold text-slate-700">Biography</label>
                <textarea id="short_bio" name="short_bio" rows="4"
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">{{ old('short_bio', $person['short_bio'] ?? '') }}</textarea>
            </div>

            <div class="flex items-center justify-end gap-3 pt-4 border-t border-slate-100">
                <a href="{{ route('admin.people.show', $person['id']) }}"
                   class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                    Cancel
                </a>
                <button type="submit"
                        class="rounded-xl bg-red-600 px-5 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                    Update person
                </button>
            </div>
        </form>
    </div>

</div>
@endsection
