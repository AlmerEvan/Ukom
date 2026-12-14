package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.FilmSubmissionItem
import com.example.filmversefe.data.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface ManageFilmsUiState {
    data object Loading : ManageFilmsUiState
    data class Success(val items: List<FilmSubmissionItem>) : ManageFilmsUiState
    data object Empty : ManageFilmsUiState
    data class Error(val message: String, val isNetworkError: Boolean = false) : ManageFilmsUiState
}

enum class FilmSubmissionTab { ALL, APPROVED, PENDING, REJECTED }

class ManageFilmsViewModel : ViewModel() {

    private val api: CinemaOwnerApiService by lazy { RetrofitClient.getCinemaOwnerApiService() }

    private val _uiState = MutableStateFlow<ManageFilmsUiState>(ManageFilmsUiState.Loading)
    val uiState: StateFlow<ManageFilmsUiState> = _uiState.asStateFlow()

    private val _selectedTab = MutableStateFlow(FilmSubmissionTab.APPROVED)
    val selectedTab: StateFlow<FilmSubmissionTab> = _selectedTab.asStateFlow()

    private val _tabCounts = MutableStateFlow<Map<FilmSubmissionTab, Int>>(emptyMap())
    val tabCounts: StateFlow<Map<FilmSubmissionTab, Int>> = _tabCounts.asStateFlow()

    // Raw data from server
    private var allItems: List<FilmSubmissionItem> = emptyList()

    init {
        loadSubmissions()
    }

    fun loadSubmissions() {
        viewModelScope.launch {
            _uiState.value = ManageFilmsUiState.Loading
            try {
                val response = api.getSubmissions()
                if (response.isSuccessful) {
                    // Sembunyikan film yang sudah dicabut (removal approved)
                    allItems = (response.body() ?: emptyList())
                        .filter { it.removalStatus != "approved" }
                    updateCounts()
                    applyFilter()
                } else {
                    _uiState.value = ManageFilmsUiState.Error("Failed to load data: ${response.code()}")
                }
            } catch (e: Exception) {
                val isNetwork = e is IOException || e is UnknownHostException || e is SocketTimeoutException
                val message = if (isNetwork) "No internet connection" else "An error occurred"
                _uiState.value = ManageFilmsUiState.Error(message, isNetwork)
            }
        }
    }

    fun selectTab(tab: FilmSubmissionTab) {
        _selectedTab.value = tab
        applyFilter()
    }

    fun requestRemoval(submissionId: Int) {
        viewModelScope.launch {
            try {
                val response = api.requestRemoval(submissionId)
                if (response.isSuccessful) {
                    // Pencabutan langsung disetujui: tandai lalu muat ulang daftar
                    allItems = allItems.map { item ->
                        if (item.id == submissionId) item.copy(removalStatus = "approved") else item
                    }
                    updateCounts()
                    applyFilter()
                    loadSubmissions()
                }
            } catch (_: Exception) {
                // Silently fail — user can retry
            }
        }
    }

    private fun updateCounts() {
        _tabCounts.value = mapOf(
            FilmSubmissionTab.APPROVED to allItems.count { it.status == "approved" },
            FilmSubmissionTab.PENDING to allItems.count { it.status == "pending" },
            FilmSubmissionTab.REJECTED to allItems.count { it.status == "rejected" }
        )
    }

    private fun applyFilter() {
        val filtered = when (_selectedTab.value) {
            FilmSubmissionTab.ALL      -> allItems
            FilmSubmissionTab.APPROVED -> allItems.filter { it.status == "approved" }
            FilmSubmissionTab.PENDING  -> allItems.filter { it.status == "pending" }
            FilmSubmissionTab.REJECTED -> allItems.filter { it.status == "rejected" }
        }
        _uiState.value = if (filtered.isEmpty()) ManageFilmsUiState.Empty
                         else ManageFilmsUiState.Success(filtered)
    }
}
