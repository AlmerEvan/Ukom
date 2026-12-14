package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.data.repository.SocialRepository
import kotlinx.coroutines.launch

/**
 * ViewModel untuk daftar permintaan follow (akun dengan profil private).
 */
class FollowRequestsViewModel(
    private val repository: SocialRepository = SocialRepository()
) : ViewModel() {

    var requests by mutableStateOf<List<SocialUser>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var toastMessage by mutableStateOf<String?>(null)
        private set

    fun clearToastMessage() {
        toastMessage = null
    }

    fun load() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                requests = repository.getFollowRequests()
            } catch (e: Exception) {
                errorMessage = "Failed to load follow requests: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    /** Muat ulang tanpa spinner penuh (dipakai setelah menerima/menolak permintaan). */
    fun refreshCount(onCount: (Int) -> Unit) {
        viewModelScope.launch {
            onCount(repository.getFollowRequests().size)
        }
    }

    fun respond(user: SocialUser, accept: Boolean) {
        viewModelScope.launch {
            val success = repository.respondFollowRequest(user.id, accept)
            if (success) {
                requests = requests.filterNot { it.id == user.id }
                toastMessage = if (accept) {
                    "Now following ${user.name}"
                } else {
                    "Request from ${user.name} declined"
                }
            } else {
                toastMessage = "Failed to update follow request"
            }
        }
    }
}
