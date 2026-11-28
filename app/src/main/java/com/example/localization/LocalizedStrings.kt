package com.example.localization

import com.example.domain.AppLanguage

data class TutorialStepStrings(
    val title: String,
    val description: String,
    val spokenScript: String
)

data class LocalizedStrings(
    val appName: String,
    val tagline: String,
    val greeting: String,
    val greetingSubtext: String,

    // Onboarding
    val onboardingStep1Title: String,
    val onboardingStep1Subtitle: String,
    val onboardingStep2Title: String,
    val onboardingStep2Subtitle: String,
    val continueButton: String,
    val backButton: String,
    val hearInstructions: String,
    val languageSelectedVoice: String,
    val sendingLanguageSelectedVoice: String,

    // Home & Voice
    val tapAndSpeak: String,
    val listeningNow: String,
    val tapToStop: String,
    val processingVoice: String,
    val typeOrPickCommand: String,
    val voiceCommandHint: String,
    val voiceFallbackTitle: String,
    val voiceFallbackSubtitle: String,
    val voiceUnavailableNote: String,
    val micPermissionNeeded: String,
    val grantMicPermission: String,
    val typeCommandPlaceholder: String,
    val runCommandButton: String,
    val quickCommandsLabel: String,
    val voiceHeardPrefix: String,
    val voiceUnrecognizedFeedback: String,
    val helpVoiceResponse: String,
    val openingSendMessageVoice: String,
    val openingMessagesVoice: String,
    val openingNotificationsVoice: String,
    val openingHistoryVoice: String,
    val openingSettingsVoice: String,

    // Home Cards
    val sendMessageTitle: String,
    val sendMessageSubtitle: String,
    val listenMessagesTitle: String,
    val listenMessagesSubtitle: String,
    val notificationsTitle: String,
    val notificationsSubtitle: String,
    val historyTitle: String,
    val historySubtitle: String,
    val settingsTitle: String,
    val newBadge: String,
    val savedCountLabel: String,

    // Send Message Flow
    val prototypeBannerTitle: String,
    val prototypeBannerSubtitle: String,
    val stepChooseContact: String,
    val stepSpeakOrType: String,
    val stepReviewAndSend: String,
    val demoContactBadge: String,
    val toLabel: String,
    val changeContact: String,
    val tapToSpeakMessage: String,
    val orTypeMessage: String,
    val messageInputPlaceholder: String,
    val quickPhrasesLabel: String,
    val quickPhrases: List<String>,
    val previewTranslationButton: String,
    val translatingMessage: String,
    val originalMessageLabel: String,
    val translatedMessageLabel: String,
    val sendingLanguageLabel: String,
    val replayOriginal: String,
    val replayTranslation: String,
    val stopAudio: String,
    val editMessageButton: String,
    val confirmAndSendButton: String,
    val emptyMessageError: String,
    val sentSuccessTitle: String,
    val sentSuccessSubtitle: String,
    val sentSuccessSpoken: String,
    val sendAnotherButton: String,
    val viewHistoryButton: String,
    val goHomeButton: String,

    // Listen to Messages
    val messagesInboxTitle: String,
    val messagesInboxHint: String,
    val sampleDemoNote: String,
    val originalTextHeader: String,
    val translationHeader: String,
    val simpleExplanationHeader: String,
    val listenOriginalButton: String,
    val listenTranslationButton: String,
    val listenExplanationButton: String,
    val showSimpleExplanation: String,
    val hideSimpleExplanation: String,
    val unreadLabel: String,

    // Notifications
    val notificationsInboxTitle: String,
    val filterAll: String,
    val filterMessages: String,
    val filterCalls: String,
    val filterOther: String,
    val readAloudBigButton: String,
    val readingAloudNow: String,
    val importantTag: String,
    val noNotificationsInCategory: String,

    // History
    val historyEmptyTitle: String,
    val historyEmptySubtitle: String,
    val simulatedSentTag: String,
    val clearHistoryButton: String,
    val deleteMessageDesc: String,

    // Settings
    val nativeLanguageSection: String,
    val nativeLanguageDesc: String,
    val outgoingLanguageSection: String,
    val outgoingLanguageDesc: String,
    val speechSpeedSection: String,
    val speedSlow: String,
    val speedNormal: String,
    val speedFast: String,
    val testVoiceButton: String,
    val testVoiceSample: String,
    val tutorialSectionTitle: String,
    val replayTutorialButton: String,
    val permissionsSectionTitle: String,
    val micPermissionLabel: String,
    val speechServiceLabel: String,
    val ttsServiceLabel: String,
    val statusGranted: String,
    val statusNotGranted: String,
    val statusReady: String,
    val statusFallbackMode: String,
    val futurePermissionsNote: String,

    // Tutorial
    val tutorialBadge: String,
    val tutorialNext: String,
    val tutorialRepeat: String,
    val tutorialSkip: String,
    val tutorialFinish: String,
    val tutorialSteps: List<TutorialStepStrings>,

    // Generic commands for quick buttons
    val cmdSendMessage: String,
    val cmdReadMessages: String,
    val cmdReadNotifications: String,
    val cmdHelpMe: String
)

object AppLocalization {
    fun stringsFor(language: AppLanguage): LocalizedStrings = when (language) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.TELUGU -> TeluguStrings
        AppLanguage.HINDI -> HindiStrings
        AppLanguage.TAMIL -> TamilStrings
        AppLanguage.KANNADA -> KannadaStrings
        AppLanguage.MALAYALAM -> MalayalamStrings
    }
}
