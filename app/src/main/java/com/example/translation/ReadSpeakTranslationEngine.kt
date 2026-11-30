package com.example.translation

import com.example.domain.AppLanguage
import org.json.JSONObject

/**
 * Result of deterministic script-based source language detection for Read & Speak.
 */
sealed interface DetectedSourceLanguage {
    data class Known(val language: AppLanguage) : DetectedSourceLanguage
    data object Neutral : DetectedSourceLanguage
    data object UnsupportedScript : DetectedSourceLanguage
}

/**
 * Deterministic, zero-latency, offline script detector covering Maatalu's 6 distinct scripts
 * (Latin/English, Telugu, Devanagari/Hindi, Tamil, Kannada, Malayalam).
 * Returns [DetectedSourceLanguage.UnsupportedScript] if letters belong only to unsupported scripts
 * (e.g., Cyrillic, Arabic, CJK) so Read & Speak can fail honestly instead of guessing.
 */
object ScriptLanguageDetector {

    fun detect(text: String): DetectedSourceLanguage {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return DetectedSourceLanguage.Neutral

        var englishCount = 0
        var teluguCount = 0
        var hindiCount = 0
        var tamilCount = 0
        var kannadaCount = 0
        var malayalamCount = 0
        var otherLetterCount = 0

        for (ch in cleaned) {
            val code = ch.code
            when {
                code in 0x0C00..0x0C7F -> teluguCount++
                code in 0x0900..0x097F -> hindiCount++
                code in 0x0B80..0x0BFF -> tamilCount++
                code in 0x0C80..0x0CFF -> kannadaCount++
                code in 0x0D00..0x0D7F -> malayalamCount++
                ch in 'A'..'Z' || ch in 'a'..'z' || code in 0x00C0..0x024F -> englishCount++
                ch.isLetter() -> otherLetterCount++
            }
        }

        val counts = listOf(
            AppLanguage.TELUGU to teluguCount,
            AppLanguage.HINDI to hindiCount,
            AppLanguage.TAMIL to tamilCount,
            AppLanguage.KANNADA to kannadaCount,
            AppLanguage.MALAYALAM to malayalamCount,
            AppLanguage.ENGLISH to englishCount
        )

        val best = counts.maxByOrNull { it.second }
        val totalSupported = counts.sumOf { it.second }

        if (totalSupported == 0) {
            return if (otherLetterCount > 0) {
                DetectedSourceLanguage.UnsupportedScript
            } else {
                DetectedSourceLanguage.Neutral
            }
        }

        if (otherLetterCount > totalSupported * 2) {
            return DetectedSourceLanguage.UnsupportedScript
        }

        return if (best != null && best.second > 0) {
            DetectedSourceLanguage.Known(best.first)
        } else {
            DetectedSourceLanguage.Neutral
        }
    }
}

/**
 * Splits long passages into ordered paragraph/sentence chunks that remain safe for both
 * on-device ML Kit translation and online MT chunk size limits, preserving paragraph breaks
 * and exact sentence order.
 */
object TranslationTextChunker {

    data class TextParagraphChunks(
        val chunks: List<String>
    )

    fun splitPreservingParagraphs(text: String, maxChunkChars: Int = 320): List<TextParagraphChunks> {
        val normalized = text.trim()
        if (normalized.isEmpty()) return emptyList()
        val limit = maxChunkChars.coerceAtLeast(40)

        val paragraphs = normalized
            .split(Regex("\\r?\\n+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        return paragraphs.map { paragraph ->
            TextParagraphChunks(splitSingleParagraph(paragraph, limit))
        }
    }

    fun splitFlat(text: String, maxChunkChars: Int = 320): List<String> {
        return splitPreservingParagraphs(text, maxChunkChars).flatMap { it.chunks }
    }

    private fun splitSingleParagraph(paragraph: String, maxChunkChars: Int): List<String> {
        if (paragraph.length <= maxChunkChars) return listOf(paragraph)

        val sentences = paragraph
            .split(Regex("(?<=[.!?।])\\s+"))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val result = mutableListOf<String>()
        val buffer = StringBuilder()

        for (sentence in sentences) {
            if (sentence.length > maxChunkChars) {
                if (buffer.isNotEmpty()) {
                    result.add(buffer.toString().trim())
                    buffer.clear()
                }
                result.addAll(splitOversizedSentence(sentence, maxChunkChars))
            } else if (buffer.isEmpty()) {
                buffer.append(sentence)
            } else if (buffer.length + 1 + sentence.length <= maxChunkChars) {
                buffer.append(' ').append(sentence)
            } else {
                result.add(buffer.toString().trim())
                buffer.clear()
                buffer.append(sentence)
            }
        }

        if (buffer.isNotEmpty()) {
            result.add(buffer.toString().trim())
        }

        return result.ifEmpty { listOf(paragraph.take(maxChunkChars)) }
    }

    private fun splitOversizedSentence(sentence: String, maxChunkChars: Int): List<String> {
        val words = sentence.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val chunks = mutableListOf<String>()
        val current = StringBuilder()

        for (word in words) {
            if (word.length > maxChunkChars) {
                if (current.isNotEmpty()) {
                    chunks.add(current.toString().trim())
                    current.clear()
                }
                var start = 0
                while (start < word.length) {
                    val end = (start + maxChunkChars).coerceAtMost(word.length)
                    chunks.add(word.substring(start, end))
                    start = end
                }
            } else if (current.isEmpty()) {
                current.append(word)
            } else if (current.length + 1 + word.length <= maxChunkChars) {
                current.append(' ').append(word)
            } else {
                chunks.add(current.toString().trim())
                current.clear()
                current.append(word)
            }
        }

        if (current.isNotEmpty()) {
            chunks.add(current.toString().trim())
        }
        return chunks
    }
}

enum class TranslationEngineKind {
    NO_TRANSLATION_NEEDED,
    ON_DEVICE_MLKIT,
    ONLINE_MYMEMORY
}

enum class TranslationModelAvailability {
    NOT_NEEDED,
    READY_OFFLINE,
    NOT_DOWNLOADED,
    DOWNLOADING,
    ONLINE_REQUIRED,
    UNSUPPORTED
}

sealed interface ReadSpeakTranslationProgress {
    data object CheckingModel : ReadSpeakTranslationProgress
    data class DownloadingModel(val languages: List<AppLanguage>) : ReadSpeakTranslationProgress
    data class Translating(val completedChunks: Int, val totalChunks: Int) : ReadSpeakTranslationProgress
}

sealed interface ReadSpeakTranslationResult {
    data class Success(
        val originalText: String,
        val translatedText: String,
        val sourceLanguage: AppLanguage,
        val targetLanguage: AppLanguage,
        val engineKind: TranslationEngineKind
    ) : ReadSpeakTranslationResult

    data class OfflineModelRequired(
        val missingLanguages: List<AppLanguage>
    ) : ReadSpeakTranslationResult

    data class NetworkRequiredForLanguage(
        val language: AppLanguage
    ) : ReadSpeakTranslationResult

    data class UnsupportedLanguage(
        val language: AppLanguage?
    ) : ReadSpeakTranslationResult

    data class ModelDownloadFailed(
        val languages: List<AppLanguage>,
        val detail: String? = null
    ) : ReadSpeakTranslationResult

    data class TranslationFailed(
        val targetLanguage: AppLanguage,
        val detail: String? = null
    ) : ReadSpeakTranslationResult
}

/**
 * Genuine non-AI translation engine contract for Read & Speak.
 * Never returns simulated/hardcoded sentence dictionaries or silent English fallbacks.
 */
interface ReadSpeakTranslator {
    suspend fun checkAvailability(
        sourceLanguage: AppLanguage?,
        targetLanguage: AppLanguage
    ): TranslationModelAvailability

    suspend fun translate(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        onProgress: (ReadSpeakTranslationProgress) -> Unit = {}
    ): ReadSpeakTranslationResult

    fun engineKindFor(sourceLanguage: AppLanguage?, targetLanguage: AppLanguage): TranslationEngineKind

    fun close() {}
}

/**
 * Pure parser for MyMemory public translation API JSON responses (used solely for Malayalam pairs
 * because Google ML Kit On-Device Translation does not ship a Malayalam model).
 */
object MyMemoryResponseParser {

    sealed interface ParseOutcome {
        data class Translated(val text: String) : ParseOutcome
        data class Failed(val reason: String) : ParseOutcome
    }

    fun parse(rawJson: String): ParseOutcome {
        return runCatching {
            val root = JSONObject(rawJson)
            val status = root.optInt("responseStatus", root.optString("responseStatus").toIntOrNull() ?: 0)
            if (status != 200) {
                val details = root.optString("responseDetails").ifBlank { "HTTP/API status $status" }
                return@runCatching ParseOutcome.Failed(details)
            }
            if (root.optBoolean("quotaFinished", false)) {
                return@runCatching ParseOutcome.Failed("Daily public translation quota reached")
            }
            val responseData = root.optJSONObject("responseData")
                ?: return@runCatching ParseOutcome.Failed("Missing responseData")
            val translatedRaw = responseData.optString("translatedText").trim()
            if (translatedRaw.isEmpty()) {
                return@runCatching ParseOutcome.Failed("Empty translation returned")
            }
            val upper = translatedRaw.uppercase()
            if (upper.startsWith("MYMEMORY WARNING") ||
                upper.startsWith("INVALID LANGUAGE PAIR") ||
                upper.startsWith("QUERY LENGTH LIMIT")
            ) {
                return@runCatching ParseOutcome.Failed(translatedRaw)
            }
            ParseOutcome.Translated(decodeBasicHtmlEntities(translatedRaw))
        }.getOrElse { error ->
            ParseOutcome.Failed(error.message ?: "Invalid translation response")
        }
    }

    private fun decodeBasicHtmlEntities(input: String): String {
        return input
            .replace("&#39;", "'")
            .replace("&#x27;", "'")
            .replace("&apos;", "'")
            .replace("&quot;", "\"")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")
    }
}
