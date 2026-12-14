package com.example.filmversefe.data.repository

import com.example.filmversefe.data.api.FilmApiService
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.model.FollowRequestAction
import com.example.filmversefe.data.model.OtherUserProfile
import com.example.filmversefe.data.model.ReportUserRequest
import com.example.filmversefe.data.model.SocialUser

class SocialRepository(
    private val api: FilmApiService = RetrofitClient.getApiService()
) {

    suspend fun getFollowing(userId: String? = null): List<SocialUser> {
        return try {
            val response = api.getFollowingUsers(userId)
            response.users
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getFollowers(userId: String? = null): List<SocialUser> {
        return try {
            val response = api.getFollowerUsers(userId)
            response.users
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun followUser(userId: String): Boolean {
        return try {
            val res = api.followUser(userId)
            res.success
        } catch (e: Exception) {
            false
        }
    }

    suspend fun unfollowUser(userId: String): Boolean {
        return try {
            val res = api.unfollowUser(userId)
            res.success
        } catch (e: Exception) {
            false
        }
    }

    suspend fun toggleFollowing(userId: String, isCurrentlyFollowing: Boolean): Boolean {
        return if (isCurrentlyFollowing) {
            val success = unfollowUser(userId)
            if (success) false else true
        } else {
            val success = followUser(userId)
            if (success) true else false
        }
    }

    suspend fun blockUser(userId: String): Boolean {
        return try {
            val res = api.blockUser(userId)
            res.success
        } catch (e: Exception) {
            false
        }
    }

    suspend fun reportUser(userId: String, reason: String = "Inappropriate content", details: String = ""): Boolean {
        return try {
            val res = api.reportUser(userId, ReportUserRequest(reason = reason, details = details))
            res.success
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getOtherUserProfile(userId: String): OtherUserProfile? {
        return try {
            val res = api.getOtherUserProfile(userId)
            if (res.success) res.user else null
        } catch (e: Exception) {
            null
        }
    }

    /** Permintaan follow yang masih menunggu konfirmasi (akun private). */
    suspend fun getFollowRequests(): List<SocialUser> {
        return try {
            api.getFollowRequests().users
        } catch (e: Exception) {
            emptyList()
        }
    }

    /** Setujui atau tolak permintaan follow. */
    suspend fun respondFollowRequest(userId: String, accept: Boolean): Boolean {
        return try {
            api.respondFollowRequest(
                userId,
                FollowRequestAction(action = if (accept) "accept" else "decline")
            ).success
        } catch (e: Exception) {
            false
        }
    }
}
