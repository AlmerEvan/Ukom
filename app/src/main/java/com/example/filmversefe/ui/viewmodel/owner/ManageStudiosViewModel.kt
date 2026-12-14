package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.CreateStudioRequest
import com.example.filmversefe.data.api.GenerateSeatsRequest
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.StudioItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ManageStudiosViewModel(
    private val apiService: CinemaOwnerApiService = RetrofitClient.getCinemaOwnerApiService()
) : ViewModel() {

    private val _studios = MutableStateFlow<List<StudioItem>>(emptyList())
    val studios: StateFlow<List<StudioItem>> = _studios.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadStudios()
    }

    fun loadStudios() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = apiService.getStudios()
                if (response.isSuccessful && response.body() != null) {
                    _studios.value = response.body()!!
                } else {
                    val raw = response.errorBody()?.string()
                    _errorMessage.value = extractErrorMessage(raw, "Failed to load studios")
                }
            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e, "Network error occurred")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createStudio(
        name: String,
        capacity: Int?,
        type: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = CreateStudioRequest(
                    name = name.trim(),
                    capacity = capacity,
                    type = type
                )
                val response = apiService.createStudio(req)
                if (response.isSuccessful) {
                    loadStudios()
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to add studio"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateStudio(
        id: Int,
        name: String,
        capacity: Int?,
        type: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = CreateStudioRequest(
                    name = name.trim(),
                    capacity = capacity,
                    type = type
                )
                val response = apiService.updateStudio(id, req)
                if (response.isSuccessful) {
                    loadStudios()
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to update studio"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteStudio(
        id: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = apiService.deleteStudio(id)
                if (response.isSuccessful) {
                    _studios.value = _studios.value.filter { it.id != id }
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to delete studio"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            }
        }
    }

    fun generateSeats(
        studioId: Int,
        rows: List<String>,
        seatsPerRow: Int,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = GenerateSeatsRequest(
                    rows = rows,
                    seatsPerRow = seatsPerRow
                )
                val response = apiService.generateSeats(studioId, req)
                if (response.isSuccessful && response.body() != null) {
                    loadStudios()
                    onSuccess(response.body()!!.totalSeats)
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to generate seats"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun getErrorMessage(e: Exception, fallback: String): String {
        return if (e is IOException || e is UnknownHostException || e is SocketTimeoutException) {
            "No internet connection"
        } else {
            e.message ?: fallback
        }
    }

    private fun extractErrorMessage(rawJson: String?, fallback: String): String {
        if (rawJson.isNullOrBlank()) return fallback
        return try {
            val json = JSONObject(rawJson)
            json.optString("message", fallback)
        } catch (_: Exception) {
            fallback
        }
    }
}
