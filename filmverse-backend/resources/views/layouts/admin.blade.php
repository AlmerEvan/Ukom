<!DOCTYPE html>
<html lang="en" class="h-full bg-slate-50">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="csrf-token" content="{{ csrf_token() }}">
    <title>{{ $title ?? 'Dashboard' }} — FilmVerse Admin</title>

    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800;900&display=swap" rel="stylesheet">

    <!-- Tailwind Play CDN fallback for zero-build preview -->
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

    <!-- Chart.js CDN -->
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.7/dist/chart.umd.min.js"></script>

    <!-- Alpine.js + Plugins -->
    <script defer src="https://cdn.jsdelivr.net/npm/@alpinejs/collapse@3.14.8/dist/cdn.min.js"></script>
    <script defer src="https://cdn.jsdelivr.net/npm/alpinejs@3.14.8/dist/cdn.min.js"></script>
    <style>
        [x-cloak] { display: none !important; }
        ::-webkit-scrollbar { width: 6px; height: 6px; }
        ::-webkit-scrollbar-track { background: transparent; }
        ::-webkit-scrollbar-thumb { background: #CBD5E1; border-radius: 9999px; }
        ::-webkit-scrollbar-thumb:hover { background: #94A3B8; }

        /* Consistent admin focus styles: Black border (#0F172A) + subtle dark ring */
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
        /* Preserve red exclusively for validation errors */
        input.is-invalid:focus,
        input[aria-invalid="true"]:focus,
        .border-rose-500:focus,
        .border-red-500:focus {
            border-color: #E11D48 !important;
            box-shadow: 0 0 0 1px rgba(225, 29, 72, 0.25) !important;
        }
    </style>
</head>
<body class="h-full font-sans antialiased text-slate-800 bg-[#F8FAFC]" x-data="{ sidebarOpen: false }">

    <div class="flex min-h-screen">
        <!-- Sidebar Navigation -->
        @include('components.sidebar')

        <!-- Mobile Backdrop -->
        <div x-show="sidebarOpen" @click="sidebarOpen = false" x-cloak
             class="fixed inset-0 z-30 bg-slate-900/40 backdrop-blur-xs lg:hidden transition-opacity"></div>

        <!-- Main Content Wrapper -->
        <div class="flex flex-1 flex-col overflow-hidden">
            <!-- Top Header -->
            @include('components.header', ['title' => $title ?? 'Administration'])

            <!-- Main Scroll Area -->
            <main class="flex-1 overflow-y-auto px-4 py-6 sm:px-6 lg:px-8">
                <!-- Page Body -->
                @yield('content')
            </main>
        </div>
    </div>

    <!-- Reusable Confirmation Modal -->
    @include('components.modal-confirm')

    @stack('scripts')
</body>
</html>
