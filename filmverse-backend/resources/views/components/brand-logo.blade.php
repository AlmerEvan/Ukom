@props([
    'size' => 'xl',
])

@php
    $sizeClasses = match($size) {
        'sm' => 'text-base',
        'base' => 'text-lg',
        'lg' => 'text-xl',
        'xl' => 'text-2xl',
        '2xl' => 'text-3xl',
        '3xl' => 'text-4xl',
        default => 'text-2xl',
    };
@endphp

<span {{ $attributes->merge(['class' => 'inline-flex items-center font-sans tracking-tight text-slate-900 select-none ' . $sizeClasses]) }}>
    <span class="font-bold">Film</span><span class="font-light">Verse</span>
</span>
