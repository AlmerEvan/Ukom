package com.example.filmversefe.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Logo teks FILMVERSE.
 *
 * Menggantikan logo gambar: "Film" memakai font tebal (Bold) dan "Verse"
 * memakai font tipis (Light) dalam satu baris tanpa spasi, meniru gaya logo
 * referensi FILMVERSE.
 *
 * Font memakai [FontFamily.SansSerif] (sans-serif geometris bawaan platform)
 * supaya tidak menambah dependensi font baru pada project ini.
 *
 * @param modifier Modifier untuk kustomisasi layout
 * @param fontSize Ukuran teks logo
 * @param color Warna teks logo
 */
@Composable
fun FilmVerseLogo(
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 44.sp,
    color: Color = Color.White
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("Film")
            }
            withStyle(SpanStyle(fontWeight = FontWeight.Light)) {
                append("Verse")
            }
        },
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        lineHeight = fontSize * 1.05f,
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.5).sp,
        softWrap = false
    )
}
