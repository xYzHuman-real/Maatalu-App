package com.example.ui.screens.tutorial

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneMissed
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.ui.components.AnimatedWaveformBar
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.GentleCoralContainer
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmSandSurface
import kotlinx.coroutines.delay

/**
 * 3D-depth tilted mini-phone container with subtle parallax breathing when reducedMotion is off.
 */
@Composable
private fun LayeredPhoneStage(
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current.density
    val infinite = rememberInfiniteTransition(label = "phoneParallax")
    val tiltY by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tiltY"
    )
    val floatY by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        // Soft sky-blue atmospheric backdrop depth layer
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .height(276.dp)
                .offset(y = if (reducedMotion) 8.dp else (10.dp - (floatY * 0.55f).dp))
                .clip(RoundedCornerShape(34.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            SoftBlueContainer.copy(alpha = 0.92f),
                            IcyBlueTopWash.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Elevated crisp white mini-phone bezel with subtle blue depth shadow & 3D perspective
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = PureCardSurface,
            border = BorderStroke(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SoftBlueBorder,
                        HairlineOutline
                    )
                )
            ),
            shadowElevation = if (reducedMotion) 4.dp else 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (reducedMotion) 4.dp else 14.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = CalmBluePrimary.copy(alpha = 0.16f),
                    spotColor = CalmBluePrimary.copy(alpha = 0.18f)
                )
                .graphicsLayer {
                    if (!reducedMotion) {
                        rotationY = tiltY
                        rotationX = 1.4f
                        translationY = floatY
                        cameraDistance = 15f * density
                    }
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Sleek top dynamic status pill inside phone mockup
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(62.dp)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(CalmBlueDeep.copy(alpha = 0.14f))
                )
                content()
            }
        }
    }
}

@Composable
private fun HighlightGlowModifier(
    active: Boolean,
    reducedMotion: Boolean
): Modifier {
    val infinite = rememberInfiniteTransition(label = "highlightPulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    if (!active) return Modifier
    val borderAlpha = if (reducedMotion) 0.9f else pulse
    return Modifier.border(
        width = 2.5.dp,
        color = CalmBluePrimary.copy(alpha = borderAlpha),
        shape = RoundedCornerShape(18.dp)
    )
}

/**
 * CHAPTER A — Send a Message Interactive Demo
 * 0: Pick contact -> 1: Speak + waveform -> 2: Translation morph -> 3: Preview audio -> 4: Sent!
 */
@Composable
fun SendMessageInteractiveDemo(
    strings: LocalizedStrings,
    phase2: Phase2LocalizedStrings,
    nativeLanguage: AppLanguage,
    sendingLanguage: AppLanguage,
    reducedMotion: Boolean,
    replayKey: Int,
    onSpeakSample: (String, AppLanguage) -> Unit
) {
    var stage by remember(replayKey) { mutableIntStateOf(0) }
    var userInteracted by remember(replayKey) { mutableStateOf(false) }

    LaunchedEffect(replayKey, userInteracted) {
        if (!userInteracted) {
            for (next in 0..4) {
                stage = next
                delay(if (reducedMotion) 2400L else 2200L)
            }
        }
    }

    val planeOffsetX by animateDpAsState(
        targetValue = if (stage == 4 && !reducedMotion) 18.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "sendPlane"
    )

    LayeredPhoneStage(reducedMotion = reducedMotion) {
        // Step pills bar inside phone
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            (0..4).forEach { idx ->
                val done = idx <= stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(if (done) CalmBluePrimary else HairlineOutline)
                        .clickable {
                            userInteracted = true
                            stage = idx
                        }
                )
            }
        }

        // 1. Contact row (interactive!)
        Surface(
            onClick = {
                userInteracted = true
                stage = if (stage == 0) 1 else 0
            },
            shape = RoundedCornerShape(18.dp),
            color = if (stage >= 1) SoftBlueContainer else WarmSandSurface,
            modifier = Modifier
                .fillMaxWidth()
                .then(HighlightGlowModifier(stage == 0, reducedMotion))
                .testTag("tutorial_demo_send_contact")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CalmBluePrimary)
                ) {
                    Text(
                        text = "LK",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureCardSurface
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lakshmi",
                        style = MaterialTheme.typography.titleMedium,
                        color = CalmBlueDeep
                    )
                    Text(
                        text = strings.demoContactBadge,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (stage == 0) {
                    Surface(shape = RoundedCornerShape(50), color = CalmBluePrimary) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = PureCardSurface,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = phase2.demoTapContact,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureCardSurface
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SageSuccess,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // 2. Dynamic middle demonstration area
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                if (reducedMotion) {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                } else {
                    (fadeIn(tween(260)) + slideInVertically { it / 6 }) togetherWith fadeOut(tween(180))
                }
            },
            label = "sendDemoBeat"
        ) { beat ->
            when (beat) {
                0 -> {
                    Surface(
                        onClick = {
                            userInteracted = true
                            stage = 1
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = WarmSandSurface.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = CalmBluePrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = strings.stepChooseContact,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                1 -> {
                    // Speaking + live waveform
                    Surface(
                        onClick = {
                            userInteracted = true
                            stage = 2
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = SoftBlueContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(HighlightGlowModifier(true, reducedMotion))
                            .testTag("tutorial_demo_send_speak")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = GentleCoralError,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = phase2.demoSpeakingNow,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CalmBlueDeep
                                )
                            }
                            if (!reducedMotion) {
                                AnimatedWaveformBar(rmsLevel = 0.65f, barColor = CalmBluePrimary)
                            }
                            Text(
                                text = "\"${phase2.demoSampleSpokenPhrase}\"",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                2, 3 -> {
                    // Translation morph + audio preview button
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmSandSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "${nativeLanguage.nativeName} → ${sendingLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CalmBluePrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = phase2.demoSampleSpokenPhrase,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                userInteracted = true
                                val sample = if (sendingLanguage == AppLanguage.ENGLISH) {
                                    phase2.demoSampleTranslatedPhrase
                                } else {
                                    phase2.demoSampleSpokenPhrase
                                }
                                onSpeakSample(sample, sendingLanguage)
                                if (beat == 2) stage = 3 else stage = 4
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = SoftBlueContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(HighlightGlowModifier(beat == 3, reducedMotion))
                                .testTag("tutorial_demo_send_preview_audio")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (beat == 2) Icons.Rounded.Translate else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    tint = CalmBluePrimary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (sendingLanguage == AppLanguage.ENGLISH) {
                                            phase2.demoSampleTranslatedPhrase
                                        } else {
                                            phase2.demoSampleSpokenPhrase
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = CalmBlueDeep
                                    )
                                    Text(
                                        text = if (beat == 2) phase2.demoTranslating else phase2.demoPreviewAudio,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CalmBluePrimary
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Stage 4: Simulated send confirmation
                    Surface(
                        onClick = {
                            userInteracted = true
                            stage = 0
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = SageSuccessContainer,
                        border = BorderStroke(1.dp, SageSuccess.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tutorial_demo_send_done")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = SageSuccess,
                                modifier = Modifier
                                    .size(28.dp)
                                    .offset(x = planeOffsetX)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = phase2.demoSentSaved,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SageSuccess
                                )
                                Text(
                                    text = strings.prototypeBannerTitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = SageSuccess,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * CHAPTER B — Listen to Messages Interactive Demo
 * 0: Incoming message arrives -> 1: Translates -> 2: Simple meaning -> 3: Reads aloud with waves
 */
@Composable
fun ListenMessageInteractiveDemo(
    strings: LocalizedStrings,
    phase2: Phase2LocalizedStrings,
    nativeLanguage: AppLanguage,
    isSpeaking: Boolean,
    reducedMotion: Boolean,
    replayKey: Int,
    onSpeakSample: (String, AppLanguage) -> Unit
) {
    var stage by remember(replayKey) { mutableIntStateOf(0) }
    var userInteracted by remember(replayKey) { mutableStateOf(false) }

    LaunchedEffect(replayKey, userInteracted) {
        if (!userInteracted) {
            for (next in 0..3) {
                stage = next
                delay(if (reducedMotion) 2500L else 2200L)
            }
        }
    }

    LayeredPhoneStage(reducedMotion = reducedMotion) {
        // Incoming message card (tappable)
        Surface(
            onClick = {
                userInteracted = true
                stage = if (stage < 3) stage + 1 else 1
            },
            shape = RoundedCornerShape(18.dp),
            color = WarmSandSurface,
            modifier = Modifier
                .fillMaxWidth()
                .then(HighlightGlowModifier(stage == 0, reducedMotion))
                .testTag("tutorial_demo_listen_card")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Lakshmi · 10:15 AM",
                        style = MaterialTheme.typography.labelLarge,
                        color = CalmBlueDeep
                    )
                    Surface(shape = RoundedCornerShape(50), color = CalmBluePrimary) {
                        Text(
                            text = if (stage == 0) phase2.demoTapMessage else strings.unreadLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = PureCardSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Amma, I ordered your BP tablets online. Delivery at 4 PM, already paid.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Translation unfolds
        AnimatedVisibility(
            visible = stage >= 1,
            enter = if (reducedMotion) fadeIn() else fadeIn() + expandVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SoftBlueContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${strings.translationHeader} · ${nativeLanguage.nativeName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = CalmBluePrimary
                    )
                    Text(
                        text = phase2.demoSampleIncomingText,
                        style = MaterialTheme.typography.titleSmall,
                        color = CalmBlueDeep
                    )
                }
            }
        }

        // Simple explanation unfolds
        AnimatedVisibility(
            visible = stage >= 2,
            enter = if (reducedMotion) fadeIn() else fadeIn() + expandVertically()
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WarmAmberContainer,
                border = BorderStroke(1.dp, WarmAmberBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = null,
                        tint = WarmAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = phase2.demoSampleIncomingSimple,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Synchronized Read Aloud interactive button
        AnimatedVisibility(
            visible = stage >= 2,
            enter = fadeIn()
        ) {
            Surface(
                onClick = {
                    userInteracted = true
                    stage = 3
                    onSpeakSample(
                        "${phase2.demoSampleIncomingText}. ${phase2.demoSampleIncomingSimple}",
                        nativeLanguage
                    )
                },
                shape = RoundedCornerShape(16.dp),
                color = CalmBluePrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .then(HighlightGlowModifier(stage == 3, reducedMotion))
                    .testTag("tutorial_demo_listen_speak_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = PureCardSurface,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.listenTranslationButton,
                        style = MaterialTheme.typography.labelLarge,
                        color = PureCardSurface
                    )
                    if (stage == 3 && !reducedMotion) {
                        Spacer(modifier = Modifier.width(12.dp))
                        AnimatedWaveformBar(
                            rmsLevel = if (isSpeaking) 0.75f else 0.45f,
                            barColor = PureCardSurface
                        )
                    }
                }
            }
        }
    }
}

/**
 * CHAPTER C — Notifications Interactive Demo
 * 3 floating layered notification cards with staggered parallax; tap any to inspect & hear aloud!
 */
@Composable
fun NotificationsInteractiveDemo(
    strings: LocalizedStrings,
    phase2: Phase2LocalizedStrings,
    nativeLanguage: AppLanguage,
    reducedMotion: Boolean,
    replayKey: Int,
    onSpeakSample: (String, AppLanguage) -> Unit
) {
    var selectedIdx by remember(replayKey) { mutableIntStateOf(-1) }
    var userInteracted by remember(replayKey) { mutableStateOf(false) }

    LaunchedEffect(replayKey, userInteracted) {
        if (!userInteracted) {
            selectedIdx = -1
            delay(1800)
            selectedIdx = 0
            delay(2800)
            selectedIdx = 1
        }
    }

    val infinite = rememberInfiniteTransition(label = "notifFloat")
    val floatA by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatA"
    )
    val floatB by infinite.animateFloat(
        initialValue = 3f,
        targetValue = -3f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatB"
    )

    val cards = listOf(
        Triple(Icons.Rounded.PhoneMissed, GentleCoralError, GentleCoralContainer),
        Triple(Icons.AutoMirrored.Rounded.Chat, SageSuccess, SageSuccessContainer),
        Triple(Icons.Rounded.Apps, CalmBluePrimary, SoftBlueContainer)
    )
    val titles = listOf(
        "Missed Call · Ramesh",
        "New Message · Lakshmi",
        "Electricity Bill Paid"
    )
    val meanings = listOf(
        phase2.demoSampleIncomingSimple,
        phase2.demoSampleIncomingText,
        strings.notificationsSubtitle
    )

    LayeredPhoneStage(reducedMotion = reducedMotion) {
        Text(
            text = phase2.demoTapNotification,
            style = MaterialTheme.typography.labelMedium,
            color = CalmBluePrimary
        )

        cards.forEachIndexed { idx, (icon, tint, bg) ->
            val isSelected = selectedIdx == idx
            val yOffset = when {
                reducedMotion -> 0.dp
                idx % 2 == 0 -> floatA.dp
                else -> floatB.dp
            }
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.02f else 0.98f,
                animationSpec = spring(stiffness = 280f),
                label = "cardScale_$idx"
            )

            Surface(
                onClick = {
                    userInteracted = true
                    selectedIdx = idx
                    onSpeakSample(meanings[idx], nativeLanguage)
                },
                shape = RoundedCornerShape(18.dp),
                color = if (isSelected) SoftBlueContainer else PureCardSurface,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) CalmBluePrimary else HairlineOutline
                ),
                shadowElevation = if (isSelected) 5.dp else 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = yOffset)
                    .scale(scale)
                    .then(HighlightGlowModifier(selectedIdx == -1 && idx == 0, reducedMotion))
                    .testTag("tutorial_demo_notif_$idx")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = titles[idx],
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = CalmBluePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isSelected) {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = meanings[idx],
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmBlueDeep
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = CalmBluePrimary
                            ) {
                                Text(
                                    text = strings.readAloudBigButton,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureCardSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * CHAPTER D — Tap and Speak Interactive Demo
 * Tap glowing mic or any voice command pill -> waveform responds -> navigates to requested feature!
 */
@Composable
fun TapAndSpeakInteractiveDemo(
    strings: LocalizedStrings,
    phase2: Phase2LocalizedStrings,
    nativeLanguage: AppLanguage,
    reducedMotion: Boolean,
    replayKey: Int,
    onSpeakSample: (String, AppLanguage) -> Unit
) {
    var activeCmdIndex by remember(replayKey) { mutableIntStateOf(0) }
    var micActive by remember(replayKey) { mutableStateOf(false) }
    var showDestination by remember(replayKey) { mutableStateOf(false) }
    var userInteracted by remember(replayKey) { mutableStateOf(false) }

    val commands = listOf(
        Triple(strings.cmdSendMessage, strings.sendMessageTitle, Icons.AutoMirrored.Rounded.Send),
        Triple(strings.cmdReadMessages, strings.listenMessagesTitle, Icons.AutoMirrored.Rounded.VolumeUp),
        Triple(strings.cmdReadNotifications, strings.notificationsTitle, Icons.Rounded.NotificationsActive)
    )

    LaunchedEffect(replayKey, userInteracted) {
        if (!userInteracted) {
            micActive = false
            showDestination = false
            delay(1000)
            micActive = true
            delay(1600)
            micActive = false
            showDestination = true
            delay(2200)
            activeCmdIndex = 1
            micActive = true
            delay(1400)
            micActive = false
            showDestination = true
        }
    }

    val infinite = rememberInfiniteTransition(label = "demoMicRings")
    val ringScale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "demoMicScale"
    )

    LayeredPhoneStage(reducedMotion = reducedMotion) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Interactive glowing microphone button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(104.dp)
            ) {
                if (micActive && !reducedMotion) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(ringScale)
                            .clip(CircleShape)
                            .background(CalmBluePrimary.copy(alpha = 0.2f))
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(76.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = if (micActive) listOf(GentleCoralError, Color(0xFF962929))
                                else listOf(CalmBlueSoft, CalmBluePrimary)
                            )
                        )
                        .clickable {
                            userInteracted = true
                            activeCmdIndex = (activeCmdIndex + 1) % commands.size
                            micActive = true
                            showDestination = true
                            val cmd = commands[activeCmdIndex]
                            onSpeakSample("${phase2.demoNavigatingTo} ${cmd.second}", nativeLanguage)
                        }
                        .testTag("tutorial_demo_mic_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = phase2.demoTapMicToTry,
                        tint = PureCardSurface,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            if (micActive && !reducedMotion) {
                AnimatedWaveformBar(rmsLevel = 0.7f, barColor = CalmBluePrimary)
            } else {
                Text(
                    text = phase2.demoTapMicToTry,
                    style = MaterialTheme.typography.labelLarge,
                    color = CalmBlueDeep
                )
            }

            // Interactive command pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                commands.forEachIndexed { idx, (cmdLabel, destLabel, _) ->
                    val selected = idx == activeCmdIndex && showDestination
                    Surface(
                        onClick = {
                            userInteracted = true
                            activeCmdIndex = idx
                            micActive = false
                            showDestination = true
                            onSpeakSample("${phase2.demoNavigatingTo} $destLabel", nativeLanguage)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) CalmBluePrimary else WarmSandSurface,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tutorial_demo_cmd_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = cmdLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) PureCardSurface else CalmBlueDeep,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Animated destination card showing Maatalu navigating to the requested feature!
            AnimatedVisibility(
                visible = showDestination,
                enter = if (reducedMotion) fadeIn() else fadeIn() + scaleIn(initialScale = 0.92f)
            ) {
                val active = commands[activeCmdIndex]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SageSuccessContainer,
                    border = BorderStroke(1.dp, SageSuccess.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = active.third,
                            contentDescription = null,
                            tint = SageSuccess,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "${phase2.demoNavigatingTo}: ${active.second}",
                            style = MaterialTheme.typography.titleSmall,
                            color = SageSuccess
                        )
                    }
                }
            }
        }
    }
}

/**
 * Celebratory Completion Animation with expanding calm ripples and spring-bouncing badge.
 */
@Composable
fun TutorialCompletionStage(
    phase2: Phase2LocalizedStrings,
    reducedMotion: Boolean,
    isSpeaking: Boolean
) {
    val infinite = rememberInfiniteTransition(label = "completeCelebration")
    val rippleScale by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "completeRipple"
    )
    val badgeScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "completeBadge"
    )

    Surface(
        shape = RoundedCornerShape(30.dp),
        color = PureCardSurface,
        border = BorderStroke(1.5.dp, SageSuccess.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tutorial_completion_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(148.dp)
            ) {
                if (!reducedMotion) {
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .scale(rippleScale)
                            .clip(CircleShape)
                            .background(SageSuccessContainer.copy(alpha = 0.55f))
                    )
                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .scale(2.05f - rippleScale * 0.9f)
                            .clip(CircleShape)
                            .background(SoftBlueContainer.copy(alpha = 0.7f))
                    )
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(96.dp)
                        .scale(badgeScale)
                        .clip(CircleShape)
                        .background(SageSuccess)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = PureCardSurface,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Text(
                text = phase2.tutorialCompleteTitle,
                style = MaterialTheme.typography.headlineLarge,
                color = SageSuccess,
                textAlign = TextAlign.Center
            )

            Text(
                text = phase2.tutorialCompleteSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.height(34.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isSpeaking && !reducedMotion) {
                    AnimatedWaveformBar(rmsLevel = 0.55f, barColor = SageSuccess)
                }
            }
        }
    }
}
