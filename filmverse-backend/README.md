# FilmVerse Admin Panel (Backend CMS)

An ultra-clean, modern web Admin Panel built with **Laravel 12** and **Tailwind CSS** for the **FilmVerse** mobile streaming application.

---

## 🎨 Design System & Layout

Based on the multi-tiered admin dashboard layout (`Screenshot (277).png`), adapted into an ultra-clean **Light Theme**:
- **Background:** `#F8FAFC` (Slate 50)
- **Cards & Surfaces:** `#FFFFFF` with subtle `#E5E7EB` (Slate 200) borders and soft shadows
- **Brand Accent:** `#E50914` (FilmVerse Crimson Red)
- **Typography:** Inter (San-Serif, 300 to 900 weights)
- **Text & Headings:** `#0F172A` (Slate 900) high-contrast text and `#64748B` (Slate 500) subtitles

---

## 🏗️ Architecture

The admin panel now uses the MySQL database through Eloquent repositories:
- All data operations pass strictly through **Repository Interfaces** (`app/Repositories/Contracts/`).
- Interfaces are bound in `AppServiceProvider` to **Eloquent Repositories** (`app/Repositories/Eloquent/`).
- The JSON files in `database/dummy/` are the seed source:
  - `titles.json`: 42 complete titles (12 Movies, 10 TV Series, 20 Anime/Animations).
  - `genres.json`: 16 film genres with descriptions.
  - `providers.json`: 9 streaming services & cinema chains (Netflix, Prime Video, Disney+, Cinema XXI, CGV, etc.).
  - `people.json`: 21 actors and directors with bios and headshots.
  - `users.json`: 5 mobile test users with statuses and activity counts.
  - `activities.json`: 13 favorite and watchlist audit trail entries.
- **Mutations (Create, Update, Delete, Toggle Status/Trending) write to MySQL.**
- Title metadata uses `synopsis`; the unused `vote_count`, `budget`, `revenue`, and `tagline` fields are not stored.

---

## 🔑 Demo Admin Credentials

Access the dashboard at `/admin/login` or the root URL `/`:

- **URL:** `http://localhost:8000/admin/login` (or `http://localhost/Ukom/filmverse-backend/public/admin/login`)
- **Email:** `admin@filmverse.com`
- **Password:** `password`

*(Stored in `.env` and `config/admin.php` during the pre-database phase; guarded by `AdminAuthMiddleware`).*

---

## 🚀 Getting Started

### 1. Requirements
- PHP >= 8.2 with `fileinfo`, `mbstring`, `json`, `openssl` extensions enabled
- Composer
- Node.js & npm (optional; Tailwind CDN is embedded as a fallback for zero-build preview)

### 2. Installation
Open terminal inside `ukom/filmverse-backend`:

```bash
cd filmverse-backend

# Ensure dependencies are installed
composer install

# Create storage symbolic link for uploaded media (posters, headshots, logos)
php artisan storage:link
```

### 3. Running the Server

#### Option A: Laravel Built-in Artisan Server (Recommended)
```bash
php artisan serve
```
Then visit: **`http://127.0.0.1:8000`** (auto-redirects to `/admin/login`).

#### Option B: XAMPP Apache
Ensure Apache is running in XAMPP control panel. Open your browser to:
**`http://localhost/Ukom/filmverse-backend/public`**

---

## 📂 Feature Modules

| Module | Route | Description |
| :--- | :--- | :--- |
| **Authentication** | `/admin/login` | Session guard, quick credentials helper, pre-DB authentication |
| **Dashboard** | `/admin/dashboard` | 4 KPI cards, Chart.js Catalog Ingestion Trend, Category Share doughnut, recent titles, and user activity |
| **Titles Catalog** | `/admin/titles` | CRUD for Movies, Series, and Anime. Filter by category, genre, sort order, and search |
| **Featured Curation** | `/admin/featured` | Manage "Trending Now" carousel pins and "Top 10" rankings |
| **Genres Taxonomy** | `/admin/genres` | CRUD for 16 film genres with automatic slug generation |
| **Talent Directory** | `/admin/people` | Cast & Crew CRUD, role filtering (actor/director), and filmography history |
| **Media Providers** | `/admin/providers` | Streaming platforms (OTT) and cinema chains CRUD |
| **Mobile Users** | `/admin/users` | Mobile app account directory, suspend/ban toggle, and deletion |
| **Activity Audit** | `/admin/activities` | Audit trail for bookmarks (Favorites) and watchlists |

---

## 🛡️ Validation & Security
- All incoming requests validated via dedicated FormRequests: `TitleRequest`, `GenreRequest`, `PersonRequest`, `ProviderRequest`.
- CSRF protection enabled on all mutation forms.
- Reusable confirmation modal protects against accidental deletions.
