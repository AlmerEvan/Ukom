package com.example.filmversefe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.filmversefe.ui.navigation.FilmVerseNavHost
import com.example.filmversefe.ui.theme.FilmVerseFeTheme

/**
 * Main Activity untuk FILMVERSE
 *
 * Entry point aplikasi
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FilmVerseFeTheme {
                FilmVerseNavHost(context = this@MainActivity)
            }
        }
    }
}