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
 * ViewModel untuk FollowingScreen dan FollowerScreen
 */
class SocialViewModel(
    private val repository: SocialRepository = SocialRepository()
) : ViewModel() {

    var followingList by mutableStateOf<List<SocialUser>>(emptyList())
        private set

    var followersList by mutableStateOf<List<SocialUser>>(emptyList())
        private set

    var isFollowingLoading by mutableStateOf(false)
        private set

    var isFollowersLoading by mutableStateOf(false)
        private set

    var followingErrorMessage by mutableStateOf<String?>(null)
        private set

    var followersErrorMessage by mutableStateOf<String?>(null)
        private set

    var toastMessage by mutableStateOf<String?>(null)
        private set

    fun clearToastMessage() {
        toastMessage = null
    }

    fun loadFollowing(targetUserId: String? = null) {
        viewModelScope.launch {
            isFollowingLoading = true
            followingErrorMessage = null
            try {
                followingList = repository.getFollowing(targetUserId)
            } catch (e: Exception) {
                followingErrorMessage = "Failed to load following: ${e.message}"
            } finally {
                isFollowingLoading = false
            }
        }
    }

    fun loadFollowers(targetUserId: String? = null) {
        viewModelScope.launch {
            isFollowersLoading = true
            followersErrorMessage = null
            try {
                followersList = repository.getFollowers(targetUserId)
            } catch (e: Exception) {
                followersErrorMessage = "Failed to load followers: ${e.message}"
            } finally {
                isFollowersLoading = false
            }
        }
    }

    fun toggleFollow(targetUser: SocialUser, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val isNowFollowing = repository.toggleFollowing(targetUser.id, targetUser.isFollowing)
            followingList = followingList.map {
                if (it.id == targetUser.id) it.copy(isFollowing = isNowFollowing) else it
            }
            followersList = followersList.map {
                if (it.id == targetUser.id) it.copy(isFollowing = isNowFollowing) else it
            }
            toastMessage = if (isNowFollowing) "Following ${targetUser.name}" else "Unfollowed ${targetUser.name}"
            onComplete(isNowFollowing)
        }
    }

    fun followUser(targetUser: SocialUser, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val success = repository.followUser(targetUser.id)
            if (success) {
                // Update following list & followers list
                followingList = followingList.map {
                    if (it.id == targetUser.id) it.copy(isFollowing = true) else it
                }
                followersList = followersList.map {
                    if (it.id == targetUser.id) it.copy(isFollowing = true) else it
                }
                toastMessage = "Following ${targetUser.name}"
            }
            onComplete()
        }
    }

    fun blockUser(userId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val success = repository.blockUser(userId)
            if (success) {
                // Bidirectional removal: remove blocked user from both following and followers list
                followingList = followingList.filter { it.id != userId }
                followersList = followersList.filter { it.id != userId }
                toastMessage = "User blocked"
            }
            onComplete()
        }
    }

    fun reportUser(userId: String, reason: String, details: String = "", onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val success = repository.reportUser(userId, reason, details)
            if (success) {
                followingList = followingList.map {
                    if (it.id == userId) it.copy(isReported = true) else it
                }
                followersList = followersList.map {
                    if (it.id == userId) it.copy(isReported = true) else it
                }
                toastMessage = "Laporan terkirim"
            }
            onComplete()
        }
    }
}
