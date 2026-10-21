package com.example.filmversefe.ui.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

/**
 * Pembuka tautan eksternal (web / aplikasi pihak ketiga).
 *
 * Tautan selalu berupa URL https agar Android membuka aplikasi yang
 * terpasang (app link) bila tersedia, dan membuka browser bila tidak.
 */
object ExternalLinkLauncher {

    /**
     * Membuka [url] di aplikasi terkait atau browser.
     *
     * @return true bila berhasil dibuka, false bila tidak ada handler
     */
    fun open(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
                // Mode external application: tidak dibuka di dalam app kita
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: Exception) {
            false
        }
    }
}
