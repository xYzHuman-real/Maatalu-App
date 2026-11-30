package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.domain.AppLanguage
import com.example.domain.SpeechSpeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface ListeningState {
    data object Idle : ListeningState
    data object Listening : ListeningState
    data object Processing : ListeningState
    data class Error(val errorCode: Int, val needsFallback: Boolean) : ListeningState
}

/**
 * Honest outcome returned by strict Text-to-Speech playback (`speakStrict`).
 * Never silently falls back to an unrelated language voice.
 */
sealed interface SpeakStrictResult {
    data class Started(val language: AppLanguage, val totalParts: Int) : SpeakStrictResult
    data object EmptyText : SpeakStrictResult
    data object TtsUnavailable : SpeakStrictResult
    data class LanguageVoiceMissing(
        val requested: AppLanguage,
        val availableAlternatives: List<AppLanguage>
    ) : SpeakStrictResult
}

/**
 * Unified native Android Text-to-Speech and SpeechRecognizer engine.
 * Handles unsupported devices or missing speech services gracefully by signaling fallback mode,
 * supports long-text chunking with accurate Pause/Resume/Repeat/Stop, and offers strict
 * voice-compatibility checks that never silently switch to an unrelated language.
 */
class VoiceController(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var currentSpeechRate: Float = SpeechSpeed.NORMAL.rate

    private val _ttsReady = MutableStateFlow(false)
    val ttsReady: StateFlow<Boolean> = _ttsReady.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _activeSpeakingTag = MutableStateFlow<String?>(null)
    val activeSpeakingTag: StateFlow<String?> = _activeSpeakingTag.asStateFlow()

    /** (1-based current part index, total parts) while reading, or (0, 0) when idle. */
    private val _playbackProgress = MutableStateFlow(0 to 0)
    val playbackProgress: StateFlow<Pair<Int, Int>> = _playbackProgress.asStateFlow()

    /** Snapshot of Maatalu languages that genuinely have a compatible voice on this device. */
    private val _supportedTtsLanguages = MutableStateFlow<List<AppLanguage>>(emptyList())
    val supportedTtsLanguages: StateFlow<List<AppLanguage>> = _supportedTtsLanguages.asStateFlow()

    /** Emits true if an active utterance was interrupted by a TTS engine error. */
    private val _lastPlaybackInterrupted = MutableStateFlow(false)
    val lastPlaybackInterrupted: StateFlow<Boolean> = _lastPlaybackInterrupted.asStateFlow()

    private val _speechRecognitionAvailable = MutableStateFlow(false)
    val speechRecognitionAvailable: StateFlow<Boolean> = _speechRecognitionAvailable.asStateFlow()

    private val _listeningState = MutableStateFlow<ListeningState>(ListeningState.Idle)
    val listeningState: StateFlow<ListeningState> = _listeningState.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _rmsLevel = MutableStateFlow(0f)
    val rmsLevel: StateFlow<Float> = _rmsLevel.asStateFlow()

    private var onFinalResultCallback: ((String) -> Unit)? = null
    private var lastSpokenText: String? = null
    private var lastSpokenLanguage: AppLanguage? = null

    // Sentence/chunk queue supporting clean Pause / Resume / Repeat / Very Long Text
    private var currentSegments: List<String> = emptyList()
    private var currentSegmentIndex: Int = 0
    private var currentPlaybackLanguage: AppLanguage = AppLanguage.ENGLISH
    private var currentPlaybackTag: String? = null
    private var currentStrictMode: Boolean = false
    private var playbackSessionId: Long = 0L
    private var pendingUtterance: Triple<String, AppLanguage, String?>? = null

    init {
        _speechRecognitionAvailable.value = runCatching {
            SpeechRecognizer.isRecognitionAvailable(context)
        }.getOrDefault(false)

        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    _ttsReady.value = true
                    refreshSupportedTtsLanguages()
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            val expectedId = "${playbackSessionId}_$currentSegmentIndex"
                            if (utteranceId == expectedId) {
                                _isSpeaking.value = true
                                _isPaused.value = false
                                _lastPlaybackInterrupted.value = false
                                _playbackProgress.value = (currentSegmentIndex + 1) to currentSegments.size
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            val expectedId = "${playbackSessionId}_$currentSegmentIndex"
                            if (utteranceId == expectedId && !_isPaused.value) {
                                val nextIndex = currentSegmentIndex + 1
                                if (nextIndex < currentSegments.size) {
                                    currentSegmentIndex = nextIndex
                                    speakCurrentSegment()
                                } else {
                                    _isSpeaking.value = false
                                    _isPaused.value = false
                                    _activeSpeakingTag.value = null
                                    _playbackProgress.value = 0 to 0
                                }
                            }
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            val expectedId = "${playbackSessionId}_$currentSegmentIndex"
                            if (utteranceId == expectedId && !_isPaused.value) {
                                _isSpeaking.value = false
                                _activeSpeakingTag.value = null
                                _playbackProgress.value = 0 to 0
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            handleUtteranceError(utteranceId)
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            handleUtteranceError(utteranceId)
                        }
                    })
                    // Speak any utterance queued while TTS engine was still warming up
                    pendingUtterance?.let { (pendingText, pendingLang, pendingTag) ->
                        pendingUtterance = null
                        speak(pendingText, pendingLang, tag = pendingTag)
                    }
                } else {
                    _ttsReady.value = false
                    _supportedTtsLanguages.value = emptyList()
                    pendingUtterance = null
                }
            }
        }
    }

    private fun handleUtteranceError(utteranceId: String?) {
        val expectedId = "${playbackSessionId}_$currentSegmentIndex"
        if (utteranceId == null || utteranceId == expectedId) {
            _isSpeaking.value = false
            _isPaused.value = false
            _activeSpeakingTag.value = null
            _playbackProgress.value = 0 to 0
            _lastPlaybackInterrupted.value = true
        }
    }

    fun updateSpeechSpeed(speed: SpeechSpeed) {
        currentSpeechRate = speed.rate
        runCatching {
            tts?.setSpeechRate(currentSpeechRate)
        }
    }

    fun refreshSupportedTtsLanguages(): List<AppLanguage> {
        val engine = tts
        if (!_ttsReady.value || engine == null) {
            _supportedTtsLanguages.value = emptyList()
            return emptyList()
        }
        val supported = AppLanguage.entries.filter { lang ->
            resolveCompatibleLocale(engine, lang) != null
        }
        _supportedTtsLanguages.value = supported
        return supported
    }

    fun isLanguageVoiceSupported(language: AppLanguage): Boolean {
        val engine = tts ?: return false
        if (!_ttsReady.value) return false
        return resolveCompatibleLocale(engine, language) != null
    }

    private fun resolveCompatibleLocale(engine: TextToSpeech, language: AppLanguage): Locale? {
        return runCatching {
            val regionalLocale = language.toLocale()
            val regionalStatus = engine.isLanguageAvailable(regionalLocale)
            if (regionalStatus >= TextToSpeech.LANG_AVAILABLE) {
                return@runCatching regionalLocale
            }
            val baseLocale = Locale.forLanguageTag(language.code)
            val baseStatus = engine.isLanguageAvailable(baseLocale)
            if (baseStatus >= TextToSpeech.LANG_AVAILABLE) {
                return@runCatching baseLocale
            }
            val matchingVoice = engine.voices?.firstOrNull { voice ->
                voice.locale?.language.equals(language.code, ignoreCase = true) &&
                    voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
            }
            matchingVoice?.locale
        }.getOrNull()
    }

    private fun applyCompatibleVoice(engine: TextToSpeech, language: AppLanguage, locale: Locale) {
        runCatching {
            val preferredVoice = engine.voices
                ?.filter { voice ->
                    voice.locale?.language.equals(language.code, ignoreCase = true) &&
                        voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) != true
                }
                ?.sortedWith(
                    compareBy<android.speech.tts.Voice>(
                        { it.isNetworkConnectionRequired },
                        { !it.locale.country.equals(locale.country, ignoreCase = true) }
                    )
                )
                ?.firstOrNull()
            if (preferredVoice != null) {
                engine.voice = preferredVoice
            } else {
                engine.language = locale
            }
        }.onFailure {
            runCatching { engine.language = locale }
        }
    }

    /**
     * Strict Text-to-Speech entry point for Phase 7 (Read & Speak).
     * Never silently switches to an unrelated language voice; returns honest diagnostic states
     * for empty text, unavailable TTS engine, or missing device voice for the requested language.
     */
    fun speakStrict(
        text: String,
        language: AppLanguage,
        tag: String = "read_speak",
        rememberForRepeat: Boolean = true
    ): SpeakStrictResult {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return SpeakStrictResult.EmptyText

        val engine = tts
        if (!_ttsReady.value || engine == null) {
            return SpeakStrictResult.TtsUnavailable
        }

        val compatibleLocale = resolveCompatibleLocale(engine, language)
        if (compatibleLocale == null) {
            val alternatives = refreshSupportedTtsLanguages()
            return SpeakStrictResult.LanguageVoiceMissing(
                requested = language,
                availableAlternatives = alternatives
            )
        }

        if (rememberForRepeat) {
            lastSpokenText = cleaned
            lastSpokenLanguage = language
        }
        pendingUtterance = null
        _lastPlaybackInterrupted.value = false

        val splitSegments = splitTextIntoSafeSegments(cleaned)
        playbackSessionId += 1L
        currentSegments = splitSegments
        currentSegmentIndex = 0
        currentPlaybackLanguage = language
        currentPlaybackTag = tag
        currentStrictMode = true
        _isPaused.value = false
        _isSpeaking.value = true
        _activeSpeakingTag.value = tag
        _playbackProgress.value = 1 to splitSegments.size
        speakCurrentSegment()
        return SpeakStrictResult.Started(language = language, totalParts = splitSegments.size)
    }

    fun speak(
        text: String,
        language: AppLanguage,
        tag: String? = null,
        rememberForRepeat: Boolean = true
    ) {
        if (text.isBlank()) return
        val cleaned = text.trim()
        if (rememberForRepeat) {
            lastSpokenText = cleaned
            lastSpokenLanguage = language
        }
        val engine = tts ?: return
        if (!_ttsReady.value) {
            pendingUtterance = Triple(cleaned, language, tag)
            return
        }
        pendingUtterance = null
        _lastPlaybackInterrupted.value = false

        val splitSegments = splitTextIntoSafeSegments(cleaned)

        playbackSessionId += 1L
        currentSegments = splitSegments
        currentSegmentIndex = 0
        currentPlaybackLanguage = language
        currentPlaybackTag = tag
        currentStrictMode = false
        _isPaused.value = false
        _activeSpeakingTag.value = tag
        _playbackProgress.value = 1 to splitSegments.size
        speakCurrentSegment()
    }

    private fun speakCurrentSegment() {
        val engine = tts ?: return
        if (!_ttsReady.value) return
        val segment = currentSegments.getOrNull(currentSegmentIndex) ?: return
        val sessionId = playbackSessionId
        val segIdx = currentSegmentIndex
        val totalParts = currentSegments.size
        val language = currentPlaybackLanguage
        val strict = currentStrictMode

        val runBlock = {
            if (sessionId == playbackSessionId && !_isPaused.value) {
                runCatching {
                    val compatibleLocale = resolveCompatibleLocale(engine, language)
                    if (compatibleLocale != null) {
                        applyCompatibleVoice(engine, language, compatibleLocale)
                    } else if (strict) {
                        _isSpeaking.value = false
                        _isPaused.value = false
                        _activeSpeakingTag.value = null
                        _playbackProgress.value = 0 to 0
                        return@runCatching
                    } else {
                        engine.language = Locale.US
                    }
                    engine.setSpeechRate(currentSpeechRate)
                    _isSpeaking.value = true
                    _isPaused.value = false
                    _playbackProgress.value = (segIdx + 1) to totalParts
                    val utteranceId = "${sessionId}_$segIdx"
                    val result = engine.speak(segment, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                    if (result == TextToSpeech.ERROR) {
                        _isSpeaking.value = false
                        _isPaused.value = false
                        _activeSpeakingTag.value = null
                        _playbackProgress.value = 0 to 0
                        _lastPlaybackInterrupted.value = true
                    }
                }.onFailure {
                    _isSpeaking.value = false
                    _isPaused.value = false
                    _activeSpeakingTag.value = null
                    _playbackProgress.value = 0 to 0
                    _lastPlaybackInterrupted.value = true
                }
            }
        }

        if (Looper.myLooper() == Looper.getMainLooper()) {
            runBlock()
        } else {
            mainHandler.post(runBlock)
        }
    }

    fun pauseSpeaking() {
        if (!_isSpeaking.value) return
        _isPaused.value = true
        _isSpeaking.value = false
        val stopNow = { runCatching { tts?.stop() }; Unit }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            stopNow()
        } else {
            mainHandler.post(stopNow)
        }
    }

    fun resumeSpeaking() {
        if (!_isPaused.value || currentSegments.isEmpty()) return
        if (!_ttsReady.value || tts == null) {
            _isPaused.value = false
            _activeSpeakingTag.value = null
            _playbackProgress.value = 0 to 0
            return
        }
        if (currentSegmentIndex >= currentSegments.size) {
            currentSegmentIndex = 0
        }
        _isPaused.value = false
        _isSpeaking.value = true
        _activeSpeakingTag.value = currentPlaybackTag
        speakCurrentSegment()
    }

    fun repeatLastSpoken(): Pair<String, AppLanguage>? {
        val text = lastSpokenText ?: return null
        val lang = lastSpokenLanguage ?: return null
        speak(text, lang, tag = "repeat_last", rememberForRepeat = false)
        return text to lang
    }

    fun stopSpeaking() {
        pendingUtterance = null
        playbackSessionId += 1L
        currentSegments = emptyList()
        currentSegmentIndex = 0
        currentStrictMode = false
        _isPaused.value = false
        _isSpeaking.value = false
        _activeSpeakingTag.value = null
        _playbackProgress.value = 0 to 0
        val stopNow = { runCatching { tts?.stop() }; Unit }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            stopNow()
        } else {
            mainHandler.post(stopNow)
        }
    }

    fun startListening(language: AppLanguage, onResult: (String) -> Unit) {
        stopSpeaking()
        onFinalResultCallback = onResult

        val available = runCatching { SpeechRecognizer.isRecognitionAvailable(context) }.getOrDefault(false)
        _speechRecognitionAvailable.value = available
        if (!available) {
            _listeningState.value = ListeningState.Error(
                errorCode = SpeechRecognizer.ERROR_CLIENT,
                needsFallback = true
            )
            return
        }

        mainHandler.post {
            runCatching {
                speechRecognizer?.destroy()
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            _listeningState.value = ListeningState.Listening
                            _partialTranscript.value = ""
                        }

                        override fun onBeginningOfSpeech() {
                            _listeningState.value = ListeningState.Listening
                        }

                        override fun onRmsChanged(rmsdB: Float) {
                            // Normalize -2..10 dB to 0f..1f for calm visual waveform
                            val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                            _rmsLevel.value = normalized
                        }

                        override fun onBufferReceived(buffer: ByteArray?) = Unit

                        override fun onEndOfSpeech() {
                            _listeningState.value = ListeningState.Processing
                            _rmsLevel.value = 0f
                        }

                        override fun onError(error: Int) {
                            _rmsLevel.value = 0f
                            val isApi31LanguageError = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && (
                                error == SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED ||
                                    error == SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE
                                )
                            val needsFallback = error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY ||
                                error == SpeechRecognizer.ERROR_SERVER ||
                                error == SpeechRecognizer.ERROR_NETWORK ||
                                error == SpeechRecognizer.ERROR_CLIENT ||
                                error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ||
                                isApi31LanguageError
                            _listeningState.value = ListeningState.Error(error, needsFallback)
                        }

                        override fun onResults(results: Bundle?) {
                            _rmsLevel.value = 0f
                            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            val best = matches?.firstOrNull().orEmpty().trim()
                            _listeningState.value = ListeningState.Idle
                            if (best.isNotEmpty()) {
                                _partialTranscript.value = best
                                onFinalResultCallback?.invoke(best)
                            } else {
                                _listeningState.value = ListeningState.Error(
                                    errorCode = SpeechRecognizer.ERROR_NO_MATCH,
                                    needsFallback = false
                                )
                            }
                        }

                        override fun onPartialResults(partialResults: Bundle?) {
                            val partial = partialResults
                                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                                ?.firstOrNull()
                                .orEmpty()
                            if (partial.isNotBlank()) {
                                _partialTranscript.value = partial
                            }
                        }

                        override fun onEvent(eventType: Int, params: Bundle?) = Unit
                    })
                }

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                    )
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47Tag)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                }
                _listeningState.value = ListeningState.Listening
                speechRecognizer?.startListening(intent)
            }.onFailure {
                _listeningState.value = ListeningState.Error(
                    errorCode = SpeechRecognizer.ERROR_CLIENT,
                    needsFallback = true
                )
            }
        }
    }

    fun stopListening() {
        mainHandler.post {
            runCatching { speechRecognizer?.stopListening() }
            _rmsLevel.value = 0f
            _listeningState.value = ListeningState.Idle
        }
    }

    fun resetListeningError() {
        if (_listeningState.value is ListeningState.Error) {
            _listeningState.value = ListeningState.Idle
        }
    }

    fun release() {
        mainHandler.post {
            runCatching { speechRecognizer?.destroy() }
            runCatching {
                tts?.stop()
                tts?.shutdown()
            }
            speechRecognizer = null
            tts = null
        }
    }

    companion object {
        /**
         * Splits arbitrarily long text (even without punctuation) into safe chunks well below
         * Android TextToSpeech.getMaxSpeechInputLength() so very long pastes read cleanly and
         * Pause/Resume picks up right where the user paused.
         */
        fun splitTextIntoSafeSegments(text: String, maxChunkChars: Int = 360): List<String> {
            val normalized = text.trim()
            if (normalized.isEmpty()) return emptyList()
            val safeLimit = maxChunkChars.coerceAtLeast(40)

            val rawSentences = normalized
                .split(Regex("(?<=[.!?।\\n])\\s+|\\n+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val chunks = mutableListOf<String>()
            for (sentence in rawSentences) {
                if (sentence.length <= safeLimit) {
                    chunks.add(sentence)
                } else {
                    val words = sentence.split(Regex("\\s+"))
                    val current = StringBuilder()
                    for (word in words) {
                        if (word.length > safeLimit) {
                            if (current.isNotEmpty()) {
                                chunks.add(current.toString().trim())
                                current.clear()
                            }
                            var start = 0
                            while (start < word.length) {
                                val end = (start + safeLimit).coerceAtMost(word.length)
                                chunks.add(word.substring(start, end))
                                start = end
                            }
                        } else if (current.length + word.length + 1 > safeLimit) {
                            chunks.add(current.toString().trim())
                            current.clear()
                            current.append(word)
                        } else {
                            if (current.isNotEmpty()) current.append(' ')
                            current.append(word)
                        }
                    }
                    if (current.isNotEmpty()) {
                        chunks.add(current.toString().trim())
                    }
                }
            }
            return chunks.ifEmpty { listOf(normalized.take(safeLimit)) }
        }
    }
}
