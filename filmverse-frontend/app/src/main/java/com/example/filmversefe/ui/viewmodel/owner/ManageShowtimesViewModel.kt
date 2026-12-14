package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.BulkShowtimeRequest
import com.example.filmversefe.data.api.CreateShowtimeRequest
import com.example.filmversefe.data.api.FilmSubmissionItem
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.UpdateShowtimeRequest
import com.example.filmversefe.data.api.ShowtimeOwnerItem
import com.example.filmversefe.data.api.StudioItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate

class ManageShowtimesViewModel(
    private val ownerApi: CinemaOwnerApiService = RetrofitClient.getCinemaOwnerApiService()
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    private val _showtimes = MutableStateFlow<List<ShowtimeOwnerItem>>(emptyList())
    val showtimes: StateFlow<List<ShowtimeOwnerItem>> = _showtimes.asStateFlow()

    private val _films = MutableStateFlow<List<FilmSubmissionItem>>(emptyList())
    val films: StateFlow<List<FilmSubmissionItem>> = _films.asStateFlow()

    private val _studios = MutableStateFlow<List<StudioItem>>(emptyList())
    val studios: StateFlow<List<StudioItem>> = _studios.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadShowtimes(_selectedDate.value.toString())
        loadAvailableFilmsAndStudios()
    }

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        loadShowtimes(date.toString())
    }

    fun loadShowtimes(date: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = ownerApi.getShowtimes(date)
                if (response.isSuccessful && response.body() != null) {
                    _showtimes.value = response.body()!!
                } else {
                    val raw = response.errorBody()?.string()
                    _errorMessage.value = extractErrorMessage(raw, "Failed to load showtimes")
                }
            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e, "Connection error occurred")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAvailableFilmsAndStudios() {
        viewModelScope.launch {
            try {
                // Ambil hanya film yang approved untuk dropdown jadwal
                val filmRes = ownerApi.getSubmissions(status = "approved")
                if (filmRes.isSuccessful && filmRes.body() != null) {
                    _films.value = filmRes.body()!!
                }
            } catch (_: Exception) {}

            try {
                // Fetch owner studios
                val studioRes = ownerApi.getStudios()
                if (studioRes.isSuccessful && studioRes.body() != null) {
                    _studios.value = studioRes.body()!!
                }
            } catch (_: Exception) {}
        }
    }

    fun createShowtime(
        filmId: String,
        studioId: Int,
        startTime: String,
        price: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = CreateShowtimeRequest(
                    filmId = filmId,
                    studioId = studioId,
                    startTime = startTime,
                    price = price
                )
                val response = ownerApi.createShowtime(req)
                if (response.isSuccessful) {
                    loadShowtimes(_selectedDate.value.toString())
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to create showtime"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun createShowtimes(
        filmId: String,
        studioId: Int,
        date: String,
        times: List<String>,
        price: Long,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val req = BulkShowtimeRequest(
                    filmId = filmId,
                    studioId = studioId,
                    date = date,
                    times = times,
                    price = price
                )
                val response = ownerApi.createShowtimesBulk(req)
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    loadShowtimes(_selectedDate.value.toString())
                    onSuccess(body.message ?: "Showtimes created")
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to create showtimes"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    /** Ubah jam tayang dan/atau harga jadwal yang sudah ada. */
    fun updateShowtime(
        id: Int,
        startTime: String,
        price: Long,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = ownerApi.updateShowtime(
                    id,
                    UpdateShowtimeRequest(startTime = startTime, price = price)
                )
                if (response.isSuccessful) {
                    loadShowtimes(_selectedDate.value.toString())
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Failed to update showtime"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteShowtime(
        id: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val response = ownerApi.deleteShowtime(id)
                if (response.isSuccessful) {
                    _showtimes.value = _showtimes.value.filter { it.id != id }
                    onSuccess()
                } else {
                    val raw = response.errorBody()?.string()
                    onError(extractErrorMessage(raw, "Showtime cannot be deleted"))
                }
            } catch (e: Exception) {
                onError(getErrorMessage(e, "Connection error occurred"))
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
