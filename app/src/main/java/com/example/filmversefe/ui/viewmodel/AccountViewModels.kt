package com.example.filmversefe.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.api.BlockedUserDto
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.NotificationPreferenceDto
import com.example.filmversefe.data.repository.AccountRepository
import com.example.filmversefe.ui.utils.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ================== Ganti password ==================

data class ChangePasswordUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class ChangePasswordViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()

    fun submit(current: String?, newPassword: String, confirmation: String, hasPassword: Boolean = true) {
        if (_state.value.isLoading) return

        val currentOrNull = current?.takeIf { it.isNotBlank() }

        // Password baru: minimal 6 karakter serta gabungan huruf, angka, dan simbol.
        val passwordProblem = Validators.passwordProblem(newPassword)

        val validationError = when {
            hasPassword && currentOrNull == null -> "Enter your current password."
            passwordProblem != null -> "Cannot continue: $passwordProblem."
            newPassword != confirmation -> "Cannot continue: password confirmation does not match."
            newPassword == currentOrNull -> "New password must be different from the current one."
            else -> null
        }
        if (validationError != null) {
            _state.value = _state.value.copy(error = validationError)
            return
        }

        _state.value = ChangePasswordUiState(isLoading = true)
        viewModelScope.launch {
            repository.changePassword(currentOrNull, newPassword, confirmation)
                .onSuccess { _state.value = ChangePasswordUiState(success = true) }
                .onFailure {
                    _state.value = ChangePasswordUiState(
                        error = it.message ?: "Could not update password."
                    )
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}

// ================== Hapus akun ==================

data class DeleteAccountUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val deleted: Boolean = false
)

class DeleteAccountViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(DeleteAccountUiState())
    val state: StateFlow<DeleteAccountUiState> = _state.asStateFlow()

    fun submit(value: String, hasPassword: Boolean = true) {
        if (value.isBlank()) {
            _state.value = _state.value.copy(
                error = if (hasPassword) {
                    "Enter your password to confirm."
                } else {
                    "Type your account email to confirm."
                }
            )
            return
        }
        if (_state.value.isLoading) return

        _state.value = DeleteAccountUiState(isLoading = true)
        viewModelScope.launch {
            val password = if (hasPassword) value.trim() else null
            val confirmEmail = if (hasPassword) null else value.trim()

            repository.deleteAccount(password, confirmEmail)
                .onSuccess { _state.value = DeleteAccountUiState(deleted = true) }
                .onFailure {
                    _state.value = DeleteAccountUiState(
                        error = it.message ?: "Could not delete account."
                    )
                }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}

// ================== Daftar akun diblokir ==================

data class BlockedAccountsUiState(
    val isLoading: Boolean = false,
    val users: List<BlockedUserDto> = emptyList(),
    val error: String? = null,
    val unblockingId: String? = null
)

class BlockedAccountsViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(BlockedAccountsUiState(isLoading = true))
    val state: StateFlow<BlockedAccountsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.blockedUsers()
                .onSuccess { _state.value = BlockedAccountsUiState(users = it) }
                .onFailure {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Could not load blocked accounts."
                    )
                }
        }
    }

    fun unblock(userId: String) {
        _state.value = _state.value.copy(unblockingId = userId)
        viewModelScope.launch {
            repository.unblock(userId)
                .onSuccess {
                    _state.value = _state.value.copy(
                        users = _state.value.users.filterNot { user -> user.id == userId },
                        unblockingId = null
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        unblockingId = null,
                        error = it.message ?: "Could not unblock this account."
                    )
                }
        }
    }
}

// ================== Preferensi notifikasi ==================

data class NotificationPreferencesUiState(
    val isLoading: Boolean = false,
    val preferences: List<NotificationPreferenceDto> = emptyList(),
    val error: String? = null,
    val saving: Boolean = false
)

class NotificationPreferencesViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationPreferencesUiState(isLoading = true))
    val state: StateFlow<NotificationPreferencesUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            repository.notificationPreferences()
                .onSuccess { _state.value = NotificationPreferencesUiState(preferences = it) }
                .onFailure {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = it.message ?: "Could not load preferences."
                    )
                }
        }
    }

    fun toggle(category: String, enabled: Boolean) {
        val updated = _state.value.preferences.map {
            if (it.category == category) it.copy(enabled = enabled) else it
        }
        _state.value = _state.value.copy(preferences = updated, saving = true)
        viewModelScope.launch {
            repository.updateNotificationPreferences(updated)
                .onSuccess { _state.value = _state.value.copy(preferences = it, saving = false) }
                .onFailure {
                    _state.value = _state.value.copy(
                        saving = false,
                        error = it.message ?: "Could not save preferences."
                    )
                }
        }
    }
}

// ================== Custom lists ==================

data class MyListsUiState(
    val isLoading: Boolean = false,
    val lists: List<CustomListDto> = emptyList(),
    val error: String? = null,
    val isCreating: Boolean = false
)

class MyListsViewModel(
    private val repository: AccountRepository = AccountRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(MyListsUiState(isLoading = true))
    val state: StateFlow<MyListsUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        // Jangan tampilkan skeleton penuh saat refresh diam-diam setelah kembali dari editor.
        val showLoading = _state.value.lists.isEmpty()
        _state.value = _state.value.copy(isLoading = showLoading, error = null)
        viewModelScope.launch {
            repository.myLists()
                .onSuccess { _state.value = MyListsUiState(lists = it) }
                .onFailure {
                    _state.value = MyListsUiState(
                        error = it.message ?: "Could not load your lists."
                    )
                }
        }
    }

    fun createList(name: String, description: String?, isPublic: Boolean) {
        if (name.isBlank()) {
            _state.value = _state.value.copy(error = "Enter a list name.")
            return
        }
        _state.value = _state.value.copy(isCreating = true, error = null)
        viewModelScope.launch {
            repository.createList(name.trim(), description?.trim()?.ifBlank { null }, isPublic)
                .onSuccess { created ->
                    _state.value = _state.value.copy(
                        lists = listOf(created) + _state.value.lists,
                        isCreating = false
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        isCreating = false,
                        error = it.message ?: "Could not create list."
                    )
                }
        }
    }

    fun updateList(id: Int, name: String, description: String?, isPublic: Boolean) {
        if (name.isBlank()) {
            _state.value = _state.value.copy(error = "Enter a list name.")
            return
        }
        viewModelScope.launch {
            repository.updateList(id, name.trim(), description?.trim()?.ifBlank { null }, isPublic)
                .onSuccess { updated ->
                    _state.value = _state.value.copy(
                        lists = _state.value.lists.map { if (it.id == updated.id) updated else it },
                        error = null
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        error = it.message ?: "Could not update list."
                    )
                }
        }
    }

    fun deleteList(id: Int) {
        viewModelScope.launch {
            repository.deleteList(id)
                .onSuccess {
                    _state.value = _state.value.copy(
                        lists = _state.value.lists.filterNot { it.id == id }
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        error = it.message ?: "Could not delete list."
                    )
                }
        }
    }

    fun removeFilm(listId: Int, titleId: String) {
        viewModelScope.launch {
            repository.removeFilmFromList(listId, titleId)
                .onSuccess { updated ->
                    _state.value = _state.value.copy(
                        lists = _state.value.lists.map { if (it.id == updated.id) updated else it }
                    )
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        error = it.message ?: "Could not remove film."
                    )
                }
        }
    }
}
