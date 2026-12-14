package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.NotificationItem
import com.example.filmversefe.data.repository.FilmRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * ViewModel untuk NotificationScreen dan Unread Badge pada Bottom Bar.
 */
class NotificationViewModel(
    private val repository: FilmRepository
) : ViewModel() {

    var notifications = mutableStateListOf<NotificationItem>()
        private set

    var unreadCount by mutableIntStateOf(0)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isRefreshing by mutableStateOf(false)
        private set

    var isLoadingMore by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var currentPage = 1
    private var hasMorePages = true
    private var recentlyDeletedNotification: NotificationItem? = null
    private var recentlyDeletedIndex: Int = -1

    private var fetchJob: Job? = null

    init {
        loadNotifications()
        fetchUnreadCount()
    }

    fun fetchUnreadCount() {
        viewModelScope.launch {
            unreadCount = repository.getUnreadCount()
        }
    }

    fun loadNotifications(page: Int = 1, isRefresh: Boolean = false) {
        if (isRefresh) {
            isRefreshing = true
        } else if (page == 1) {
            isLoading = true
        } else {
            isLoadingMore = true
        }
        errorMessage = null

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                val response = repository.getNotifications(page = page, perPage = 20)
                if (page == 1) {
                    notifications.clear()
                    notifications.addAll(response.notifications)
                } else {
                    notifications.addAll(response.notifications)
                }
                currentPage = response.currentPage
                hasMorePages = response.currentPage < response.lastPage
                unreadCount = response.unreadCount
            } catch (e: Exception) {
                if (notifications.isEmpty()) {
                    errorMessage = e.message ?: "Failed to load notifications"
                }
            } finally {
                isLoading = false
                isRefreshing = false
                isLoadingMore = false
            }
        }
    }

    fun refresh() {
        loadNotifications(page = 1, isRefresh = true)
    }

    fun loadMore() {
        if (isLoadingMore || !hasMorePages || isLoading || isRefreshing) return
        loadNotifications(page = currentPage + 1)
    }

    fun markAsRead(id: Long) {
        val index = notifications.indexOfFirst { it.id == id }
        if (index != -1 && !notifications[index].isRead) {
            val updated = notifications[index].copy(isRead = true)
            notifications[index] = updated
            if (unreadCount > 0) {
                unreadCount--
            }

            viewModelScope.launch {
                repository.markNotificationRead(id)
            }
        }
    }

    fun markAllAsRead() {
        if (unreadCount == 0) return

        val updatedList = notifications.map { it.copy(isRead = true) }
        notifications.clear()
        notifications.addAll(updatedList)
        unreadCount = 0

        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun deleteNotification(notification: NotificationItem) {
        recentlyDeletedIndex = notifications.indexOfFirst { it.id == notification.id }
        recentlyDeletedNotification = notification
        notifications.remove(notification)

        if (!notification.isRead && unreadCount > 0) {
            unreadCount--
        }

        viewModelScope.launch {
            repository.deleteNotification(notification.id)
        }
    }

    fun deleteAllNotifications() {
        if (notifications.isEmpty()) return

        notifications.clear()
        unreadCount = 0

        viewModelScope.launch {
            repository.deleteAllNotifications()
        }
    }

    fun undoDelete() {
        val item = recentlyDeletedNotification ?: return
        val targetIndex = if (recentlyDeletedIndex in 0..notifications.size) recentlyDeletedIndex else 0
        notifications.add(targetIndex, item)
        if (!item.isRead) {
            unreadCount++
        }
        recentlyDeletedNotification = null
        recentlyDeletedIndex = -1
    }

    fun followUser(userId: String) {
        // Optimistic update for notifications with this actor_id
        notifications.forEachIndexed { index, notif ->
            if (notif.type == "follow" && notif.actorId == userId) {
                notifications[index] = notif.copy(isFollowingBack = true)
            }
        }

        viewModelScope.launch {
            val success = repository.followUser(userId)
            if (!success) {
                // Revert if failed
                notifications.forEachIndexed { index, notif ->
                    if (notif.type == "follow" && notif.actorId == userId) {
                        notifications[index] = notif.copy(isFollowingBack = false)
                    }
                }
            }
        }
    }
}
