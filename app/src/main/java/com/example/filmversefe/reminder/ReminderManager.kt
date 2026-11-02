package com.example.filmversefe.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.filmversefe.MainActivity
import com.example.filmversefe.R
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeParseException

object ReminderManager {
    const val CHANNEL_ID = "film_reminders_channel"
    const val CHANNEL_NAME = "Film Reminders"
    const val ACTION_FILM_REMINDER = "com.example.filmversefe.ACTION_FILM_REMINDER"
    const val EXTRA_FILM_ID = "extra_film_id"
    const val EXTRA_FILM_TITLE = "extra_film_title"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for upcoming movie releases"
            }
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun scheduleReminder(
        context: Context,
        filmId: String,
        title: String,
        releaseDateStr: String
    ) {
        val prefs = ReminderPreferences(context)
        prefs.saveReminder(filmId, title, releaseDateStr)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, FilmReminderReceiver::class.java).apply {
            action = ACTION_FILM_REMINDER
            putExtra(EXTRA_FILM_ID, filmId)
            putExtra(EXTRA_FILM_TITLE, title)
        }

        val requestCode = filmId.hashCode()
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        var triggerMillis = calculateTriggerMillis(releaseDateStr)
        val now = System.currentTimeMillis()

        // Jika tanggal rilis sudah lewat atau hari ini, picu dalam 5 detik untuk konfirmasi visual
        if (triggerMillis <= now) {
            triggerMillis = now + 5000L
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    pendingIntent
                )
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context, filmId: String) {
        val prefs = ReminderPreferences(context)
        prefs.removeReminder(filmId)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, FilmReminderReceiver::class.java).apply {
            action = ACTION_FILM_REMINDER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            filmId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    fun rescheduleAll(context: Context) {
        createNotificationChannel(context)
        val prefs = ReminderPreferences(context)
        val reminders = prefs.getAllReminders()
        reminders.forEach { reminder ->
            scheduleReminder(context, reminder.filmId, reminder.title, reminder.releaseDate)
        }
    }

    fun showNotification(context: Context, filmId: String, title: String) {
        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
            if (permission != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_FILM_ID, filmId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            filmId.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.logo_filmverse)
            .setContentTitle("Film Released Today: $title")
            .setContentText("$title is now in cinemas. Check showtimes and watch now!")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$title is now playing in cinemas (XXI, CGV, Cinépolis). Check showtimes and don't miss out!")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(filmId.hashCode(), notification)
    }

    private fun calculateTriggerMillis(releaseDateStr: String): Long {
        return try {
            val date = LocalDate.parse(releaseDateStr.take(10))
            // Jadwalkan jam 09:00 pagi pada tanggal rilis
            date.atTime(9, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        } catch (e: DateTimeParseException) {
            System.currentTimeMillis() + 10_000L
        }
    }
}
