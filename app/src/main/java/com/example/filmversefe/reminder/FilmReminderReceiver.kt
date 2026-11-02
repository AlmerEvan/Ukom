package com.example.filmversefe.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class FilmReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return

        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON" -> {
                // Perangkat restart, jadwalkan ulang seluruh alarm dari database/preferences lokal
                ReminderManager.rescheduleAll(context)
            }

            ReminderManager.ACTION_FILM_REMINDER -> {
                val filmId = intent.getStringExtra(ReminderManager.EXTRA_FILM_ID) ?: return
                val title = intent.getStringExtra(ReminderManager.EXTRA_FILM_TITLE) ?: "Film Terbaru"
                ReminderManager.showNotification(context, filmId, title)
            }
        }
    }
}
