package com.example

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.domain.AppLanguage
import com.example.translation.DetectedSourceLanguage
import com.example.translation.HybridReadSpeakTranslator
import com.example.translation.MyMemoryResponseParser
import com.example.translation.ReadSpeakTranslationProgress
import com.example.translation.ReadSpeakTranslationResult
import com.example.translation.ReadSpeakTranslator
import com.example.translation.ScriptLanguageDetector
import com.example.translation.TranslationEngineKind
import com.example.translation.TranslationModelAvailability
import com.example.translation.TranslationTextChunker
import com.example.viewmodel.MaataluViewModel
import com.example.voice.ReadSpeakSpeechBridge
import com.example.voice.SpeakStrictResult
import com.example.voice.VoiceController
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration
import java.util.Locale

/**
 * Automated JVM/Robolectric tests for the Read & Speak translation -> TTS pipeline.
 *
 * NOTE: Because ML Kit native models and device TTS voice packs are not installed in the headless
 * JVM test environment, ViewModel pipeline tests use deterministic fake [ReadSpeakTranslator] and
 * [ReadSpeakSpeechBridge] doubles to verify language routing, translation ordering, cancellation,
 * non-fallback error handling, TTS locale matching, and playback controls.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReadSpeakTranslationTest {

    private data class SpokenInvocation(
        val text: String,
        val language: AppLanguage,
        val locale: Locale,
        val tag: String
    )

    private class RecordingSpeechBridge(
        var supportedLanguages: MutableSet<AppLanguage> = AppLanguage.entries.toMutableSet(),
        var ttsAvailable: Boolean = true
    ) : ReadSpeakSpeechBridge {

        val spokenCalls = mutableListOf<SpokenInvocation>()
        var pauseCount = 0
        var resumeCount = 0
        var stopCount = 0

        override var isSpeaking: Boolean = false
        override var isPaused: Boolean = false
        override var activeSpeakingTag: String? = null

        override fun refreshSupportedTtsLanguages(): List<AppLanguage> = supportedLanguages.toList()

        override fun speakStrict(
            text: String,
            language: AppLanguage,
            tag: String,
            rememberForRepeat: Boolean
        ): SpeakStrictResult {
            val cleaned = text.trim()
            if (cleaned.isEmpty()) return SpeakStrictResult.EmptyText
            if (!ttsAvailable) return SpeakStrictResult.TtsUnavailable
            if (!supportedLanguages.contains(language)) {
                return SpeakStrictResult.LanguageVoiceMissing(
                    requested = language,
                    availableAlternatives = supportedLanguages.toList()
                )
            }
            spokenCalls.add(SpokenInvocation(cleaned, language, language.toLocale(), tag))
            isSpeaking = true
            isPaused = false
            activeSpeakingTag = tag
            val segments = VoiceController.splitTextIntoSafeSegments(cleaned)
            return SpeakStrictResult.Started(language, segments.size)
        }

        override fun pauseSpeaking() {
            if (isSpeaking) {
                isSpeaking = false
                isPaused = true
                pauseCount++
            }
        }

        override fun resumeSpeaking() {
            if (isPaused) {
                isPaused = false
                isSpeaking = true
                resumeCount++
            }
        }

        override fun stopSpeaking() {
            isSpeaking = false
            isPaused = false
            activeSpeakingTag = null
            stopCount++
        }

        override fun stopListening() = Unit
    }

    private class FakeReadSpeakTranslator(
        private val availabilityProvider: (AppLanguage?, AppLanguage) -> TranslationModelAvailability = { src, tgt ->
            when {
                src == null || src == tgt -> TranslationModelAvailability.NOT_NEEDED
                tgt == AppLanguage.MALAYALAM || src == AppLanguage.MALAYALAM -> TranslationModelAvailability.ONLINE_REQUIRED
                else -> TranslationModelAvailability.READY_OFFLINE
            }
        },
        private val handler: suspend (
            text: String,
            source: AppLanguage,
            target: AppLanguage,
            onProgress: (ReadSpeakTranslationProgress) -> Unit
        ) -> ReadSpeakTranslationResult
    ) : ReadSpeakTranslator {

        var translateInvocationCount: Int = 0
            private set

        override fun engineKindFor(
            sourceLanguage: AppLanguage?,
            targetLanguage: AppLanguage
        ): TranslationEngineKind {
            if (sourceLanguage == null || sourceLanguage == targetLanguage) {
                return TranslationEngineKind.NO_TRANSLATION_NEEDED
            }
            return if (HybridReadSpeakTranslator.supportsMlKitOnDevice(sourceLanguage) &&
                HybridReadSpeakTranslator.supportsMlKitOnDevice(targetLanguage)
            ) {
                TranslationEngineKind.ON_DEVICE_MLKIT
            } else {
                TranslationEngineKind.ONLINE_MYMEMORY
            }
        }

        override suspend fun checkAvailability(
            sourceLanguage: AppLanguage?,
            targetLanguage: AppLanguage
        ): TranslationModelAvailability = availabilityProvider(sourceLanguage, targetLanguage)

        override suspend fun translate(
            text: String,
            sourceLanguage: AppLanguage,
            targetLanguage: AppLanguage,
            onProgress: (ReadSpeakTranslationProgress) -> Unit
        ): ReadSpeakTranslationResult {
            translateInvocationCount++
            return handler(text, sourceLanguage, targetLanguage, onProgress)
        }
    }

    private fun awaitCondition(
        timeoutMs: Long = 5_000L,
        failureMessage: String = "Condition not satisfied within ${timeoutMs}ms",
        predicate: () -> Boolean
    ) {
        val mainLooper = shadowOf(Looper.getMainLooper())
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            mainLooper.idle()
            if (predicate()) return
            mainLooper.idleFor(Duration.ofMillis(25))
            Thread.sleep(15)
        }
        mainLooper.idle()
        assertTrue(failureMessage, predicate())
    }

    private fun createViewModel(
        translator: ReadSpeakTranslator,
        speechBridge: RecordingSpeechBridge
    ): MaataluViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        return MaataluViewModel(
            application = app,
            readSpeakTranslator = translator,
            voiceController = VoiceController(app),
            readSpeakSpeechBridgeOverride = speechBridge
        )
    }

    private fun sampleFakeTranslator(): FakeReadSpeakTranslator = FakeReadSpeakTranslator { text, source, target, onProgress ->
        onProgress(ReadSpeakTranslationProgress.Translating(0, 1))
        val translated = when (target) {
            AppLanguage.TELUGU -> "మీరు ఎలా ఉన్నారు? నేను బాగున్నాను."
            AppLanguage.HINDI -> "आप कैसे हैं? मैं ठीक हूँ।"
            AppLanguage.TAMIL -> "நீங்கள் எப்படி இருக்கிறீர்கள்? நான் நலமாக இருக்கிறேன்."
            AppLanguage.KANNADA -> "ನೀವು ಹೇಗಿದ್ದೀರಿ? ನಾನು ಚೆನ್ನಾಗಿದ್ದೇನೆ."
            AppLanguage.MALAYALAM -> "നിങ്ങൾക്ക് സുഖമാണോ? എനിക്ക് സുഖമാണ്."
            AppLanguage.ENGLISH -> text
        }
        val kind = if (target == AppLanguage.MALAYALAM || source == AppLanguage.MALAYALAM) {
            TranslationEngineKind.ONLINE_MYMEMORY
        } else {
            TranslationEngineKind.ON_DEVICE_MLKIT
        }
        onProgress(ReadSpeakTranslationProgress.Translating(1, 1))
        ReadSpeakTranslationResult.Success(
            originalText = text,
            translatedText = translated,
            sourceLanguage = source,
            targetLanguage = target,
            engineKind = kind
        )
    }

    @Test
    fun `1_English input with English target speaks original English without invoking translator`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            val input = "How are you? I am doing well."
            vm.updateReadSpeakText(input)
            vm.selectReadSpeakLanguage(AppLanguage.ENGLISH)
            vm.readSpeakAloud(allowRapidRepeat = true)

            assertEquals(0, translator.translateInvocationCount)
            assertEquals(1, speech.spokenCalls.size)
            assertEquals(input, speech.spokenCalls.first().text)
            assertEquals(AppLanguage.ENGLISH, speech.spokenCalls.first().language)
            assertEquals(AppLanguage.ENGLISH.toLocale(), speech.spokenCalls.first().locale)
            assertNull(vm.readSpeakUiState.value.translatedText)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `2_English input with Telugu target translates to Telugu and speaks Telugu with te locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            val input = "How are you? I am doing well."
            vm.updateReadSpeakText(input)
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition(failureMessage = "Expected Telugu translation to complete and speak") {
                speech.spokenCalls.size == 1 && !vm.readSpeakUiState.value.isTranslating
            }
            assertEquals(1, translator.translateInvocationCount)
            assertEquals("మీరు ఎలా ఉన్నారు? నేను బాగున్నాను.", vm.readSpeakUiState.value.translatedText)
            assertEquals("మీరు ఎలా ఉన్నారు? నేను బాగున్నాను.", speech.spokenCalls.first().text)
            assertNotEquals(input, speech.spokenCalls.first().text)
            assertEquals(AppLanguage.TELUGU, speech.spokenCalls.first().language)
            assertEquals("te", speech.spokenCalls.first().locale.language)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `3_English input with Hindi target speaks Hindi translation with hi locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")
            vm.selectReadSpeakLanguage(AppLanguage.HINDI)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { speech.spokenCalls.size == 1 }
            assertEquals("आप कैसे हैं? मैं ठीक हूँ।", speech.spokenCalls.first().text)
            assertEquals(AppLanguage.HINDI, speech.spokenCalls.first().language)
            assertEquals("hi", speech.spokenCalls.first().locale.language)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `4_English input with Tamil target speaks Tamil translation with ta locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")
            vm.selectReadSpeakLanguage(AppLanguage.TAMIL)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { speech.spokenCalls.size == 1 }
            assertEquals("நீங்கள் எப்படி இருக்கிறீர்கள்? நான் நலமாக இருக்கிறேன்.", speech.spokenCalls.first().text)
            assertEquals(AppLanguage.TAMIL, speech.spokenCalls.first().language)
            assertEquals("ta", speech.spokenCalls.first().locale.language)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `5_English input with Kannada target speaks Kannada translation with kn locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")
            vm.selectReadSpeakLanguage(AppLanguage.KANNADA)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { speech.spokenCalls.size == 1 }
            assertEquals("ನೀವು ಹೇಗಿದ್ದೀರಿ? ನಾನು ಚೆನ್ನಾಗಿದ್ದೇನೆ.", speech.spokenCalls.first().text)
            assertEquals(AppLanguage.KANNADA, speech.spokenCalls.first().language)
            assertEquals("kn", speech.spokenCalls.first().locale.language)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `6_English input with Malayalam target speaks Malayalam translation with ml locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")
            vm.selectReadSpeakLanguage(AppLanguage.MALAYALAM)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { speech.spokenCalls.size == 1 }
            assertEquals("നിങ്ങൾക്ക് സുഖമാണോ? എനിക്ക് സുഖമാണ്.", speech.spokenCalls.first().text)
            assertEquals(AppLanguage.MALAYALAM, speech.spokenCalls.first().language)
            assertEquals("ml", speech.spokenCalls.first().locale.language)
            assertEquals(TranslationEngineKind.ONLINE_MYMEMORY, vm.readSpeakUiState.value.translationEngineKind)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `7_changing selected target language changes spoken output and TTS locale`() {
        val translator = sampleFakeTranslator()
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")

            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)
            awaitCondition { speech.spokenCalls.size == 1 }

            vm.selectReadSpeakLanguage(AppLanguage.HINDI)
            assertNull("Switching language must clear stale translated text", vm.readSpeakUiState.value.translatedText)
            vm.readSpeakAloud(allowRapidRepeat = true)
            awaitCondition { speech.spokenCalls.size == 2 }

            assertEquals("మీరు ఎలా ఉన్నారు? నేను బాగున్నాను.", speech.spokenCalls[0].text)
            assertEquals(AppLanguage.TELUGU, speech.spokenCalls[0].language)
            assertEquals("आप कैसे हैं? मैं ठीक हूँ।", speech.spokenCalls[1].text)
            assertEquals(AppLanguage.HINDI, speech.spokenCalls[1].language)
            assertNotEquals(speech.spokenCalls[0].text, speech.spokenCalls[1].text)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `8_translation failure and offline missing model NEVER trigger English fallback for non-English target`() {
        val failingTranslator = FakeReadSpeakTranslator { _, _, target, _ ->
            ReadSpeakTranslationResult.TranslationFailed(target, "Simulated engine error")
        }
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(failingTranslator, speech)
        try {
            vm.updateReadSpeakText("Please call me tomorrow morning.")
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { !vm.readSpeakUiState.value.isTranslating && vm.readSpeakUiState.value.isError }
            assertTrue("Must NEVER speak original English text when translation fails", speech.spokenCalls.isEmpty())
            assertNull(vm.readSpeakUiState.value.translatedText)
            assertNotNull(vm.readSpeakUiState.value.statusMessage)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }

        // Also test offline missing model -> never speaks English fallback
        val offlineTranslator = FakeReadSpeakTranslator { _, _, target, _ ->
            ReadSpeakTranslationResult.OfflineModelRequired(listOf(target))
        }
        val speech2 = RecordingSpeechBridge()
        val vm2 = createViewModel(offlineTranslator, speech2)
        try {
            vm2.updateReadSpeakText("Please call me tomorrow morning.")
            vm2.selectReadSpeakLanguage(AppLanguage.TAMIL)
            vm2.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { !vm2.readSpeakUiState.value.isTranslating && vm2.readSpeakUiState.value.isError }
            assertTrue("Must NEVER speak English when offline model is missing", speech2.spokenCalls.isEmpty())
            assertEquals(TranslationModelAvailability.NOT_DOWNLOADED, vm2.readSpeakUiState.value.modelAvailability)
        } finally {
            vm2.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `9_TTS locale matches selected target language and missing regional voice never falls back to English`() {
        val translator = sampleFakeTranslator()
        // Only English TTS voice installed; Telugu TTS voice is missing
        val speech = RecordingSpeechBridge(supportedLanguages = mutableSetOf(AppLanguage.ENGLISH))
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you? I am doing well.")
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { !vm.readSpeakUiState.value.isTranslating && vm.readSpeakUiState.value.isError }
            // Translation STILL succeeded and is shown cleanly to the user
            assertEquals("మీరు ఎలా ఉన్నారు? నేను బాగున్నాను.", vm.readSpeakUiState.value.translatedText)
            // Missing Telugu voice reported honestly; English TTS was NEVER spoken!
            assertEquals(AppLanguage.TELUGU, vm.readSpeakUiState.value.missingVoiceLanguage)
            assertTrue(vm.readSpeakUiState.value.availableAlternatives.contains(AppLanguage.ENGLISH))
            assertTrue("Must not silently speak with English voice when Telugu voice is missing", speech.spokenCalls.isEmpty())
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `10_long text is chunked, translated in strict sentence order, and spoken in order`() {
        val longInput = (1..12).joinToString(" ") { idx ->
            "Sentence number $idx explains an important medicine instruction clearly for the family."
        }
        assertTrue(longInput.length > 800)

        val observedChunkOrder = mutableListOf<String>()
        val chunkedTranslator = FakeReadSpeakTranslator { text, source, target, onProgress ->
            val chunks = TranslationTextChunker.splitFlat(text, maxChunkChars = 220)
            assertTrue("Long text should split into multiple chunks", chunks.size >= 4)
            val translatedChunks = chunks.mapIndexed { index, chunk ->
                observedChunkOrder.add(chunk)
                onProgress(ReadSpeakTranslationProgress.Translating(index + 1, chunks.size))
                "[TE-${index + 1}] $chunk"
            }
            ReadSpeakTranslationResult.Success(
                originalText = text,
                translatedText = translatedChunks.joinToString(" "),
                sourceLanguage = source,
                targetLanguage = target,
                engineKind = TranslationEngineKind.ON_DEVICE_MLKIT
            )
        }

        val speech = RecordingSpeechBridge()
        val vm = createViewModel(chunkedTranslator, speech)
        try {
            vm.updateReadSpeakText(longInput)
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)

            awaitCondition { speech.spokenCalls.size == 1 }
            val spoken = speech.spokenCalls.first().text
            val idx1 = spoken.indexOf("[TE-1]")
            val idx2 = spoken.indexOf("[TE-2]")
            val idx3 = spoken.indexOf("[TE-3]")
            val idx4 = spoken.indexOf("[TE-4]")
            assertTrue("Chunks must remain in strict sequential order", idx1 in 0 until idx2 && idx2 < idx3 && idx3 < idx4)
            assertEquals(longInput, observedChunkOrder.joinToString(" "))
            assertEquals(AppLanguage.TELUGU, speech.spokenCalls.first().language)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `11_rapid language switching cancels stale translation and never produces stale output`() {
        val teluguGate = CompletableDeferred<Unit>()
        val hindiGate = CompletableDeferred<Unit>()
        val slowThenFastTranslator = FakeReadSpeakTranslator { text, source, target, _ ->
            when (target) {
                AppLanguage.TELUGU -> {
                    teluguGate.await()
                    ReadSpeakTranslationResult.Success(
                        text, "STALE_TELUGU_OUTPUT", source, target, TranslationEngineKind.ON_DEVICE_MLKIT
                    )
                }
                AppLanguage.HINDI -> {
                    hindiGate.await()
                    ReadSpeakTranslationResult.Success(
                        text, "ताज़ा हिंदी अनुवाद", source, target, TranslationEngineKind.ON_DEVICE_MLKIT
                    )
                }
                else -> ReadSpeakTranslationResult.Success(
                    text, text, source, target, TranslationEngineKind.NO_TRANSLATION_NEEDED
                )
            }
        }

        val speech = RecordingSpeechBridge()
        val vm = createViewModel(slowThenFastTranslator, speech)
        try {
            vm.updateReadSpeakText("Good morning everyone.")
            // Start slow Telugu translation
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)
            awaitCondition { vm.readSpeakUiState.value.isTranslating }

            // Rapidly switch to Hindi BEFORE Telugu completes
            vm.selectReadSpeakLanguage(AppLanguage.HINDI)
            vm.readSpeakAloud(allowRapidRepeat = true)

            // Release both (even if stale Telugu resolves after switch)
            teluguGate.complete(Unit)
            hindiGate.complete(Unit)

            awaitCondition { !vm.readSpeakUiState.value.isTranslating && speech.spokenCalls.size == 1 }
            assertEquals("ताज़ा हिंदी अनुवाद", vm.readSpeakUiState.value.translatedText)
            assertEquals("ताज़ा हिंदी अनुवाद", speech.spokenCalls.single().text)
            assertEquals(AppLanguage.HINDI, speech.spokenCalls.single().language)
            assertTrue(speech.spokenCalls.none { it.text.contains("STALE_TELUGU") })
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `12_play pause resume repeat stop clear and duplicate-request prevention work reliably`() {
        val gate = CompletableDeferred<Unit>()
        val translator = FakeReadSpeakTranslator { text, source, target, _ ->
            gate.await()
            ReadSpeakTranslationResult.Success(
                originalText = text,
                translatedText = "మీరు ఎలా ఉన్నారు?",
                sourceLanguage = source,
                targetLanguage = target,
                engineKind = TranslationEngineKind.ON_DEVICE_MLKIT
            )
        }
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("How are you?")
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)

            // Duplicate taps while translation is in flight must trigger only ONE translation request
            vm.readSpeakAloud(allowRapidRepeat = true)
            vm.readSpeakAloud(allowRapidRepeat = true)
            awaitCondition { vm.readSpeakUiState.value.isTranslating }
            assertEquals(1, translator.translateInvocationCount)

            gate.complete(Unit)
            awaitCondition { !vm.readSpeakUiState.value.isTranslating && speech.spokenCalls.size == 1 }
            assertTrue(speech.isSpeaking)

            // Pause
            vm.pauseReadSpeak()
            assertFalse(speech.isSpeaking)
            assertTrue(speech.isPaused)
            assertEquals(1, speech.pauseCount)

            // Resume
            vm.resumeReadSpeak()
            assertTrue(speech.isSpeaking)
            assertFalse(speech.isPaused)
            assertEquals(1, speech.resumeCount)

            // Repeat reuses cached verified translation and replays in Telugu
            vm.repeatReadSpeak()
            assertEquals(1, translator.translateInvocationCount)
            assertEquals(2, speech.spokenCalls.size)
            assertEquals("మీరు ఎలా ఉన్నారు?", speech.spokenCalls[1].text)
            assertEquals(AppLanguage.TELUGU, speech.spokenCalls[1].language)

            // Stop
            vm.stopReadSpeak()
            assertFalse(speech.isSpeaking)
            assertFalse(speech.isPaused)

            // Clear resets text, translatedText, and errors
            vm.clearReadSpeakText()
            assertEquals("", vm.readSpeakUiState.value.text)
            assertNull(vm.readSpeakUiState.value.translatedText)
            assertFalse(vm.readSpeakUiState.value.isError)
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `leaving screen cancels active translation and stops speech cleanly`() {
        val neverFinishes = CompletableDeferred<Unit>()
        val translator = FakeReadSpeakTranslator { text, source, target, onProgress ->
            onProgress(ReadSpeakTranslationProgress.DownloadingModel(listOf(target)))
            neverFinishes.await()
            ReadSpeakTranslationResult.Success(text, "SHOULD_NOT_SPEAK", source, target, TranslationEngineKind.ON_DEVICE_MLKIT)
        }
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(translator, speech)
        try {
            vm.updateReadSpeakText("Hello doctor")
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)
            awaitCondition { vm.readSpeakUiState.value.isDownloadingModel }

            // User leaves Read & Speak screen mid-download
            vm.onReadSpeakScreenDisposed()
            neverFinishes.complete(Unit)
            shadowOf(Looper.getMainLooper()).idle()

            assertFalse(vm.readSpeakUiState.value.isTranslating)
            assertFalse(vm.readSpeakUiState.value.isDownloadingModel)
            assertTrue("Cancelled screen-exit translation must never speak", speech.spokenCalls.isEmpty())
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    @Test
    fun `ScriptLanguageDetector, unsupported script handling, and MyMemoryResponseParser behave accurately`() {
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.ENGLISH), ScriptLanguageDetector.detect("How are you?"))
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.TELUGU), ScriptLanguageDetector.detect("మీరు ఎలా ఉన్నారు?"))
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.HINDI), ScriptLanguageDetector.detect("आप कैसे हैं?"))
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.TAMIL), ScriptLanguageDetector.detect("நீங்கள் எப்படி இருக்கிறீர்கள்?"))
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.KANNADA), ScriptLanguageDetector.detect("ನೀವು ಹೇಗಿದ್ದೀರಿ?"))
        assertEquals(DetectedSourceLanguage.Known(AppLanguage.MALAYALAM), ScriptLanguageDetector.detect("നിങ്ങൾക്ക് സുഖമാണോ?"))
        assertEquals(DetectedSourceLanguage.Neutral, ScriptLanguageDetector.detect("12345 67890"))
        assertEquals(DetectedSourceLanguage.UnsupportedScript, ScriptLanguageDetector.detect("Привет мир"))

        // Unsupported script in ViewModel fails honestly without calling TTS
        val speech = RecordingSpeechBridge()
        val vm = createViewModel(sampleFakeTranslator(), speech)
        try {
            vm.updateReadSpeakText("Привет мир")
            vm.selectReadSpeakLanguage(AppLanguage.TELUGU)
            vm.readSpeakAloud(allowRapidRepeat = true)
            assertTrue(vm.readSpeakUiState.value.isError)
            assertEquals(vm.currentReadSpeakStrings().unsupportedLanguageError, vm.readSpeakUiState.value.statusMessage)
            assertTrue(speech.spokenCalls.isEmpty())
        } finally {
            vm.voiceController.release()
            shadowOf(Looper.getMainLooper()).idle()
        }

        // MyMemory JSON parser checks
        val okJson = """{"responseData":{"translatedText":"നിങ്ങൾക്ക് സുഖമാണോ?"},"quotaFinished":false,"responseStatus":200}"""
        assertEquals(
            MyMemoryResponseParser.ParseOutcome.Translated("നിങ്ങൾക്ക് സുഖമാണോ?"),
            MyMemoryResponseParser.parse(okJson)
        )
        val quotaJson = """{"responseData":{"translatedText":"MYMEMORY WARNING: YOU USED ALL AVAILABLE FREE TRANSLATIONS"},"quotaFinished":true,"responseStatus":200}"""
        assertTrue(MyMemoryResponseParser.parse(quotaJson) is MyMemoryResponseParser.ParseOutcome.Failed)
    }
}
