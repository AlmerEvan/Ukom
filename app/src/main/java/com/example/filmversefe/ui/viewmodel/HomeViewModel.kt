package com.example.filmversefe.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.reminder.ReminderManager
import com.example.filmversefe.reminder.ReminderPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Home Screen ViewModel
 *
 * Mengelola state untuk Home Screen:
 * - List film
 * - Loading state
 * - Error handling
 *
 * Dependency Injection: Manual via Compose viewModel()
 */
class HomeViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    // ========== STATE ==========

    /** List film yang ditampilkan */
    var films by mutableStateOf<List<Film>>(emptyList())
        private set

    /** List film In Cinema (NOW_PLAYING) */
    var inCinemaFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    var isInCinemaLoading by mutableStateOf(false)
        private set

    /** List film Coming Soon (COMING_SOON) */
    var comingSoonFilms by mutableStateOf<List<Film>>(emptyList())
        private set

    var isComingSoonLoading by mutableStateOf(false)
        private set

    /** Loading state */
    var isLoading by mutableStateOf(false)
        private set

    /** Error message (null if no error) */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Kategori aktif yang ditampilkan di Home (Movie, Series, Animation) */
    var selectedCategory by mutableStateOf(CATEGORY_MOVIE)
        private set

    /** True saat sedang berpindah tab kategori (menampilkan loading state) */
    var isSwitchingCategory by mutableStateOf(false)
        private set

    // ========== FUNCTIONS ==========

    /**
     * Ganti kategori aktif yang ditampilkan di Home.
     *
     * @param category salah satu dari [CATEGORY_MOVIE], [CATEGORY_SERIES],
     *                   atau [CATEGORY_ANIMATION]
     */
    fun selectCategory(category: String) {
        if (category == selectedCategory) return

        selectedCategory = category
        isSwitchingCategory = true

        // Transisi singkat supaya perpindahan tab terasa responsif
        viewModelScope.launch {
            delay(CATEGORY_SWITCH_DELAY_MS)
            isSwitchingCategory = false
        }
    }

    /**
     * Load semua film dari API
     */
    fun loadFilms(context: Context? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            try {
                // Load semua film sekaligus (tidak filter by type)
                films = repository.fetchAllFilms()
            } catch (e: Exception) {
                errorMessage = "Failed to load films: ${e.message}"
                films = emptyList()
            } finally {
                isLoading = false
            }
        }
        loadInCinemaFilms()
        loadComingSoonFilms(context)
    }

    /**
     * Load film In Cinema (NOW_PLAYING)
     */
    fun loadInCinemaFilms() {
        viewModelScope.launch {
            isInCinemaLoading = true
            try {
                inCinemaFilms = repository.fetchInCinemaFilms()
            } catch (e: Exception) {
                // Biarkan list sebelumnya jika error
            } finally {
                isInCinemaLoading = false
            }
        }
    }

    /**
     * Load film Coming Soon (COMING_SOON)
     */
    fun loadComingSoonFilms(context: Context? = null) {
        viewModelScope.launch {
            isComingSoonLoading = true
            try {
                val fetched = repository.fetchComingSoonFilms()
                if (context != null) {
                    val prefs = ReminderPreferences(context)
                    comingSoonFilms = fetched.map { film ->
                        if (prefs.isReminded(film.id)) film.copy(isReminded = true) else film
                    }
                } else {
                    comingSoonFilms = fetched
                }
            } catch (e: Exception) {
                // Biarkan list sebelumnya jika error
            } finally {
                isComingSoonLoading = false
            }
        }
    }

    /**
     * Toggle reminder untuk film Coming Soon
     */
    fun toggleReminder(film: Film, context: Context) {
        val prefs = ReminderPreferences(context)
        val currentlyReminded = prefs.isReminded(film.id) || film.isReminded
        val nextState = !currentlyReminded

        if (nextState) {
            ReminderManager.scheduleReminder(
                context = context,
                filmId = film.id,
                title = film.title,
                releaseDateStr = film.releaseDate
            )
        } else {
            ReminderManager.cancelReminder(context = context, filmId = film.id)
        }

        // Update local state segera agar UI responsif seketika
        comingSoonFilms = comingSoonFilms.map {
            if (it.id == film.id) it.copy(isReminded = nextState) else it
        }

        // Sinkronisasi dengan backend API
        viewModelScope.launch {
            try {
                val updated = repository.toggleReminder(film.id)
                comingSoonFilms = comingSoonFilms.map {
                    if (it.id == updated.id) updated.copy(isReminded = nextState) else it
                }
            } catch (e: Exception) {
                // Status lokal sudah tersimpan di SharedPreferences
            }
        }
    }

    /**
     * Toggle favorite status untuk film
     *
     * @param film Film yang akan di-toggle
     */
    fun toggleFavorite(film: Film) {
        viewModelScope.launch {
            try {
                val updatedFilm = repository.toggleFavorite(film.id)

                // Update list dengan film yang sudah updated
                films = films.map {
                    if (it.id == updatedFilm.id) updatedFilm else it
                }
            } catch (e: Exception) {
                errorMessage = "Failed to update favorite: ${e.message}"
            }
        }
    }

    companion object {
        /** Kategori Movie (film) */
        const val CATEGORY_MOVIE = "FILM"

        /** Kategori Series */
        const val CATEGORY_SERIES = "SERIES"

        /** Kategori Animation (anime sudah digabung ke sini) */
        const val CATEGORY_ANIMATION = "ANIMATION"

        /** Durasi transisi saat berpindah tab kategori (ms) */
        private const val CATEGORY_SWITCH_DELAY_MS = 220L
    }
}
