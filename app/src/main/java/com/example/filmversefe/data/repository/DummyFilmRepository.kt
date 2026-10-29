package com.example.filmversefe.data.repository

import com.example.filmversefe.data.model.Film

/**
 * DEPRECATED: Dummy data removed.
 * Single source of truth is MySQL via FilmRepository and FilmApiService.
 */
@Deprecated("Use FilmRepository connected to backend API instead")
object DummyFilmRepository {
    fun getDummyFilms(): List<Film> = emptyList()
    fun getFavoriteFilms(): List<Film> = emptyList()
    fun getWatchlistFilms(): List<Film> = emptyList()
    fun searchFilms(query: String): List<Film> = emptyList()
    fun toggleFavorite(id: String) {}
    fun toggleWatchlist(id: String) {}
}
