@extends('layouts.admin', ['title' => 'New Announcement'])

@section('content')
<div class="mx-auto max-w-2xl space-y-6">

    <!-- Header -->
    <div class="flex items-center gap-3">
        <a href="{{ route('admin.announcements.index') }}"
           class="rounded-xl border border-slate-200 bg-white p-2 text-slate-500 hover:bg-slate-50 hover:text-slate-700 transition">
            <svg class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M10.5 19.5L3 12m0 0l7.5-7.5M3 12h18" />
            </svg>
        </a>
        <h1 class="text-xl font-bold tracking-tight text-slate-900">New announcement</h1>
    </div>

    <!-- Validation Summary -->
    @if($errors->any())
        <div class="rounded-xl border border-rose-200 bg-rose-50 px-4 py-3 text-xs font-medium text-rose-800">
            <ul class="list-inside list-disc space-y-1">
                @foreach($errors->all() as $error)
                    <li>{{ $error }}</li>
                @endforeach
            </ul>
        </div>
    @endif

    <!-- Form Card -->
    <div class="rounded-2xl border border-slate-200 bg-white p-6 shadow-2xs">
        <form action="{{ route('admin.announcements.store') }}" method="POST" class="space-y-4">
            @csrf

            <!-- Title -->
            <div>
                <label for="title" class="block text-xs font-semibold text-slate-700">Notification title *</label>
                <input type="text" id="title" name="title" value="{{ old('title') }}" required maxlength="120"
                       class="mt-1 w-full rounded-xl border border-slate-200 px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition"
                       placeholder="e.g. New feature: e-ticket wallet">
            </div>

            <!-- Message -->
            <div>
                <label for="message" class="block text-xs font-semibold text-slate-700">Message *</label>
                <textarea id="message" name="message" rows="4" required maxlength="500"
                          class="mt-1 w-full rounded-xl border border-slate-200 p-3 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15"
                          placeholder="Short message shown under the notification title in the app...">{{ old('message') }}</textarea>
                <p class="mt-1 text-[11px] text-slate-400">Maximum 500 characters. The app truncates longer messages to two lines.</p>
            </div>

            <!-- Audience -->
            <div>
                <label for="audience" class="block text-xs font-semibold text-slate-700">Audience *</label>
                <select id="audience" name="audience" required
                        class="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="all" {{ old('audience', 'all') === 'all' ? 'selected' : '' }}>
                        All users ({{ number_format($audienceCounts['all']) }} recipients)
                    </option>
                    <option value="regular" {{ old('audience') === 'regular' ? 'selected' : '' }}>
                        App users only ({{ number_format($audienceCounts['regular']) }} recipients)
                    </option>
                    <option value="cinema_owner" {{ old('audience') === 'cinema_owner' ? 'selected' : '' }}>
                        Cinema owners only ({{ number_format($audienceCounts['cinema_owner']) }} recipients)
                    </option>
                </select>
                <p class="mt-1 text-[11px] text-slate-400">Only active accounts that are not banned receive the notification.</p>
            </div>

            <!-- Linked film -->
            <div>
                <label for="film_id" class="block text-xs font-semibold text-slate-700">Linked film (optional)</label>
                <select id="film_id" name="film_id"
                        class="mt-1 w-full rounded-xl border border-slate-200 bg-white px-3.5 py-2.5 text-xs text-slate-900 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">No film — tapping the notification opens nothing</option>
                    @foreach($films as $film)
                        <option value="{{ $film->id }}" {{ old('film_id') === $film->id ? 'selected' : '' }}>
                            {{ $film->title }}
                        </option>
                    @endforeach
                </select>
                <p class="mt-1 text-[11px] text-slate-400">When set, tapping the notification in the app opens this film's detail page.</p>
            </div>

            <div class="flex items-center justify-end gap-3 border-t border-slate-100 pt-4">
                <a href="{{ route('admin.announcements.index') }}"
                   class="rounded-xl border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50 transition">
                    Cancel
                </a>
                <button type="submit"
                        class="rounded-xl bg-red-600 px-5 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                    Send to app
                </button>
            </div>
        </form>
    </div>

</div>
@endsection
