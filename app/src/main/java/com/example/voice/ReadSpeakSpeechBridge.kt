package com.example.voice

import com.example.domain.AppLanguage

/**
 * Thin seam between MaataluViewModel's Read & Speak pipeline and [VoiceController].
 * Production delegates directly to [VoiceController]; unit/Robolectric tests can supply a
 * recording fake to verify exact translated text, TTS locale, and playback controls deterministically.
 */
interface ReadSpeakSpeechBridge {
    val isSpeaking: Boolean
    val isPaused: Boolean
    val activeSpeakingTag: String?

    fun refreshSupportedTtsLanguages(): List<AppLanguage>

    fun speakStrict(
        text: String,
        language: AppLanguage,
        tag: String,
        rememberForRepeat: Boolean = true
    ): SpeakStrictResult

    fun pauseSpeaking()
    fun resumeSpeaking()
    fun stopSpeaking()
    fun stopListening()
}

class VoiceControllerReadSpeakBridge(
    private val voiceController: VoiceController
) : ReadSpeakSpeechBridge {

    override val isSpeaking: Boolean
        get() = voiceController.isSpeaking.value

    override val isPaused: Boolean
        get() = voiceController.isPaused.value

    override val activeSpeakingTag: String?
        get() = voiceController.activeSpeakingTag.value

    override fun refreshSupportedTtsLanguages(): List<AppLanguage> =
        voiceController.refreshSupportedTtsLanguages()

    override fun speakStrict(
        text: String,
        language: AppLanguage,
        tag: String,
        rememberForRepeat: Boolean
    ): SpeakStrictResult = voiceController.speakStrict(
        text = text,
        language = language,
        tag = tag,
        rememberForRepeat = rememberForRepeat
    )

    override fun pauseSpeaking() = voiceController.pauseSpeaking()

    override fun resumeSpeaking() = voiceController.resumeSpeaking()

    override fun stopSpeaking() = voiceController.stopSpeaking()

    override fun stopListening() = voiceController.stopListening()
}
