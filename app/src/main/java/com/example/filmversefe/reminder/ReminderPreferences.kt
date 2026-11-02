package com.example.filmversefe.reminder

import android.content.Context
import android.content.SharedPreferences

data class SavedReminder(
    val filmId: String,
    val title: String,
    val releaseDate: String
)

class ReminderPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("film_reminder_prefs", Context.MODE_PRIVATE)

    fun isReminded(filmId: String): Boolean {
        return prefs.getBoolean("remind_$filmId", false)
    }

    fun saveReminder(filmId: String, title: String, releaseDate: String) {
        val allIds = getRemindedIds().toMutableSet()
        allIds.add(filmId)

        prefs.edit()
            .putBoolean("remind_$filmId", true)
            .putString("title_$filmId", title)
            .putString("release_date_$filmId", releaseDate)
            .putStringSet("all_reminded_ids", allIds)
            .apply()
    }

    fun removeReminder(filmId: String) {
        val allIds = getRemindedIds().toMutableSet()
        allIds.remove(filmId)

        prefs.edit()
            .remove("remind_$filmId")
            .remove("title_$filmId")
            .remove("release_date_$filmId")
            .putStringSet("all_reminded_ids", allIds)
            .apply()
    }

    fun getRemindedIds(): Set<String> {
        return prefs.getStringSet("all_reminded_ids", emptySet()) ?: emptySet()
    }

    fun getAllReminders(): List<SavedReminder> {
        val ids = getRemindedIds()
        return ids.mapNotNull { id ->
            val title = prefs.getString("title_$id", null) ?: return@mapNotNull null
            val releaseDate = prefs.getString("release_date_$id", null) ?: return@mapNotNull null
            SavedReminder(filmId = id, title = title, releaseDate = releaseDate)
        }
    }
}
