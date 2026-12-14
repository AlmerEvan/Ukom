package com.example.filmversefe.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.CustomListFilmDto
import com.example.filmversefe.data.model.Film
import com.example.filmversefe.data.repository.AccountRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * State editor list (Screen 3 + Screen 4). Satu ViewModel dipakai untuk
 * mode buat dan mode edit, termasuk daftar entri yang bisa diurutkan.
 */
data class ListEditorUiState(
    val listId: Int? = null,
    val name: String = "",
    val description: String = "",
    val isPublic: Boolean = false,
    val entries: List<CustomListFilmDto> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val savedList: CustomListDto? = null,
    val initialName: String = "",
    val initialDescription: String = "",
    val initialPublic: Boolean = false,
    val initialEntries: List<String> = emptyList()
) {
    val isEditing: Boolean get() = listId != null

    val hasChanges: Boolean
        get() = name != initialName ||
            description != initialDescription ||
            isPublic != initialPublic ||
            entries.map { it.titleId } != initialEntries

    val canSave: Boolean
        get() = name.isNotBlank() && !isSaving && (!isEditing || hasChanges)
}

class ListEditorViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ListEditorUiState())
    val state: StateFlow<ListEditorUiState> = _state.asStateFlow()

    private var started = false

    /** Mode buat: formulir kosong. */
    fun startCreate(force: Boolean = false) {
        if (started && !force) return
        started = true
        _state.value = ListEditorUiState()
    }

    /** Mode edit: muat data list dari database. */
    fun startEdit(listId: Int, force: Boolean = false) {
        if (started && !force && _state.value.listId == listId) return
        started = true
        _state.value = ListEditorUiState(listId = listId, isLoading = true)
        viewModelScope.launch {
            repository.listDetail(listId)
                .onSuccess { list -> _state.value = fromList(list) }
                .onFailure {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Could not load lists."
                    )
                }
        }
    }

    private fun fromList(list: CustomListDto): ListEditorUiState {
        val entries = list.films.filter { it.titleId.isNotBlank() }
        return ListEditorUiState(
            listId = list.id,
            name = list.name,
            description = list.description.orEmpty(),
            isPublic = list.isPublic,
            entries = entries,
            isLoading = false,
            initialName = list.name,
            initialDescription = list.description.orEmpty(),
            initialPublic = list.isPublic,
            initialEntries = entries.map { it.titleId }
        )
    }

    fun setName(value: String) {
        _state.value = _state.value.copy(name = value.take(60), error = null)
    }

    fun setDescription(value: String) {
        _state.value = _state.value.copy(description = value.take(500), error = null)
    }

    fun setPublic(value: Boolean) {
        _state.value = _state.value.copy(isPublic = value)
    }

    fun togglePublic() {
        _state.value = _state.value.copy(isPublic = !_state.value.isPublic)
    }

    /** @return false jika film sudah ada di list. */
    fun addFilm(film: Film): Boolean {
        val existing = _state.value.entries
        if (existing.any { it.titleId == film.id }) return false
        val newEntry = CustomListFilmDto(
            titleId = film.id,
            title = film.title,
            posterUrl = film.posterUrl,
            releaseDate = film.releaseDate,
            position = existing.size + 1
        )
        _state.value = _state.value.copy(entries = existing + newEntry)
        return true
    }

    fun removeFilm(titleId: String) {
        val updated = _state.value.entries
            .filterNot { it.titleId == titleId }
            .mapIndexed { index, entry -> entry.copy(position = index + 1) }
        _state.value = _state.value.copy(entries = updated)
    }

    /** Backkan film yang dihapus (Undo) pada posisi semula. */
    fun restoreEntry(entry: CustomListFilmDto, index: Int) {
        if (_state.value.entries.any { it.titleId == entry.titleId }) return
        val entries = _state.value.entries.toMutableList()
        entries.add(index.coerceIn(0, entries.size), entry)
        _state.value = _state.value.copy(
            entries = entries.mapIndexed { i, item -> item.copy(position = i + 1) }
        )
    }

    fun moveEntry(from: Int, to: Int) {
        val entries = _state.value.entries.toMutableList()
        if (from !in entries.indices || to !in entries.indices || from == to) return
        val item = entries.removeAt(from)
        entries.add(to, item)
        _state.value = _state.value.copy(
            entries = entries.mapIndexed { index, entry -> entry.copy(position = index + 1) }
        )
    }

    fun save() {
        val current = _state.value
        if (!current.canSave) {
            _state.value = current.copy(error = "Nama list wajib diisi.")
            return
        }

        _state.value = current.copy(isSaving = true, error = null)
        viewModelScope.launch {
            val entries = current.entries.map { it.titleId }
            val result = if (current.isEditing && current.listId != null) {
                repository.updateList(
                    id = current.listId,
                    name = current.name.trim(),
                    description = current.description.trim().ifBlank { null },
                    isPublic = current.isPublic,
                    entries = entries
                )
            } else {
                repository.createList(
                    name = current.name.trim(),
                    description = current.description.trim().ifBlank { null },
                    isPublic = current.isPublic,
                    entries = entries
                )
            }

            result
                .onSuccess { saved ->
                    _state.value = _state.value.copy(
                        isSaving = false,
                        savedList = saved,
                        listId = saved.id,
                        initialName = saved.name,
                        initialDescription = saved.description.orEmpty(),
                        initialPublic = saved.isPublic,
                        initialEntries = saved.films.map { it.titleId }
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        isSaving = false,
                        error = it.message ?: "Could not save list."
                    )
                }
        }
    }

    fun consumeSaved() {
        _state.value = _state.value.copy(savedList = null)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
