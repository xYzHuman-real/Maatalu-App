package com.example.localization

import com.example.domain.AppLanguage

data class LegalSection(
    val heading: String,
    val body: String
)

data class PermissionStepCopy(
    val title: String,
    val badgeOptional: Boolean,
    val whatAllows: String,
    val whyNeeded: String,
    val ifSkipped: String,
    val narration: String,
    val mockupScreenTitle: String,
    val mockupRowTitle: String,
    val mockupRowSubtitle: String,
    val mockupActionLabel: String,
    val mockupEnabledHint: String,
    val actionButtonLabel: String,
    val secondaryActionLabel: String = "",
    val extraHonestNote: String = ""
)

data class AuthPermissionStrings(
    // Auth & Consent
    val authTitle: String,
    val authSubtitle: String,
    val authSpokenGuide: String,
    val consentSectionTitle: String,
    val agreePrivacyPrefix: String,
    val privacyPolicyLink: String,
    val agreeTermsPrefix: String,
    val termsLink: String,
    val consentRequiredHint: String,
    val continueWithGoogle: String,
    val signingInGoogle: String,
    val googleNotConfiguredTitle: String,
    val googleNotConfiguredBody: String,
    val googleCancelledBody: String,
    val googleErrorPrefix: String,
    val demoModeDivider: String,
    val demoModeButton: String,
    val demoModeCaption: String,
    val closeButton: String,
    val privacyPolicyTitle: String,
    val privacyPolicySections: List<LegalSection>,
    val termsTitle: String,
    val termsSections: List<LegalSection>,

    // Settings Account & Permissions Additions
    val accountSectionTitle: String,
    val signedInGoogleBadge: String,
    val demoModeAccountBadge: String,
    val signOutButton: String,
    val reviewPermissionsButton: String,
    val viewPrivacyTermsLabel: String,

    // Permission Onboarding Shared Controls
    val permissionSetupHeader: String,
    val whatThisAllowsLabel: String,
    val whyNeededLabel: String,
    val ifSkippedLabel: String,
    val visualGuideBadge: String,
    val repeatDemoButton: String,
    val hearExplanationButton: String,
    val optionalBadge: String,
    val recommendedBadge: String,
    val statusGranted: String,
    val statusNotGranted: String,
    val statusAvailable: String,
    val statusUnavailable: String,
    val statusRequiresAndroidSettings: String,
    val retryButton: String,
    val skipForNowButton: String,
    val continueButton: String,
    val openAppSettingsButton: String,
    val learnHowButton: String,
    val permissionDeniedHint: String,
    val ttsTestSuccessHint: String,

    // 5 Illustrated Permission Steps
    val micStep: PermissionStepCopy,
    val speechStep: PermissionStepCopy,
    val notificationsStep: PermissionStepCopy,
    val contactsStep: PermissionStepCopy,
    val ttsStep: PermissionStepCopy,

    // Permission Status Dashboard
    val dashboardTitle: String,
    val dashboardSubtitle: String,
    val dashboardNarration: String,
    val dashboardAllReadyNote: String,
    val dashboardPartialNote: String,
    val dashboardContinueHome: String,
    val labelMicrophone: String,
    val labelNotifications: String,
    val labelContacts: String,
    val labelSpeechRecognition: String,
    val labelTextToSpeech: String,
    val labelAndroidNotificationAccess: String,
    val featureDependsMic: String,
    val featureDependsNotifications: String,
    val featureDependsContacts: String,
    val featureDependsSpeech: String,
    val featureDependsTts: String,
    val featureDependsNotifAccess: String
)

object AuthPermissionLocalization {

    fun forLanguage(language: AppLanguage): AuthPermissionStrings = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.TELUGU -> telugu
        AppLanguage.HINDI -> hindi
        AppLanguage.TAMIL -> AuthPermissionLocalizationSouth.tamil
        AppLanguage.KANNADA -> AuthPermissionLocalizationSouth.kannada
        AppLanguage.MALAYALAM -> AuthPermissionLocalizationSouth.malayalam
    }

    private val english = AuthPermissionStrings(
        authTitle = "Welcome to Maatalu",
        authSubtitle = "Sign in with Google to continue, after reviewing how Maatalu handles your privacy.",
        authSpokenGuide = "Welcome to Maatalu. Please tick both boxes for the Privacy Policy and Terms and Conditions, then tap Continue with Google. You can also try Demo Mode without a Google account.",
        consentSectionTitle = "Before you continue",
        agreePrivacyPrefix = "I agree to the ",
        privacyPolicyLink = "Privacy Policy",
        agreeTermsPrefix = "I agree to the ",
        termsLink = "Terms & Conditions",
        consentRequiredHint = "Please tick both boxes above to enable Continue with Google.",
        continueWithGoogle = "Continue with Google",
        signingInGoogle = "Signing in with Google…",
        googleNotConfiguredTitle = "Google Sign-In is not configured",
        googleNotConfiguredBody = "Google Sign-In credentials are missing or unavailable in this build. Maatalu will not fake a Google login. You can use Prototype Demo Mode below to test the app offline.",
        googleCancelledBody = "Google Sign-In was cancelled before finishing. Tap Continue with Google to try again, or use Demo Mode below.",
        googleErrorPrefix = "Google Sign-In could not finish: ",
        demoModeDivider = "Or try without an account",
        demoModeButton = "Continue in Demo Mode (Local Prototype)",
        demoModeCaption = "Clearly labeled offline prototype mode. No Google sign-in or API keys required.",
        closeButton = "Close",
        privacyPolicyTitle = "Maatalu Privacy Policy",
        privacyPolicySections = listOf(
            LegalSection(
                "1. Account Information",
                "If you sign in with Google, Maatalu receives your basic Google account display name and email via Firebase Authentication so it can remember your sign-in session. If you choose Demo Mode, no account data is collected."
            ),
            LegalSection(
                "2. Microphone & Speech Recognition",
                "Maatalu uses your microphone only when you tap a speak button. Spoken audio is handled by Android's built-in SpeechRecognizer service. Maatalu never records audio in the background."
            ),
            LegalSection(
                "3. Notifications & Android Notification Access",
                "Notification permission lets Maatalu show alerts on your phone. Reading notifications from other apps requires manually turning on Notification Access in Android Settings. In this prototype, Maatalu displays clearly labeled local demo notifications and does not read live notifications from other apps."
            ),
            LegalSection(
                "4. Contacts",
                "Contacts permission is optional and checked only for device readiness in this prototype. Maatalu currently uses built-in demo contacts and never reads, uploads, or messages your real phone contacts."
            ),
            LegalSection(
                "5. Local Storage, Read & Speak & Translation",
                "Your language choices, preferences, and simulated message history are stored locally on your device using Android DataStore and Room SQLite without custom end-to-end encryption. Read & Speak uses your phone's built-in Android Text-to-Speech and SpeechRecognizer with no AI or external APIs. Translation and outgoing messaging in this prototype run locally in offline simulation mode and do not send real SMS or WhatsApp messages."
            ),
            LegalSection(
                "6. Your Privacy Controls",
                "You can revoke any permission in Android Settings, clear your local message history, or sign out from Maatalu Settings at any time."
            )
        ),
        termsTitle = "Terms & Conditions",
        termsSections = listOf(
            LegalSection(
                "1. Purpose of Maatalu",
                "Maatalu is a voice-first accessibility prototype designed to make everyday phone communication calmer and easier in regional languages."
            ),
            LegalSection(
                "2. Honest Prototype Scope",
                "Outgoing messages, contact lists, incoming samples, and translations currently operate in clearly labeled local simulation mode so you can explore every workflow safely without sending real messages."
            ),
            LegalSection(
                "3. Permissions & Consent",
                "Every device permission is requested only after a clear explanation in your language. Skipping optional permissions is allowed and will only limit the features that rely on them."
            ),
            LegalSection(
                "4. User Responsibility",
                "Always review translated text before sharing important medical, financial, or personal information outside this prototype."
            )
        ),
        accountSectionTitle = "Account & Privacy",
        signedInGoogleBadge = "Signed in with Google",
        demoModeAccountBadge = "Prototype Demo Mode (Offline)",
        signOutButton = "Sign Out / Switch Mode",
        reviewPermissionsButton = "Open Permission Guide & Status",
        viewPrivacyTermsLabel = "View Privacy Policy & Terms",
        permissionSetupHeader = "Permission Setup",
        whatThisAllowsLabel = "What this allows",
        whyNeededLabel = "Why Maatalu needs it",
        ifSkippedLabel = "If you skip this",
        visualGuideBadge = "Visual Guide Demonstration",
        repeatDemoButton = "Repeat demo",
        hearExplanationButton = "Hear explanation",
        optionalBadge = "Optional",
        recommendedBadge = "Recommended",
        statusGranted = "Granted",
        statusNotGranted = "Not granted",
        statusAvailable = "Available",
        statusUnavailable = "Unavailable",
        statusRequiresAndroidSettings = "Requires Android Settings",
        retryButton = "Retry",
        skipForNowButton = "Skip for now",
        continueButton = "Continue",
        openAppSettingsButton = "Open Android App Settings",
        learnHowButton = "Learn how",
        permissionDeniedHint = "Permission is still off. You can tap Retry or open Android Settings anytime.",
        ttsTestSuccessHint = "Voice playback started in your language.",
        micStep = PermissionStepCopy(
            title = "Microphone Access",
            badgeOptional = false,
            whatAllows = "Lets you speak to Maatalu using the blue microphone button.",
            whyNeeded = "So you can give voice commands and dictate messages without typing on a small keyboard.",
            ifSkipped = "Voice listening will stay off, and you can still use large touch buttons and typing.",
            narration = "Microphone access lets you talk to Maatalu instead of typing. Watch the guide, then tap Allow Microphone and choose While using the app.",
            mockupScreenTitle = "Android Permission Prompt",
            mockupRowTitle = "Allow Maatalu to record audio?",
            mockupRowSubtitle = "Used only when you tap Speak",
            mockupActionLabel = "While using the app",
            mockupEnabledHint = "Microphone ready when you tap Speak",
            actionButtonLabel = "Allow Microphone"
        ),
        speechStep = PermissionStepCopy(
            title = "Speech Recognition",
            badgeOptional = true,
            whatAllows = "Turns your spoken words into clear text automatically.",
            whyNeeded = "So Maatalu can understand commands like 'Send a message' or 'Read notifications'.",
            ifSkipped = "If speech recognition is unavailable on this device, Maatalu opens large quick-action buttons automatically.",
            narration = "Speech recognition converts your voice into words. Maatalu checks whether your phone supports speech recognition right now.",
            mockupScreenTitle = "Voice Input Service",
            mockupRowTitle = "Android Speech Recognition",
            mockupRowSubtitle = "Converts voice to text on device",
            mockupActionLabel = "Check availability",
            mockupEnabledHint = "Speech service checked on your phone",
            actionButtonLabel = "Check Speech Service",
            extraHonestNote = "Some emulators or devices without Google Speech Services do not provide live dictation. Maatalu automatically offers the Manual Command Sheet when unavailable."
        ),
        notificationsStep = PermissionStepCopy(
            title = "Notifications & Alerts",
            badgeOptional = true,
            whatAllows = "Lets Maatalu show helpful reminders and read incoming alerts aloud.",
            whyNeeded = "So you do not miss family messages, medicine reminders, or missed-call notices.",
            ifSkipped = "You can still open Maatalu anytime to explore demo notifications and spoken explanations.",
            narration = "Notifications help Maatalu alert you and explain important messages. Reading other apps' alerts requires turning on Notification Access inside Android Settings.",
            mockupScreenTitle = "Android Notification Settings",
            mockupRowTitle = "Allow Notifications & Notification Access",
            mockupRowSubtitle = "Settings → Special access → Maatalu",
            mockupActionLabel = "Allow",
            mockupEnabledHint = "Notifications switch turned ON",
            actionButtonLabel = "Allow Notifications",
            secondaryActionLabel = "Open Notification Access Settings",
            extraHonestNote = "Important: Allowing notifications grants Maatalu permission to show alerts. Reading notifications from other apps requires enabling Notification Access manually in Android Settings."
        ),
        contactsStep = PermissionStepCopy(
            title = "Contacts Access",
            badgeOptional = true,
            whatAllows = "Helps you pick family members and friends quickly by name.",
            whyNeeded = "So you can say 'Send a message to Lakshmi' without memorizing phone numbers.",
            ifSkipped = "Completely optional! Maatalu safely uses built-in demo contacts and manual selection.",
            narration = "Contacts access is optional. If you allow it, Maatalu can help you pick people by name. If you skip it, demo contacts work right away.",
            mockupScreenTitle = "Contacts Permission",
            mockupRowTitle = "Allow Maatalu to access contacts?",
            mockupRowSubtitle = "Only read when you choose a person",
            mockupActionLabel = "Allow",
            mockupEnabledHint = "Contacts permission enabled",
            actionButtonLabel = "Allow Contacts",
            extraHonestNote = "Maatalu never reads or sends messages to your contacts without your direct confirmation."
        ),
        ttsStep = PermissionStepCopy(
            title = "Read Aloud Voice (Text-to-Speech)",
            badgeOptional = true,
            whatAllows = "Reads messages, notifications, and instructions aloud in your language.",
            whyNeeded = "So you never have to strain your eyes reading tiny phone text.",
            ifSkipped = "Everything still appears in large, high-contrast text on screen.",
            narration = "Text to speech lets Maatalu read every message and instruction aloud slowly and clearly. Tap Test Voice Aloud to hear it now.",
            mockupScreenTitle = "Spoken Audio Output",
            mockupRowTitle = "Read Aloud in Your Language",
            mockupRowSubtitle = "Slow, Normal, or Fast speed anytime",
            mockupActionLabel = "Test Voice",
            mockupEnabledHint = "Spoken feedback playing clearly",
            actionButtonLabel = "Test Voice Aloud"
        ),
        dashboardTitle = "Permission Status",
        dashboardSubtitle = "Here is the real status reported by your phone. You can retry any item or continue to Maatalu now.",
        dashboardNarration = "Here is your permission checklist. Every status shown here comes directly from your phone. Tap Continue to Maatalu whenever you are ready.",
        dashboardAllReadyNote = "Core voice and audio features are ready on your device.",
        dashboardPartialNote = "Some permissions are off. You can still use Maatalu safely — affected features will guide you or use touch fallbacks.",
        dashboardContinueHome = "Continue to Maatalu",
        labelMicrophone = "Microphone",
        labelNotifications = "Notifications",
        labelContacts = "Contacts",
        labelSpeechRecognition = "Speech Recognition",
        labelTextToSpeech = "Text-to-Speech",
        labelAndroidNotificationAccess = "Android Notification Access",
        featureDependsMic = "Needed for voice commands & dictation (manual touch fallback available)",
        featureDependsNotifications = "Needed for spoken alert banners (demo inbox still works)",
        featureDependsContacts = "Optional — demo & manual contacts work without this",
        featureDependsSpeech = "Needed for live voice-to-text (manual quick-commands sheet works without it)",
        featureDependsTts = "Needed to hear messages aloud (large text display still works)",
        featureDependsNotifAccess = "Optional — enable in Android Settings to read other apps' alerts"
    )

    private val telugu = english.copy(
        authTitle = "మాటలు కు స్వాగతం",
        authSubtitle = "మీ గోప్యతా వివరాలను చూసిన తర్వాత Google ద్వారా కొనసాగండి.",
        authSpokenGuide = "మాటలు కు స్వాగతం. దయచేసి గోప్యతా విధానం మరియు నిబంధనల రెండు పెట్టెలను టిక్ చేసి, Google తో కొనసాగండి నొక్కండి. లేదా ఖాతా లేకుండా డెమో మోడ్ ఉపయోగించవచ్చు.",
        consentSectionTitle = "కొనసాగే ముందు",
        agreePrivacyPrefix = "నేను అంగీకరిస్తున్నాను: ",
        privacyPolicyLink = "గోప్యతా విధానం",
        agreeTermsPrefix = "నేను అంగీకరిస్తున్నాను: ",
        termsLink = "నిబంధనలు & షరతులు",
        consentRequiredHint = "Google తో కొనసాగడానికి పై రెండు పెట్టెలను టిక్ చేయండి.",
        continueWithGoogle = "Google తో కొనసాగండి",
        signingInGoogle = "Google లో సైన్ ఇన్ అవుతోంది…",
        googleNotConfiguredTitle = "Google సైన్-ఇన్ అందుబాటులో లేదు",
        googleNotConfiguredBody = "ఈ బిల్డ్‌లో Google సైన్-ఇన్ సెటప్ లేదు. మాటలు నకిలీ లాగిన్ చూపదు. మీరు కింద ఉన్న ఆఫ్‌లైన్ డెమో మోడ్‌ను ఉపయోగించవచ్చు.",
        googleCancelledBody = "Google సైన్-ఇన్ పూర్తి కాకుండానే రద్దయింది. మళ్లీ ప్రయత్నించండి లేదా డెమో మోడ్ ఉపయోగించండి.",
        googleErrorPrefix = "Google సైన్-ఇన్ విఫలమైంది: ",
        demoModeDivider = "లేదా ఖాతా లేకుండా ప్రయత్నించండి",
        demoModeButton = "డెమో మోడ్‌లో కొనసాగండి (లోకల్ ప్రోటోటైప్)",
        demoModeCaption = "ఆఫ్‌లైన్ ప్రోటోటైప్ మోడ్. Google ఖాతా లేదా API కీలు అవసరం లేదు.",
        closeButton = "మూసివేయండి",
        privacyPolicyTitle = "మాటలు గోప్యతా విధానం",
        termsTitle = "నిబంధనలు & షరతులు",
        accountSectionTitle = "ఖాతా & గోప్యత",
        signedInGoogleBadge = "Google తో సైన్ ఇన్ అయ్యారు",
        demoModeAccountBadge = "ప్రోటోటైప్ డెమో మోడ్ (ఆఫ్‌లైన్)",
        signOutButton = "సైన్ అవుట్ / మోడ్ మార్చండి",
        reviewPermissionsButton = "అనుమతుల గైడ్ & స్థితి చూడండి",
        viewPrivacyTermsLabel = "గోప్యతా విధానం & నిబంధనలు చూడండి",
        permissionSetupHeader = "అనుమతుల సెటప్",
        whatThisAllowsLabel = "ఇది ఏమి అనుమతిస్తుంది",
        whyNeededLabel = "మాటలు కు ఇది ఎందుకు అవసరం",
        ifSkippedLabel = "దీన్ని దాటవేస్తే",
        visualGuideBadge = "దృశ్య మార్గదర్శి ప్రదర్శన",
        repeatDemoButton = "మళ్లీ చూపించు",
        hearExplanationButton = "వివరణ వినండి",
        optionalBadge = "ఐచ్ఛికం",
        recommendedBadge = "సిఫార్సు చేయబడింది",
        statusGranted = "అనుమతించబడింది",
        statusNotGranted = "అనుమతించబడలేదు",
        statusAvailable = "అందుబాటులో ఉంది",
        statusUnavailable = "అందుబాటులో లేదు",
        statusRequiresAndroidSettings = "Android సెట్టింగ్స్ అవసరం",
        retryButton = "మళ్లీ ప్రయత్నించండి",
        skipForNowButton = "ఇప్పుడు దాటవేయండి",
        continueButton = "కొనసాగండి",
        openAppSettingsButton = "Android యాప్ సెట్టింగ్స్ తెరవండి",
        learnHowButton = "ఎలా చేయాలో చూడండి",
        permissionDeniedHint = "అనుమతి ఇంకా ఆఫ్‌లో ఉంది. మళ్లీ ప్రయత్నించండి లేదా Android సెట్టింగ్స్ తెరవండి.",
        ttsTestSuccessHint = "మీ భాషలో వాయిస్ వినిపిస్తోంది.",
        micStep = english.micStep.copy(
            title = "మైక్రోఫోన్ అనుమతి",
            whatAllows = "నీలి మైక్రోఫోన్ బటన్ నొక్కి మాటలు తో మాట్లాడటానికి వీలు కల్పిస్తుంది.",
            whyNeeded = "చిన్న కీబోర్డ్‌లో టైప్ చేయకుండానే వాయిస్ ద్వారా సందేశాలు పంపడానికి.",
            ifSkipped = "వాయిస్ వినడం ఆఫ్‌లో ఉంటుంది, కానీ పెద్ద టచ్ బటన్లు మరియు టైపింగ్ పనిచేస్తాయి.",
            narration = "మైక్రోఫోన్ అనుమతితో మీరు టైప్ చేయకుండా మాటలు తో మాట్లాడవచ్చు. మైక్రోఫోన్ అనుమతించు నొక్కండి.",
            actionButtonLabel = "మైక్రోఫోన్ అనుమతించు"
        ),
        speechStep = english.speechStep.copy(
            title = "వాయిస్ గుర్తింపు (Speech)",
            whatAllows = "మీరు మాట్లాడే మాటలను అక్షరాలుగా మారుస్తుంది.",
            whyNeeded = "'సందేశం పంపు' లేదా 'నోటిఫికేషన్లు చదువు' వంటి ఆదేశాలను అర్థం చేసుకోవడానికి.",
            ifSkipped = "ఈ ఫోన్‌లో వాయిస్ గుర్తింపు లేకపోతే, పెద్ద త్వరిత బటన్ల షీట్ తెరుచుకుంటుంది.",
            narration = "వాయిస్ గుర్తింపు మీ మాటలను టెక్స్ట్‌గా మారుస్తుంది. మీ ఫోన్ మద్దతును ఇక్కడ తనిఖీ చేయండి.",
            actionButtonLabel = "వాయిస్ సేవ తనిఖీ చేయండి"
        ),
        notificationsStep = english.notificationsStep.copy(
            title = "నోటిఫికేషన్లు & అలర్ట్‌లు",
            whatAllows = "ముఖ్యమైన సందేశాలు మరియు రిమైండర్‌లను చదివి వినిపించడానికి సహాయపడుతుంది.",
            whyNeeded = "కుటుంబ సందేశాలు లేదా మందుల రిమైండర్‌లను మిస్ కాకుండా ఉండటానికి.",
            ifSkipped = "మీరు ఎప్పుడైనా యాప్ తెరిచి డెమో నోటిఫికేషన్లు వినవచ్చు.",
            narration = "నోటిఫికేషన్లు ముఖ్యమైన సందేశాలను తెలియజేస్తాయి. ఇతర యాప్‌ల అలర్ట్‌ల కోసం Android సెట్టింగ్స్‌లో నోటిఫికేషన్ యాక్సెస్ ఆన్ చేయాలి.",
            actionButtonLabel = "నోటిఫికేషన్లు అనుమతించు",
            secondaryActionLabel = "నోటిఫికేషన్ యాక్సెస్ సెట్టింగ్స్ తెరవండి"
        ),
        contactsStep = english.contactsStep.copy(
            title = "కాంటాక్ట్‌ల అనుమతి",
            whatAllows = "కుటుంబ సభ్యులను పేరు ద్వారా సులభంగా ఎంచుకోవడానికి సహాయపడుతుంది.",
            whyNeeded = "ఫోన్ నంబర్లు గుర్తుంచుకోకుండానే పేరుతో సందేశం పంపడానికి.",
            ifSkipped = "పూర్తిగా ఐచ్ఛికం! డెమో కాంటాక్ట్‌లు మరియు మాన్యువల్ ఎంపిక పనిచేస్తాయి.",
            narration = "కాంటాక్ట్‌ల అనుమతి ఐచ్ఛికం. మీరు దీన్ని దాటవేసినా డెమో కాంటాక్ట్‌లతో సందేశం పంపవచ్చు.",
            actionButtonLabel = "కాంటాక్ట్‌లు అనుమతించు"
        ),
        ttsStep = english.ttsStep.copy(
            title = "బిగ్గరగా చదివే వాయిస్ (TTS)",
            whatAllows = "సందేశాలు, నోటిఫికేషన్లు మరియు సూచనలను మీ భాషలో చదివి వినిపిస్తుంది.",
            whyNeeded = "చిన్న అక్షరాలను చదవడానికి కళ్లకు శ్రమ లేకుండా ఉండటానికి.",
            ifSkipped = "అన్నీ పెద్ద స్పష్టమైన అక్షరాలలో స్క్రీన్‌పై కనిపిస్తాయి.",
            narration = "వాయిస్ రీడింగ్ ద్వారా మాటలు మీకు అన్ని సందేశాలను నెమ్మదిగా చదివి వినిపిస్తుంది. ఇప్పుడే పరీక్షించండి.",
            actionButtonLabel = "వాయిస్ పరీక్షించండి"
        ),
        dashboardTitle = "అనుమతుల స్థితి",
        dashboardSubtitle = "మీ ఫోన్ నుండి వచ్చిన అసలైన అనుమతుల స్థితి ఇక్కడ ఉంది. మీరు ఇప్పుడే మాటలు కు కొనసాగవచ్చు.",
        dashboardNarration = "మీ అనుమతుల జాబితా ఇక్కడ ఉంది. సిద్ధంగా ఉన్నప్పుడు మాటలు కు కొనసాగండి నొక్కండి.",
        dashboardContinueHome = "మాటలు కు కొనసాగండి",
        labelMicrophone = "మైక్రోఫోన్",
        labelNotifications = "నోటిఫికేషన్లు",
        labelContacts = "కాంటాక్ట్‌లు",
        labelSpeechRecognition = "వాయిస్ గుర్తింపు",
        labelTextToSpeech = "బిగ్గరగా చదివే వాయిస్",
        labelAndroidNotificationAccess = "Android నోటిఫికేషన్ యాక్సెస్"
    )

    private val hindi = english.copy(
        authTitle = "माटालु में आपका स्वागत है",
        authSubtitle = "गोपनीयता जानकारी पढ़ने के बाद Google के साथ आगे बढ़ें।",
        authSpokenGuide = "माटालु में स्वागत है। कृपया गोपनीयता नीति और नियम व शर्तों के दोनों बॉक्स चुनें, फिर Google के साथ जारी रखें दबाएँ। आप बिना खाते के डेमो मोड भी आज़मा सकते हैं।",
        consentSectionTitle = "आगे बढ़ने से पहले",
        agreePrivacyPrefix = "मैं सहमत हूँ: ",
        privacyPolicyLink = "गोपनीयता नीति",
        agreeTermsPrefix = "मैं सहमत हूँ: ",
        termsLink = "नियम एवं शर्तें",
        consentRequiredHint = "Google से आगे बढ़ने के लिए ऊपर दोनों बॉक्स चुनें।",
        continueWithGoogle = "Google के साथ जारी रखें",
        signingInGoogle = "Google से साइन इन हो रहा है…",
        googleNotConfiguredTitle = "Google साइन-इन उपलब्ध नहीं है",
        googleNotConfiguredBody = "इस बिल्ड में Google साइन-इन कॉन्फ़िगर नहीं है। माटालु नकली लॉगिन नहीं दिखाएगा। आप नीचे ऑफ़लाइन डेमो मोड का उपयोग कर सकते हैं।",
        googleCancelledBody = "Google साइन-इन पूरा होने से पहले रद्द हो गया। फिर कोशिश करें या डेमो मोड चुनें।",
        googleErrorPrefix = "Google साइन-इन पूरा नहीं हो सका: ",
        demoModeDivider = "या बिना खाते के आज़माएँ",
        demoModeButton = "डेमो मोड में जारी रखें (लोकल प्रोटोटाइप)",
        demoModeCaption = "ऑफ़लाइन प्रोटोटाइप मोड। किसी Google खाते या API कुंजी की आवश्यकता नहीं।",
        closeButton = "बंद करें",
        privacyPolicyTitle = "माटालु गोपनीयता नीति",
        termsTitle = "नियम एवं शर्तें",
        accountSectionTitle = "खाता और गोपनीयता",
        signedInGoogleBadge = "Google से साइन इन",
        demoModeAccountBadge = "प्रोटोटाइप डेमो मोड (ऑफ़लाइन)",
        signOutButton = "साइन आउट / मोड बदलें",
        reviewPermissionsButton = "अनुमति गाइड और स्थिति देखें",
        viewPrivacyTermsLabel = "गोपनीयता नीति और शर्तें देखें",
        permissionSetupHeader = "अनुमति सेटअप",
        whatThisAllowsLabel = "यह क्या अनुमति देता है",
        whyNeededLabel = "माटालु को इसकी ज़रूरत क्यों है",
        ifSkippedLabel = "यदि आप इसे छोड़ते हैं",
        visualGuideBadge = "दृश्य गाइड प्रदर्शन",
        repeatDemoButton = "फिर से दिखाएँ",
        hearExplanationButton = "विवरण सुनें",
        optionalBadge = "वैकल्पिक",
        recommendedBadge = "सुझाया गया",
        statusGranted = "अनुमति मिली",
        statusNotGranted = "अनुमति नहीं मिली",
        statusAvailable = "उपलब्ध",
        statusUnavailable = "उपलब्ध नहीं",
        statusRequiresAndroidSettings = "Android सेटिंग्स आवश्यक",
        retryButton = "फिर प्रयास करें",
        skipForNowButton = "अभी छोड़ें",
        continueButton = "आगे बढ़ें",
        openAppSettingsButton = "Android ऐप सेटिंग्स खोलें",
        learnHowButton = "तरीका देखें",
        permissionDeniedHint = "अनुमति अभी बंद है। आप फिर प्रयास करें दबा सकते हैं या Android सेटिंग्स खोल सकते हैं।",
        ttsTestSuccessHint = "आपकी भाषा में आवाज़ चल रही है।",
        micStep = english.micStep.copy(
            title = "माइक्रोफ़ोन अनुमति",
            whatAllows = "नीले माइक्रोफ़ोन बटन से माटालु से बोलने की सुविधा देता है।",
            whyNeeded = "ताकि आप छोटे कीबोर्ड पर टाइप किए बिना बोलकर संदेश भेज सकें।",
            ifSkipped = "बोलकर नियंत्रण बंद रहेगा, पर बड़े बटन और टाइपिंग काम करते रहेंगे।",
            narration = "माइक्रोफ़ोन अनुमति से आप टाइप किए बिना बोलकर माटालु का उपयोग कर सकते हैं। माइक्रोफ़ोन अनुमति दें दबाएँ।",
            actionButtonLabel = "माइक्रोफ़ोन अनुमति दें"
        ),
        speechStep = english.speechStep.copy(
            title = "आवाज़ पहचान (Speech)",
            whatAllows = "आपके बोले हुए शब्दों को साफ़ टेक्स्ट में बदलता है।",
            whyNeeded = "ताकि माटालु 'संदेश भेजो' या 'नोटिफ़िकेशन पढ़ो' जैसे आदेश समझ सके।",
            ifSkipped = "यदि इस फ़ोन में यह सेवा उपलब्ध नहीं है, तो बड़े त्वरित बटन अपने आप खुलेंगे।",
            narration = "आवाज़ पहचान आपके शब्दों को टेक्स्ट में बदलती है। यहाँ अपने फ़ोन की सेवा जाँचें।",
            actionButtonLabel = "आवाज़ सेवा जाँचें"
        ),
        notificationsStep = english.notificationsStep.copy(
            title = "नोटिफ़िकेशन और अलर्ट",
            whatAllows = "ज़रूरी संदेश और रिमाइंडर दिखाने व बोलकर समझाने में मदद करता है।",
            whyNeeded = "ताकि परिवार के संदेश या दवाई की याद दिलाने वाले अलर्ट न छूटें।",
            ifSkipped = "आप ऐप खोलकर डेमो नोटिफ़िकेशन कभी भी सुन सकते हैं।",
            narration = "नोटिफ़िकेशन अनुमति से माटालु आपको अलर्ट बता सकता है। अन्य ऐप्स के अलर्ट पढ़ने के लिए Android सेटिंग्स में नोटिफ़िकेशन एक्सेस चालू करना होता है।",
            actionButtonLabel = "नोटिफ़िकेशन अनुमति दें",
            secondaryActionLabel = "नोटिफ़िकेशन एक्सेस सेटिंग्स खोलें"
        ),
        contactsStep = english.contactsStep.copy(
            title = "संपर्क (Contacts) अनुमति",
            whatAllows = "परिवार और दोस्तों को नाम से चुनने में मदद करता है।",
            whyNeeded = "ताकि नंबर याद किए बिना सीधे नाम बोलकर संदेश भेज सकें।",
            ifSkipped = "पूरी तरह वैकल्पिक! डेमो संपर्क और मैनुअल चयन काम करेंगे।",
            narration = "संपर्क अनुमति वैकल्पिक है। इसे छोड़ने पर भी डेमो संपर्क आसानी से काम करेंगे।",
            actionButtonLabel = "संपर्क अनुमति दें"
        ),
        ttsStep = english.ttsStep.copy(
            title = "बोलकर पढ़ना (Text-to-Speech)",
            whatAllows = "संदेश, अलर्ट और निर्देश आपकी भाषा में बोलकर सुनाता है।",
            whyNeeded = "ताकि छोटे अक्षर पढ़ने में आँखों पर ज़ोर न पड़े।",
            ifSkipped = "सभी संदेश बड़े और साफ़ अक्षरों में स्क्रीन पर दिखेंगे।",
            narration = "टेक्स्ट टू स्पीच से माटालु हर संदेश आपको आराम से पढ़कर सुनाता है। अभी आवाज़ जाँचें।",
            actionButtonLabel = "आवाज़ जाँचें"
        ),
        dashboardTitle = "अनुमति स्थिति",
        dashboardSubtitle = "यहाँ आपके फ़ोन की वास्तविक अनुमति स्थिति दिख रही है। तैयार होने पर माटालु में जाएँ।",
        dashboardNarration = "यह आपकी अनुमति सूची है। जब आप तैयार हों, माटालु पर आगे बढ़ें दबाएँ।",
        dashboardContinueHome = "माटालु पर आगे बढ़ें",
        labelMicrophone = "माइक्रोफ़ोन",
        labelNotifications = "नोटिफ़िकेशन",
        labelContacts = "संपर्क",
        labelSpeechRecognition = "आवाज़ पहचान",
        labelTextToSpeech = "बोलकर पढ़ना",
        labelAndroidNotificationAccess = "Android नोटिफ़िकेशन एक्सेस"
    )
}
