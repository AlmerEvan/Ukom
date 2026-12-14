package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.CinemaOwnerDetail
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.UpdateCinemaRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface CinemaInfoUiState {
    data object Loading : CinemaInfoUiState
    data class Success(val cinema: CinemaOwnerDetail) : CinemaInfoUiState
    data class Error(val message: String) : CinemaInfoUiState
}

class CinemaInfoViewModel(
    private val apiService: CinemaOwnerApiService = RetrofitClient.getCinemaOwnerApiService()
) : ViewModel() {

    private val _uiState = MutableStateFlow<CinemaInfoUiState>(CinemaInfoUiState.Loading)
    val uiState: StateFlow<CinemaInfoUiState> = _uiState.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    init {
        loadCinema()
    }

    fun loadCinema() {
        viewModelScope.launch {
            _uiState.value = CinemaInfoUiState.Loading
            try {
                val response = apiService.getCinema()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = CinemaInfoUiState.Success(response.body()!!)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to load cinema information (${response.code()})"
                    _uiState.value = CinemaInfoUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                val isNetwork = e is IOException || e is UnknownHostException || e is SocketTimeoutException
                val msg = if (isNetwork) "No internet connection" else (e.message ?: "Network error occurred")
                _uiState.value = CinemaInfoUiState.Error(msg)
            }
        }
    }

    fun updateCinema(
        name: String,
        address: String,
        city: String,
        phone: String?,
        photoUrl: String? = null,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isUpdating.value = true
            try {
                val req = UpdateCinemaRequest(
                    name = name.trim(),
                    address = address.trim(),
                    city = city.trim(),
                    phone = phone?.trim()?.ifBlank { null },
                    photoUrl = photoUrl
                )
                val response = apiService.updateCinema(req)
                if (response.isSuccessful && response.body() != null) {
                    val updated = response.body()!!
                    _uiState.value = CinemaInfoUiState.Success(updated)
                    onSuccess()
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Failed to update cinema"
                    onError(errorMsg)
                }
            } catch (e: Exception) {
                val isNetwork = e is IOException || e is UnknownHostException || e is SocketTimeoutException
                val msg = if (isNetwork) "No internet connection" else (e.message ?: "Connection error occurred")
                onError(msg)
            } finally {
                _isUpdating.value = false
            }
        }
    }
}
