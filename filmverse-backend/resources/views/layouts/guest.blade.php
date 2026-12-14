<!DOCTYPE html>
<html lang="en" class="h-full bg-slate-50">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="csrf-token" content="{{ csrf_token() }}">
    <title>{{ $title ?? 'FilmVerse Admin' }}</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">

    <!-- Tailwind CSS v3/v4 Play CDN Fallback for instant zero-config rendering -->
    <script src="https://cdn.tailwindcss.com"></script>
    <script>
        tailwind.config = {
            theme: {
                extend: {
                    fontFamily: {
                        sans: ['Inter', 'sans-serif'],
                    },
                    colors: {
                        filmverse: {
                            red: '#E50914',
                            'red-hover': '#b80710',
                            'red-light': '#FEF2F2',
                            bg: '#F8FAFC',
                            card: '#FFFFFF',
                            border: '#E5E7EB',
                            text: '#0F172A',
                            muted: '#64748B',
                        }
                    }
                }
            }
        }
    </script>

    <!-- Alpine.js -->
    <script defer src="https://cdn.jsdelivr.net/npm/alpinejs@3.14.8/dist/cdn.min.js"></script>
    <style>
        [x-cloak] { display: none !important; }

        /* Global black focus state for input, select, and textarea */
        input:focus:not([type="checkbox"]):not([type="radio"]),
        select:focus,
        textarea:focus {
            border-color: #0F172A !important;
            outline: 2px solid transparent !important;
            outline-offset: 2px !important;
            box-shadow: 0 0 0 1px rgba(15, 23, 42, 0.15) !important;
        }

        input[type="checkbox"]:focus,
        input[type="radio"]:focus {
            outline: none !important;
            box-shadow: 0 0 0 2px rgba(15, 23, 42, 0.15) !important;
        }

        /* Keep red border and focus ring for validation error states */
        input.is-invalid:focus,
        input[aria-invalid="true"]:focus,
        .border-rose-500:focus,
        .border-red-500:focus {
            border-color: #E11D48 !important;
            box-shadow: 0 0 0 1px rgba(225, 29, 72, 0.25) !important;
        }
    </style>
</head>
<body class="h-full font-sans antialiased text-slate-800 bg-[#F8FAFC]">
    @yield('content')
</body>
</html>
