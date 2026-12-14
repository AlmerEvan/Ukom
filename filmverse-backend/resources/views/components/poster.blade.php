@props([
    'url' => null,
    'alt' => 'Poster',
    'class' => '',
])

<div {{ $attributes->merge(['class' => 'relative aspect-[2/3] w-full overflow-hidden rounded-2xl border border-slate-200 bg-slate-100 shadow-xs ' . $class]) }}>
    @if ($url)
        <img src="{{ $url }}"
             alt="{{ $alt }}"
             class="h-full w-full object-cover"
             onerror="this.style.display='none'; this.nextElementSibling.style.display='flex'">
        <!-- Fallback placeholder (hidden by default) -->
        <div class="hidden absolute inset-0 items-center justify-center bg-slate-100">
            <svg class="h-10 w-10 text-slate-300" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 10.5l4.72-4.72a.75.75 0 011.28.53v11.38a.75.75 0 01-1.28.53l-4.72-4.72M4.5 18.75h9a2.25 2.25 0 002.25-2.25v-9a2.25 2.25 0 00-2.25-2.25h-9A2.25 2.25 0 002.25 7.5v9a2.25 2.25 0 002.25 2.25z" />
            </svg>
        </div>
    @else
        <!-- No poster placeholder -->
        <div class="absolute inset-0 flex flex-col items-center justify-center bg-slate-100 p-3 text-center">
            <svg class="h-10 w-10 text-slate-300" fill="none" viewBox="0 0 24 24" stroke-width="1.5" stroke="currentColor">
                <path stroke-linecap="round" stroke-linejoin="round" d="M15.75 10.5l4.72-4.72a.75.75 0 011.28.53v11.38a.75.75 0 01-1.28.53l-4.72-4.72M4.5 18.75h9a2.25 2.25 0 002.25-2.25v-9a2.25 2.25 0 00-2.25-2.25h-9A2.25 2.25 0 002.25 7.5v9a2.25 2.25 0 002.25 2.25z" />
            </svg>
            <p class="mt-2 text-[10px] font-medium text-slate-400 leading-tight">No poster</p>
        </div>
    @endif

    {{ $slot }}
</div>
