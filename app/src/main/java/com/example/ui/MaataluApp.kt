package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.GoogleAuthController
import com.example.localization.AppLocalization
import com.example.localization.AuthPermissionLocalization
import com.example.localization.Phase2Localization
import com.example.localization.Phase3Localization
import com.example.localization.ReadSpeakLocalization
import com.example.permissions.PermissionStatusChecker
import com.example.ui.components.FloatingGlassBottomNavigation
import com.example.ui.components.FloatingNavTab
import com.example.ui.components.ManualVoiceFallbackSheet
import com.example.ui.screens.AuthConsentScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ListenMessagesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionOnboardingScreen
import com.example.ui.screens.ReadSpeakScreen
import com.example.ui.screens.SendMessageScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TutorialScreen
import com.example.viewmodel.MaataluViewModel
import com.example.viewmodel.NavigationEvent
import com.example.voice.ListeningState

object MaataluRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val AUTH = "auth"
    const val TUTORIAL = "tutorial"
    const val PERMISSIONS_ONBOARDING = "permissions_onboarding"
    const val HOME = "home"
    const val SEND_MESSAGE = "send_message"
    const val LISTEN_MESSAGES = "listen_messages"
    const val NOTIFICATIONS = "notifications"
    const val READ_SPEAK = "read_speak"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

private enum class MicActionTarget {
    VOICE_COMMAND,
    DICTATE_MESSAGE,
    RERECORD_MESSAGE,
    READ_SPEAK_DICTATE,
    READ_SPEAK_COMMAND,
    SETTINGS_GRANT_ONLY,
    PERMISSION_ONBOARDING
}

@Composable
fun MaataluApp(
    viewModel: MaataluViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val preferencesLoaded by viewModel.preferencesLoaded.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val sentHistory by viewModel.sentHistory.collectAsStateWithLifecycle()
    val incomingMessages by viewModel.incomingMessages.collectAsStateWithLifecycle()
    val visibleNotifications by viewModel.visibleNotifications.collectAsStateWithLifecycle()
    val unreadNotificationsCount by viewModel.unreadNotificationsCount.collectAsStateWithLifecycle()
    val activeIncomingMessageId by viewModel.activeIncomingMessageId.collectAsStateWithLifecycle()
    val activeNotificationId by viewModel.activeNotificationId.collectAsStateWithLifecycle()
    val sendUiState by viewModel.sendUiState.collectAsStateWithLifecycle()
    val readSpeakUiState by viewModel.readSpeakUiState.collectAsStateWithLifecycle()
    val homeVoiceFeedback by viewModel.homeVoiceFeedback.collectAsStateWithLifecycle()
    val showManualSheet by viewModel.showManualCommandSheet.collectAsStateWithLifecycle()

    val listeningState by viewModel.voiceController.listeningState.collectAsStateWithLifecycle()
    val partialTranscript by viewModel.voiceController.partialTranscript.collectAsStateWithLifecycle()
    val rmsLevel by viewModel.voiceController.rmsLevel.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.voiceController.isSpeaking.collectAsStateWithLifecycle()
    val isPaused by viewModel.voiceController.isPaused.collectAsStateWithLifecycle()
    val activeSpeakingTag by viewModel.voiceController.activeSpeakingTag.collectAsStateWithLifecycle()
    val playbackProgress by viewModel.voiceController.playbackProgress.collectAsStateWithLifecycle()
    val supportedTtsLanguages by viewModel.voiceController.supportedTtsLanguages.collectAsStateWithLifecycle()
    val lastPlaybackInterrupted by viewModel.voiceController.lastPlaybackInterrupted.collectAsStateWithLifecycle()
    val speechRecognitionAvailable by viewModel.voiceController.speechRecognitionAvailable.collectAsStateWithLifecycle()
    val ttsReady by viewModel.voiceController.ttsReady.collectAsStateWithLifecycle()

    val strings = remember(preferences.nativeLanguage) {
        AppLocalization.stringsFor(preferences.nativeLanguage)
    }
    val phase2Strings = remember(preferences.nativeLanguage) {
        Phase2Localization.forLanguage(preferences.nativeLanguage)
    }
    val phase3Strings = remember(preferences.nativeLanguage) {
        Phase3Localization.forLanguage(preferences.nativeLanguage)
    }
    val authStrings = remember(preferences.nativeLanguage) {
        AuthPermissionLocalization.forLanguage(preferences.nativeLanguage)
    }
    val readSpeakStrings = remember(preferences.nativeLanguage) {
        ReadSpeakLocalization.forLanguage(preferences.nativeLanguage)
    }

    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionSnapshot by remember {
        mutableStateOf(PermissionStatusChecker.inspect(context, ttsReady))
    }
    var lastDeniedPermission by remember { mutableStateOf<String?>(null) }
    var pendingMicAction by remember { mutableStateOf<MicActionTarget?>(null) }
    var activeMicAction by remember { mutableStateOf<MicActionTarget?>(null) }

    fun refreshPermissions() {
        permissionSnapshot = PermissionStatusChecker.inspect(context, ttsReady)
    }

    LaunchedEffect(ttsReady) {
        refreshPermissions()
    }

    DisposableEffect(lifecycleOwner, ttsReady) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                refreshPermissions()
                viewModel.refreshReadSpeakVoices()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        lastDeniedPermission = if (granted) null else "notifications"
        refreshPermissions()
    }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        lastDeniedPermission = if (granted) null else "contacts"
        refreshPermissions()
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        refreshPermissions()
        val action = pendingMicAction
        pendingMicAction = null
        if (!granted && action == MicActionTarget.PERMISSION_ONBOARDING) {
            lastDeniedPermission = "mic"
        } else if (granted) {
            lastDeniedPermission = null
        }
        val routeNow = navController.currentDestination?.route ?: MaataluRoutes.HOME
        if (granted) {
            when (action) {
                MicActionTarget.VOICE_COMMAND -> {
                    if (speechRecognitionAvailable) {
                        viewModel.startHomeVoiceListening(currentRoute = routeNow)
                    } else {
                        viewModel.openManualCommandSheet()
                    }
                }
                MicActionTarget.DICTATE_MESSAGE -> {
                    if (speechRecognitionAvailable) {
                        viewModel.startDictatingMessage(replaceExisting = false)
                    } else {
                        viewModel.showSendValidationError(phase2Strings.voiceErrorUnavailable)
                    }
                }
                MicActionTarget.RERECORD_MESSAGE -> {
                    if (speechRecognitionAvailable) {
                        viewModel.clearDraftMessage()
                        viewModel.startDictatingMessage(replaceExisting = true)
                    } else {
                        viewModel.showSendValidationError(phase2Strings.voiceErrorUnavailable)
                    }
                }
                MicActionTarget.READ_SPEAK_DICTATE -> {
                    if (speechRecognitionAvailable) {
                        activeMicAction = MicActionTarget.READ_SPEAK_DICTATE
                        viewModel.startReadSpeakDictation()
                    } else {
                        viewModel.showReadSpeakError(readSpeakStrings.speechUnavailableNotice)
                    }
                }
                MicActionTarget.READ_SPEAK_COMMAND -> {
                    if (speechRecognitionAvailable) {
                        activeMicAction = MicActionTarget.READ_SPEAK_COMMAND
                        viewModel.startReadSpeakVoiceCommand()
                    } else {
                        viewModel.showReadSpeakError(readSpeakStrings.speechUnavailableNotice)
                    }
                }
                MicActionTarget.SETTINGS_GRANT_ONLY,
                MicActionTarget.PERMISSION_ONBOARDING,
                null -> Unit
            }
        } else {
            when (action) {
                MicActionTarget.VOICE_COMMAND -> {
                    viewModel.showVoiceErrorFeedback(phase2Strings.voiceErrorPermission)
                    viewModel.openManualCommandSheet()
                }
                MicActionTarget.DICTATE_MESSAGE, MicActionTarget.RERECORD_MESSAGE -> {
                    viewModel.showSendValidationError(phase2Strings.voiceErrorPermission)
                }
                MicActionTarget.READ_SPEAK_DICTATE, MicActionTarget.READ_SPEAK_COMMAND -> {
                    viewModel.showReadSpeakError(readSpeakStrings.micPermissionDeniedNotice)
                }
                MicActionTarget.SETTINGS_GRANT_ONLY,
                MicActionTarget.PERMISSION_ONBOARDING,
                null -> Unit
            }
        }
    }

    // Surface clear localized voice errors and open fallback sheet automatically on unsupported devices
    LaunchedEffect(listeningState) {
        if (listeningState is ListeningState.Idle) {
            activeMicAction = null
        }
        val routeNow = navController.currentDestination?.route
        val err = listeningState as? ListeningState.Error ?: return@LaunchedEffect
        activeMicAction = null
        val errMsg = when {
            err.errorCode == SpeechRecognizer.ERROR_NO_MATCH ||
                err.errorCode == SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> phase2Strings.voiceErrorNoMatch
            err.errorCode == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> phase2Strings.voiceErrorPermission
            else -> phase2Strings.voiceErrorUnavailable
        }
        when (routeNow) {
            MaataluRoutes.HOME,
            MaataluRoutes.LISTEN_MESSAGES,
            MaataluRoutes.NOTIFICATIONS -> {
                viewModel.showVoiceErrorFeedback(errMsg)
                if (err.needsFallback) {
                    viewModel.openManualCommandSheet()
                }
            }
            MaataluRoutes.SEND_MESSAGE -> {
                viewModel.showSendValidationError(errMsg)
            }
            MaataluRoutes.READ_SPEAK -> {
                val readSpeakErr = when {
                    err.errorCode == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> readSpeakStrings.micPermissionDeniedNotice
                    err.needsFallback -> readSpeakStrings.speechUnavailableNotice
                    else -> errMsg
                }
                viewModel.showReadSpeakError(readSpeakErr)
            }
            else -> Unit
        }
    }

    // Observe voice-driven navigation events
    LaunchedEffect(Unit) {
        viewModel.navEvents.collect { event ->
            when (event) {
                NavigationEvent.ToSendMessage -> navController.navigate(MaataluRoutes.SEND_MESSAGE) {
                    launchSingleTop = true
                }
                NavigationEvent.ToListenMessages -> navController.navigate(MaataluRoutes.LISTEN_MESSAGES) {
                    launchSingleTop = true
                }
                NavigationEvent.ToNotifications -> navController.navigate(MaataluRoutes.NOTIFICATIONS) {
                    launchSingleTop = true
                }
                NavigationEvent.ToReadSpeak -> navController.navigate(MaataluRoutes.READ_SPEAK) {
                    launchSingleTop = true
                }
                NavigationEvent.ToHistory -> navController.navigate(MaataluRoutes.HISTORY) {
                    launchSingleTop = true
                }
                NavigationEvent.ToSettings -> navController.navigate(MaataluRoutes.SETTINGS) {
                    launchSingleTop = true
                }
                NavigationEvent.ToTutorial -> navController.navigate(MaataluRoutes.TUTORIAL) {
                    launchSingleTop = true
                }
                NavigationEvent.ToHome -> {
                    if (!navController.popBackStack(MaataluRoutes.HOME, inclusive = false)) {
                        navController.navigate(MaataluRoutes.HOME) { launchSingleTop = true }
                    }
                }
                NavigationEvent.GoBack -> {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            }
        }
    }

    fun triggerVoiceAction(target: MicActionTarget) {
        if (listeningState is ListeningState.Listening) {
            viewModel.stopVoiceListening()
            return
        }
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        refreshPermissions()

        if (!hasPermission) {
            pendingMicAction = target
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        val routeNow = navController.currentDestination?.route ?: MaataluRoutes.HOME
        when (target) {
            MicActionTarget.VOICE_COMMAND -> {
                if (speechRecognitionAvailable) {
                    viewModel.startHomeVoiceListening(currentRoute = routeNow)
                } else {
                    viewModel.openManualCommandSheet()
                }
            }
            MicActionTarget.DICTATE_MESSAGE -> {
                if (speechRecognitionAvailable) {
                    viewModel.startDictatingMessage(replaceExisting = false)
                } else {
                    viewModel.showSendValidationError(phase2Strings.voiceErrorUnavailable)
                }
            }
            MicActionTarget.RERECORD_MESSAGE -> {
                if (speechRecognitionAvailable) {
                    viewModel.clearDraftMessage()
                    viewModel.startDictatingMessage(replaceExisting = true)
                } else {
                    viewModel.showSendValidationError(phase2Strings.voiceErrorUnavailable)
                }
            }
            MicActionTarget.READ_SPEAK_DICTATE -> {
                if (speechRecognitionAvailable) {
                    activeMicAction = MicActionTarget.READ_SPEAK_DICTATE
                    viewModel.startReadSpeakDictation()
                } else {
                    viewModel.showReadSpeakError(readSpeakStrings.speechUnavailableNotice)
                }
            }
            MicActionTarget.READ_SPEAK_COMMAND -> {
                if (speechRecognitionAvailable) {
                    activeMicAction = MicActionTarget.READ_SPEAK_COMMAND
                    viewModel.startReadSpeakVoiceCommand()
                } else {
                    viewModel.showReadSpeakError(readSpeakStrings.speechUnavailableNotice)
                }
            }
            MicActionTarget.SETTINGS_GRANT_ONLY,
            MicActionTarget.PERMISSION_ONBOARDING -> Unit
        }
    }

    val unreadMessagesCount = incomingMessages.count { it.isUnread }

    // Floating translucent glass bottom navigation appears on top-level tabbed views only
    val showFloatingBottomNav = currentRoute == MaataluRoutes.HOME ||
        (currentRoute == MaataluRoutes.LISTEN_MESSAGES && activeIncomingMessageId == null) ||
        (currentRoute == MaataluRoutes.NOTIFICATIONS && activeNotificationId == null)

    val selectedFloatingTab = when (currentRoute) {
        MaataluRoutes.LISTEN_MESSAGES -> FloatingNavTab.MESSAGES
        MaataluRoutes.NOTIFICATIONS -> FloatingNavTab.NOTIFICATIONS
        else -> FloatingNavTab.HOME
    }

    if (showManualSheet && currentRoute != MaataluRoutes.HOME) {
        ManualVoiceFallbackSheet(
            strings = strings,
            phase2Strings = phase2Strings,
            phase3Strings = phase3Strings,
            speechUnavailable = !speechRecognitionAvailable,
            onRunCommand = { commandText ->
                viewModel.handleVoiceCommandText(
                    commandText,
                    currentRoute = currentRoute ?: MaataluRoutes.HOME
                )
            },
            onDismiss = { viewModel.dismissManualCommandSheet() }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = MaataluRoutes.SPLASH,
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(180)) }
        ) {
            composable(MaataluRoutes.SPLASH) {
                SplashScreen(
                    tagline = strings.tagline,
                    readyToAdvance = preferencesLoaded,
                    reducedMotion = preferences.reducedMotion,
                    onFinished = {
                        val hasActiveGoogleUser = GoogleAuthController.currentSignedInUser(context) != null
                        val destination = MaataluViewModel.resolveRequiredStartRoute(
                            prefs = preferences,
                            hasActiveGoogleUser = hasActiveGoogleUser
                        )
                        navController.navigate(destination) {
                            popUpTo(MaataluRoutes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MaataluRoutes.ONBOARDING) {
                OnboardingScreen(
                    initialNativeLanguage = preferences.nativeLanguage,
                    initialSendingLanguage = preferences.sendingLanguage,
                    isSpeaking = isSpeaking,
                    onSelectNativeLanguage = { lang ->
                        viewModel.selectNativeLanguage(lang, speakFeedback = true)
                    },
                    onSelectSendingLanguage = { lang ->
                        viewModel.selectSendingLanguage(lang, speakFeedback = true)
                    },
                    onSpeakText = { text, lang, tag ->
                        viewModel.speakText(text, lang, tag)
                    },
                    onComplete = { nativeLang, sendLang ->
                        viewModel.completeOnboarding(nativeLang, sendLang)
                        navController.navigate(MaataluRoutes.AUTH) {
                            popUpTo(MaataluRoutes.ONBOARDING) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MaataluRoutes.AUTH) {
                AuthConsentScreen(
                    strings = strings,
                    authStrings = authStrings,
                    nativeLanguage = preferences.nativeLanguage,
                    initialPrivacyAccepted = preferences.privacyPolicyAccepted,
                    initialTermsAccepted = preferences.termsAccepted,
                    isSpeaking = isSpeaking,
                    onConsentChanged = { privacyAccepted, termsAccepted ->
                        viewModel.updateConsentStatus(privacyAccepted, termsAccepted)
                    },
                    onSpeakText = { text, lang, tag ->
                        viewModel.speakText(text, lang, tag)
                    },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onGoogleAuthSuccess = { displayName, email ->
                        viewModel.completeGoogleSignIn(displayName, email)
                        val nextRoute = when {
                            !preferences.tutorialCompleted -> MaataluRoutes.TUTORIAL
                            !preferences.permissionsOnboardingCompleted -> MaataluRoutes.PERMISSIONS_ONBOARDING
                            else -> MaataluRoutes.HOME
                        }
                        navController.navigate(nextRoute) {
                            popUpTo(MaataluRoutes.AUTH) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onContinueDemoMode = {
                        viewModel.enterDemoAuthMode()
                        val nextRoute = when {
                            !preferences.tutorialCompleted -> MaataluRoutes.TUTORIAL
                            !preferences.permissionsOnboardingCompleted -> MaataluRoutes.PERMISSIONS_ONBOARDING
                            else -> MaataluRoutes.HOME
                        }
                        navController.navigate(nextRoute) {
                            popUpTo(MaataluRoutes.AUTH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MaataluRoutes.TUTORIAL) {
                TutorialScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    nativeLanguage = preferences.nativeLanguage,
                    sendingLanguage = preferences.sendingLanguage,
                    reducedMotion = preferences.reducedMotion,
                    isSpeaking = isSpeaking,
                    onToggleReducedMotion = { viewModel.setReducedMotion(it) },
                    onSpeak = { text, lang, tag ->
                        viewModel.voiceController.speak(text, lang, tag)
                    },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onFinish = {
                        viewModel.completeTutorial()
                        val previousRoute = navController.previousBackStackEntry?.destination?.route
                        if (previousRoute == MaataluRoutes.SETTINGS) {
                            navController.popBackStack()
                        } else if (!preferences.permissionsOnboardingCompleted) {
                            navController.navigate(MaataluRoutes.PERMISSIONS_ONBOARDING) {
                                popUpTo(MaataluRoutes.TUTORIAL) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(MaataluRoutes.HOME) {
                                popUpTo(MaataluRoutes.TUTORIAL) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(MaataluRoutes.PERMISSIONS_ONBOARDING) {
                PermissionOnboardingScreen(
                    strings = strings,
                    authStrings = authStrings,
                    nativeLanguage = preferences.nativeLanguage,
                    snapshot = permissionSnapshot,
                    reducedMotion = preferences.reducedMotion,
                    isSpeaking = isSpeaking,
                    lastDeniedPermission = lastDeniedPermission,
                    onRequestMic = {
                        lastDeniedPermission = null
                        pendingMicAction = MicActionTarget.PERMISSION_ONBOARDING
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onRequestNotifications = {
                        lastDeniedPermission = null
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationsPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            PermissionStatusChecker.openAppDetailsSettings(context)
                        }
                    },
                    onOpenNotificationAccessSettings = {
                        PermissionStatusChecker.openNotificationAccessSettings(context)
                    },
                    onRequestContacts = {
                        lastDeniedPermission = null
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onOpenAppSettings = {
                        PermissionStatusChecker.openAppDetailsSettings(context)
                    },
                    onRefreshPermissions = { refreshPermissions() },
                    onSpeakText = { text, lang, tag ->
                        viewModel.speakText(text, lang, tag)
                    },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onFinish = {
                        viewModel.completePermissionsOnboarding()
                        val previousRoute = navController.previousBackStackEntry?.destination?.route
                        if (previousRoute == MaataluRoutes.SETTINGS) {
                            navController.popBackStack()
                        } else {
                            navController.navigate(MaataluRoutes.HOME) {
                                popUpTo(MaataluRoutes.PERMISSIONS_ONBOARDING) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(MaataluRoutes.HOME) {
                HomeScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    phase3Strings = phase3Strings,
                    readSpeakStrings = readSpeakStrings,
                    listeningState = listeningState,
                    partialTranscript = partialTranscript,
                    rmsLevel = rmsLevel,
                    voiceFeedback = homeVoiceFeedback,
                    speechRecognitionAvailable = speechRecognitionAvailable,
                    showManualSheet = showManualSheet,
                    reducedMotion = preferences.reducedMotion,
                    hasActiveDraft = sendUiState.hasActiveDraft,
                    unreadMessagesCount = unreadMessagesCount,
                    notificationsCount = unreadNotificationsCount,
                    historyCount = sentHistory.size,
                    onMicClick = { triggerVoiceAction(MicActionTarget.VOICE_COMMAND) },
                    onOpenManualFallback = { viewModel.openManualCommandSheet() },
                    onDismissManualFallback = { viewModel.dismissManualCommandSheet() },
                    onRunManualCommand = { commandText ->
                        viewModel.handleVoiceCommandText(commandText, currentRoute = MaataluRoutes.HOME)
                    },
                    onOpenSendMessage = {
                        viewModel.clearHomeVoiceFeedback()
                        viewModel.openSendMessagePreservingDraft()
                        navController.navigate(MaataluRoutes.SEND_MESSAGE) { launchSingleTop = true }
                    },
                    onOpenListenMessages = {
                        viewModel.clearHomeVoiceFeedback()
                        navController.navigate(MaataluRoutes.LISTEN_MESSAGES) {
                            popUpTo(MaataluRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenNotifications = {
                        viewModel.clearHomeVoiceFeedback()
                        navController.navigate(MaataluRoutes.NOTIFICATIONS) {
                            popUpTo(MaataluRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenReadSpeak = {
                        viewModel.clearHomeVoiceFeedback()
                        viewModel.refreshReadSpeakVoices()
                        navController.navigate(MaataluRoutes.READ_SPEAK) { launchSingleTop = true }
                    },
                    onOpenHistory = {
                        viewModel.clearHomeVoiceFeedback()
                        navController.navigate(MaataluRoutes.HISTORY) { launchSingleTop = true }
                    },
                    onOpenSettings = {
                        viewModel.clearHomeVoiceFeedback()
                        navController.navigate(MaataluRoutes.SETTINGS) { launchSingleTop = true }
                    }
                )
            }

            composable(MaataluRoutes.READ_SPEAK) {
                ReadSpeakScreen(
                    strings = strings,
                    readSpeakStrings = readSpeakStrings,
                    uiState = readSpeakUiState,
                    activeLanguage = readSpeakUiState.overrideLanguage ?: preferences.nativeLanguage,
                    ttsReady = ttsReady,
                    supportedTtsLanguages = supportedTtsLanguages,
                    isSpeaking = isSpeaking,
                    isPaused = isPaused,
                    activeSpeakingTag = activeSpeakingTag,
                    playbackProgress = playbackProgress,
                    lastPlaybackInterrupted = lastPlaybackInterrupted,
                    listeningState = listeningState,
                    partialTranscript = partialTranscript,
                    isListeningForDictation = activeMicAction == MicActionTarget.READ_SPEAK_DICTATE,
                    isListeningForCommand = activeMicAction == MicActionTarget.READ_SPEAK_COMMAND,
                    speechRecognitionAvailable = speechRecognitionAvailable,
                    reducedMotion = preferences.reducedMotion,
                    onTextChange = { viewModel.updateReadSpeakText(it) },
                    onPasteText = { viewModel.pasteReadSpeakText(it) },
                    onClearText = { viewModel.clearReadSpeakText() },
                    onSelectLanguage = { viewModel.selectReadSpeakLanguage(it) },
                    onTranslatePreview = { viewModel.translateReadSpeakPreview() },
                    onReadAloud = { viewModel.readSpeakAloud() },
                    onPause = { viewModel.pauseReadSpeak() },
                    onResume = { viewModel.resumeReadSpeak() },
                    onRepeat = { viewModel.repeatReadSpeak() },
                    onStop = { viewModel.stopReadSpeak() },
                    onLeaveScreen = { viewModel.onReadSpeakScreenDisposed() },
                    onSpeakToTypeClick = { triggerVoiceAction(MicActionTarget.READ_SPEAK_DICTATE) },
                    onSpeakCommandClick = { triggerVoiceAction(MicActionTarget.READ_SPEAK_COMMAND) },
                    onRunVoiceCommand = { viewModel.handleReadSpeakVoiceCommand(it) },
                    onRefreshVoices = { viewModel.refreshReadSpeakVoices() },
                    onPlaybackInterrupted = { viewModel.onReadSpeakPlaybackInterrupted() },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MaataluRoutes.SEND_MESSAGE) {
                SendMessageScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    phase3Strings = phase3Strings,
                    nativeLanguage = preferences.nativeLanguage,
                    defaultSendingLanguage = preferences.sendingLanguage,
                    uiState = sendUiState,
                    contacts = viewModel.demoContacts,
                    recentContactIds = preferences.recentContactIds,
                    conversationForContact = { contact ->
                        viewModel.buildConversationForContact(
                            contact = contact,
                            sentList = sentHistory,
                            incomingList = incomingMessages,
                            nativeLang = preferences.nativeLanguage,
                            youLabel = phase3Strings.youSentLabel
                        )
                    },
                    listeningState = listeningState,
                    partialTranscript = partialTranscript,
                    rmsLevel = rmsLevel,
                    isSpeaking = isSpeaking,
                    activeSpeakingTag = activeSpeakingTag,
                    reducedMotion = preferences.reducedMotion,
                    onBackToHome = {
                        viewModel.openSendMessagePreservingDraft()
                        navController.popBackStack()
                    },
                    onSelectContact = { viewModel.selectContactForMessage(it) },
                    onGoBackToContacts = { viewModel.goBackToContacts() },
                    onDraftChange = { viewModel.updateDraftMessage(it) },
                    onClearDraft = { viewModel.clearDraftMessage() },
                    onDictateClick = { triggerVoiceAction(MicActionTarget.DICTATE_MESSAGE) },
                    onReRecordVoice = { triggerVoiceAction(MicActionTarget.RERECORD_MESSAGE) },
                    onVoiceEditFromReview = {
                        viewModel.editDraftFromReview()
                        triggerVoiceAction(MicActionTarget.RERECORD_MESSAGE)
                    },
                    onPreviewTranslation = { override -> viewModel.translateAndPreviewMessage(override) },
                    onEditDraft = { viewModel.editDraftFromReview() },
                    onConfirmSend = { viewModel.confirmAndSendDemoMessage() },
                    onSpeakText = { text, lang, tag -> viewModel.speakText(text, lang, tag) },
                    onSendAnother = { viewModel.resetSendFlow() },
                    onOpenHistory = {
                        viewModel.resetSendFlow()
                        navController.navigate(MaataluRoutes.HISTORY) {
                            popUpTo(MaataluRoutes.HOME)
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(MaataluRoutes.LISTEN_MESSAGES) {
                ListenMessagesScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    phase3Strings = phase3Strings,
                    nativeLanguage = preferences.nativeLanguage,
                    messages = incomingMessages,
                    selectedMessageId = activeIncomingMessageId,
                    isSpeaking = isSpeaking,
                    isPaused = isPaused,
                    activeSpeakingTag = activeSpeakingTag,
                    onSelectMessage = { viewModel.openIncomingMessage(it) },
                    onReplyToSender = { senderName ->
                        viewModel.startReplyToContactByName(senderName)
                        navController.navigate(MaataluRoutes.SEND_MESSAGE) { launchSingleTop = true }
                    },
                    onSpeakText = { text, lang, tag -> viewModel.speakText(text, lang, tag) },
                    onSpeakSlowly = { text, lang, tag -> viewModel.speakSlowly(text, lang, tag) },
                    onPauseSpeaking = { viewModel.pauseSpeaking() },
                    onResumeSpeaking = { viewModel.resumeSpeaking() },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onRepeatLast = { viewModel.repeatLastOrExplainEmpty() },
                    onGoHome = {
                        viewModel.stopSpeaking()
                        navController.popBackStack(MaataluRoutes.HOME, inclusive = false)
                    },
                    onVoiceCommandMicClick = { triggerVoiceAction(MicActionTarget.VOICE_COMMAND) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MaataluRoutes.NOTIFICATIONS) {
                NotificationsScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    phase3Strings = phase3Strings,
                    nativeLanguage = preferences.nativeLanguage,
                    notifications = visibleNotifications,
                    readNotificationIds = preferences.readNotificationIds,
                    selectedNotifId = activeNotificationId,
                    isSpeaking = isSpeaking,
                    isPaused = isPaused,
                    activeSpeakingTag = activeSpeakingTag,
                    onSelectNotification = { viewModel.openNotification(it) },
                    onMarkAllRead = { viewModel.markAllNotificationsRead() },
                    onClearRead = { viewModel.clearReadNotifications() },
                    onRestoreDemoAlerts = { viewModel.restoreDemoNotifications() },
                    onSpeakText = { text, lang, tag -> viewModel.speakText(text, lang, tag) },
                    onSpeakSlowly = { text, lang, tag -> viewModel.speakSlowly(text, lang, tag) },
                    onPauseSpeaking = { viewModel.pauseSpeaking() },
                    onResumeSpeaking = { viewModel.resumeSpeaking() },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onRepeatLast = { viewModel.repeatLastOrExplainEmpty() },
                    onGoHome = {
                        viewModel.stopSpeaking()
                        navController.popBackStack(MaataluRoutes.HOME, inclusive = false)
                    },
                    onVoiceCommandMicClick = { triggerVoiceAction(MicActionTarget.VOICE_COMMAND) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MaataluRoutes.HISTORY) {
                HistoryScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    historyItems = sentHistory,
                    isSpeaking = isSpeaking,
                    activeSpeakingTag = activeSpeakingTag,
                    onSpeakText = { text, lang, tag -> viewModel.speakText(text, lang, tag) },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onDeleteItem = { viewModel.deleteHistoryItem(it) },
                    onClearAll = { viewModel.clearAllHistory() },
                    onSendMessageClick = {
                        viewModel.resetSendFlow()
                        navController.navigate(MaataluRoutes.SEND_MESSAGE) { launchSingleTop = true }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(MaataluRoutes.SETTINGS) {
                SettingsScreen(
                    strings = strings,
                    phase2Strings = phase2Strings,
                    authStrings = authStrings,
                    preferences = preferences,
                    permissionSnapshot = permissionSnapshot,
                    isSpeaking = isSpeaking,
                    onSelectNativeLanguage = { viewModel.selectNativeLanguage(it, speakFeedback = true) },
                    onSelectSendingLanguage = { viewModel.selectSendingLanguage(it, speakFeedback = true) },
                    onSelectSpeechSpeed = { viewModel.setSpeechSpeed(it) },
                    onToggleReducedMotion = { viewModel.setReducedMotion(it) },
                    onTestVoice = {
                        viewModel.speakText(
                            strings.testVoiceSample,
                            preferences.nativeLanguage,
                            "settings_test_voice"
                        )
                    },
                    onSpeakText = { text, lang, tag -> viewModel.speakText(text, lang, tag) },
                    onStopSpeaking = { viewModel.stopSpeaking() },
                    onReplayTutorial = {
                        navController.navigate(MaataluRoutes.TUTORIAL) { launchSingleTop = true }
                    },
                    onOpenPermissionSetup = {
                        navController.navigate(MaataluRoutes.PERMISSIONS_ONBOARDING) { launchSingleTop = true }
                    },
                    onRequestMicPermission = {
                        pendingMicAction = MicActionTarget.SETTINGS_GRANT_ONLY
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    onSignOut = {
                        GoogleAuthController.signOut(context, scope) {
                            viewModel.signOutAccount()
                            navController.navigate(MaataluRoutes.AUTH) {
                                popUpTo(0) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Signature Floating Translucent Glass Capsule + Separate Circular Voice Button
        AnimatedVisibility(
            visible = showFloatingBottomNav,
            enter = if (preferences.reducedMotion) fadeIn(tween(140)) else fadeIn(tween(220)) + slideInVertically { it / 2 },
            exit = if (preferences.reducedMotion) fadeOut(tween(120)) else fadeOut(tween(160)) + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            FloatingGlassBottomNavigation(
                selectedTab = selectedFloatingTab,
                language = preferences.nativeLanguage,
                unreadMessagesCount = unreadMessagesCount,
                unreadNotificationsCount = unreadNotificationsCount,
                isListening = listeningState is ListeningState.Listening,
                rmsLevel = rmsLevel,
                reducedMotion = preferences.reducedMotion,
                micContentDescription = strings.tapAndSpeak,
                onSelectTab = { tab ->
                    viewModel.clearHomeVoiceFeedback()
                    viewModel.stopSpeaking()
                    when (tab) {
                        FloatingNavTab.HOME -> {
                            viewModel.openIncomingMessage(null)
                            viewModel.openNotification(null)
                            if (currentRoute != MaataluRoutes.HOME) {
                                if (!navController.popBackStack(MaataluRoutes.HOME, inclusive = false)) {
                                    navController.navigate(MaataluRoutes.HOME) { launchSingleTop = true }
                                }
                            }
                        }
                        FloatingNavTab.MESSAGES -> {
                            viewModel.openIncomingMessage(null)
                            if (currentRoute != MaataluRoutes.LISTEN_MESSAGES) {
                                navController.navigate(MaataluRoutes.LISTEN_MESSAGES) {
                                    popUpTo(MaataluRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        FloatingNavTab.NOTIFICATIONS -> {
                            viewModel.openNotification(null)
                            if (currentRoute != MaataluRoutes.NOTIFICATIONS) {
                                navController.navigate(MaataluRoutes.NOTIFICATIONS) {
                                    popUpTo(MaataluRoutes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                },
                onMicClick = { triggerVoiceAction(MicActionTarget.VOICE_COMMAND) }
            )
        }
    }
}
