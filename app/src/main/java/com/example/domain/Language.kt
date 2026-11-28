package com.example.domain

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val bcp47Tag: String,
    val nativeName: String,
    val englishName: String,
    val scriptSample: String
) {
    TELUGU(
        code = "te",
        bcp47Tag = "te-IN",
        nativeName = "తెలుగు",
        englishName = "Telugu",
        scriptSample = "నమస్కారం"
    ),
    HINDI(
        code = "hi",
        bcp47Tag = "hi-IN",
        nativeName = "हिन्दी",
        englishName = "Hindi",
        scriptSample = "नमस्ते"
    ),
    TAMIL(
        code = "ta",
        bcp47Tag = "ta-IN",
        nativeName = "தமிழ்",
        englishName = "Tamil",
        scriptSample = "வணக்கம்"
    ),
    KANNADA(
        code = "kn",
        bcp47Tag = "kn-IN",
        nativeName = "ಕನ್ನಡ",
        englishName = "Kannada",
        scriptSample = "ನಮಸ್ಕಾರ"
    ),
    MALAYALAM(
        code = "ml",
        bcp47Tag = "ml-IN",
        nativeName = "മലയാളം",
        englishName = "Malayalam",
        scriptSample = "നമസ്കാരം"
    ),
    ENGLISH(
        code = "en",
        bcp47Tag = "en-IN",
        nativeName = "English",
        englishName = "English",
        scriptSample = "Hello"
    );

    fun toLocale(): Locale = Locale.forLanguageTag(bcp47Tag)

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code == code } ?: ENGLISH
        }
    }
}

enum class SpeechSpeed(val key: String, val rate: Float) {
    SLOW("slow", 0.75f),
    NORMAL("normal", 0.95f),
    FAST("fast", 1.18f);

    companion object {
        fun fromKey(key: String?): SpeechSpeed {
            return entries.firstOrNull { it.key == key } ?: NORMAL
        }
    }
}
