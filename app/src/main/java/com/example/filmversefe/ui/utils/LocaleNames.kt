package com.example.filmversefe.ui.utils

/**
 * Pemetaan kode bahasa & negara (ISO) menjadi nama lengkap.
 *
 * Dipakai pada tab "Details" agar yang ditampilkan adalah "English"
 * (bukan "en") dan "United States" (bukan "US").
 */
object LocaleNames {

    private val LANGUAGE_NAMES: Map<String, String> = mapOf(
        "en" to "English",
        "id" to "Indonesian",
        "ms" to "Malay",
        "ja" to "Japanese",
        "ko" to "Korean",
        "zh" to "Chinese",
        "fr" to "French",
        "de" to "German",
        "es" to "Spanish",
        "it" to "Italian",
        "pt" to "Portuguese",
        "ru" to "Russian",
        "uk" to "Ukrainian",
        "hi" to "Hindi",
        "th" to "Thai",
        "vi" to "Vietnamese",
        "nl" to "Dutch",
        "sv" to "Swedish",
        "da" to "Danish",
        "no" to "Norwegian",
        "fi" to "Finnish",
        "pl" to "Polish",
        "tr" to "Turkish",
        "ar" to "Arabic",
        "he" to "Hebrew",
        "ta" to "Tamil",
        "te" to "Telugu",
        "cs" to "Czech",
        "el" to "Greek",
        "hu" to "Hungarian",
        "ro" to "Romanian",
        "ca" to "Catalan"
    )

    private val COUNTRY_NAMES: Map<String, String> = mapOf(
        "US" to "United States",
        "ID" to "Indonesia",
        "GB" to "United Kingdom",
        "FR" to "France",
        "DE" to "Germany",
        "JP" to "Japan",
        "KR" to "South Korea",
        "CN" to "China",
        "TW" to "Taiwan",
        "HK" to "Hong Kong",
        "IN" to "India",
        "AU" to "Australia",
        "CA" to "Canada",
        "BR" to "Brazil",
        "MX" to "Mexico",
        "ES" to "Spain",
        "IT" to "Italy",
        "NL" to "Netherlands",
        "SE" to "Sweden",
        "NO" to "Norway",
        "DK" to "Denmark",
        "FI" to "Finland",
        "RU" to "Russia",
        "TH" to "Thailand",
        "VN" to "Vietnam",
        "MY" to "Malaysia",
        "SG" to "Singapore",
        "PH" to "Philippines",
        "NZ" to "New Zealand",
        "PT" to "Portugal",
        "PL" to "Poland",
        "TR" to "Turkey",
        "ZA" to "South Africa",
        "AR" to "Argentina",
        "IE" to "Ireland",
        "BE" to "Belgium",
        "AT" to "Austria",
        "CH" to "Switzerland",
        "CZ" to "Czechia",
        "GR" to "Greece",
        "HU" to "Hungary"
    )

    /**
     * Nama lengkap bahasa dari kode ISO 639-1 (contoh: "en" -> "English").
     */
    fun languageName(code: String?): String {
        if (code.isNullOrBlank()) return ""
        return LANGUAGE_NAMES[code.trim().lowercase()] ?: code.trim().uppercase()
    }

    /**
     * Nama lengkap negara dari kode ISO 3166-1 (contoh: "US" -> "United States").
     */
    fun countryName(code: String?): String {
        if (code.isNullOrBlank()) return ""
        val key = code.trim().uppercase()
        return COUNTRY_NAMES[key] ?: key
    }
}
