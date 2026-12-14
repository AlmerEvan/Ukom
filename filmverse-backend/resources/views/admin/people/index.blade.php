@extends('layouts.admin', ['title' => 'Cast & Directors Directory'])

@section('content')
<div class="space-y-6">

    <!-- Header -->
    <div class="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
            <h1 class="text-2xl font-black tracking-tight text-slate-900">Cast & Crew Directory</h1>
        </div>
        <div class="flex items-center gap-3">
            <a href="{{ route('admin.people.create') }}"
               class="inline-flex items-center gap-2 rounded-xl bg-red-600 px-4 py-2 text-xs font-semibold text-white shadow-xs hover:bg-red-700 transition">
                <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2.5" stroke="currentColor">
                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 4.5v15m7.5-7.5h-15" />
                </svg>
                <span>Add Person</span>
            </a>
        </div>
    </div>

    <!-- Filter & Search Bar -->
    <div class="rounded-2xl border border-slate-200 bg-white p-4 shadow-2xs">
        <form action="{{ route('admin.people.index') }}" method="GET" class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
            <div class="relative flex-1">
                <div class="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3">
                    <svg class="h-4 w-4 text-slate-400" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                        <path stroke-linecap="round" stroke-linejoin="round" d="M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z" />
                    </svg>
                </div>
                <input type="text" name="search" value="{{ request('search') }}"
                       placeholder="Search by person name or biography..."
                       class="w-full rounded-xl border border-slate-200 bg-slate-50/50 py-2 pl-9 pr-3 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:bg-white focus:outline-hidden focus:ring-1 focus:ring-slate-900/15 transition">
            </div>

            <div class="flex items-center gap-2">
                <select name="role" onchange="this.form.submit()"
                        class="rounded-xl border border-slate-200 bg-white py-2 px-3 text-xs font-medium text-slate-700 focus:border-slate-900 focus:outline-hidden focus:ring-1 focus:ring-slate-900/15">
                    <option value="">All roles</option>
                    <option value="director" {{ request('role') === 'director' ? 'selected' : '' }}>Directors</option>
                    <option value="actor" {{ request('role') === 'actor' ? 'selected' : '' }}>Actors</option>
                    <option value="both" {{ request('role') === 'both' ? 'selected' : '' }}>Both</option>
                </select>

                <button type="submit"
                        class="rounded-xl bg-slate-900 px-4 py-2 text-xs font-semibold text-white hover:bg-slate-800 transition">
                    Filter
                </button>

                @if(request()->hasAny(['search', 'role']))
                    <a href="{{ route('admin.people.index') }}"
                       class="rounded-xl border border-slate-200 px-3 py-2 text-xs font-medium text-slate-500 hover:bg-slate-50">
                        Reset
                    </a>
                @endif
            </div>
        </form>
    </div>

    <!-- People Cards Grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
        @forelse ($people as $person)
            <div class="rounded-2xl border border-slate-200 bg-white p-5 shadow-2xs hover:shadow-md transition flex flex-col justify-between group">
                <div>
                    <div>
                        <h3 class="text-sm font-bold text-slate-900 group-hover:text-red-600 transition">{{ $person['name'] }}</h3>
                        <span class="mt-1 inline-flex rounded-full bg-slate-100 px-2 py-0.5 text-[10px] font-medium text-slate-700 capitalize">
                            {{ ucfirst(implode(', ', (array) ($person['role_type'] ?? ['actor']))) }}
                        </span>
                    </div>

                    <p class="mt-3.5 text-xs text-slate-500 line-clamp-3 leading-relaxed">
                        {{ $person['short_bio'] ?? 'No biography available.' }}
                    </p>
                </div>

                <div class="mt-4 flex items-center justify-between border-t border-slate-100 pt-3">
                    <a href="{{ route('admin.people.show', $person['id']) }}"
                       class="text-xs font-semibold text-slate-600 hover:text-red-600 transition">
                        View Profile &rarr;
                    </a>

                    <div class="flex items-center gap-1">
                        <a href="{{ route('admin.people.edit', $person['id']) }}"
                           class="rounded-lg p-1.5 text-slate-400 hover:text-blue-600 hover:bg-slate-100 transition">
                            <svg class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke-width="2" stroke="currentColor">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L10.582 16.07a4.5 4.5 0 01-1.897 1.13L6 18l.8-2.685a4.5 4.5 0 011.13-1.897l8.932-8.931zm0 0L19.5 7.125M18 14v4.75A2.25 2.25 0 0115.75 21H5.25A2.25 2.25 0 013 18.75V8.25A2.25 2.25 0 015.25 6H10" />
                            </svg>
                        </a>
                        <button type="button"
                                onclick="openConfirmModal('{{ route('admin.people.destroy', $person['id']) }}', 'Delete Person', 'Are you sure you want to remove \'{{ addslashes($person['name']) }}\'?')"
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
                No individuals found matching your criteria.
            </div>
        @endforelse
    </div>

    <!-- Pagination -->
    @if ($people->hasPages())
        <div class="border-t border-slate-100 pt-4">
            {{ $people->withQueryString()->links() }}
        </div>
    @endif

</div>
@endsection
