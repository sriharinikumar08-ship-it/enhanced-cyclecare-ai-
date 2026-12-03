package com.simats.enhancedcyclecareai.domain.guidance

import java.util.Locale

data class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val bcp47Tag: String,
    val locale: Locale
) {
    val fullLabel: String get() = if (displayName.equals(nativeName, ignoreCase = true)) displayName else "$displayName ($nativeName)"
}

object LanguageCatalog {

    val defaultLanguage = AppLanguage(
        code = "en",
        displayName = "English",
        nativeName = "English",
        bcp47Tag = "en-IN",
        locale = Locale("en", "IN")
    )

    val supportedLanguages: List<AppLanguage> = listOf(
        defaultLanguage,
        AppLanguage("en-US", "English (US)", "English (US)", "en-US", Locale.US),
        AppLanguage("ta", "Tamil", "தமிழ்", "ta-IN", Locale("ta", "IN")),
        AppLanguage("hi", "Hindi", "हिन्दी", "hi-IN", Locale("hi", "IN")),
        AppLanguage("te", "Telugu", "తెలుగు", "te-IN", Locale("te", "IN")),
        AppLanguage("kn", "Kannada", "ಕನ್ನಡ", "kn-IN", Locale("kn", "IN")),
        AppLanguage("ml", "Malayalam", "മലയാളം", "ml-IN", Locale("ml", "IN")),
        AppLanguage("bn", "Bengali", "বাংলা", "bn-IN", Locale("bn", "IN")),
        AppLanguage("mr", "Marathi", "मराठी", "mr-IN", Locale("mr", "IN")),
        AppLanguage("gu", "Gujarati", "ગુજરાતી", "gu-IN", Locale("gu", "IN")),
        AppLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ", "pa-IN", Locale("pa", "IN")),
        AppLanguage("ur", "Urdu", "اردو", "ur-PK", Locale("ur", "PK")),
        AppLanguage("or", "Odia", "ଓଡ଼ିଆ", "or-IN", Locale("or", "IN")),
        AppLanguage("as", "Assamese", "অসমীয়া", "as-IN", Locale("as", "IN")),
        AppLanguage("es", "Spanish", "Español", "es-ES", Locale("es", "ES")),
        AppLanguage("fr", "French", "Français", "fr-FR", Locale.FRENCH),
        AppLanguage("de", "German", "Deutsch", "de-DE", Locale.GERMAN),
        AppLanguage("ar", "Arabic", "العربية", "ar-SA", Locale("ar", "SA")),
        AppLanguage("pt", "Portuguese", "Português", "pt-BR", Locale("pt", "BR")),
        AppLanguage("zh", "Chinese", "中文", "zh-CN", Locale.SIMPLIFIED_CHINESE),
        AppLanguage("ja", "Japanese", "日本語", "ja-JP", Locale.JAPANESE),
        AppLanguage("ko", "Korean", "한국어", "ko-KR", Locale.KOREAN)
    )

    fun findByCode(code: String?): AppLanguage {
        if (code.isNullOrBlank()) return defaultLanguage
        val clean = code.trim().lowercase(Locale.ENGLISH)
        return supportedLanguages.firstOrNull {
            it.code.equals(clean, ignoreCase = true) || it.bcp47Tag.lowercase(Locale.ENGLISH).startsWith(clean)
        } ?: defaultLanguage
    }

    /**
     * Inspects Unicode characters in the input text to detect native script language on-device.
     */
    fun detectLanguage(text: String): AppLanguage? {
        if (text.isBlank()) return null
        for (ch in text) {
            val codePoint = ch.code
            // Tamil
            if (codePoint in 0x0B80..0x0BFF) return findByCode("ta")
            // Telugu
            if (codePoint in 0x0C00..0x0C7F) return findByCode("te")
            // Kannada
            if (codePoint in 0x0C80..0x0CFF) return findByCode("kn")
            // Malayalam
            if (codePoint in 0x0D00..0x0D7F) return findByCode("ml")
            // Devanagari (Hindi/Marathi)
            if (codePoint in 0x0900..0x097F) return findByCode("hi")
            // Bengali / Assamese
            if (codePoint in 0x0980..0x09FF) return findByCode("bn")
            // Gujarati
            if (codePoint in 0x0A80..0x0AFF) return findByCode("gu")
            // Gurmukhi (Punjabi)
            if (codePoint in 0x0A00..0x0A7F) return findByCode("pa")
            // Odia
            if (codePoint in 0x0B00..0x0B7F) return findByCode("or")
            // Arabic / Urdu
            if (codePoint in 0x0600..0x06FF) return findByCode("ar")
            // Japanese
            if (codePoint in 0x3040..0x30FF) return findByCode("ja")
            // Korean
            if (codePoint in 0xAC00..0xD7AF) return findByCode("ko")
            // Chinese
            if (codePoint in 0x4E00..0x9FFF) return findByCode("zh")
        }
        return null
    }
}
