package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3LocalizedStrings
import com.example.localization.ReadSpeakStrings
import com.example.ui.components.LargeVoiceMicButton
import com.example.ui.components.ManualVoiceFallbackSheet
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.GentleCoralContainer
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmWhiteBackground
import com.example.viewmodel.HomeVoiceFeedback
import com.example.voice.ListeningState

/**
 * Blue & White Redesigned Home Screen:
 * Visibly showcases Maatalu's cohesive blue-and-white identity with a layered icy-blue canvas,
 * a soft sky-blue luminous voice-assistant stage, crisp white alternating cards with subtle blue
 * shadows, deep navy typography, and compact balanced quick actions.
 */
@Composable
fun HomeScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    phase3Strings: Phase3LocalizedStrings,
    readSpeakStrings: ReadSpeakStrings,
    listeningState: ListeningState,
    partialTranscript: String,
    rmsLevel: Float,
    voiceFeedback: HomeVoiceFeedback,
    speechRecognitionAvailable: Boolean,
    showManualSheet: Boolean,
    reducedMotion: Boolean,
    hasActiveDraft: Boolean,
    unreadMessagesCount: Int,
    notificationsCount: Int,
    historyCount: Int,
    onMicClick: () -> Unit,
    onOpenManualFallback: () -> Unit,
    onDismissManualFallback: () -> Unit,
    onRunManualCommand: (String) -> Unit,
    onOpenSendMessage: () -> Unit,
    onOpenListenMessages: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenReadSpeak: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isListening = listeningState is ListeningState.Listening
    val isProcessing = listeningState is ListeningState.Processing

    if (showManualSheet) {
        ManualVoiceFallbackSheet(
            strings = strings,
            phase2Strings = phase2Strings,
            phase3Strings = phase3Strings,
            speechUnavailable = !speechRecognitionAvailable,
            onRunCommand = onRunManualCommand,
            onDismiss = onDismissManualFallback
        )
    }

    Scaffold(
        containerColor = WarmWhiteBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            IcyBlueTopWash,
                            IcyBlueMidWash,
                            WarmWhiteBackground,
                            SoftBlueContainer.copy(alpha = 0.45f)
                        )
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                // Bottom padding clears the floating translucent glass bottom navigation comfortably
                contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 16.dp, bottom = 118.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Minimal Editorial Top Header: Deep Navy Greeting + Crisp White Circular Shortcuts
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.greeting,
                                style = MaterialTheme.typography.displayMedium,
                                color = DeepInkPrimary,
                                modifier = Modifier.testTag("home_greeting")
                            )
                            Text(
                                text = strings.greetingSubtext,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TopUtilityCircleButton(
                                icon = Icons.Outlined.History,
                                contentDescription = strings.historyTitle,
                                showDot = historyCount > 0,
                                onClick = onOpenHistory,
                                testTagName = "home_history_icon"
                            )
                            TopUtilityCircleButton(
                                icon = Icons.Outlined.Settings,
                                contentDescription = strings.settingsTitle,
                                showDot = false,
                                onClick = onOpenSettings,
                                testTagName = "home_settings_icon"
                            )
                        }
                    }
                }

                // 2. Central Voice Assistant Hero in a Soft Sky-Blue Luminous Stage
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(32.dp),
                                ambientColor = CalmBluePrimary.copy(alpha = 0.14f),
                                spotColor = CalmBluePrimary.copy(alpha = 0.16f)
                            )
                            .clip(RoundedCornerShape(32.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        PureCardSurface,
                                        SkyBlueCardSurface,
                                        SoftBlueContainer.copy(alpha = 0.85f)
                                    )
                                )
                            )
                            .border(1.dp, SoftBlueBorder, RoundedCornerShape(32.dp))
                            .padding(horizontal = 20.dp, vertical = 22.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            LargeVoiceMicButton(
                                isListening = isListening,
                                rmsLevel = rmsLevel,
                                label = strings.tapAndSpeak,
                                stopLabel = if (isProcessing) strings.processingVoice else strings.tapToStop,
                                onClick = onMicClick,
                                orbSize = 114.dp,
                                reducedMotion = reducedMotion,
                                testTagName = "home_voice_mic_button"
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = when {
                                    isListening && partialTranscript.isNotBlank() -> "\"$partialTranscript\""
                                    isListening -> strings.listeningNow
                                    isProcessing -> strings.processingVoice
                                    else -> phase2Strings.voiceCommandHintExtended
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isListening) CalmBlueDeep else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            AnimatedVisibility(
                                visible = voiceFeedback.assistantMessage.isNotBlank(),
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (voiceFeedback.isError) GentleCoralContainer else PureCardSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (voiceFeedback.isError) GentleCoralError.copy(alpha = 0.35f) else SoftBlueBorder
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (voiceFeedback.heardText.isNotBlank()) {
                                            Text(
                                                text = "${strings.voiceHeardPrefix} \"${voiceFeedback.heardText}\"",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (voiceFeedback.isError) GentleCoralError else CalmBluePrimary
                                            )
                                        }
                                        Text(
                                            text = voiceFeedback.assistantMessage,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DeepInkPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedButton(
                                onClick = onOpenManualFallback,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, SoftBlueBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = PureCardSurface,
                                    contentColor = CalmBlueDeep
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_manual_command_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Keyboard,
                                    contentDescription = null,
                                    tint = CalmBluePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.typeOrPickCommand,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CalmBlueDeep
                                )
                            }
                        }
                    }
                }

                // 3. Compact Balanced Blue & White Quick-Actions Grid
                //    Tier A: Confident Blue-Accented Spotlight Card for Send a Message
                //    Tier B: Alternating Crisp White & Soft Sky-Blue side-by-side compact tiles
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Primary Send a Message spotlight bar with rich blue gradient accent
                        Surface(
                            onClick = onOpenSendMessage,
                            shape = RoundedCornerShape(24.dp),
                            color = CalmBluePrimary,
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 80.dp)
                                .testTag("home_card_send_message")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(CalmBluePrimary, CalmBlueSoft)
                                        )
                                    )
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(PureCardSurface.copy(alpha = 0.20f))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        tint = PureCardSurface,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = strings.sendMessageTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureCardSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (hasActiveDraft) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(PureCardSurface)
                                            )
                                        }
                                    }
                                    Text(
                                        text = strings.sendMessageSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PureCardSurface.copy(alpha = 0.88f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(PureCardSurface.copy(alpha = 0.22f))
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = PureCardSurface,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Balanced side-by-side compact tiles alternating Pure White & Soft Sky Blue
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CompactHomeTile(
                                title = strings.listenMessagesTitle,
                                subtitle = strings.listenMessagesSubtitle,
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                cardBg = PureCardSurface,
                                cardBorder = SoftBlueBorder,
                                iconTint = CalmBluePrimary,
                                iconBg = SoftBlueContainer,
                                badgeText = if (unreadMessagesCount > 0) "$unreadMessagesCount" else null,
                                badgeBg = CalmBluePrimary,
                                badgeTint = PureCardSurface,
                                onClick = onOpenListenMessages,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_card_listen_messages")
                            )
                            CompactHomeTile(
                                title = strings.notificationsTitle,
                                subtitle = strings.notificationsSubtitle,
                                icon = Icons.Rounded.NotificationsActive,
                                cardBg = SkyBlueCardSurface,
                                cardBorder = SoftBlueBorder,
                                iconTint = CalmBlueDeep,
                                iconBg = PureCardSurface,
                                badgeText = if (notificationsCount > 0) "$notificationsCount" else null,
                                badgeBg = CalmBlueDeep,
                                badgeTint = PureCardSurface,
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_card_notifications")
                            )
                        }

                        // Phase 7: Dedicated Read & Speak Accessibility Card (Pure White + Soft Blue Accent)
                        Surface(
                            onClick = onOpenReadSpeak,
                            shape = RoundedCornerShape(24.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.dp, SoftBlueBorder),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 78.dp)
                                .testTag("home_card_read_speak")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(SoftBlueContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = CalmBluePrimary,
                                        modifier = Modifier.size(23.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = readSpeakStrings.homeCardTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepInkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = readSpeakStrings.homeCardSubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SkyBlueCardSurface)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = CalmBluePrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopUtilityCircleButton(
    icon: ImageVector,
    contentDescription: String,
    showDot: Boolean,
    onClick: () -> Unit,
    testTagName: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = PureCardSurface,
        border = BorderStroke(1.dp, SoftBlueBorder),
        shadowElevation = 3.dp,
        modifier = Modifier
            .size(48.dp)
            .testTag(testTagName)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = CalmBlueDeep,
                modifier = Modifier.size(22.dp)
            )
            if (showDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = 10.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CalmBluePrimary)
                        .border(1.5.dp, PureCardSurface, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun CompactHomeTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardBg: Color,
    cardBorder: Color,
    iconTint: Color,
    iconBg: Color,
    badgeText: String?,
    badgeBg: Color,
    badgeTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = cardBg,
        border = BorderStroke(1.dp, cardBorder),
        shadowElevation = 3.dp,
        modifier = modifier.heightIn(min = 150.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(iconBg)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (badgeText != null) {
                    Surface(
                        shape = CircleShape,
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeTint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepInkPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
