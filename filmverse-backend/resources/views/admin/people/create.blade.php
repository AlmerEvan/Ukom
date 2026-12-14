@extends('layouts.admin', ['title' => 'Add Cast or Director'])

@section('content')
<div class="mx-auto max-w-xl space-y-6">

    <!-- Header -->
    <div class="flex items-center gap-3">
        <a href="{{ route('admin.people.index') }}"
           class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
            <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
            </svg>
        </a>
        <div>
            <h1 class="text-xl font-bold tracking-tight text-slate-900">Add Person</h1>
        </div>
    </div>

    <!-- Form Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <form action="{{ route('admin.people.store') }}" method="POST" enctype="multipart/form-data" class="space-y-4">
            @csrf

            <!-- Name -->
            <div>
                <label for="name" class="block text-xs font-semibold text-slate-700">Full name *</label>
                <input type="text" id="name" name="name" value="{{ old('name') }}" required
                       class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition"
                       placeholder="e.g. Christopher Nolan, Leonardo DiCaprio">
            </div>

            <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
                <!-- Role -->
                <div>
                    <label for="role" class="block text-xs font-semibold text-slate-700">Primary role *</label>
                    <select id="role" name="role" required
                            class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                        <option value="actor" {{ old('role') === 'actor' ? 'selected' : '' }}>Actor / actress</option>
                        <option value="director" {{ old('role') === 'director' ? 'selected' : '' }}>Director</option>
                        <option value="both" {{ old('role') === 'both' ? 'selected' : '' }}>Both (director & actor)</option>
                    </select>
                </div>

                <!-- Birth Date -->
                <div>
                    <label for="birth_date" class="block text-xs font-semibold text-slate-700">Birth date</label>
                    <input type="date" id="birth_date" name="birth_date" value="{{ old('birth_date') }}"
                           class="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                </div>
            </div>

            <!-- Bio -->
            <div>
                <label for="bio" class="block text-xs font-semibold text-slate-700">Biography</label>
                <textarea id="bio" name="bio" rows="4"
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15"
                          placeholder="Career highlights, film honors, and background...">{{ old('bio') }}</textarea>
            </div>

            <div class="flex items-center justify-end gap-3 pt-4 border-t border-slate-100">
                <a href="{{ route('admin.people.index') }}"
                   class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                    Cancel
                </a>
                <button type="submit"
                        class="rounded-xl bg-red-600 px-5 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                    Save person
                </button>
            </div>
        </form>
    </div>

</div>
@endsection
