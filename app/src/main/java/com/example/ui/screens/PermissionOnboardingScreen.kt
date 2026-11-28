package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.PermissionSnapshot
import com.example.localization.AuthPermissionStrings
import com.example.localization.LocalizedStrings
import com.example.localization.PermissionStepCopy
import com.example.ui.components.PermissionAnimatedGuide
import com.example.ui.components.PermissionGuideType
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SlateInkSecondary
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmWhiteBackground

private const val STEP_MIC = 0
private const val STEP_SPEECH = 1
private const val STEP_NOTIFICATIONS = 2
private const val STEP_CONTACTS = 3
private const val STEP_TTS = 4
private const val STEP_DASHBOARD = 5
private const val TOTAL_STEPS = 6

@Composable
fun PermissionOnboardingScreen(
    strings: LocalizedStrings,
    authStrings: AuthPermissionStrings,
    nativeLanguage: AppLanguage,
    snapshot: PermissionSnapshot,
    reducedMotion: Boolean,
    isSpeaking: Boolean,
    lastDeniedPermission: String?,
    onRequestMic: () -> Unit,
    onRequestNotifications: () -> Unit,
    onOpenNotificationAccessSettings: () -> Unit,
    onRequestContacts: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onFinish: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(STEP_MIC) }
    var replayCounter by remember { mutableIntStateOf(0) }
    var ttsTestedHint by remember { mutableStateOf(false) }

    BackHandler(enabled = currentStep > STEP_MIC) {
        onStopSpeaking()
        currentStep = (currentStep - 1).coerceAtLeast(STEP_MIC)
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    // Automatically refresh live Android permission state and speak native-language guide per step
    LaunchedEffect(currentStep, nativeLanguage) {
        onRefreshPermissions()
        val narration = when (currentStep) {
            STEP_MIC -> authStrings.micStep.narration
            STEP_SPEECH -> authStrings.speechStep.narration
            STEP_NOTIFICATIONS -> authStrings.notificationsStep.narration
            STEP_CONTACTS -> authStrings.contactsStep.narration
            STEP_TTS -> authStrings.ttsStep.narration
            else -> authStrings.dashboardNarration
        }
        onSpeakText(narration, nativeLanguage, "perm_step_$currentStep")
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = PureCardSurface.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.7f)),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentStep > STEP_MIC) {
                        OutlinedButton(
                            onClick = {
                                onStopSpeaking()
                                currentStep -= 1
                            },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, HairlineOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureCardSurface,
                                contentColor = DeepInkPrimary
                            ),
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 56.dp)
                                .testTag("perm_back_button")
                        ) {
                            Text(strings.backButton, style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (currentStep < STEP_DASHBOARD) {
                        OutlinedButton(
                            onClick = {
                                onStopSpeaking()
                                currentStep += 1
                            },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, SoftBlueBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SkyBlueCardSurface,
                                contentColor = CalmBlueDeep
                            ),
                            modifier = Modifier
                                .weight(0.42f)
                                .heightIn(min = 56.dp)
                                .testTag("perm_skip_button")
                        ) {
                            Text(authStrings.skipForNowButton, style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = {
                                onStopSpeaking()
                                currentStep += 1
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CalmBluePrimary,
                                contentColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .weight(0.58f)
                                .heightIn(min = 56.dp)
                                .testTag("perm_next_button")
                        ) {
                            Text(authStrings.continueButton, style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = {
                                onStopSpeaking()
                                onFinish()
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CalmBluePrimary,
                                contentColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 58.dp)
                                .testTag("perm_dashboard_continue_home")
                        ) {
                            Text(
                                text = authStrings.dashboardContinueHome,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to IcyBlueTopWash,
                            0.38f to IcyBlueMidWash,
                            0.8f to WarmWhiteBackground,
                            1.0f to SoftBlueContainer.copy(alpha = 0.55f)
                        )
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // Step Progress Pills
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(TOTAL_STEPS) { idx ->
                        val width by animateDpAsState(
                            targetValue = if (idx == currentStep) 28.dp else 10.dp,
                            animationSpec = tween(220),
                            label = "permPill$idx"
                        )
                        Box(
                            modifier = Modifier
                                .height(7.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= currentStep) CalmBluePrimary else HairlineOutline
                                )
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftBlueContainer,
                        border = BorderStroke(1.dp, SoftBlueBorder)
                    ) {
                        Text(
                            text = "${currentStep + 1} / $TOTAL_STEPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = CalmBlueDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                    label = "permissionStepContent",
                    modifier = Modifier.weight(1f)
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (step < STEP_DASHBOARD) {
                            PermissionStepBody(
                                step = step,
                                strings = strings,
                                authStrings = authStrings,
                                nativeLanguage = nativeLanguage,
                                snapshot = snapshot,
                                reducedMotion = reducedMotion,
                                isSpeaking = isSpeaking,
                                replayCounter = replayCounter,
                                showDeniedBanner = (step == STEP_MIC && lastDeniedPermission == "mic" && !snapshot.micGranted) ||
                                    (step == STEP_NOTIFICATIONS && lastDeniedPermission == "notifications" && !snapshot.notificationsGranted) ||
                                    (step == STEP_CONTACTS && lastDeniedPermission == "contacts" && !snapshot.contactsGranted),
                                ttsTestedHint = ttsTestedHint,
                                onReplayDemo = { replayCounter += 1 },
                                onSpeak = { text -> onSpeakText(text, nativeLanguage, "perm_read_$step") },
                                onPrimaryAction = {
                                    when (step) {
                                        STEP_MIC -> onRequestMic()
                                        STEP_SPEECH -> onRefreshPermissions()
                                        STEP_NOTIFICATIONS -> {
                                            if (snapshot.requiresRuntimeNotificationPermission) {
                                                onRequestNotifications()
                                            } else {
                                                onOpenAppSettings()
                                            }
                                        }
                                        STEP_CONTACTS -> onRequestContacts()
                                        STEP_TTS -> {
                                            ttsTestedHint = true
                                            onSpeakText(
                                                strings.testVoiceSample,
                                                nativeLanguage,
                                                "perm_tts_test"
                                            )
                                        }
                                    }
                                },
                                onSecondaryAction = {
                                    when (step) {
                                        STEP_NOTIFICATIONS -> onOpenNotificationAccessSettings()
                                        else -> onOpenAppSettings()
                                    }
                                }
                            )
                        } else {
                            PermissionDashboardBody(
                                strings = strings,
                                authStrings = authStrings,
                                nativeLanguage = nativeLanguage,
                                snapshot = snapshot,
                                isSpeaking = isSpeaking,
                                onSpeakDashboard = {
                                    onSpeakText(authStrings.dashboardNarration, nativeLanguage, "perm_dash")
                                },
                                onRetryMic = onRequestMic,
                                onRetryNotifications = {
                                    if (snapshot.requiresRuntimeNotificationPermission) {
                                        onRequestNotifications()
                                    } else {
                                        onOpenAppSettings()
                                    }
                                },
                                onRetryContacts = onRequestContacts,
                                onRefreshServices = onRefreshPermissions,
                                onOpenNotificationAccess = onOpenNotificationAccessSettings,
                                onTestVoice = {
                                    onSpeakText(strings.testVoiceSample, nativeLanguage, "perm_dash_tts")
                                },
                                onLearnHowStep = { targetStep ->
                                    onStopSpeaking()
                                    currentStep = targetStep
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStepBody(
    step: Int,
    strings: LocalizedStrings,
    authStrings: AuthPermissionStrings,
    nativeLanguage: AppLanguage,
    snapshot: PermissionSnapshot,
    reducedMotion: Boolean,
    isSpeaking: Boolean,
    replayCounter: Int,
    showDeniedBanner: Boolean,
    ttsTestedHint: Boolean,
    onReplayDemo: () -> Unit,
    onSpeak: (String) -> Unit,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit
) {
    val (guideType, copy, isPositive, statusLabel) = when (step) {
        STEP_MIC -> Quad(
            PermissionGuideType.MICROPHONE,
            authStrings.micStep,
            snapshot.micGranted,
            if (snapshot.micGranted) authStrings.statusGranted else authStrings.statusNotGranted
        )
        STEP_SPEECH -> Quad(
            PermissionGuideType.SPEECH,
            authStrings.speechStep,
            snapshot.speechRecognitionAvailable,
            if (snapshot.speechRecognitionAvailable) authStrings.statusAvailable else authStrings.statusUnavailable
        )
        STEP_NOTIFICATIONS -> Quad(
            PermissionGuideType.NOTIFICATIONS,
            authStrings.notificationsStep,
            snapshot.notificationsGranted,
            if (snapshot.notificationsGranted) authStrings.statusGranted else authStrings.statusNotGranted
        )
        STEP_CONTACTS -> Quad(
            PermissionGuideType.CONTACTS,
            authStrings.contactsStep,
            snapshot.contactsGranted,
            if (snapshot.contactsGranted) authStrings.statusGranted else authStrings.statusNotGranted
        )
        else -> Quad(
            PermissionGuideType.TTS,
            authStrings.ttsStep,
            snapshot.ttsAvailable,
            if (snapshot.ttsAvailable) authStrings.statusAvailable else authStrings.statusUnavailable
        )
    }

    // Header Title + Optional/Recommended + Real Status Chip
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChip(
                label = if (copy.badgeOptional) authStrings.optionalBadge else authStrings.recommendedBadge,
                containerColor = SoftBlueContainer,
                contentColor = CalmBlueDeep,
                showCheck = false
            )
            StatusChip(
                label = statusLabel,
                containerColor = if (isPositive) SageSuccessContainer else WarmAmberContainer,
                contentColor = if (isPositive) SageSuccess else WarmAmber,
                showCheck = isPositive,
                testTagName = "perm_step_status_chip"
            )
        }

        Text(
            text = copy.title,
            style = MaterialTheme.typography.headlineMedium,
            color = DeepInkPrimary,
            modifier = Modifier.testTag("perm_step_title")
        )
    }

    // Interactive Animated Phone Settings Mockup
    PermissionAnimatedGuide(
        guideType = guideType,
        copy = copy,
        visualGuideBadge = authStrings.visualGuideBadge,
        replayTrigger = replayCounter,
        reducedMotion = reducedMotion
    )

    // Repeat Demo + Hear Explanation controls
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedButton(
            onClick = onReplayDemo,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SoftBlueBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = PureCardSurface,
                contentColor = CalmBlueDeep
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .testTag("perm_repeat_demo_button")
        ) {
            Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(authStrings.repeatDemoButton, style = MaterialTheme.typography.labelLarge)
        }

        Box(modifier = Modifier.weight(1f)) {
            SpeakAloudButton(
                label = authStrings.hearExplanationButton,
                stopLabel = strings.stopAudio,
                isPlaying = isSpeaking,
                onClick = { onSpeak(copy.narration) },
                modifier = Modifier.fillMaxWidth(),
                testTagName = "perm_hear_explanation_button"
            )
        }
    }

    // Structured Clear Explanation Card
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureCardSurface,
        border = BorderStroke(1.dp, HairlineOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoBlock(heading = authStrings.whatThisAllowsLabel, body = copy.whatAllows)
            InfoBlock(heading = authStrings.whyNeededLabel, body = copy.whyNeeded)
            InfoBlock(heading = authStrings.ifSkippedLabel, body = copy.ifSkipped)
            if (copy.extraHonestNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SkyBlueCardSurface,
                    border = BorderStroke(1.dp, SoftBlueBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = CalmBluePrimary,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = copy.extraHonestNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = CalmBlueDeep
                        )
                    }
                }
            }
        }
    }

    // Honest Denial / Test Feedback Banner
    if (showDeniedBanner) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = WarmAmberContainer,
            border = BorderStroke(1.dp, WarmAmberBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("perm_denied_banner")
        ) {
            Text(
                text = authStrings.permissionDeniedHint,
                style = MaterialTheme.typography.bodyMedium,
                color = WarmAmber,
                modifier = Modifier.padding(14.dp)
            )
        }
    } else if (step == STEP_TTS && ttsTestedHint) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SageSuccessContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = authStrings.ttsTestSuccessHint,
                style = MaterialTheme.typography.bodyMedium,
                color = SageSuccess,
                modifier = Modifier.padding(14.dp)
            )
        }
    }

    // Real System Permission Request / Test Controls
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val actionText = when {
            showDeniedBanner -> authStrings.retryButton
            else -> copy.actionButtonLabel
        }
        Button(
            onClick = onPrimaryAction,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPositive && step != STEP_TTS) SageSuccess else CalmBluePrimary,
                contentColor = PureCardSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("perm_primary_action_button")
        ) {
            Icon(
                imageVector = if (isPositive && step != STEP_TTS) Icons.Rounded.CheckCircle else Icons.Rounded.Security,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isPositive && step != STEP_TTS && step != STEP_SPEECH) {
                    "${copy.title}: ${authStrings.statusGranted}"
                } else {
                    actionText
                },
                style = MaterialTheme.typography.labelLarge
            )
        }

        if (step == STEP_NOTIFICATIONS) {
            OutlinedButton(
                onClick = onSecondaryAction,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftBlueBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureCardSurface,
                    contentColor = CalmBlueDeep
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("perm_open_notif_access_button")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (snapshot.notificationAccessEnabled) {
                        "${authStrings.labelAndroidNotificationAccess}: ${authStrings.statusGranted}"
                    } else {
                        copy.secondaryActionLabel
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        } else if (showDeniedBanner) {
            OutlinedButton(
                onClick = onSecondaryAction,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, SoftBlueBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("perm_open_app_settings_button")
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(authStrings.openAppSettingsButton, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun PermissionDashboardBody(
    strings: LocalizedStrings,
    authStrings: AuthPermissionStrings,
    nativeLanguage: AppLanguage,
    snapshot: PermissionSnapshot,
    isSpeaking: Boolean,
    onSpeakDashboard: () -> Unit,
    onRetryMic: () -> Unit,
    onRetryNotifications: () -> Unit,
    onRetryContacts: () -> Unit,
    onRefreshServices: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onTestVoice: () -> Unit,
    onLearnHowStep: (Int) -> Unit
) {
    val allCoreReady = snapshot.micGranted && snapshot.ttsAvailable

    Text(
        text = authStrings.dashboardTitle,
        style = MaterialTheme.typography.headlineMedium,
        color = DeepInkPrimary,
        modifier = Modifier.testTag("perm_dashboard_title")
    )
    Text(
        text = authStrings.dashboardSubtitle,
        style = MaterialTheme.typography.bodyLarge,
        color = SlateInkSecondary
    )

    SpeakAloudButton(
        label = authStrings.hearExplanationButton,
        stopLabel = strings.stopAudio,
        isPlaying = isSpeaking,
        onClick = onSpeakDashboard,
        testTagName = "perm_dashboard_hear_button"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (allCoreReady) SageSuccessContainer else SkyBlueCardSurface,
        border = BorderStroke(
            1.dp,
            if (allCoreReady) SageSuccess.copy(alpha = 0.35f) else SoftBlueBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = if (allCoreReady) authStrings.dashboardAllReadyNote else authStrings.dashboardPartialNote,
            style = MaterialTheme.typography.bodyMedium,
            color = if (allCoreReady) SageSuccess else CalmBlueDeep,
            modifier = Modifier.padding(14.dp)
        )
    }

    DashboardPermissionCard(
        icon = Icons.Rounded.Mic,
        title = authStrings.labelMicrophone,
        statusLabel = if (snapshot.micGranted) authStrings.statusGranted else authStrings.statusNotGranted,
        positive = snapshot.micGranted,
        featureNote = authStrings.featureDependsMic,
        retryLabel = authStrings.retryButton,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = !snapshot.micGranted,
        onRetry = onRetryMic,
        onLearnHow = { onLearnHowStep(STEP_MIC) },
        testTagPrefix = "dash_mic"
    )

    DashboardPermissionCard(
        icon = Icons.Rounded.NotificationsActive,
        title = authStrings.labelNotifications,
        statusLabel = if (snapshot.notificationsGranted) authStrings.statusGranted else authStrings.statusNotGranted,
        positive = snapshot.notificationsGranted,
        featureNote = authStrings.featureDependsNotifications,
        retryLabel = authStrings.retryButton,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = !snapshot.notificationsGranted,
        onRetry = onRetryNotifications,
        onLearnHow = { onLearnHowStep(STEP_NOTIFICATIONS) },
        testTagPrefix = "dash_notif"
    )

    DashboardPermissionCard(
        icon = Icons.Rounded.Contacts,
        title = authStrings.labelContacts,
        statusLabel = if (snapshot.contactsGranted) authStrings.statusAvailable else authStrings.statusNotGranted,
        positive = snapshot.contactsGranted,
        featureNote = authStrings.featureDependsContacts,
        retryLabel = authStrings.retryButton,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = !snapshot.contactsGranted,
        onRetry = onRetryContacts,
        onLearnHow = { onLearnHowStep(STEP_CONTACTS) },
        testTagPrefix = "dash_contacts"
    )

    DashboardPermissionCard(
        icon = Icons.Rounded.GraphicEq,
        title = authStrings.labelSpeechRecognition,
        statusLabel = if (snapshot.speechRecognitionAvailable) authStrings.statusAvailable else authStrings.statusUnavailable,
        positive = snapshot.speechRecognitionAvailable,
        featureNote = authStrings.featureDependsSpeech,
        retryLabel = authStrings.retryButton,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = !snapshot.speechRecognitionAvailable,
        onRetry = onRefreshServices,
        onLearnHow = { onLearnHowStep(STEP_SPEECH) },
        testTagPrefix = "dash_speech"
    )

    DashboardPermissionCard(
        icon = Icons.Rounded.VolumeUp,
        title = authStrings.labelTextToSpeech,
        statusLabel = if (snapshot.ttsAvailable) authStrings.statusAvailable else authStrings.statusUnavailable,
        positive = snapshot.ttsAvailable,
        featureNote = authStrings.featureDependsTts,
        retryLabel = authStrings.ttsStep.actionButtonLabel,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = true,
        onRetry = onTestVoice,
        onLearnHow = { onLearnHowStep(STEP_TTS) },
        testTagPrefix = "dash_tts"
    )

    DashboardPermissionCard(
        icon = Icons.Rounded.Settings,
        title = authStrings.labelAndroidNotificationAccess,
        statusLabel = if (snapshot.notificationAccessEnabled) {
            authStrings.statusGranted
        } else {
            authStrings.statusRequiresAndroidSettings
        },
        positive = snapshot.notificationAccessEnabled,
        featureNote = authStrings.featureDependsNotifAccess,
        retryLabel = authStrings.notificationsStep.secondaryActionLabel,
        learnHowLabel = authStrings.learnHowButton,
        showRetry = !snapshot.notificationAccessEnabled,
        onRetry = onOpenNotificationAccess,
        onLearnHow = { onLearnHowStep(STEP_NOTIFICATIONS) },
        testTagPrefix = "dash_notif_access"
    )
}

@Composable
private fun DashboardPermissionCard(
    icon: ImageVector,
    title: String,
    statusLabel: String,
    positive: Boolean,
    featureNote: String,
    retryLabel: String,
    learnHowLabel: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    onLearnHow: () -> Unit,
    testTagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureCardSurface,
        border = BorderStroke(1.dp, if (positive) SoftBlueBorder else HairlineOutline),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (positive) SageSuccessContainer else SoftBlueContainer)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (positive) SageSuccess else CalmBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInkPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatusChip(
                    label = statusLabel,
                    containerColor = if (positive) SageSuccessContainer else WarmAmberContainer,
                    contentColor = if (positive) SageSuccess else WarmAmber,
                    showCheck = positive,
                    testTagName = "${testTagPrefix}_status"
                )
            }

            Text(
                text = featureNote,
                style = MaterialTheme.typography.bodySmall,
                color = SlateInkSecondary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showRetry) {
                    OutlinedButton(
                        onClick = onRetry,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, CalmBluePrimary.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SkyBlueCardSurface,
                            contentColor = CalmBlueDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_retry")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(retryLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = onLearnHow,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = DeepInkPrimary
                    ),
                    modifier = Modifier
                        .weight(if (showRetry) 0.9f else 1f)
                        .heightIn(min = 48.dp)
                        .testTag("${testTagPrefix}_learn_how")
                ) {
                    Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(learnHowLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun InfoBlock(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = heading,
            style = MaterialTheme.typography.labelLarge,
            color = CalmBlueDeep
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = DeepInkPrimary
        )
    }
}

@Composable
private fun StatusChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    showCheck: Boolean,
    testTagName: String? = null
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        modifier = if (testTagName != null) Modifier.testTag(testTagName) else Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showCheck) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
