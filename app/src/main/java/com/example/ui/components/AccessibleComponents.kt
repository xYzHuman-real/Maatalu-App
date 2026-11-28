package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3LocalizedStrings
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmWhiteBackground

@Composable
fun CalmTopBar(
    title: String,
    backLabel: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showBackButton: Boolean = true,
    trailingContent: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBackButton) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = PureCardSurface,
                border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.85f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(48.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = CircleShape,
                        ambientColor = CalmBluePrimary.copy(alpha = 0.14f),
                        spotColor = CalmBluePrimary.copy(alpha = 0.14f)
                    )
                    .testTag("top_bar_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = backLabel,
                        tint = CalmBlueDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = DeepInkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingContent()
        }
    }
}

@Composable
fun PrototypeSimulationBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prototype_simulation_banner"),
        shape = RoundedCornerShape(18.dp),
        color = WarmAmberContainer.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, WarmAmberBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = WarmAmber,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = WarmAmber
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

/**
 * Refined, sculpted circular voice orb with gentle idle breathing, delicate rim lighting,
 * responsive listening waveform, and full reduced-motion support.
 */
@Composable
fun LargeVoiceMicButton(
    isListening: Boolean,
    rmsLevel: Float,
    label: String,
    stopLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    orbSize: Dp = 104.dp,
    reducedMotion: Boolean = false,
    testTagName: String = "voice_mic_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "orbPressScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "micOrbPulse")
    val idleBreath by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "idleBreath"
    )
    val listenOuterPulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "listenOuterRing"
    )
    val listenMidPulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(780, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "listenMidRing"
    )
    val rmsBoost by animateFloatAsState(
        targetValue = if (isListening && !reducedMotion) (1f + rmsLevel * 0.14f) else 1f,
        animationSpec = spring(stiffness = 220f),
        label = "rmsScale"
    )

    val containerSpan = orbSize + 52.dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(containerSpan)
        ) {
            if (isListening) {
                Box(
                    modifier = Modifier
                        .size(orbSize + 40.dp)
                        .scale(if (reducedMotion) 1.08f else listenOuterPulse * rmsBoost)
                        .clip(CircleShape)
                        .background(GentleCoralError.copy(alpha = 0.11f))
                )
                Box(
                    modifier = Modifier
                        .size(orbSize + 20.dp)
                        .scale(if (reducedMotion) 1.04f else listenMidPulse)
                        .clip(CircleShape)
                        .background(GentleCoralError.copy(alpha = 0.20f))
                )
            } else {
                // Soft concentric luminous halos for calm Apple-like focal presence
                Box(
                    modifier = Modifier
                        .size(orbSize + 42.dp)
                        .scale(if (reducedMotion) 1f else idleBreath)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SoftBlueContainer.copy(alpha = 0.72f),
                                    SoftBlueContainer.copy(alpha = 0.0f)
                                )
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .size(orbSize + 18.dp)
                        .clip(CircleShape)
                        .background(PureCardSurface)
                        .border(1.dp, SoftBlueBorder.copy(alpha = 0.85f), CircleShape)
                )
            }

            // Primary sculpted circular voice orb
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(orbSize)
                    .scale(pressScale)
                    .shadow(
                        elevation = if (isListening) 16.dp else 12.dp,
                        shape = CircleShape,
                        ambientColor = (if (isListening) GentleCoralError else CalmBluePrimary).copy(alpha = 0.30f),
                        spotColor = (if (isListening) GentleCoralError else CalmBluePrimary).copy(alpha = 0.34f)
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isListening) {
                                listOf(Color(0xFFD64B4B), GentleCoralError, Color(0xFF992C2C))
                            } else {
                                listOf(CalmBlueSoft, CalmBluePrimary, CalmBlueDeep)
                            }
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.55f),
                                Color.White.copy(alpha = 0.10f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.30f)),
                        role = Role.Button,
                        onClick = onClick
                    )
                    .semantics {
                        contentDescription = if (isListening) stopLabel else label
                    }
                    .testTag(testTagName)
            ) {
                Icon(
                    imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = PureCardSurface,
                    modifier = Modifier.size(orbSize * 0.42f)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isListening) stopLabel else label,
            style = MaterialTheme.typography.titleLarge,
            color = if (isListening) GentleCoralError else DeepInkPrimary,
            textAlign = TextAlign.Center
        )

        AnimatedVisibility(visible = isListening) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                AnimatedWaveformBar(
                    rmsLevel = rmsLevel,
                    barColor = GentleCoralError
                )
            }
        }
    }
}

@Composable
fun AnimatedWaveformBar(
    rmsLevel: Float,
    modifier: Modifier = Modifier,
    barColor: Color = CalmBluePrimary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val phases = listOf(0, 120, 240, 80, 200, 320, 160, 280, 100)
    Row(
        modifier = modifier.height(34.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        phases.forEachIndexed { index, delayMs ->
            val anim by infiniteTransition.animateFloat(
                initialValue = 0.24f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 440 + (index % 3) * 85,
                        delayMillis = delayMs,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$index"
            )
            val centerWeight = 1f - kotlin.math.abs(index - 4) * 0.1f
            val heightFactor = ((anim * 0.72f + rmsLevel * 0.45f) * centerWeight).coerceIn(0.20f, 1f)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((32.dp * heightFactor))
                    .clip(RoundedCornerShape(50))
                    .background(barColor.copy(alpha = 0.86f))
            )
        }
    }
}

@Composable
fun SpeakAloudButton(
    label: String,
    stopLabel: String,
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    testTagName: String = "speak_aloud_button"
) {
    if (filled) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPlaying) GentleCoralError else CalmBluePrimary,
                contentColor = PureCardSurface
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
            modifier = modifier
                .heightIn(min = 56.dp)
                .testTag(testTagName)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (isPlaying) stopLabel else label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (isPlaying) GentleCoralError else SoftBlueBorder
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isPlaying) MaterialTheme.colorScheme.errorContainer else SkyBlueCardSurface,
                contentColor = if (isPlaying) GentleCoralError else CalmBlueDeep
            ),
            modifier = modifier
                .heightIn(min = 52.dp)
                .testTag(testTagName)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isPlaying) stopLabel else label,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun LanguageChoiceCard(
    language: AppLanguage,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTagName: String = "lang_card_${language.code}"
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (selected) SoftBlueContainer else PureCardSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) CalmBluePrimary else HairlineOutline
        ),
        shadowElevation = if (selected) 4.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 98.dp)
            .testTag(testTagName)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = language.nativeName,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (selected) CalmBlueDeep else DeepInkPrimary
                )
                Text(
                    text = language.englishName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = language.scriptSample,
                    style = MaterialTheme.typography.bodySmall,
                    color = CalmBluePrimary
                )
            }
            if (selected) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(CalmBluePrimary)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = PureCardSurface,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualVoiceFallbackSheet(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    phase3Strings: Phase3LocalizedStrings,
    speechUnavailable: Boolean,
    onRunCommand: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var inputText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmWhiteBackground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = strings.voiceFallbackTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (speechUnavailable) strings.voiceUnavailableNote else strings.voiceFallbackSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = strings.typeCommandPlaceholder,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureCardSurface,
                        unfocusedContainerColor = PureCardSurface,
                        focusedBorderColor = CalmBluePrimary,
                        unfocusedBorderColor = HairlineOutline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manual_command_input")
                )
                Button(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            onRunCommand(inputText.trim())
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("manual_command_submit")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = strings.runCommandButton
                    )
                }
            }

            Text(
                text = strings.quickCommandsLabel,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val quickCommands = listOf(
                phase3Strings.cmdSendToLakshmi to "quick_cmd_send_lakshmi",
                phase3Strings.cmdReadLatestMessage to "quick_cmd_read_latest",
                phase3Strings.cmdExplainThis to "quick_cmd_explain",
                strings.cmdSendMessage to "quick_cmd_send",
                strings.cmdReadMessages to "quick_cmd_read",
                strings.cmdReadNotifications to "quick_cmd_notif",
                phase3Strings.cmdSpeakSlower to "quick_cmd_slow",
                phase2Strings.cmdRepeatThat to "quick_cmd_repeat",
                phase3Strings.cmdGoHome to "quick_cmd_home",
                strings.cmdHelpMe to "quick_cmd_help"
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quickCommands.forEach { (cmdText, tag) ->
                    Surface(
                        onClick = { onRunCommand(cmdText) },
                        shape = RoundedCornerShape(18.dp),
                        color = PureCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.72f)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag(tag)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = cmdText,
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepInkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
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

/**
 * Accessible Pause / Resume, Replay, and Read Slowly control strip for long audio playback.
 */
@Composable
fun AudioControlStrip(
    isSpeaking: Boolean,
    isPaused: Boolean,
    pauseLabel: String,
    resumeLabel: String,
    replayLabel: String,
    readSlowlyLabel: String,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onReadSlowly: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isSpeaking || isPaused) {
            OutlinedButton(
                onClick = { if (isPaused) onResume() else onPause() },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, CalmBluePrimary),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SoftBlueContainer,
                    contentColor = CalmBlueDeep
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("audio_pause_resume_button")
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPaused) resumeLabel else pauseLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            OutlinedButton(
                onClick = onReplay,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, HairlineOutline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureCardSurface,
                    contentColor = DeepInkPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("audio_replay_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay,
                    contentDescription = null,
                    tint = CalmBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = replayLabel,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        OutlinedButton(
            onClick = onReadSlowly,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, HairlineOutline),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = PureCardSurface,
                contentColor = DeepInkPrimary
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 50.dp)
                .testTag("audio_read_slowly_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.SlowMotionVideo,
                contentDescription = null,
                tint = CalmBluePrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = readSlowlyLabel,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Context-aware voice helper card allowing users to speak or tap
 * "What does this mean?", "Repeat it", "Read slowly", or "Go home" right inside reader screens.
 */
@Composable
fun ContextVoiceHelperCard(
    title: String,
    explainLabel: String,
    repeatLabel: String,
    readSlowlyLabel: String,
    goHomeLabel: String,
    onExplain: () -> Unit,
    onRepeat: () -> Unit,
    onReadSlowly: () -> Unit,
    onGoHome: () -> Unit,
    onSpeakCommand: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SkyBlueCardSurface,
        border = BorderStroke(1.dp, SoftBlueBorder),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = CalmBlueDeep,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = onSpeakCommand,
                    shape = CircleShape,
                    color = CalmBluePrimary,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("context_voice_mic_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = title,
                            tint = PureCardSurface,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onExplain,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = CalmBlueDeep
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("context_cmd_explain")
                ) {
                    Text(
                        text = explainLabel,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = onRepeat,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = DeepInkPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("context_cmd_repeat")
                ) {
                    Text(
                        text = repeatLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepInkPrimary,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReadSlowly,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = DeepInkPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("context_cmd_slow")
                ) {
                    Text(
                        text = readSlowlyLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepInkPrimary,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
                OutlinedButton(
                    onClick = onGoHome,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = CalmBluePrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("context_cmd_home")
                ) {
                    Text(
                        text = goHomeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = CalmBluePrimary,
                        maxLines = 2,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
