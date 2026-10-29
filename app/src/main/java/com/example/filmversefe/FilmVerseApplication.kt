package com.example.filmversefe

import android.app.Application
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences

/**
 * FILMVERSE Application
 */
class FilmVerseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val prefs = UserPreferences(this)
        RetrofitClient.tokenProvider = { prefs.authToken }
    }
}
