# FilmVerse Frontend Architecture & Data Analysis

**Document Version:** 1.0.0  
**Analyzed Project:** `ukom/filmverse-frontend` (Android / Kotlin Jetpack Compose)  
**Target Backend:** `ukom/filmverse-backend` (Laravel 12 Admin Panel)  
**Date:** 2026-10-23  

---

## 1. Screens & Navigation Flow

The frontend application is built with Jetpack Compose using `NavHost` (`com.example.filmversefe.ui.navigation.NavigationRoutes`).

### 1.1 Screen Tree & Routes

1. **Splash & Entry Flow**
   - `splash` (`SplashScreen`): Checks session in `UserPreferences.isLoggedIn`.
     - If logged in -> Navigate to `main` (`MainScreen`).
     - If not logged in -> Navigate to `login` (`LoginScreen`).

2. **Authentication Flow**
   - `login` (`LoginScreen`): Allows email sign-in or Google Sign-In. Directs to `main` upon success. Links to `register`.
   - `register` (`RegisterScreen`): Asks for user Name & Email -> Triggers OTP generation -> Navigates to `otp`.
   - `otp?email={email}&name={name}` (`OtpVerificationScreen`): 6-digit verification code (`123456`). On success, initializes user session and opens `main`.

3. **Main Application Shell with Bottom Navigation (`MainScreen`)**
   The shell renders a persistent 5-tab bottom navigation bar (`Scaffold`):
   - **Tab 1: `tab_home` (`HomeScreen`)**
     - Top bar with FilmVerse logo and 3 category tabs: `Movie`, `Series`, `Animation`.
     - Each category renders 2 primary dynamic sections:
       1. **Trending Now** (`isTrending = true`): Horizontal scrolling banner cards.
       2. **Top 10 Rated** (`isTopRated = true`): Horizontal ranked cards (rank 1–10).
   - **Tab 2: `tab_watchlist` (`WatchlistScreen`)**
     - Grid of titles bookmarked for later viewing (`isWatchlist = true`).
   - **Tab 3: `tab_favorite` (`FavoriteScreen`)**
     - Grid of titles liked/loved by user (`isFavorite = true`).
   - **Tab 4: `tab_search` (`SearchScreen`)**
     - Search input with live debounced filtering across title, synopsis, and genres.
     - Search history tags and quick recommendation chips.
   - **Tab 5: `tab_profile` (`ProfileScreen`)**
     - User profile header: Name, Email, Avatar, Favorite count badge, Watchlist count badge.
     - Quick navigation links:
       - `modal_edit_profile` (`EditProfileScreen`): Edit name, bio, profile image uri, visibility.
       - `modal_settings` (`SettingScreen`): App preferences, notifications, theme.
       - `modal_about` (`AboutScreen`): Version and app details.
       - `modal_privacy` (`PrivacyPolicyScreen`): Privacy policy statement.
       - `modal_terms` (`TermsConditionsScreen`): Terms of service.
       - Sign Out: Clears user session from `UserPreferences` and returns to `login`.

4. **Detail & Extended Flow**
   - `detail/{filmId}` (`MovieDetailScreen`):
     - Hero header with backdrop image, title, rating (out of 10), release year, duration/runtime, and genre chips.
     - Action CTAs:
       - "Watch Trailer": Opens YouTube trailer intent via external browser.
       - Favorite button: Toggles favorite state (`/api/films/{id}/favorite`).
       - Watchlist button: Toggles watchlist state (`/api/films/{id}/watchlist`).
     - Synopsis paragraph.
     - **"Where to Watch"** preview row: Shows top 3 providers (cinemas or streaming platforms). Clicking "See All" navigates to `availability/{filmId}`.
     - **"Cast, Crew & Details"** multi-tab section:
       - **Cast tab**: Horizontal list / rows of cast members with photo, real name, and character name.
       - **Crew tab**: Grouped by job title (Director, Writer, Producer, Cinematography, Music, etc.).
       - **Details tab**: Production Studios, Origin Country, Original Language, Spoken Languages, Alternative Titles, Networks.
   - `availability/{filmId}` (`AvailabilityScreen`):
     - Comprehensive breakdown of all places to watch:
       - `In Cinemas`: Shown if film is a movie released within window [-45 days, +7 days] (XXI, CGV, Cinepolis).
       - `Stream`: SVOD flatrate platforms (Netflix, Prime Video, Vidio, Disney+ Hotstar).
       - `Rent`: TVOD digital rent.
       - `Buy`: EST digital purchase.

---

## 2. Models & Data Entities Analysis

The frontend defines clear data models under `com.example.filmversefe.data.model`.

### 2.1 Film Entity (`Film.kt` & `FilmExtras.kt`)
Represents a cinematic title (Movie, Series, or Animation).

| Field Name | Type | Description |
|---|---|---|
| `id` | `String` | Unique identifier (e.g. "1" - "42") |
| `title` | `String` | Official title |
| `poster_url` | `String` | Poster image URL or local drawable identifier |
| `backdrop_url` | `String` | Backdrop image URL or local drawable identifier |
| `rating` | `Float` | Critic / audience score (0.0 – 10.0) |
| `synopsis` | `String` | Full plot synopsis |
| `release_date` | `String` | Release date formatted `YYYY-MM-DD` |
| `genres` | `List<String>` | Array of genre names |
| `duration` | `Int` | Runtime in minutes (for movies) or average episode length |
| `trailer_url` | `String?` | YouTube video URL |
| `is_favorite` | `Boolean` | User favorite state |
| `is_watchlist` | `Boolean` | User watchlist state |
| `type` | `String` | Content type: `"film"`, `"series"`, `"anime"`, `"animation"` |
| `category` | `String` | Primary top-level category: `"FILM"`, `"SERIES"`, `"ANIMATION"` |
| `is_trending` | `Boolean` | Featured in "Trending Now" carousel |
| `is_top_rated` | `Boolean` | Featured in "Top 10 Rated" list |
| `total_seasons` | `Int?` | Total seasons (for TV Series) |
| `episode_count` | `Int?` | Total episodes (for Anime / Series) |
| `status` | `String?` | Production status: `"Ongoing"`, `"Finished"` |
| `studio` | `String?` | Main animation / production studio |
| `original_language` | `String?` | ISO 639-1 language code (e.g. "en", "ko", "ja") |
| `director` | `DirectorInfo?` | Lead director object (`person_id`, `name`, `photo_url`) |
| `cast` | `List<CastMember>` | Lead cast list (`person_id`, `name`, `photo_url`, `character_name`, `order`) |
| `credits` | `FilmCredits?` | Full credits (`cast: List<CreditPerson>`, `crew: List<CreditPerson>`) |
| `watch_providers` | `WatchProviders?`| Availability mappings (`flatrate`, `rent`, `buy`, `ads`) |
| `alternative_titles` | `AlternativeTitles?`| Localized alternative titles |
| `production_companies` | `List<ProductionCompany>` | Production entities |
| `production_countries` | `List<ProductionCountry>` | Countries of origin |
| `spoken_languages` | `List<SpokenLanguage>` | Spoken languages in film |
| `networks` | `List<Network>` | Broadcast/streaming networks (e.g. HBO, Netflix) |

### 2.2 Person Entity (`Person.kt`)
Represents directors, actors, writers, and technical crew.

| Field Name | Type | Description |
|---|---|---|
| `id` | `String` | Unique person identifier (e.g. `"nolan_1"`, `"murphy_1"`) |
| `name` | `String` | Full name |
| `photo_url` | `String` | Headshot image URL |
| `role_type` | `PersonRole` | Enum: `DIRECTOR`, `ACTOR`, `PRODUCER`, `WRITER`, `CINEMATOGRAPHER` |
| `character_name` | `String?` | Default / prominent character played |
| `job` | `String?` | Crew job title (e.g. "Director", "Executive Producer", "Writer") |
| `department` | `String?` | Department (Directing, Writing, Production, Camera, Sound) |
| `short_bio` | `String` | Biography |
| `birth_year` | `Int?` | Year of birth |
| `birth_place` | `String?` | Place of birth |
| `known_for` | `String` | Primary specialty or genre |

### 2.3 Streaming Provider & Cinema Entity (`ProviderLinks.kt` & `FilmAvailability.kt`)
Represents places where titles can be viewed.

| Field Name | Type | Description |
|---|---|---|
| `id` / `provider_id` | `String` / `Int` | Unique provider ID |
| `name` | `String` | Display name (e.g. Netflix, Disney+, XXI, CGV) |
| `type` | `String` | `"cinema"`, `"stream"`, `"rent"`, `"buy"` |
| `logo_path` | `String?` | Logo image path or URL |
| `is_cinema` | `Boolean` | True if physical cinema theater chain |
| `search_url_template`| `String` | Deep link template (e.g. `https://www.netflix.com/search?q=%s`) |
| `display_priority` | `Int` | Ordering index for UI display |

### 2.4 User Entity (`AuthUser.kt` & `FakeAuthRepository.kt`)
Represents mobile app users.

| Field Name | Type | Description |
|---|---|---|
| `id` | `String` | Unique user identifier (`user_1`, `user_2`, etc.) |
| `name` | `String` | Full user name |
| `email` | `String` | Registered email |
| `status` | `String` | Account state (`"active"`, `"banned"`) |
| `registered_at` | `String` | Registration timestamp |
| `favorite_count` | `Int` | Count of favorited titles |
| `watchlist_count` | `Int` | Count of bookmarked titles |

---

## 3. Dummy Data Source & Structure

All dummy data in the frontend originates from:
1. `filmverse-frontend/app/src/main/java/com/example/filmversefe/data/repository/DummyFilmRepository.kt`:
   - Contains **42 titles** total:
     - **12 Movies** (Inception, Parasite, Interstellar, Joker, Everything Everywhere All at Once, Dune: Part Two, The Maze Runner, Spider-Man: No Way Home, Avatar: The Way of Water, Avengers: Secret Wars, Gravity, Avengers: Infinity War)
     - **10 TV Series** (Breaking Bad, Stranger Things, Game of Thrones, Chernobyl, The Last of Us, The Crown, Band of Brothers, Ted Lasso, The Mandalorian, House of the Dragon)
     - **10 Anime** (Fullmetal Alchemist: Brotherhood, Attack on Titan, Death Note, One Piece, Spirited Away, Your Name, Demon Slayer, Jujutsu Kaisen, Hunter x Hunter, Vinland Saga)
     - **10 Western Animations** (Toy Story, Spider-Man: Into the Spider-Verse, WALL-E, The Lion King, Finding Nemo, Up, Coco, Ratatouille, Inside Out, Spider-Man: Across the Spider-Verse)
   - Initial active favorite IDs: `"6"`, `"3"`, `"11"`
   - Initial active watchlist IDs: `"5"`, `"7"`, `"4"`
2. `filmverse-frontend/app/src/main/java/com/example/filmversefe/data/repository/FakeAuthRepository.kt`:
   - Dummy accounts:
     - `demo@movieapp.com` (Demo User)
     - `ahmad@filmverse.id` (Ahmad Fauzi)
     - `siti@filmverse.id` (Siti Nurhaliza)
     - `google.user@filmverse.id` (Google User)
3. `filmverse-frontend/app/src/main/java/com/example/filmversefe/data/config/ProviderLinks.kt`:
   - 3 Cinema chains: XXI, CGV, Cinepolis
   - 6 Streaming services: Netflix, Amazon Prime Video, Vidio, Disney+ Hotstar, GoPlay, Catchplay+

---

## 4. Entity Relationships

```
+------------------+         many-to-many         +------------------+
|      GENRES      |<============================>|   TITLES / FILMS |
+------------------+                              +------------------+
                                                     |        |
                         many-to-many (cast & crew)  |        |  many-to-many (availability)
                                                     v        v
+------------------+                              +-----------------------+
|  PEOPLE / CAST   |<=============================|  STREAMING PROVIDERS  |
|     & CREW       |                              |       & CINEMAS       |
+------------------+                              +-----------------------+
                                                     ^        ^
                         favorites & watchlist       |        |
                                                     |        |
                                                  +------------------+
                                                  |   USERS (MOBILE) |
                                                  +------------------+
```

1. **Title <-> Genres**: Many-to-Many. Each title belongs to 1–5 genres (e.g. Action, Sci-Fi, Drama).
2. **Title <-> People (Cast & Crew)**: Many-to-Many. Each title has 1 director and multiple cast members (with character name and order) and crew members (with specific job and department).
3. **Title <-> Streaming Providers**: Many-to-Many with pivot attribute `availability_type` (`stream`, `rent`, `buy`, `cinema`).
4. **User <-> Favorites**: Many-to-Many. Users toggle likes on specific titles.
5. **User <-> Watchlists**: Many-to-Many. Users bookmark specific titles to watch later.

---

## 5. User Actions Visible in Admin Panel

The Admin Panel needs to display real user engagement metrics based on mobile app interactions:
1. **User Management**:
   - View registered user profiles (name, email, registration date).
   - View user status (`active` / `banned`) with toggle action to block malicious users.
2. **User Activity Monitoring**:
   - View which titles are most favorited and watchlisted.
   - Per-user activity log: List of titles favorited and titles saved to watchlist by each user.
3. **Curated Lists Control**:
   - Ability to toggle and reorder **Trending Now** (`is_trending`) titles.
   - Ability to toggle and reorder **Top 10 Rated** (`is_top_rated`) titles per category.

---

## 6. Admin Panel Menu & Navigation Architecture

Following the reference layout (School Admin Dashboard style) with a clean **Light Theme**:
- Header: Logo on left, admin avatar and dropdown menu on right.
- Left Sidebar with Collapsible Groups:

```
DASHBOARD
  ├── Dashboard (Overview KPI cards, trends chart, donut category distribution, quick tables)

CONTENT
  ├── Movies (Titles with category = 'FILM')
  ├── Series (Titles with category = 'SERIES')
  ├── Animations (Titles with category = 'ANIMATION', covering anime & 3D animation)
  ├── Genres (Genre management)
  └── Featured & Trending (Curation for 'Trending Now' & 'Top 10' per category)

PEOPLE
  └── People (Cast & Crew directory with role filters: Director, Actor, Producer, Writer, etc.)

STREAMING
  └── Streaming Providers (Streaming services & Cinema theater chains)

USERS & ENGAGEMENT
  ├── Users (Mobile app user accounts, status, details)
  └── User Activities (Favorites & Watchlists activity viewer)

SYSTEM
  ├── Admin Profile
  └── Sign Out
```

*Note on Titles separation:*
In the frontend, `HomeScreen` explicitly presents 3 separate category tabs (`Movie`, `Series`, `Animation`). Having dedicated submenus in the Admin Panel sidebar (`Movies`, `Series`, `Animations`) directly matches the frontend's organizational model while maintaining a unified Title form structure under the hood.

---

## 7. Assumptions & Technical Constraints

1. **Storage Mechanism (Pre-Database Phase)**:
   - Data is stored in structured JSON files located in `database/dummy/` or `storage/app/dummy/`.
   - Repositories read from and write back to these JSON files to persist CRUD operations during development.
   - All controllers interact solely through repository interfaces (`TitleRepositoryInterface`, `PersonRepositoryInterface`, `GenreRepositoryInterface`, `ProviderRepositoryInterface`, `UserRepositoryInterface`).
2. **Authentication (Pre-Database Phase)**:
   - Admin credentials configured in `.env` (`ADMIN_EMAIL=admin@filmverse.com`, `ADMIN_PASSWORD=password`).
   - Standard session auth middleware guarding `/admin/*`.
   - `SESSION_DRIVER=file` and `CACHE_STORE=file` so no database setup is required.
3. **Design System**:
   - Palette: Pure White / Light Gray background (`#F8FAFC`), white cards (`#FFFFFF`) with subtle border (`#E5E7EB`) and smooth shadow.
   - Accent: FilmVerse Crimson Red (`#E50914`) for primary buttons, active states, and highlights.
   - Text: Charcoal Black (`#0F172A`) for headings/body, Slate Gray (`#64748B`) for metadata.
