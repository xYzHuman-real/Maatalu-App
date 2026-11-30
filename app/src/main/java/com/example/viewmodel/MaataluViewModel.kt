package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MaataluDatabase
import com.example.data.MessageHistoryRepository
import com.example.data.PreferencesRepository
import com.example.data.SentMessageEntity
import com.example.data.demo.DemoContactProvider
import com.example.data.demo.DemoIncomingMessageProvider
import com.example.data.demo.DemoNotificationProvider
import com.example.data.demo.SimulatedMessagingTransport
import com.example.data.demo.SimulatedTranslationEngine
import com.example.domain.AppLanguage
import com.example.domain.ContactProvider
import com.example.domain.ConversationEntry
import com.example.domain.DemoContact
import com.example.domain.DemoNotification
import com.example.domain.IncomingMessage
import com.example.domain.IncomingMessageProvider
import com.example.domain.MessagingTransport
import com.example.domain.NotificationProvider
import com.example.domain.SpeechSpeed
import com.example.domain.TranslationEngine
import com.example.domain.UserPreferences
import com.example.domain.VoiceCommand
import com.example.localization.AppLocalization
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2Localization
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3Localization
import com.example.localization.Phase3LocalizedStrings
import com.example.localization.ReadSpeakCommand
import com.example.localization.ReadSpeakCommandParser
import com.example.localization.ReadSpeakLocalization
import com.example.localization.ReadSpeakStrings
import com.example.localization.VoiceCommandParser
import com.example.translation.DetectedSourceLanguage
import com.example.translation.HybridReadSpeakTranslator
import com.example.translation.ReadSpeakTranslationProgress
import com.example.translation.ReadSpeakTranslationResult
import com.example.translation.ReadSpeakTranslator
import com.example.translation.ScriptLanguageDetector
import com.example.translation.TranslationEngineKind
import com.example.translation.TranslationModelAvailability
import com.example.voice.ReadSpeakSpeechBridge
import com.example.voice.SpeakStrictResult
import com.example.voice.VoiceController
import com.example.voice.VoiceControllerReadSpeakBridge
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SendStep {
    PICK_CONTACT,
    COMPOSE_MESSAGE,
    REVIEW_TRANSLATION,
    SENT_SUCCESS
}

data class SendMessageUiState(
    val step: SendStep = SendStep.PICK_CONTACT,
    val selectedContact: DemoContact? = null,
    val draftMessage: String = "",
    val translatedMessage: String = "",
    val overrideSendingLanguage: AppLanguage? = null,
    val isTranslating: Boolean = false,
    val isSending: Boolean = false,
    val validationError: String? = null,
    val lastSentTimestamp: Long = 0L
) {
    val hasActiveDraft: Boolean
        get() = selectedContact != null &&
            (step == SendStep.COMPOSE_MESSAGE || step == SendStep.REVIEW_TRANSLATION) &&
            draftMessage.isNotBlank()
}

data class HomeVoiceFeedback(
    val heardText: String = "",
    val assistantMessage: String = "",
    val isError: Boolean = false
)

data class ReadSpeakUiState(
    val text: String = "",
    val overrideLanguage: AppLanguage? = null,
    val detectedSourceLanguage: AppLanguage? = null,
    val isUnsupportedSourceScript: Boolean = false,
    val translatedText: String? = null,
    val translatedForSourceText: String? = null,
    val translatedSourceLanguage: AppLanguage? = null,
    val translatedTargetLanguage: AppLanguage? = null,
    val translationEngineKind: TranslationEngineKind = TranslationEngineKind.NO_TRANSLATION_NEEDED,
    val modelAvailability: TranslationModelAvailability = TranslationModelAvailability.NOT_NEEDED,
    val isTranslating: Boolean = false,
    val isDownloadingModel: Boolean = false,
    val translationProgressMessage: String? = null,
    val statusMessage: String? = null,
    val isError: Boolean = false,
    val missingVoiceLanguage: AppLanguage? = null,
    val availableAlternatives: List<AppLanguage> = emptyList(),
    val commandFeedback: String? = null
)

sealed interface NavigationEvent {
    data object ToSendMessage : NavigationEvent
    data object ToListenMessages : NavigationEvent
    data object ToNotifications : NavigationEvent
    data object ToReadSpeak : NavigationEvent
    data object ToHistory : NavigationEvent
    data object ToSettings : NavigationEvent
    data object ToTutorial : NavigationEvent
    data object ToHome : NavigationEvent
    data object GoBack : NavigationEvent
}

class MaataluViewModel internal constructor(
    application: Application,
    private val readSpeakTranslator: ReadSpeakTranslator,
    val voiceController: VoiceController,
    readSpeakSpeechBridgeOverride: ReadSpeakSpeechBridge?
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        readSpeakTranslator = HybridReadSpeakTranslator(application.applicationContext),
        voiceController = VoiceController(application),
        readSpeakSpeechBridgeOverride = null
    )

    private val preferencesRepository = PreferencesRepository(application)
    private val historyRepository = MessageHistoryRepository(
        MaataluDatabase.getInstance(application).sentMessageDao()
    )

    // Demo Providers (swappable via interfaces)
    private val contactProvider: ContactProvider = DemoContactProvider()
    private val incomingMessageProvider: IncomingMessageProvider = DemoIncomingMessageProvider()
    private val notificationProvider: NotificationProvider = DemoNotificationProvider()
    private val translationEngine: TranslationEngine = SimulatedTranslationEngine()
    private val messagingTransport: MessagingTransport = SimulatedMessagingTransport()

    private val readSpeakSpeechBridge: ReadSpeakSpeechBridge =
        readSpeakSpeechBridgeOverride ?: VoiceControllerReadSpeakBridge(voiceController)

    private val _preferencesLoaded = MutableStateFlow(false)
    val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = UserPreferences()
        )

    val sentHistory: StateFlow<List<SentMessageEntity>> = historyRepository.sentMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val demoContacts: List<DemoContact> = contactProvider.getContacts()
    private val baseIncomingMessages: List<IncomingMessage> = incomingMessageProvider.getIncomingMessages()
    val demoNotifications: List<DemoNotification> = notificationProvider.getNotifications()

    val incomingMessages: StateFlow<List<IncomingMessage>> = preferences
        .map { prefs ->
            baseIncomingMessages.map { msg ->
                val isRead = prefs.readIncomingMessageIds.contains(msg.id)
                msg.copy(isUnread = msg.isUnread && !isRead)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = baseIncomingMessages
        )

    val visibleNotifications: StateFlow<List<DemoNotification>> = preferences
        .map { prefs ->
            demoNotifications.filterNot { prefs.clearedNotificationIds.contains(it.id) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = demoNotifications
        )

    val unreadNotificationsCount: StateFlow<Int> = preferences
        .map { prefs ->
            demoNotifications.count { notif ->
                !prefs.clearedNotificationIds.contains(notif.id) &&
                    !prefs.readNotificationIds.contains(notif.id)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = demoNotifications.size
        )

    private val _activeIncomingMessageId = MutableStateFlow<String?>(null)
    val activeIncomingMessageId: StateFlow<String?> = _activeIncomingMessageId.asStateFlow()

    private val _activeNotificationId = MutableStateFlow<String?>(null)
    val activeNotificationId: StateFlow<String?> = _activeNotificationId.asStateFlow()

    private val _sendUiState = MutableStateFlow(SendMessageUiState())
    val sendUiState: StateFlow<SendMessageUiState> = _sendUiState.asStateFlow()

    private val _homeVoiceFeedback = MutableStateFlow(HomeVoiceFeedback())
    val homeVoiceFeedback: StateFlow<HomeVoiceFeedback> = _homeVoiceFeedback.asStateFlow()

    private val _showManualCommandSheet = MutableStateFlow(false)
    val showManualCommandSheet: StateFlow<Boolean> = _showManualCommandSheet.asStateFlow()

    private val _readSpeakUiState = MutableStateFlow(ReadSpeakUiState())
    val readSpeakUiState: StateFlow<ReadSpeakUiState> = _readSpeakUiState.asStateFlow()

    private val _navEvents = MutableSharedFlow<NavigationEvent>(extraBufferCapacity = 4)
    val navEvents: SharedFlow<NavigationEvent> = _navEvents.asSharedFlow()

    init {
        viewModelScope.launch {
            val initial = preferencesRepository.preferencesFlow.first()
            voiceController.updateSpeechSpeed(initial.speechSpeed)
            _preferencesLoaded.value = true
        }
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                voiceController.updateSpeechSpeed(prefs.speechSpeed)
            }
        }
    }

    private var lastSendConfirmTimeMillis: Long = 0L
    private var lastReadSpeakActionTimeMillis: Long = 0L
    private var translateJob: Job? = null
    private var readSpeakTranslateJob: Job? = null
    private var readSpeakModelCheckJob: Job? = null
    private var readSpeakTranslationRequestId: Long = 0L
    private var inFlightReadSpeakKey: Pair<String, AppLanguage>? = null
    private var pendingSpeakAfterTranslation: Boolean = false

    fun currentStrings(): LocalizedStrings = AppLocalization.stringsFor(preferences.value.nativeLanguage)

    fun currentPhase2Strings(): Phase2LocalizedStrings =
        Phase2Localization.forLanguage(preferences.value.nativeLanguage)

    fun currentPhase3Strings(): Phase3LocalizedStrings =
        Phase3Localization.forLanguage(preferences.value.nativeLanguage)

    fun currentReadSpeakStrings(): ReadSpeakStrings =
        ReadSpeakLocalization.forLanguage(preferences.value.nativeLanguage)

    // --- Language & Preferences ---

    fun selectNativeLanguage(language: AppLanguage, speakFeedback: Boolean = true) {
        viewModelScope.launch {
            preferencesRepository.setNativeLanguage(language)
            if (speakFeedback) {
                val strings = AppLocalization.stringsFor(language)
                voiceController.speak(strings.languageSelectedVoice, language, tag = "lang_native")
            }
        }
    }

    fun selectSendingLanguage(language: AppLanguage, speakFeedback: Boolean = true) {
        viewModelScope.launch {
            preferencesRepository.setSendingLanguage(language)
            if (speakFeedback) {
                val nativeLang = preferences.value.nativeLanguage
                val strings = AppLocalization.stringsFor(nativeLang)
                val confirmation = "${strings.outgoingLanguageSection}: ${language.nativeName}"
                voiceController.speak(confirmation, nativeLang, tag = "lang_send")
            }
        }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        voiceController.updateSpeechSpeed(speed)
        viewModelScope.launch {
            preferencesRepository.setSpeechSpeed(speed)
        }
    }

    fun completeOnboarding(nativeLanguage: AppLanguage, sendingLanguage: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.completeOnboarding(nativeLanguage, sendingLanguage)
        }
    }

    fun updateConsentStatus(privacyAccepted: Boolean, termsAccepted: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setConsentStatus(privacyAccepted, termsAccepted)
        }
    }

    fun completeGoogleSignIn(displayName: String, email: String) {
        viewModelScope.launch {
            preferencesRepository.setConsentStatus(privacyAccepted = true, termsAccepted = true)
            preferencesRepository.setAuthSession(
                mode = com.example.domain.AuthSessionMode.GOOGLE,
                displayName = displayName,
                email = email
            )
        }
    }

    fun enterDemoAuthMode() {
        viewModelScope.launch {
            preferencesRepository.setConsentStatus(privacyAccepted = true, termsAccepted = true)
            preferencesRepository.setAuthSession(
                mode = com.example.domain.AuthSessionMode.DEMO,
                displayName = "",
                email = ""
            )
        }
    }

    fun signOutAccount() {
        voiceController.stopSpeaking()
        viewModelScope.launch {
            preferencesRepository.setAuthSession(
                mode = com.example.domain.AuthSessionMode.NONE,
                displayName = "",
                email = ""
            )
        }
    }

    fun completeTutorial() {
        voiceController.stopSpeaking()
        viewModelScope.launch {
            preferencesRepository.setTutorialCompleted(true)
        }
    }

    fun completePermissionsOnboarding() {
        voiceController.stopSpeaking()
        viewModelScope.launch {
            preferencesRepository.setPermissionsOnboardingCompleted(true)
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setReducedMotion(enabled)
        }
    }

    companion object {
        const val READ_SPEAK_TAG = "read_speak_main"

        /**
         * Determines the exact next required step in the onboarding & auth pipeline:
         * Splash -> Language Onboarding -> Auth & Privacy Consent -> Tutorial -> Permission Setup -> Home.
         * Never skips to Home before all required steps are complete.
         */
        fun resolveRequiredStartRoute(
            prefs: UserPreferences,
            hasActiveGoogleUser: Boolean
        ): String {
            if (!prefs.onboardingCompleted) return "onboarding"
            val isAuthenticatedOrDemo = when (prefs.authMode) {
                com.example.domain.AuthSessionMode.GOOGLE -> hasActiveGoogleUser
                com.example.domain.AuthSessionMode.DEMO -> true
                com.example.domain.AuthSessionMode.NONE -> false
            }
            if (!prefs.hasRequiredConsent || !isAuthenticatedOrDemo) return "auth"
            if (!prefs.tutorialCompleted) return "tutorial"
            if (!prefs.permissionsOnboardingCompleted) return "permissions_onboarding"
            return "home"
        }
    }

    // --- Speech Output Helpers ---

    fun speakText(text: String, language: AppLanguage, tag: String) {
        if (voiceController.isSpeaking.value && voiceController.activeSpeakingTag.value == tag) {
            voiceController.stopSpeaking()
        } else {
            voiceController.speak(text, language, tag = tag)
        }
    }

    fun speakSlowly(text: String, language: AppLanguage, tag: String) {
        setSpeechSpeed(SpeechSpeed.SLOW)
        voiceController.speak(text, language, tag = tag)
    }

    fun pauseSpeaking() {
        voiceController.pauseSpeaking()
    }

    fun resumeSpeaking() {
        voiceController.resumeSpeaking()
    }

    fun stopSpeaking() {
        voiceController.stopSpeaking()
    }

    fun repeatLastOrExplainEmpty() {
        val repeated = voiceController.repeatLastSpoken()
        if (repeated == null) {
            val nativeLang = preferences.value.nativeLanguage
            voiceController.speak(currentPhase2Strings().nothingToRepeatVoice, nativeLang, "repeat_empty")
        }
    }

    // --- Context-Aware Voice Assistant ---

    fun startHomeVoiceListening(currentRoute: String = "home") {
        val lang = preferences.value.nativeLanguage
        _homeVoiceFeedback.value = HomeVoiceFeedback()
        voiceController.startListening(lang) { recognized ->
            handleVoiceCommandText(recognized, currentRoute = currentRoute)
        }
    }

    fun stopVoiceListening() {
        voiceController.stopListening()
    }

    fun openManualCommandSheet() {
        voiceController.resetListeningError()
        _showManualCommandSheet.value = true
    }

    fun dismissManualCommandSheet() {
        _showManualCommandSheet.value = false
    }

    fun handleVoiceCommandText(rawText: String, currentRoute: String = "home") {
        _showManualCommandSheet.value = false
        val strings = currentStrings()
        val p2 = currentPhase2Strings()
        val p3 = currentPhase3Strings()
        val nativeLang = preferences.value.nativeLanguage
        val command = VoiceCommandParser.parse(rawText, demoContacts)

        when (command) {
            is VoiceCommand.SendMessageTo -> {
                val matched = VoiceCommandParser.findContactInTranscript(
                    command.contactQuery.lowercase(),
                    demoContacts
                ) ?: demoContacts.firstOrNull {
                    it.name.contains(command.contactQuery, ignoreCase = true)
                }

                if (matched != null) {
                    val spoken = String.format(p3.openingMessageToContactVoice, matched.name)
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = spoken
                    )
                    voiceController.speak(spoken, nativeLang, "cmd_send_to")
                    val existingDraft = if (_sendUiState.value.selectedContact?.id == matched.id) {
                        _sendUiState.value.draftMessage
                    } else {
                        ""
                    }
                    _sendUiState.value = SendMessageUiState(
                        step = SendStep.COMPOSE_MESSAGE,
                        selectedContact = matched,
                        draftMessage = existingDraft
                    )
                    _navEvents.tryEmit(NavigationEvent.ToSendMessage)
                } else {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p3.contactNotFoundVoice,
                        isError = true
                    )
                    voiceController.speak(p3.contactNotFoundVoice, nativeLang, "cmd_send_not_found")
                    openSendMessagePreservingDraft()
                    _navEvents.tryEmit(NavigationEvent.ToSendMessage)
                }
            }
            VoiceCommand.SendMessage -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.openingSendMessageVoice
                )
                voiceController.speak(strings.openingSendMessageVoice, nativeLang, "cmd_send")
                openSendMessagePreservingDraft()
                _navEvents.tryEmit(NavigationEvent.ToSendMessage)
            }
            VoiceCommand.ReadLatestMessage -> {
                val latest = incomingMessages.value.firstOrNull { it.isUnread }
                    ?: incomingMessages.value.firstOrNull()
                if (latest != null) {
                    openIncomingMessage(latest.id)
                    val spoken = "${p3.readingLatestMessageVoice} ${latest.senderName}. ${latest.translatedFor(nativeLang)}"
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = spoken
                    )
                    voiceController.speak(spoken, nativeLang, "msg_trans_${latest.id}")
                    _navEvents.tryEmit(NavigationEvent.ToListenMessages)
                } else {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = strings.openingMessagesVoice
                    )
                    voiceController.speak(strings.openingMessagesVoice, nativeLang, "cmd_msg")
                    _navEvents.tryEmit(NavigationEvent.ToListenMessages)
                }
            }
            VoiceCommand.ExplainCurrentMessage -> {
                val openMsg = incomingMessages.value.firstOrNull { it.id == _activeIncomingMessageId.value }
                val openNotif = visibleNotifications.value.firstOrNull { it.id == _activeNotificationId.value }

                when {
                    currentRoute == "listen_messages" && openMsg != null -> {
                        val explanation = openMsg.explanationFor(nativeLang)
                        _homeVoiceFeedback.value = HomeVoiceFeedback(heardText = rawText, assistantMessage = explanation)
                        voiceController.speak(explanation, nativeLang, "msg_exp_${openMsg.id}")
                    }
                    currentRoute == "notifications" && openNotif != null -> {
                        val explanation = openNotif.explanationFor(nativeLang)
                        _homeVoiceFeedback.value = HomeVoiceFeedback(heardText = rawText, assistantMessage = explanation)
                        voiceController.speak(explanation, nativeLang, "notif_exp_${openNotif.id}")
                    }
                    else -> {
                        val latest = openMsg
                            ?: incomingMessages.value.firstOrNull { it.isUnread }
                            ?: incomingMessages.value.firstOrNull()
                        if (latest != null) {
                            openIncomingMessage(latest.id)
                            val explanation = "${latest.senderName}. ${latest.explanationFor(nativeLang)}"
                            _homeVoiceFeedback.value = HomeVoiceFeedback(heardText = rawText, assistantMessage = explanation)
                            voiceController.speak(explanation, nativeLang, "msg_exp_${latest.id}")
                            _navEvents.tryEmit(NavigationEvent.ToListenMessages)
                        }
                    }
                }
            }
            VoiceCommand.SpeakSlower -> {
                setSpeechSpeed(SpeechSpeed.SLOW)
                val openMsg = incomingMessages.value.firstOrNull { it.id == _activeIncomingMessageId.value }
                val openNotif = visibleNotifications.value.firstOrNull { it.id == _activeNotificationId.value }
                val followUp = when {
                    currentRoute == "listen_messages" && openMsg != null ->
                        "${p3.speakingSlowerVoice} ${openMsg.translatedFor(nativeLang)}"
                    currentRoute == "notifications" && openNotif != null ->
                        "${p3.speakingSlowerVoice} ${openNotif.translatedFor(nativeLang)}"
                    else -> p3.speakingSlowerVoice
                }
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = p3.speakingSlowerVoice
                )
                voiceController.speak(followUp, nativeLang, "cmd_slow")
            }
            VoiceCommand.ReadMessages -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.openingMessagesVoice
                )
                voiceController.speak(strings.openingMessagesVoice, nativeLang, "cmd_msg")
                _navEvents.tryEmit(NavigationEvent.ToListenMessages)
            }
            VoiceCommand.ReadNotifications -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.openingNotificationsVoice
                )
                voiceController.speak(strings.openingNotificationsVoice, nativeLang, "cmd_notif")
                _navEvents.tryEmit(NavigationEvent.ToNotifications)
            }
            VoiceCommand.OpenReadSpeak -> {
                val rs = currentReadSpeakStrings()
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = rs.screenTitle
                )
                voiceController.speak(rs.screenTitle, nativeLang, "cmd_read_speak")
                _navEvents.tryEmit(NavigationEvent.ToReadSpeak)
            }
            VoiceCommand.OpenHistory -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.openingHistoryVoice
                )
                voiceController.speak(strings.openingHistoryVoice, nativeLang, "cmd_hist")
                _navEvents.tryEmit(NavigationEvent.ToHistory)
            }
            VoiceCommand.OpenSettings -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.openingSettingsVoice
                )
                voiceController.speak(strings.openingSettingsVoice, nativeLang, "cmd_set")
                _navEvents.tryEmit(NavigationEvent.ToSettings)
            }
            VoiceCommand.Help -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.helpVoiceResponse
                )
                voiceController.speak(strings.helpVoiceResponse, nativeLang, "cmd_help")
            }
            VoiceCommand.GoHome -> {
                if (currentRoute == "home") {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p2.alreadyOnHomeVoice
                    )
                    voiceController.speak(p2.alreadyOnHomeVoice, nativeLang, "cmd_home_already")
                } else {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p3.goingHomeVoice
                    )
                    voiceController.speak(p3.goingHomeVoice, nativeLang, "cmd_home")
                    _navEvents.tryEmit(NavigationEvent.ToHome)
                }
            }
            VoiceCommand.GoBack -> {
                if (currentRoute == "home") {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p2.alreadyOnHomeVoice
                    )
                    voiceController.speak(p2.alreadyOnHomeVoice, nativeLang, "cmd_back_home")
                } else {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p2.goingBackVoice
                    )
                    voiceController.speak(p2.goingBackVoice, nativeLang, "cmd_back")
                    _navEvents.tryEmit(NavigationEvent.GoBack)
                }
            }
            VoiceCommand.RepeatThat -> {
                val repeated = voiceController.repeatLastSpoken()
                if (repeated != null) {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = "${p2.repeatingLastVoice} ${repeated.first}"
                    )
                } else {
                    _homeVoiceFeedback.value = HomeVoiceFeedback(
                        heardText = rawText,
                        assistantMessage = p2.nothingToRepeatVoice
                    )
                    voiceController.speak(p2.nothingToRepeatVoice, nativeLang, "cmd_repeat_empty")
                }
            }
            is VoiceCommand.Unrecognized -> {
                _homeVoiceFeedback.value = HomeVoiceFeedback(
                    heardText = rawText,
                    assistantMessage = strings.voiceUnrecognizedFeedback,
                    isError = true
                )
                voiceController.speak(strings.voiceUnrecognizedFeedback, nativeLang, "cmd_err")
            }
        }
    }

    fun showVoiceErrorFeedback(message: String) {
        _homeVoiceFeedback.value = HomeVoiceFeedback(
            heardText = "",
            assistantMessage = message,
            isError = true
        )
    }

    fun clearHomeVoiceFeedback() {
        _homeVoiceFeedback.value = HomeVoiceFeedback()
    }

    // --- Send Message Simulated Flow ---

    fun resetSendFlow() {
        translateJob?.cancel()
        voiceController.stopSpeaking()
        voiceController.stopListening()
        _sendUiState.value = SendMessageUiState()
    }

    fun showSendValidationError(message: String) {
        _sendUiState.update { it.copy(validationError = message) }
    }

    /**
     * Preserves an active draft when navigating away and returning,
     * while cleanly starting fresh if the previous message was already sent.
     */
    fun openSendMessagePreservingDraft() {
        if (_sendUiState.value.step == SendStep.SENT_SUCCESS) {
            resetSendFlow()
        }
    }

    fun selectContactForMessage(contact: DemoContact) {
        _sendUiState.update { current ->
            val preserveDraft = current.selectedContact?.id == contact.id
            current.copy(
                selectedContact = contact,
                step = SendStep.COMPOSE_MESSAGE,
                draftMessage = if (preserveDraft) current.draftMessage else "",
                translatedMessage = if (preserveDraft) current.translatedMessage else "",
                validationError = null
            )
        }
    }

    fun updateDraftMessage(text: String) {
        _sendUiState.update {
            it.copy(draftMessage = text, validationError = null)
        }
    }

    fun startReplyToContactByName(senderName: String) {
        voiceController.stopSpeaking()
        voiceController.stopListening()
        val matched = demoContacts.firstOrNull {
            it.name.equals(senderName, ignoreCase = true)
        }
        _sendUiState.value = if (matched != null) {
            SendMessageUiState(
                step = SendStep.COMPOSE_MESSAGE,
                selectedContact = matched
            )
        } else {
            SendMessageUiState()
        }
    }

    fun clearDraftMessage() {
        _sendUiState.update { it.copy(draftMessage = "", validationError = null) }
    }

    fun startDictatingMessage(replaceExisting: Boolean = false) {
        val lang = preferences.value.nativeLanguage
        voiceController.startListening(lang) { recognized ->
            val current = _sendUiState.value.draftMessage.trim()
            val updated = if (replaceExisting || current.isEmpty()) recognized else "$current $recognized"
            _sendUiState.update { it.copy(draftMessage = updated, validationError = null) }
        }
    }

    fun translateAndPreviewMessage(targetLanguageOverride: AppLanguage? = null) {
        val state = _sendUiState.value
        val draft = state.draftMessage.trim()
        if (draft.isEmpty()) {
            _sendUiState.update { it.copy(validationError = currentStrings().emptyMessageError) }
            return
        }

        val sourceLang = preferences.value.nativeLanguage
        val targetLang = targetLanguageOverride ?: state.overrideSendingLanguage ?: preferences.value.sendingLanguage

        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            _sendUiState.update {
                it.copy(
                    step = SendStep.REVIEW_TRANSLATION,
                    overrideSendingLanguage = targetLang,
                    isTranslating = true,
                    validationError = null
                )
            }
            val result = runCatching {
                translationEngine.translate(draft, sourceLang, targetLang)
            }.getOrNull()

            if (result != null) {
                _sendUiState.update {
                    it.copy(
                        translatedMessage = result.translatedText,
                        isTranslating = false
                    )
                }
            } else {
                _sendUiState.update {
                    it.copy(
                        translatedMessage = draft,
                        isTranslating = false
                    )
                }
            }
        }
    }

    fun editDraftFromReview() {
        translateJob?.cancel()
        voiceController.stopSpeaking()
        _sendUiState.update { it.copy(step = SendStep.COMPOSE_MESSAGE, isTranslating = false, validationError = null) }
    }

    fun goBackToContacts() {
        translateJob?.cancel()
        voiceController.stopSpeaking()
        _sendUiState.update { it.copy(step = SendStep.PICK_CONTACT, isTranslating = false, validationError = null) }
    }

    fun confirmAndSendDemoMessage() {
        val now = System.currentTimeMillis()
        if (now - lastSendConfirmTimeMillis < 900L) return
        val state = _sendUiState.value
        val contact = state.selectedContact ?: return
        if (state.isSending || state.isTranslating || state.draftMessage.isBlank() || state.translatedMessage.isBlank()) {
            return
        }
        lastSendConfirmTimeMillis = now
        // Synchronously lock isSending before launching coroutine to prevent duplicate taps
        _sendUiState.update { it.copy(isSending = true, validationError = null) }

        val sourceLang = preferences.value.nativeLanguage
        val targetLang = state.overrideSendingLanguage ?: preferences.value.sendingLanguage
        val strings = currentStrings()
        val draftClean = state.draftMessage.trim()
        val translatedClean = state.translatedMessage.trim()

        viewModelScope.launch {
            val outcome = runCatching {
                messagingTransport.sendMessage(
                    contact = contact,
                    originalText = draftClean,
                    translatedText = translatedClean,
                    sourceLanguage = sourceLang,
                    targetLanguage = targetLang
                )
            }.getOrNull()

            if (outcome != null && outcome.success) {
                runCatching {
                    historyRepository.saveSentMessage(
                        SentMessageEntity(
                            contactId = contact.id,
                            contactName = contact.name,
                            contactRelation = contact.relation(sourceLang),
                            originalText = draftClean,
                            originalLanguageCode = sourceLang.code,
                            translatedText = translatedClean,
                            sendingLanguageCode = targetLang.code,
                            timestampMillis = outcome.timestampMillis,
                            isSimulated = outcome.isSimulated
                        )
                    )
                }
                preferencesRepository.recordRecentContact(contact.id)
                _sendUiState.update {
                    it.copy(
                        isSending = false,
                        step = SendStep.SENT_SUCCESS,
                        lastSentTimestamp = outcome.timestampMillis,
                        validationError = null
                    )
                }
                voiceController.speak(strings.sentSuccessSpoken, sourceLang, tag = "send_done")
            } else {
                _sendUiState.update {
                    it.copy(
                        isSending = false,
                        validationError = outcome?.errorMessage ?: strings.emptyMessageError
                    )
                }
            }
        }
    }

    /**
     * Builds a simulated per-contact conversation thread merging sample incoming messages
     * and locally saved Room sent messages.
     */
    fun buildConversationForContact(
        contact: DemoContact,
        sentList: List<SentMessageEntity>,
        incomingList: List<IncomingMessage>,
        nativeLang: AppLanguage,
        youLabel: String
    ): List<ConversationEntry> {
        val timeFormatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
        val incomingEntries = incomingList
            .filter { it.senderName.equals(contact.name, ignoreCase = true) }
            .map { msg ->
                ConversationEntry(
                    id = "in_${msg.id}",
                    isFromUser = false,
                    senderLabel = msg.senderName,
                    originalText = msg.originalText,
                    translatedText = msg.translatedFor(nativeLang),
                    originalLanguage = msg.originalLanguage,
                    translatedLanguage = nativeLang,
                    timeLabel = msg.timeLabel,
                    isSimulated = true
                )
            }
        val sentEntries = sentList
            .filter {
                it.contactId == contact.id || it.contactName.equals(contact.name, ignoreCase = true)
            }
            .sortedBy { it.timestampMillis }
            .map { sent ->
                ConversationEntry(
                    id = "out_${sent.id}",
                    isFromUser = true,
                    senderLabel = youLabel,
                    originalText = sent.originalText,
                    translatedText = sent.translatedText,
                    originalLanguage = AppLanguage.fromCode(sent.originalLanguageCode),
                    translatedLanguage = AppLanguage.fromCode(sent.sendingLanguageCode),
                    timeLabel = timeFormatter.format(Date(sent.timestampMillis)),
                    isSimulated = sent.isSimulated
                )
            }
        return incomingEntries + sentEntries
    }

    // --- Incoming Messages (Persisted Read State) ---

    fun openIncomingMessage(messageId: String?) {
        _activeIncomingMessageId.value = messageId
        if (messageId != null) {
            markIncomingMessageRead(messageId)
        }
    }

    fun markIncomingMessageRead(messageId: String) {
        viewModelScope.launch {
            preferencesRepository.markIncomingMessageRead(messageId)
        }
    }

    // --- Notification Center (Persisted Read & Cleared State) ---

    fun openNotification(notificationId: String?) {
        _activeNotificationId.value = notificationId
        if (notificationId != null) {
            markNotificationRead(notificationId)
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            preferencesRepository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        val visibleIds = visibleNotifications.value.map { it.id }
        if (visibleIds.isEmpty()) return
        viewModelScope.launch {
            preferencesRepository.markAllNotificationsRead(visibleIds)
        }
    }

    fun clearReadNotifications() {
        val readIds = preferences.value.readNotificationIds
        val toClear = visibleNotifications.value
            .filter { readIds.contains(it.id) }
            .map { it.id }
        if (toClear.isEmpty()) return
        viewModelScope.launch {
            preferencesRepository.clearNotifications(toClear)
        }
    }

    fun restoreDemoNotifications() {
        viewModelScope.launch {
            preferencesRepository.restoreAllDemoNotifications()
        }
    }

    // --- History Management ---

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            historyRepository.deleteMessage(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }

    // --- Phase 7: Read & Speak (Genuine Non-AI Translation + Native Device TTS & Rule-Based Commands) ---

    fun effectiveReadSpeakLanguage(): AppLanguage =
        _readSpeakUiState.value.overrideLanguage ?: preferences.value.nativeLanguage

    fun refreshReadSpeakVoices() {
        readSpeakSpeechBridge.refreshSupportedTtsLanguages()
        refreshReadSpeakTranslationStatus()
    }

    private fun cancelReadSpeakTranslation(resetBusyState: Boolean = true) {
        readSpeakTranslationRequestId += 1L
        readSpeakTranslateJob?.cancel()
        readSpeakTranslateJob = null
        inFlightReadSpeakKey = null
        pendingSpeakAfterTranslation = false
        if (resetBusyState) {
            _readSpeakUiState.update { current ->
                current.copy(
                    isTranslating = false,
                    isDownloadingModel = false,
                    translationProgressMessage = null
                )
            }
        }
    }

    private fun formatLanguageDisplayName(language: AppLanguage): String =
        "${language.nativeName} (${language.englishName})"

    private fun formatLanguageList(languages: List<AppLanguage>): String =
        languages.distinct().joinToString(", ") { formatLanguageDisplayName(it) }

    private fun refreshReadSpeakTranslationStatus() {
        val trimmed = _readSpeakUiState.value.text.trim()
        val targetLang = effectiveReadSpeakLanguage()
        val detected = ScriptLanguageDetector.detect(trimmed)
        val detectedLang = (detected as? DetectedSourceLanguage.Known)?.language
        val unsupported = detected is DetectedSourceLanguage.UnsupportedScript

        val engineKind = when {
            unsupported -> TranslationEngineKind.NO_TRANSLATION_NEEDED
            else -> readSpeakTranslator.engineKindFor(detectedLang, targetLang)
        }
        val immediateAvailability = when {
            unsupported -> TranslationModelAvailability.UNSUPPORTED
            detectedLang == null || detectedLang == targetLang -> TranslationModelAvailability.NOT_NEEDED
            engineKind == TranslationEngineKind.ONLINE_MYMEMORY -> TranslationModelAvailability.ONLINE_REQUIRED
            else -> _readSpeakUiState.value.modelAvailability
        }

        _readSpeakUiState.update { current ->
            current.copy(
                detectedSourceLanguage = detectedLang,
                isUnsupportedSourceScript = unsupported,
                translationEngineKind = engineKind,
                modelAvailability = immediateAvailability
            )
        }

        readSpeakModelCheckJob?.cancel()
        if (!unsupported && detectedLang != null && detectedLang != targetLang) {
            readSpeakModelCheckJob = viewModelScope.launch {
                val availability = runCatching {
                    readSpeakTranslator.checkAvailability(detectedLang, targetLang)
                }.getOrDefault(TranslationModelAvailability.NOT_DOWNLOADED)
                if (_readSpeakUiState.value.text.trim() == trimmed &&
                    effectiveReadSpeakLanguage() == targetLang &&
                    !_readSpeakUiState.value.isDownloadingModel
                ) {
                    _readSpeakUiState.update { it.copy(modelAvailability = availability) }
                }
            }
        }
    }

    fun updateReadSpeakText(text: String) {
        val newTrimmed = text.trim()
        val previous = _readSpeakUiState.value
        val textChanged = newTrimmed != previous.text.trim()
        if (textChanged && readSpeakTranslateJob?.isActive == true) {
            cancelReadSpeakTranslation(resetBusyState = true)
        }
        if (textChanged && readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG) {
            readSpeakSpeechBridge.stopSpeaking()
        }

        val detected = ScriptLanguageDetector.detect(newTrimmed)
        val detectedLang = (detected as? DetectedSourceLanguage.Known)?.language
        val unsupported = detected is DetectedSourceLanguage.UnsupportedScript
        val keepTranslation = !textChanged && previous.translatedForSourceText == newTrimmed

        _readSpeakUiState.update { current ->
            current.copy(
                text = text,
                detectedSourceLanguage = detectedLang,
                isUnsupportedSourceScript = unsupported,
                translatedText = if (keepTranslation) current.translatedText else null,
                translatedForSourceText = if (keepTranslation) current.translatedForSourceText else null,
                translatedSourceLanguage = if (keepTranslation) current.translatedSourceLanguage else null,
                translatedTargetLanguage = if (keepTranslation) current.translatedTargetLanguage else null,
                statusMessage = if (current.isError && text.isNotBlank()) null else current.statusMessage,
                isError = if (text.isNotBlank()) false else current.isError,
                missingVoiceLanguage = if (textChanged) null else current.missingVoiceLanguage,
                commandFeedback = null
            )
        }
        refreshReadSpeakTranslationStatus()
    }

    fun pasteReadSpeakText(clipboardText: String?) {
        val rs = currentReadSpeakStrings()
        val pasted = clipboardText?.trim().orEmpty()
        if (pasted.isEmpty()) {
            _readSpeakUiState.update {
                it.copy(
                    statusMessage = rs.clipboardEmptyHint,
                    isError = true,
                    missingVoiceLanguage = null,
                    commandFeedback = null
                )
            }
            return
        }
        cancelReadSpeakTranslation(resetBusyState = true)
        if (readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG) {
            readSpeakSpeechBridge.stopSpeaking()
        }
        val currentText = _readSpeakUiState.value.text
        val updated = if (currentText.isBlank()) pasted else "${currentText.trimEnd()}\n$pasted"
        val detected = ScriptLanguageDetector.detect(updated)
        val detectedLang = (detected as? DetectedSourceLanguage.Known)?.language
        val unsupported = detected is DetectedSourceLanguage.UnsupportedScript

        _readSpeakUiState.update { current ->
            current.copy(
                text = updated,
                detectedSourceLanguage = detectedLang,
                isUnsupportedSourceScript = unsupported,
                translatedText = null,
                translatedForSourceText = null,
                translatedSourceLanguage = null,
                translatedTargetLanguage = null,
                statusMessage = null,
                isError = false,
                missingVoiceLanguage = null,
                commandFeedback = null
            )
        }
        refreshReadSpeakTranslationStatus()
    }

    fun clearReadSpeakText() {
        cancelReadSpeakTranslation(resetBusyState = true)
        readSpeakModelCheckJob?.cancel()
        readSpeakSpeechBridge.stopSpeaking()
        readSpeakSpeechBridge.stopListening()
        _readSpeakUiState.update { current ->
            current.copy(
                text = "",
                detectedSourceLanguage = null,
                isUnsupportedSourceScript = false,
                translatedText = null,
                translatedForSourceText = null,
                translatedSourceLanguage = null,
                translatedTargetLanguage = null,
                translationEngineKind = TranslationEngineKind.NO_TRANSLATION_NEEDED,
                modelAvailability = TranslationModelAvailability.NOT_NEEDED,
                isTranslating = false,
                isDownloadingModel = false,
                translationProgressMessage = null,
                statusMessage = null,
                isError = false,
                missingVoiceLanguage = null,
                availableAlternatives = emptyList(),
                commandFeedback = null
            )
        }
    }

    fun selectReadSpeakLanguage(language: AppLanguage) {
        if (readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG) {
            readSpeakSpeechBridge.stopSpeaking()
        }
        cancelReadSpeakTranslation(resetBusyState = true)
        val supported = readSpeakSpeechBridge.refreshSupportedTtsLanguages()
        val isSupported = supported.contains(language)
        _readSpeakUiState.update { current ->
            current.copy(
                overrideLanguage = language,
                translatedText = null,
                translatedForSourceText = null,
                translatedSourceLanguage = null,
                translatedTargetLanguage = null,
                statusMessage = null,
                isError = false,
                missingVoiceLanguage = null,
                availableAlternatives = if (isSupported) emptyList() else supported,
                commandFeedback = null
            )
        }
        refreshReadSpeakTranslationStatus()
    }

    fun translateReadSpeakPreview() {
        runReadSpeakTranslationPipeline(speakAfter = false, allowRapidRepeat = true)
    }

    fun readSpeakAloud(allowRapidRepeat: Boolean = false) {
        runReadSpeakTranslationPipeline(speakAfter = true, allowRapidRepeat = allowRapidRepeat)
    }

    private fun runReadSpeakTranslationPipeline(
        speakAfter: Boolean,
        allowRapidRepeat: Boolean
    ) {
        val now = System.currentTimeMillis()
        if (!allowRapidRepeat && now - lastReadSpeakActionTimeMillis < 300L) return
        lastReadSpeakActionTimeMillis = now

        val rs = currentReadSpeakStrings()
        val trimmed = _readSpeakUiState.value.text.trim()
        if (trimmed.isEmpty()) {
            cancelReadSpeakTranslation(resetBusyState = true)
            readSpeakSpeechBridge.stopSpeaking()
            _readSpeakUiState.update {
                it.copy(
                    statusMessage = rs.emptyTextError,
                    isError = true,
                    missingVoiceLanguage = null,
                    availableAlternatives = emptyList()
                )
            }
            return
        }

        val targetLang = effectiveReadSpeakLanguage()
        val detected = ScriptLanguageDetector.detect(trimmed)

        if (detected is DetectedSourceLanguage.UnsupportedScript) {
            cancelReadSpeakTranslation(resetBusyState = true)
            readSpeakSpeechBridge.stopSpeaking()
            _readSpeakUiState.update {
                it.copy(
                    detectedSourceLanguage = null,
                    isUnsupportedSourceScript = true,
                    translatedText = null,
                    translatedForSourceText = null,
                    translatedSourceLanguage = null,
                    translatedTargetLanguage = null,
                    modelAvailability = TranslationModelAvailability.UNSUPPORTED,
                    statusMessage = rs.unsupportedLanguageError,
                    isError = true,
                    missingVoiceLanguage = null,
                    availableAlternatives = emptyList()
                )
            }
            return
        }

        val sourceLang = (detected as? DetectedSourceLanguage.Known)?.language
        if (sourceLang == null || sourceLang == targetLang) {
            // Source text is already in target language (or language-neutral numbers/symbols).
            cancelReadSpeakTranslation(resetBusyState = true)
            _readSpeakUiState.update {
                it.copy(
                    detectedSourceLanguage = sourceLang,
                    isUnsupportedSourceScript = false,
                    translatedText = null,
                    translatedForSourceText = null,
                    translatedSourceLanguage = null,
                    translatedTargetLanguage = null,
                    translationEngineKind = TranslationEngineKind.NO_TRANSLATION_NEEDED,
                    modelAvailability = TranslationModelAvailability.NOT_NEEDED
                )
            }
            if (speakAfter) {
                speakReadSpeakTextStrict(trimmed, targetLang)
            }
            return
        }

        // Reuse already-verified translation for the exact same input and target language.
        val snapshot = _readSpeakUiState.value
        val cachedTranslation = snapshot.translatedText
        if (!cachedTranslation.isNullOrBlank() &&
            snapshot.translatedForSourceText == trimmed &&
            snapshot.translatedSourceLanguage == sourceLang &&
            snapshot.translatedTargetLanguage == targetLang
        ) {
            if (speakAfter) {
                speakReadSpeakTextStrict(cachedTranslation, targetLang)
            }
            return
        }

        // Prevent duplicate concurrent translation requests for the exact same text & target language.
        val requestKey = trimmed to targetLang
        if (readSpeakTranslateJob?.isActive == true && inFlightReadSpeakKey == requestKey) {
            if (speakAfter) {
                pendingSpeakAfterTranslation = true
            }
            return
        }

        // Start a single tracked translation request, cancelling any stale request immediately.
        cancelReadSpeakTranslation(resetBusyState = false)
        if (readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG) {
            readSpeakSpeechBridge.stopSpeaking()
        }

        val requestId = readSpeakTranslationRequestId
        inFlightReadSpeakKey = requestKey
        pendingSpeakAfterTranslation = speakAfter
        val expectedEngineKind = readSpeakTranslator.engineKindFor(sourceLang, targetLang)

        _readSpeakUiState.update { current ->
            current.copy(
                detectedSourceLanguage = sourceLang,
                isUnsupportedSourceScript = false,
                translatedText = null,
                translatedForSourceText = null,
                translatedSourceLanguage = null,
                translatedTargetLanguage = null,
                translationEngineKind = expectedEngineKind,
                isTranslating = true,
                isDownloadingModel = false,
                translationProgressMessage = String.format(
                    rs.translatingToTemplate,
                    formatLanguageDisplayName(targetLang)
                ),
                statusMessage = null,
                isError = false,
                missingVoiceLanguage = null,
                availableAlternatives = emptyList()
            )
        }

        readSpeakTranslateJob = viewModelScope.launch {
            try {
                val result = readSpeakTranslator.translate(
                    text = trimmed,
                    sourceLanguage = sourceLang,
                    targetLanguage = targetLang
                ) { progress ->
                    if (requestId != readSpeakTranslationRequestId) return@translate
                    val latestStrings = currentReadSpeakStrings()
                    when (progress) {
                        ReadSpeakTranslationProgress.CheckingModel -> {
                            _readSpeakUiState.update {
                                it.copy(
                                    isTranslating = true,
                                    isDownloadingModel = false,
                                    translationProgressMessage = String.format(
                                        latestStrings.translatingToTemplate,
                                        formatLanguageDisplayName(targetLang)
                                    )
                                )
                            }
                        }
                        is ReadSpeakTranslationProgress.DownloadingModel -> {
                            _readSpeakUiState.update {
                                it.copy(
                                    isTranslating = true,
                                    isDownloadingModel = true,
                                    modelAvailability = TranslationModelAvailability.DOWNLOADING,
                                    translationProgressMessage = String.format(
                                        latestStrings.downloadingModelTemplate,
                                        formatLanguageList(progress.languages)
                                    )
                                )
                            }
                        }
                        is ReadSpeakTranslationProgress.Translating -> {
                            val msg = if (progress.totalChunks > 1) {
                                String.format(
                                    latestStrings.translatingPartTemplate,
                                    (progress.completedChunks + 1).coerceAtMost(progress.totalChunks),
                                    progress.totalChunks
                                )
                            } else {
                                String.format(
                                    latestStrings.translatingToTemplate,
                                    formatLanguageDisplayName(targetLang)
                                )
                            }
                            _readSpeakUiState.update {
                                it.copy(
                                    isTranslating = true,
                                    isDownloadingModel = false,
                                    translationProgressMessage = msg
                                )
                            }
                        }
                    }
                }

                // Discard stale results if user switched languages, edited text, stopped, or left screen.
                if (requestId != readSpeakTranslationRequestId ||
                    _readSpeakUiState.value.text.trim() != trimmed ||
                    effectiveReadSpeakLanguage() != targetLang
                ) {
                    return@launch
                }

                val shouldSpeakNow = pendingSpeakAfterTranslation
                inFlightReadSpeakKey = null
                pendingSpeakAfterTranslation = false
                val latestStrings = currentReadSpeakStrings()

                when (result) {
                    is ReadSpeakTranslationResult.Success -> {
                        val updatedAvailability = when (result.engineKind) {
                            TranslationEngineKind.ON_DEVICE_MLKIT -> TranslationModelAvailability.READY_OFFLINE
                            TranslationEngineKind.ONLINE_MYMEMORY -> TranslationModelAvailability.ONLINE_REQUIRED
                            TranslationEngineKind.NO_TRANSLATION_NEEDED -> TranslationModelAvailability.NOT_NEEDED
                        }
                        _readSpeakUiState.update {
                            it.copy(
                                detectedSourceLanguage = result.sourceLanguage,
                                translatedText = result.translatedText,
                                translatedForSourceText = trimmed,
                                translatedSourceLanguage = result.sourceLanguage,
                                translatedTargetLanguage = result.targetLanguage,
                                translationEngineKind = result.engineKind,
                                modelAvailability = updatedAvailability,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = null,
                                isError = false,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                        if (shouldSpeakNow) {
                            speakReadSpeakTextStrict(result.translatedText, result.targetLanguage)
                        }
                    }

                    is ReadSpeakTranslationResult.OfflineModelRequired -> {
                        // Never speak original English text when target translation model is missing.
                        _readSpeakUiState.update {
                            it.copy(
                                translatedText = null,
                                translatedForSourceText = null,
                                translatedSourceLanguage = null,
                                translatedTargetLanguage = null,
                                modelAvailability = TranslationModelAvailability.NOT_DOWNLOADED,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = String.format(
                                    latestStrings.offlineModelRequiredTemplate,
                                    formatLanguageList(result.missingLanguages)
                                ),
                                isError = true,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                    }

                    is ReadSpeakTranslationResult.NetworkRequiredForLanguage -> {
                        _readSpeakUiState.update {
                            it.copy(
                                translatedText = null,
                                translatedForSourceText = null,
                                translatedSourceLanguage = null,
                                translatedTargetLanguage = null,
                                modelAvailability = TranslationModelAvailability.ONLINE_REQUIRED,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = String.format(
                                    latestStrings.offlineOnlineOnlyLanguageTemplate,
                                    formatLanguageDisplayName(result.language)
                                ),
                                isError = true,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                    }

                    is ReadSpeakTranslationResult.UnsupportedLanguage -> {
                        _readSpeakUiState.update {
                            it.copy(
                                translatedText = null,
                                translatedForSourceText = null,
                                translatedSourceLanguage = null,
                                translatedTargetLanguage = null,
                                modelAvailability = TranslationModelAvailability.UNSUPPORTED,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = latestStrings.unsupportedLanguageError,
                                isError = true,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                    }

                    is ReadSpeakTranslationResult.ModelDownloadFailed -> {
                        _readSpeakUiState.update {
                            it.copy(
                                translatedText = null,
                                translatedForSourceText = null,
                                translatedSourceLanguage = null,
                                translatedTargetLanguage = null,
                                modelAvailability = TranslationModelAvailability.NOT_DOWNLOADED,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = String.format(
                                    latestStrings.modelDownloadFailedTemplate,
                                    formatLanguageList(result.languages)
                                ),
                                isError = true,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                    }

                    is ReadSpeakTranslationResult.TranslationFailed -> {
                        // Never silently fall back to original text on translation failure.
                        _readSpeakUiState.update {
                            it.copy(
                                translatedText = null,
                                translatedForSourceText = null,
                                translatedSourceLanguage = null,
                                translatedTargetLanguage = null,
                                isTranslating = false,
                                isDownloadingModel = false,
                                translationProgressMessage = null,
                                statusMessage = String.format(
                                    latestStrings.translationFailedTemplate,
                                    formatLanguageDisplayName(result.targetLanguage)
                                ),
                                isError = true,
                                missingVoiceLanguage = null,
                                availableAlternatives = emptyList()
                            )
                        }
                    }
                }
            } catch (ce: CancellationException) {
                if (requestId == readSpeakTranslationRequestId) {
                    inFlightReadSpeakKey = null
                    pendingSpeakAfterTranslation = false
                    _readSpeakUiState.update {
                        it.copy(
                            isTranslating = false,
                            isDownloadingModel = false,
                            translationProgressMessage = null
                        )
                    }
                }
                throw ce
            }
        }
    }

    private fun speakReadSpeakTextStrict(textToSpeak: String, targetLang: AppLanguage) {
        val rs = currentReadSpeakStrings()
        when (val result = readSpeakSpeechBridge.speakStrict(textToSpeak, targetLang, tag = READ_SPEAK_TAG)) {
            is SpeakStrictResult.Started -> {
                _readSpeakUiState.update {
                    it.copy(
                        statusMessage = null,
                        isError = false,
                        missingVoiceLanguage = null,
                        availableAlternatives = emptyList()
                    )
                }
            }
            SpeakStrictResult.EmptyText -> {
                _readSpeakUiState.update {
                    it.copy(
                        statusMessage = rs.emptyTextError,
                        isError = true,
                        missingVoiceLanguage = null,
                        availableAlternatives = emptyList()
                    )
                }
            }
            SpeakStrictResult.TtsUnavailable -> {
                _readSpeakUiState.update {
                    it.copy(
                        statusMessage = rs.ttsUnavailableError,
                        isError = true,
                        missingVoiceLanguage = null,
                        availableAlternatives = emptyList()
                    )
                }
            }
            is SpeakStrictResult.LanguageVoiceMissing -> {
                val displayName = formatLanguageDisplayName(result.requested)
                _readSpeakUiState.update {
                    it.copy(
                        statusMessage = String.format(rs.missingVoiceTemplate, displayName),
                        isError = true,
                        missingVoiceLanguage = result.requested,
                        availableAlternatives = result.availableAlternatives
                    )
                }
            }
        }
    }

    fun pauseReadSpeak() {
        if (readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG && readSpeakSpeechBridge.isSpeaking) {
            readSpeakSpeechBridge.pauseSpeaking()
        }
    }

    fun resumeReadSpeak() {
        if (readSpeakSpeechBridge.activeSpeakingTag == READ_SPEAK_TAG && readSpeakSpeechBridge.isPaused) {
            readSpeakSpeechBridge.resumeSpeaking()
        }
    }

    fun repeatReadSpeak() {
        readSpeakSpeechBridge.stopSpeaking()
        readSpeakAloud(allowRapidRepeat = true)
    }

    fun stopReadSpeak() {
        cancelReadSpeakTranslation(resetBusyState = true)
        readSpeakSpeechBridge.stopSpeaking()
        _readSpeakUiState.update { it.copy(commandFeedback = null) }
    }

    fun onReadSpeakScreenDisposed() {
        cancelReadSpeakTranslation(resetBusyState = true)
        readSpeakModelCheckJob?.cancel()
        readSpeakSpeechBridge.stopSpeaking()
        readSpeakSpeechBridge.stopListening()
    }

    fun startReadSpeakDictation() {
        val lang = effectiveReadSpeakLanguage()
        _readSpeakUiState.update { it.copy(statusMessage = null, isError = false, commandFeedback = null) }
        voiceController.startListening(lang) { recognized ->
            val cleaned = recognized.trim()
            if (cleaned.isNotEmpty()) {
                val existing = _readSpeakUiState.value.text.trim()
                val combined = if (existing.isEmpty()) cleaned else "$existing $cleaned"
                updateReadSpeakText(combined)
            }
        }
    }

    fun startReadSpeakVoiceCommand() {
        val lang = preferences.value.nativeLanguage
        _readSpeakUiState.update { it.copy(commandFeedback = null) }
        voiceController.startListening(lang) { recognized ->
            handleReadSpeakVoiceCommand(recognized)
        }
    }

    fun handleReadSpeakVoiceCommand(rawSpoken: String) {
        val rs = currentReadSpeakStrings()
        when (ReadSpeakCommandParser.parse(rawSpoken)) {
            ReadSpeakCommand.ReadThis -> {
                readSpeakAloud(allowRapidRepeat = true)
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdReadThis}")
                }
            }
            ReadSpeakCommand.Pause -> {
                pauseReadSpeak()
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdPause}")
                }
            }
            ReadSpeakCommand.Resume -> {
                resumeReadSpeak()
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdResume}")
                }
            }
            ReadSpeakCommand.Repeat -> {
                repeatReadSpeak()
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdRepeat}")
                }
            }
            ReadSpeakCommand.StopReading -> {
                stopReadSpeak()
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdStopReading}")
                }
            }
            ReadSpeakCommand.ClearText -> {
                clearReadSpeakText()
                _readSpeakUiState.update {
                    it.copy(commandFeedback = "${rs.commandExecutedPrefix} ${rs.cmdClearText}")
                }
            }
            is ReadSpeakCommand.Unrecognized -> {
                _readSpeakUiState.update {
                    it.copy(
                        statusMessage = rs.commandUnrecognizedNotice,
                        isError = true,
                        commandFeedback = null
                    )
                }
            }
        }
    }

    fun showReadSpeakError(message: String) {
        _readSpeakUiState.update {
            it.copy(
                statusMessage = message,
                isError = true,
                commandFeedback = null
            )
        }
    }

    fun onReadSpeakPlaybackInterrupted() {
        val rs = currentReadSpeakStrings()
        _readSpeakUiState.update {
            it.copy(
                statusMessage = rs.interruptedSpeechNotice,
                isError = true
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        cancelReadSpeakTranslation(resetBusyState = false)
        readSpeakModelCheckJob?.cancel()
        readSpeakTranslator.close()
        voiceController.release()
    }
}
