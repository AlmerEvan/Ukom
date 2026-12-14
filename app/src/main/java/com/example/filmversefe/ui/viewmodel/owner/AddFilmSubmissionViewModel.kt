package com.example.filmversefe.ui.viewmodel.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CastInput
import com.example.filmversefe.data.api.CatalogFilmItem
import com.example.filmversefe.data.api.CinemaOwnerApiService
import com.example.filmversefe.data.api.CrewInput
import com.example.filmversefe.data.api.FilmSubmissionItem
import com.example.filmversefe.data.api.FormDataResponse
import com.example.filmversefe.data.api.GenreItem
import com.example.filmversefe.data.api.PersonItem
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.SubmitFilmRequest
import com.example.filmversefe.data.api.SubmitNewFilmRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ===================== UI States =====================

sealed interface FormDataState {
    data object Loading : FormDataState
    data class Success(val genres: List<GenreItem>, val people: List<PersonItem>) : FormDataState
    data class Error(val message: String) : FormDataState
}

/** Hasil pencarian katalog film yang sudah terverifikasi admin. */
sealed interface CatalogUiState {
    data object Idle : CatalogUiState
    data object Loading : CatalogUiState
    data class Success(val films: List<CatalogFilmItem>) : CatalogUiState
    data class Error(val message: String) : CatalogUiState
}

sealed interface SubmitUiState {
    data object Idle : SubmitUiState
    data object Loading : SubmitUiState
    data class Success(val item: FilmSubmissionItem) : SubmitUiState
    data class Error(val message: String) : SubmitUiState
}

data class CastInputUi(
    val personId: String,
    val name: String,
    val character: String = ""
)

data class CrewInputUi(
    val personId: String,
    val name: String,
    val job: String
)

// ===================== ViewModel =====================

class AddFilmSubmissionViewModel : ViewModel() {

    private val api: CinemaOwnerApiService by lazy { RetrofitClient.getCinemaOwnerApiService() }

    private val _formDataState = MutableStateFlow<FormDataState>(FormDataState.Loading)
    val formDataState: StateFlow<FormDataState> = _formDataState.asStateFlow()

    private val _castList = MutableStateFlow<List<CastInputUi>>(emptyList())
    val castList: StateFlow<List<CastInputUi>> = _castList.asStateFlow()

    private val _crewList = MutableStateFlow<List<CrewInputUi>>(emptyList())
    val crewList: StateFlow<List<CrewInputUi>> = _crewList.asStateFlow()

    private val _submitState = MutableStateFlow<SubmitUiState>(SubmitUiState.Idle)
    val submitState: StateFlow<SubmitUiState> = _submitState.asStateFlow()

    private val _catalogState = MutableStateFlow<CatalogUiState>(CatalogUiState.Idle)
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    private val _catalogQuery = MutableStateFlow("")
    val catalogQuery: StateFlow<String> = _catalogQuery.asStateFlow()

    init {
        loadFormData()
        loadCatalog()
    }

    /**
     * Cari film yang sudah ada di katalog (sudah diverifikasi admin).
     * Ini jalur utama: data film tidak diduplikasi.
     */
    fun loadCatalog(query: String? = null) {
        if (query != null) {
            _catalogQuery.value = query
        }

        viewModelScope.launch {
            _catalogState.value = CatalogUiState.Loading
            try {
                val response = api.getCatalog(_catalogQuery.value.trim().ifBlank { null })
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    _catalogState.value = CatalogUiState.Success(body)
                } else {
                    _catalogState.value = CatalogUiState.Error("Failed to load film catalog: ${response.code()}")
                }
            } catch (e: Exception) {
                _catalogState.value = CatalogUiState.Error("No internet connection")
            }
        }
    }

    /** Ajukan film yang sudah ada di katalog untuk bioskop ini. */
    fun submitCatalogFilm(titleId: String) {
        if (_submitState.value is SubmitUiState.Loading) return

        viewModelScope.launch {
            _submitState.value = SubmitUiState.Loading
            try {
                val response = api.submitExistingFilm(SubmitFilmRequest(titleId = titleId))
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    _submitState.value = SubmitUiState.Success(body)
                } else {
                    _submitState.value = SubmitUiState.Error(extractErrorMessage(response.errorBody()?.string()))
                }
            } catch (e: Exception) {
                _submitState.value = SubmitUiState.Error("An error occurred. Please check your internet connection.")
            }
        }
    }

    private fun extractErrorMessage(raw: String?): String {
        if (raw.isNullOrBlank()) return "Failed to submit film"

        return try {
            val json = org.json.JSONObject(raw)
            json.optString("message").ifBlank { "Failed to submit film" }
        } catch (_: Exception) {
            "Failed to submit film"
        }
    }

    fun loadFormData() {
        viewModelScope.launch {
            _formDataState.value = FormDataState.Loading
            try {
                val response = api.getFormData()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    _formDataState.value = FormDataState.Success(
                        genres = body.genres,
                        people = body.people
                    )
                } else {
                    _formDataState.value = FormDataState.Error("Failed to load form data: ${response.code()}")
                }
            } catch (e: Exception) {
                _formDataState.value = FormDataState.Error("No internet connection")
            }
        }
    }

    fun addCast(personId: String, name: String, character: String) {
        _castList.value = _castList.value + CastInputUi(personId, name, character)
    }

    fun removeCast(index: Int) {
        _castList.value = _castList.value.toMutableList().also { it.removeAt(index) }
    }

    fun addCrew(personId: String, name: String, job: String) {
        _crewList.value = _crewList.value + CrewInputUi(personId, name, job)
    }

    fun removeCrew(index: Int) {
        _crewList.value = _crewList.value.toMutableList().also { it.removeAt(index) }
    }

    fun resetSubmitState() {
        _submitState.value = SubmitUiState.Idle
    }

    /**
     * Ajukan JUDUL BARU. Hanya judul yang wajib — detail lain opsional,
     * sisanya dilengkapi admin sebelum film diverifikasi.
     */
    fun submit(
        title: String,
        synopsis: String? = null,
        releaseDate: String? = null,
        duration: Int? = null,
        posterUrl: String? = null,
        trailerUrl: String? = null,
        genres: List<Int> = emptyList(),
        backdropUrl: String? = null
    ) {
        viewModelScope.launch {
            _submitState.value = SubmitUiState.Loading
            try {
                val request = SubmitNewFilmRequest(
                    title       = title,
                    synopsis    = synopsis,
                    releaseDate = releaseDate,
                    duration    = duration,
                    posterUrl   = posterUrl?.ifBlank { null },
                    backdropUrl = backdropUrl?.ifBlank { null },
                    trailerUrl  = trailerUrl?.ifBlank { null },
                    genres      = genres,
                    cast        = _castList.value.mapIndexed { i, c ->
                        CastInput(personId = c.personId, character = c.character.ifBlank { null }, order = i + 1)
                    },
                    crew        = _crewList.value.mapIndexed { i, c ->
                        CrewInput(personId = c.personId, job = c.job, order = i + 1)
                    }
                )
                val response = api.submitNewFilm(request)
                if (response.isSuccessful && response.body() != null) {
                    _submitState.value = SubmitUiState.Success(response.body()!!)
                } else {
                    val errMsg = if (response.code() == 422) {
                        extractErrorMessage(response.errorBody()?.string())
                    } else {
                        "Failed to submit film: ${response.code()}"
                    }
                    _submitState.value = SubmitUiState.Error(errMsg)
                }
            } catch (e: Exception) {
                _submitState.value = SubmitUiState.Error("An error occurred. Please check your internet connection.")
            }
        }
    }
}
