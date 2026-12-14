@extends('layouts.admin', ['title' => 'Edit Genre: ' . $genre['name']])

@section('content')
<div class="mx-auto max-w-xl space-y-6">

    <!-- Header -->
    <div class="flex items-center gap-3">
        <a href="{{ route('admin.genres.index') }}"
           class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
            <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
            </svg>
        </a>
        <div>
            <h1 class="text-xl font-bold tracking-tight text-slate-900">Edit genre</h1>
            <p class="text-xs text-slate-500">Updating taxonomy details for <span class="font-semibold text-slate-800">{{ $genre['name'] }}</span></p>
        </div>
    </div>

    <!-- Form Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <form action="{{ route('admin.genres.update', $genre['id']) }}" method="POST" class="space-y-4">
            @csrf
            @method('PUT')

            <!-- Genre Name -->
            <div>
                <label for="name" class="block text-xs font-semibold text-slate-700">Genre name *</label>
                <input type="text" id="name" name="name" value="{{ old('name', $genre['name']) }}" required
                       class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <!-- Slug -->
            <div>
                <label for="slug" class="block text-xs font-semibold text-slate-700">URL slug</label>
                <input type="text" id="slug" name="slug" value="{{ old('slug', $genre['slug'] ?? '') }}"
                       class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
            </div>

            <!-- Description -->
            <div>
                <label for="description" class="block text-xs font-semibold text-slate-700">Description</label>
                <textarea id="description" name="description" rows="3"
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">{{ old('description', $genre['description'] ?? '') }}</textarea>
            </div>

            <div class="flex items-center justify-end gap-3 pt-4 border-t border-slate-100">
                <a href="{{ route('admin.genres.index') }}"
                   class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                    Cancel
                </a>
                <button type="submit"
                        class="rounded-xl bg-red-600 px-5 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                    Update genre
                </button>
            </div>
        </form>
    </div>

</div>
@endsection
