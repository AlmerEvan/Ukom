package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.model.SearchPerson
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SearchInputTab(val title: String) {
    FILMS("Films"),
    CAST_OR_DIRECTOR("Cast or Director"),
    LISTS("List"),
    ALL("All")
}

/**
 * ViewModel untuk SearchInputScreen.
 *
 * Mengelola:
 * - Query input dengan debounce 400ms (min 2 karakter)
 * - Tab aktif (Films, Cast or Director, All)
 * - Caching hasil pencarian per-tab agar tidak reload saat bolak-balik tab
 * - Pembatalan request sebelumnya jika query berubah
 */
class SearchInputViewModel(
    private val repository: FilmRepository,
    private val accountRepository: com.example.filmversefe.data.repository.AccountRepository =
        com.example.filmversefe.data.repository.AccountRepository()
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    var selectedTabIndex by mutableIntStateOf(0)
        private set

    // Results per tab
    var filmsResults by mutableStateOf<List<Film>>(emptyList())
        private set
    var peopleResults by mutableStateOf<List<SearchPerson>>(emptyList())
        private set
    var usersResults by mutableStateOf<List<SocialUser>>(emptyList())
        private set
    var listsResults by mutableStateOf<List<com.example.filmversefe.data.api.CustomListDto>>(emptyList())
        private set

    // Loading per tab
    var isFilmsLoading by mutableStateOf(false)
        private set
    var isPeopleLoading by mutableStateOf(false)
        private set
    var isUsersLoading by mutableStateOf(false)
        private set
    var isListsLoading by mutableStateOf(false)
        private set

    // Error states
    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Has searched flags
    var hasSearchedFilms by mutableStateOf(false)
        private set
    var hasSearchedPeople by mutableStateOf(false)
        private set
    var hasSearchedUsers by mutableStateOf(false)
        private set
    var hasSearchedLists by mutableStateOf(false)
        private set

    // Query caching per tab
    private var cachedFilmsQuery: String? = null
    private var cachedPeopleQuery: String? = null
    private var cachedUsersQuery: String? = null
    private var cachedListsQuery: String? = null

    // Jobs
    private var debounceJob: Job? = null
    private var filmsJob: Job? = null
    private var peopleJob: Job? = null
    private var usersJob: Job? = null
    private var listsJob: Job? = null

    private var currentSearchToken = 0

    fun updateSearchQuery(newQuery: String) {
        searchQuery = newQuery
        debounceJob?.cancel()

        val trimmed = newQuery.trim()
        if (trimmed.length < 2) {
            clearAllResults()
            return
        }

        val token = ++currentSearchToken
        debounceJob = viewModelScope.launch {
            delay(400)
            if (token == currentSearchToken) {
                // Ketiga hasil selalu dimuat agar tab mana pun (khususnya "All")
                // langsung menampilkan film, cast/director, dan user lain.
                searchAll(trimmed)
            }
        }
    }

    fun selectTab(tabIndex: Int) {
        if (selectedTabIndex == tabIndex) return
        selectedTabIndex = tabIndex
        val query = searchQuery.trim()
        if (query.length >= 2 &&
            (cachedFilmsQuery != query || cachedPeopleQuery != query || cachedUsersQuery != query)
        ) {
            searchAll(query)
        }
    }

    fun executeSearch() {
        val query = searchQuery.trim()
        debounceJob?.cancel()
        if (query.length < 2) return
        searchAll(query, force = true)
    }

    fun retry() {
        executeSearch()
    }

    fun clearSearch() {
        searchQuery = ""
        debounceJob?.cancel()
        clearAllResults()
    }

    private fun clearAllResults() {
        filmsJob?.cancel()
        peopleJob?.cancel()
        usersJob?.cancel()
        listsJob?.cancel()
        filmsResults = emptyList()
        peopleResults = emptyList()
        usersResults = emptyList()
        listsResults = emptyList()
        isFilmsLoading = false
        isPeopleLoading = false
        isUsersLoading = false
        isListsLoading = false
        hasSearchedFilms = false
        hasSearchedPeople = false
        hasSearchedUsers = false
        hasSearchedLists = false
        errorMessage = null
        cachedFilmsQuery = null
        cachedPeopleQuery = null
        cachedUsersQuery = null
        cachedListsQuery = null
    }

    /**
     * Memuat film, cast/director, dan user sekaligus untuk satu query.
     * Hasil user selalu tersedia sehingga pencarian user lain tidak lagi
     * bergantung pada tab yang sedang aktif.
     */
    private fun searchAll(query: String, force: Boolean = false) {
        if (force || cachedFilmsQuery != query) {
            searchFilms(query)
        }
        if (force || cachedPeopleQuery != query) {
            searchPeople(query)
        }
        if (force || cachedUsersQuery != query) {
            searchUsers(query)
        }
        if (force || cachedListsQuery != query) {
            searchLists(query)
        }
    }

    private fun searchFilms(query: String) {
        filmsJob?.cancel()
        isFilmsLoading = true
        errorMessage = null
        filmsJob = viewModelScope.launch {
            try {
                val results = repository.searchFilms(query)
                filmsResults = results
                cachedFilmsQuery = query
                hasSearchedFilms = true
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load films"
                filmsResults = emptyList()
            } finally {
                isFilmsLoading = false
            }
        }
    }

    private fun searchPeople(query: String) {
        peopleJob?.cancel()
        isPeopleLoading = true
        errorMessage = null
        peopleJob = viewModelScope.launch {
            try {
                val results = repository.searchPeople(query)
                peopleResults = results
                cachedPeopleQuery = query
                hasSearchedPeople = true
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load people"
                peopleResults = emptyList()
            } finally {
                isPeopleLoading = false
            }
        }
    }

    private fun searchUsers(query: String) {
        usersJob?.cancel()
        isUsersLoading = true
        errorMessage = null
        usersJob = viewModelScope.launch {
            try {
                val results = repository.searchUsers(query)
                usersResults = results
                cachedUsersQuery = query
                hasSearchedUsers = true
            } catch (e: Exception) {
                errorMessage = e.message ?: "Failed to load users"
                usersResults = emptyList()
            } finally {
                isUsersLoading = false
            }
        }
    }

    private fun searchLists(query: String) {
        listsJob?.cancel()
        isListsLoading = true
        errorMessage = null
        listsJob = viewModelScope.launch {
            try {
                accountRepository.searchLists(query)
                    .onSuccess { lists ->
                        listsResults = lists
                        cachedListsQuery = query
                        hasSearchedLists = true
                    }
                    .onFailure { e ->
                        errorMessage = e.message ?: "Failed to load lists"
                        listsResults = emptyList()
                    }
            } finally {
                isListsLoading = false
            }
        }
    }
}
