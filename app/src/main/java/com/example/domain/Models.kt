package com.example.domain

data class DemoContact(
    val id: String,
    val name: String,
    val relationByLanguage: Map<AppLanguage, String>,
    val phoneLabel: String,
    val initials: String,
    val preferredLanguage: AppLanguage,
    val isDemo: Boolean = true
) {
    fun relation(lang: AppLanguage): String =
        relationByLanguage[lang] ?: relationByLanguage[AppLanguage.ENGLISH].orEmpty()
}

enum class MessageTone {
    CARING,
    REMINDER,
    HAPPY,
    IMPORTANT
}

data class IncomingMessage(
    val id: String,
    val senderName: String,
    val senderRelationByLanguage: Map<AppLanguage, String>,
    val channelLabel: String,
    val timeLabel: String,
    val originalLanguage: AppLanguage,
    val originalText: String,
    val translations: Map<AppLanguage, String>,
    val simpleExplanations: Map<AppLanguage, String>,
    val tone: MessageTone = MessageTone.CARING,
    val toneContextByLanguage: Map<AppLanguage, String> = emptyMap(),
    val isUnread: Boolean = true
) {
    fun relation(lang: AppLanguage): String =
        senderRelationByLanguage[lang] ?: senderRelationByLanguage[AppLanguage.ENGLISH].orEmpty()

    fun translatedFor(lang: AppLanguage): String =
        translations[lang] ?: originalText

    fun explanationFor(lang: AppLanguage): String =
        simpleExplanations[lang] ?: simpleExplanations[AppLanguage.ENGLISH].orEmpty()

    fun toneContextFor(lang: AppLanguage): String =
        toneContextByLanguage[lang] ?: toneContextByLanguage[AppLanguage.ENGLISH].orEmpty()
}

data class ConversationEntry(
    val id: String,
    val isFromUser: Boolean,
    val senderLabel: String,
    val originalText: String,
    val translatedText: String,
    val originalLanguage: AppLanguage,
    val translatedLanguage: AppLanguage,
    val timeLabel: String,
    val isSimulated: Boolean = true
)

enum class NotificationCategory {
    MESSAGE,
    CALL,
    OTHER
}

data class DemoNotification(
    val id: String,
    val appName: String,
    val category: NotificationCategory,
    val title: String,
    val timeLabel: String,
    val originalLanguage: AppLanguage,
    val body: String,
    val translations: Map<AppLanguage, String>,
    val simpleExplanations: Map<AppLanguage, String>,
    val isImportant: Boolean = false
) {
    fun translatedFor(lang: AppLanguage): String =
        translations[lang] ?: body

    fun explanationFor(lang: AppLanguage): String =
        simpleExplanations[lang] ?: simpleExplanations[AppLanguage.ENGLISH].orEmpty()
}

sealed interface VoiceCommand {
    data object SendMessage : VoiceCommand
    data class SendMessageTo(val contactQuery: String) : VoiceCommand
    data object ReadMessages : VoiceCommand
    data object ReadLatestMessage : VoiceCommand
    data object ExplainCurrentMessage : VoiceCommand
    data object ReadNotifications : VoiceCommand
    data object OpenReadSpeak : VoiceCommand
    data object OpenHistory : VoiceCommand
    data object OpenSettings : VoiceCommand
    data object Help : VoiceCommand
    data object GoBack : VoiceCommand
    data object GoHome : VoiceCommand
    data object RepeatThat : VoiceCommand
    data object SpeakSlower : VoiceCommand
    data class Unrecognized(val rawTranscript: String) : VoiceCommand
}

data class TranslationResult(
    val originalText: String,
    val sourceLanguage: AppLanguage,
    val translatedText: String,
    val targetLanguage: AppLanguage,
    val isSimulated: Boolean = true
)

data class SendMessageOutcome(
    val success: Boolean,
    val isSimulated: Boolean,
    val timestampMillis: Long,
    val errorMessage: String? = null
)

enum class AuthSessionMode(val key: String) {
    NONE("none"),
    GOOGLE("google"),
    DEMO("demo");

    companion object {
        fun fromKey(raw: String?): AuthSessionMode =
            entries.firstOrNull { it.key == raw } ?: NONE
    }
}

data class PermissionSnapshot(
    val micGranted: Boolean = false,
    val speechRecognitionAvailable: Boolean = false,
    val notificationsGranted: Boolean = false,
    val notificationAccessEnabled: Boolean = false,
    val contactsGranted: Boolean = false,
    val ttsAvailable: Boolean = false,
    val requiresRuntimeNotificationPermission: Boolean = true
)

data class UserPreferences(
    val nativeLanguage: AppLanguage = AppLanguage.ENGLISH,
    val sendingLanguage: AppLanguage = AppLanguage.ENGLISH,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val onboardingCompleted: Boolean = false,
    val privacyPolicyAccepted: Boolean = false,
    val termsAccepted: Boolean = false,
    val authMode: AuthSessionMode = AuthSessionMode.NONE,
    val authDisplayName: String = "",
    val authEmail: String = "",
    val tutorialCompleted: Boolean = false,
    val permissionsOnboardingCompleted: Boolean = false,
    val reducedMotion: Boolean = false,
    val readNotificationIds: Set<String> = emptySet(),
    val clearedNotificationIds: Set<String> = emptySet(),
    val readIncomingMessageIds: Set<String> = emptySet(),
    val recentContactIds: List<String> = emptyList()
) {
    val hasRequiredConsent: Boolean
        get() = privacyPolicyAccepted && termsAccepted
}
