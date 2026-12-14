package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.SalesReportResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed interface SalesReportUiState {
    data object Loading : SalesReportUiState
    data class Success(val report: SalesReportResponse) : SalesReportUiState
    data object Empty : SalesReportUiState
    data class Error(val message: String, val isNetworkError: Boolean = false) : SalesReportUiState
}

class SalesReportViewModel(
    private val apiService: CinemaOwnerApiService = RetrofitClient.getCinemaOwnerApiService()
) : ViewModel() {

    private val apiDateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val uiDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

    private val _fromDate = MutableStateFlow<LocalDate>(LocalDate.now().withDayOfMonth(1))
    val fromDate: StateFlow<LocalDate> = _fromDate.asStateFlow()

    private val _toDate = MutableStateFlow<LocalDate>(LocalDate.now())
    val toDate: StateFlow<LocalDate> = _toDate.asStateFlow()

    private val _uiState = MutableStateFlow<SalesReportUiState>(SalesReportUiState.Loading)
    val uiState: StateFlow<SalesReportUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun setFromDate(date: LocalDate) {
        _fromDate.value = date
        if (date.isAfter(_toDate.value)) {
            _toDate.value = date
        }
    }

    fun setToDate(date: LocalDate) {
        _toDate.value = date
        if (date.isBefore(_fromDate.value)) {
            _fromDate.value = date
        }
    }

    fun loadReport() {
        viewModelScope.launch {
            _uiState.value = SalesReportUiState.Loading
            val fromStr = _fromDate.value.format(apiDateFormatter)
            val toStr = _toDate.value.format(apiDateFormatter)

            try {
                val response = apiService.getSalesReport(from = fromStr, to = toStr)
                if (response.isSuccessful && response.body() != null) {
                    val report = response.body()!!
                    val isDataEmpty = report.summary.totalBookings == 0 &&
                            report.byDate.isEmpty() &&
                            report.byFilm.isEmpty()

                    if (isDataEmpty) {
                        _uiState.value = SalesReportUiState.Empty
                    } else {
                        _uiState.value = SalesReportUiState.Success(report)
                    }
                } else {
                    val raw = response.errorBody()?.string()
                    val msg = extractErrorMessage(raw, "Failed to load sales report")
                    _uiState.value = SalesReportUiState.Error(msg, isNetworkError = false)
                }
            } catch (e: Exception) {
                val isNetwork = e is IOException || e is UnknownHostException || e is SocketTimeoutException
                val msg = if (isNetwork) {
                    "No internet connection"
                } else {
                    e.message ?: "A connection error occurred"
                }
                _uiState.value = SalesReportUiState.Error(msg, isNetworkError = isNetwork)
            }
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
