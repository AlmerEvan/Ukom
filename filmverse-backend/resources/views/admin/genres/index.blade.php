@extends('layouts.admin', ['title' => 'All Genres'])

@section('content')
<div class="space-y-6">

    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">All Genres</h1>
        </div>
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.genres.create') }}"
               class="inline-flex items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                </svg>
                <span>Add Genre</span>
            </a>
        </div>
    </div>

    <!-- Search Bar -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.genres.index') }}" method="GET" class="flex items-center gap-3">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search genres by name or description..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>
            <button type="submit"
                    class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                Search
            </button>
            @if (request('search'))
                <a href="{{ route('admin.genres.index') }}"
                   class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                    Reset
                </a>
            @endif
        </form>
    </div>

    <!-- Genres Cards Grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        @forelse ($genres as $genre)
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs hover:shadow-md transition flex flex-col justify-between group">
                <div>
                    <div class="flex items-start justify-between">
                        <div>
                            <h3 class="text-sm font-bold text-slate-900">{{ $genre['name'] }}</h3>
                            <p class="text-[11px] text-slate-400 font-mono">{{ $genre['slug'] ?? \Illuminate\Support\Str::slug($genre['name']) }}</p>
                        </div>

                        <span class="rounded-full bg-slate-100 px-2.5 py-0.5 text-[11px] font-bold text-slate-700">
                            {{ $genreCounts[$genre['name']] ?? 0 }} titles
                        </span>
                    </div>

                    <p class="mt-3 text-xs text-slate-500 line-clamp-2 leading-relaxed">
                        {{ $genre['description'] ?? 'No genre description provided.' }}
                    </p>
                </div>

                <div class="mt-5 flex items-center justify-between border-t border-slate-100 pt-3">
                    <a href="{{ route('admin.genres.show', $genre['id']) }}"
                       class="text-xs font-semibold text-slate-600 hover:text-red-600 transition">
                        View Titles &rarr;
                    </a>

                    <div class="flex items-center gap-1">
                        <a href="{{ route('admin.genres.edit', $genre['id']) }}"
                           class="rounded-lg p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 transition">
                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125M18 14v4.75A2.25 2.25 0 0115.75 21H5.25A2.25 2.25 0 013 18.75V8.25A2.25 2.25 0 015.25 6H10" />
                            </svg>
                        </a>
                        <button type="button"
                                onclick="openConfirmModal('{{ route('admin.genres.destroy', $genre['id']) }}', 'Delete Genre', 'Are you sure you want to delete the \'{{ addslashes($genre['name']) }}\' genre?')"
                                class="rounded-lg p-1.5 text-slate-400 hover:text-rose-600 hover:bg-slate-100 transition">
                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.164-2.09-2.201a51.964 51.964 0 00-3.32 0c-1.18.037-2.09 1.022-2.09 2.201v.916m7.5 0a48.667 48.667 0 00-7.5 0" />
                            </svg>
                        </button>
                    </div>
                </div>
            </div>
        @empty
            <div class="col-span-full py-12 text-center text-slate-400">
                No genres found.
            </div>
        @endforelse
    </div>

    <!-- Pagination -->
    @if ($genres->hasPages())
        <div class="border-t border-slate-100 pt-4">
            {{ $genres->withQueryString()->links() }}
        </div>
    @endif

</div>
@endsection
