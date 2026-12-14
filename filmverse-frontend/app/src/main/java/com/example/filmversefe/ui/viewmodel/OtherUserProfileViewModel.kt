package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.OtherUserProfile
import com.example.filmversefe.data.repository.SocialRepository
import kotlinx.coroutines.launch

class OtherUserProfileViewModel(
    private val repository: SocialRepository = SocialRepository()
) : ViewModel() {

    var profile by mutableStateOf<OtherUserProfile?>(null)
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

    fun loadProfile(userId: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val data = repository.getOtherUserProfile(userId)
                if (data != null) {
                    profile = data
                } else {
                    errorMessage = "Failed to load user profile."
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load profile: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleFollow() {
        val current = profile ?: return
        if (current.isSelf) return

        viewModelScope.launch {
            if (current.isFollowing || current.isRequested) {
                repository.unfollowUser(current.id)
            } else {
                repository.followUser(current.id)
            }
            // Muat ulang agar status following / requested sesuai server
            val refreshed = repository.getOtherUserProfile(current.id)
            if (refreshed != null) {
                profile = refreshed
            }
        }
    }

    fun blockUser(onComplete: () -> Unit = {}) {
        val current = profile ?: return
        viewModelScope.launch {
            val success = repository.blockUser(current.id)
            if (success) {
                toastMessage = "User blocked"
            }
            onComplete()
        }
    }

    fun reportUser(reason: String, onComplete: () -> Unit = {}) {
        val current = profile ?: return
        viewModelScope.launch {
            val success = repository.reportUser(current.id, reason)
            if (success) {
                profile = current.copy(isReported = true)
                toastMessage = "Laporan terkirim"
            }
            onComplete()
        }
    }
}
