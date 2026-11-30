package com.example.translation

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.domain.AppLanguage
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ConcurrentHashMap

/**
 * Genuine, non-AI, zero-API-key Read & Speak translator for Maatalu Stage 2:
 *
 * 1. **Google ML Kit On-Device Translation (`com.google.mlkit:translate`)** handles all pairs
 *    among English (`en`), Telugu (`te`), Hindi (`hi`), Tamil (`ta`), and Kannada (`kn`).
 *    Models (~30 MB each) download once on demand and translate completely offline thereafter.
 * 2. **MyMemory Public Keyless Machine Translation API** handles pairs involving Malayalam (`ml`),
 *    because Google ML Kit On-Device Translation does not include a Malayalam model.
 *    Malayalam translation requires an active internet connection and honestly reports when offline.
 *
 * Neither path uses generative AI, Gemini, LLMs, API keys, or hardcoded sentence dictionaries.
 */
class HybridReadSpeakTranslator(
    private val context: Context
) : ReadSpeakTranslator {

    private val clientCache = ConcurrentHashMap<Pair<String, String>, Translator>()

    override fun engineKindFor(
        sourceLanguage: AppLanguage?,
        targetLanguage: AppLanguage
    ): TranslationEngineKind {
        if (sourceLanguage == null || sourceLanguage == targetLanguage) {
            return TranslationEngineKind.NO_TRANSLATION_NEEDED
        }
        return if (supportsMlKitOnDevice(sourceLanguage) && supportsMlKitOnDevice(targetLanguage)) {
            TranslationEngineKind.ON_DEVICE_MLKIT
        } else {
            TranslationEngineKind.ONLINE_MYMEMORY
        }
    }

    override suspend fun checkAvailability(
        sourceLanguage: AppLanguage?,
        targetLanguage: AppLanguage
    ): TranslationModelAvailability {
        if (sourceLanguage == null || sourceLanguage == targetLanguage) {
            return TranslationModelAvailability.NOT_NEEDED
        }
        if (!supportsMlKitOnDevice(sourceLanguage) || !supportsMlKitOnDevice(targetLanguage)) {
            return TranslationModelAvailability.ONLINE_REQUIRED
        }

        return withContext(Dispatchers.IO) {
            runCatching {
                val missing = findMissingMlKitModels(sourceLanguage, targetLanguage)
                if (missing.isEmpty()) {
                    TranslationModelAvailability.READY_OFFLINE
                } else {
                    TranslationModelAvailability.NOT_DOWNLOADED
                }
            }.getOrDefault(TranslationModelAvailability.NOT_DOWNLOADED)
        }
    }

    override suspend fun translate(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        onProgress: (ReadSpeakTranslationProgress) -> Unit
    ): ReadSpeakTranslationResult {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) {
            return ReadSpeakTranslationResult.TranslationFailed(targetLanguage, "Empty text")
        }
        if (sourceLanguage == targetLanguage) {
            return ReadSpeakTranslationResult.Success(
                originalText = cleaned,
                translatedText = cleaned,
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                engineKind = TranslationEngineKind.NO_TRANSLATION_NEEDED
            )
        }

        return if (supportsMlKitOnDevice(sourceLanguage) && supportsMlKitOnDevice(targetLanguage)) {
            translateWithMlKit(cleaned, sourceLanguage, targetLanguage, onProgress)
        } else {
            translateWithMyMemory(cleaned, sourceLanguage, targetLanguage, onProgress)
        }
    }

    private suspend fun translateWithMlKit(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        onProgress: (ReadSpeakTranslationProgress) -> Unit
    ): ReadSpeakTranslationResult {
        val srcTag = toMlKitLanguageCode(sourceLanguage)
            ?: return ReadSpeakTranslationResult.UnsupportedLanguage(sourceLanguage)
        val tgtTag = toMlKitLanguageCode(targetLanguage)
            ?: return ReadSpeakTranslationResult.UnsupportedLanguage(targetLanguage)

        return try {
            onProgress(ReadSpeakTranslationProgress.CheckingModel)
            currentCoroutineContext().ensureActive()

            val missingLanguages = withContext(Dispatchers.IO) {
                findMissingMlKitModels(sourceLanguage, targetLanguage)
            }

            if (missingLanguages.isNotEmpty()) {
                if (!isNetworkConnected()) {
                    return ReadSpeakTranslationResult.OfflineModelRequired(missingLanguages)
                }
                onProgress(ReadSpeakTranslationProgress.DownloadingModel(missingLanguages))
                currentCoroutineContext().ensureActive()

                val translator = getOrCreateMlKitClient(srcTag, tgtTag)
                val conditions = DownloadConditions.Builder().build()
                try {
                    withContext(Dispatchers.IO) {
                        translator.downloadModelIfNeeded(conditions).await()
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Exception) {
                    return ReadSpeakTranslationResult.ModelDownloadFailed(
                        languages = missingLanguages,
                        detail = e.localizedMessage
                    )
                }
            }

            currentCoroutineContext().ensureActive()
            val translator = getOrCreateMlKitClient(srcTag, tgtTag)
            val paragraphs = TranslationTextChunker.splitPreservingParagraphs(text, maxChunkChars = 320)
            val totalChunks = paragraphs.sumOf { it.chunks.size }.coerceAtLeast(1)
            var completed = 0
            onProgress(ReadSpeakTranslationProgress.Translating(0, totalChunks))

            val translatedParagraphs = mutableListOf<String>()
            for (paragraph in paragraphs) {
                val translatedChunks = mutableListOf<String>()
                for (chunk in paragraph.chunks) {
                    currentCoroutineContext().ensureActive()
                    val translatedChunk = withContext(Dispatchers.IO) {
                        translator.translate(chunk).await()
                    }.trim()
                    if (translatedChunk.isEmpty()) {
                        return ReadSpeakTranslationResult.TranslationFailed(
                            targetLanguage = targetLanguage,
                            detail = "ML Kit returned empty translation"
                        )
                    }
                    translatedChunks.add(translatedChunk)
                    completed += 1
                    onProgress(ReadSpeakTranslationProgress.Translating(completed, totalChunks))
                }
                translatedParagraphs.add(translatedChunks.joinToString(" "))
            }

            ReadSpeakTranslationResult.Success(
                originalText = text,
                translatedText = translatedParagraphs.joinToString("\n"),
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                engineKind = TranslationEngineKind.ON_DEVICE_MLKIT
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            ReadSpeakTranslationResult.TranslationFailed(
                targetLanguage = targetLanguage,
                detail = e.localizedMessage
            )
        }
    }

    private suspend fun translateWithMyMemory(
        text: String,
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage,
        onProgress: (ReadSpeakTranslationProgress) -> Unit
    ): ReadSpeakTranslationResult {
        val networkLanguage = if (targetLanguage == AppLanguage.MALAYALAM) {
            AppLanguage.MALAYALAM
        } else {
            sourceLanguage
        }
        if (!isNetworkConnected()) {
            return ReadSpeakTranslationResult.NetworkRequiredForLanguage(networkLanguage)
        }

        return try {
            val paragraphs = TranslationTextChunker.splitPreservingParagraphs(text, maxChunkChars = 280)
            val totalChunks = paragraphs.sumOf { it.chunks.size }.coerceAtLeast(1)
            var completed = 0
            onProgress(ReadSpeakTranslationProgress.Translating(0, totalChunks))

            val langPair = "${sourceLanguage.code}|${targetLanguage.code}"
            val translatedParagraphs = mutableListOf<String>()

            for (paragraph in paragraphs) {
                val translatedChunks = mutableListOf<String>()
                for (chunk in paragraph.chunks) {
                    currentCoroutineContext().ensureActive()
                    val rawJson = withContext(Dispatchers.IO) {
                        fetchMyMemoryJson(chunk, langPair)
                    }
                    when (val parsed = MyMemoryResponseParser.parse(rawJson)) {
                        is MyMemoryResponseParser.ParseOutcome.Translated -> {
                            translatedChunks.add(parsed.text)
                            completed += 1
                            onProgress(ReadSpeakTranslationProgress.Translating(completed, totalChunks))
                        }
                        is MyMemoryResponseParser.ParseOutcome.Failed -> {
                            return ReadSpeakTranslationResult.TranslationFailed(
                                targetLanguage = targetLanguage,
                                detail = parsed.reason
                            )
                        }
                    }
                }
                translatedParagraphs.add(translatedChunks.joinToString(" "))
            }

            ReadSpeakTranslationResult.Success(
                originalText = text,
                translatedText = translatedParagraphs.joinToString("\n"),
                sourceLanguage = sourceLanguage,
                targetLanguage = targetLanguage,
                engineKind = TranslationEngineKind.ONLINE_MYMEMORY
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            ReadSpeakTranslationResult.TranslationFailed(
                targetLanguage = targetLanguage,
                detail = e.localizedMessage
            )
        }
    }

    private fun fetchMyMemoryJson(chunk: String, langPair: String): String {
        val encodedQuery = URLEncoder.encode(chunk, StandardCharsets.UTF_8.name())
        val encodedPair = URLEncoder.encode(langPair, StandardCharsets.UTF_8.name())
        val endpoint = "https://api.mymemory.translated.net/get?q=$encodedQuery&langpair=$encodedPair"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "MaataluAndroid/1.0")
        }
        return try {
            val stream = if (connection.responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: throw IllegalStateException("HTTP ${connection.responseCode}")
            }
            BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun findMissingMlKitModels(
        sourceLanguage: AppLanguage,
        targetLanguage: AppLanguage
    ): List<AppLanguage> {
        val manager = RemoteModelManager.getInstance()
        val required = listOf(sourceLanguage, targetLanguage).distinct()
        val missing = mutableListOf<AppLanguage>()
        for (lang in required) {
            val code = toMlKitLanguageCode(lang) ?: continue
            val model = TranslateRemoteModel.Builder(code).build()
            val downloaded = runCatching { manager.isModelDownloaded(model).await() }.getOrDefault(false)
            if (!downloaded) {
                missing.add(lang)
            }
        }
        return missing
    }

    private fun getOrCreateMlKitClient(sourceCode: String, targetCode: String): Translator {
        return clientCache.computeIfAbsent(sourceCode to targetCode) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceCode)
                .setTargetLanguage(targetCode)
                .build()
            Translation.getClient(options)
        }
    }

    private fun isNetworkConnected(): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching false
            val network = cm.activeNetwork ?: return@runCatching false
            val capabilities = cm.getNetworkCapabilities(network) ?: return@runCatching false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(false)
    }

    override fun close() {
        clientCache.values.forEach { translator ->
            runCatching { translator.close() }
        }
        clientCache.clear()
    }

    companion object {
        /**
         * Official ML Kit On-Device Translation language coverage among Maatalu's 6 languages.
         * Malayalam (`ml`) is NOT supported by ML Kit Translate and therefore routes to MyMemory.
         */
        fun supportsMlKitOnDevice(language: AppLanguage): Boolean = toMlKitLanguageCode(language) != null

        fun toMlKitLanguageCode(language: AppLanguage): String? = when (language) {
            AppLanguage.ENGLISH -> TranslateLanguage.ENGLISH
            AppLanguage.TELUGU -> TranslateLanguage.TELUGU
            AppLanguage.HINDI -> TranslateLanguage.HINDI
            AppLanguage.TAMIL -> TranslateLanguage.TAMIL
            AppLanguage.KANNADA -> TranslateLanguage.KANNADA
            AppLanguage.MALAYALAM -> null
        }
    }
}
