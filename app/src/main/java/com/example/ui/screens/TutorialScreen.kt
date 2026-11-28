package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.ui.components.AnimatedWaveformBar
import com.example.ui.screens.tutorial.ListenMessageInteractiveDemo
import com.example.ui.screens.tutorial.NotificationsInteractiveDemo
import com.example.ui.screens.tutorial.SendMessageInteractiveDemo
import com.example.ui.screens.tutorial.TapAndSpeakInteractiveDemo
import com.example.ui.screens.tutorial.TutorialCompletionStage
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmWhiteBackground

@Composable
fun TutorialScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    nativeLanguage: AppLanguage,
    sendingLanguage: AppLanguage,
    reducedMotion: Boolean,
    isSpeaking: Boolean,
    onToggleReducedMotion: (Boolean) -> Unit,
    onSpeak: (String, AppLanguage, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onFinish: () -> Unit
) {
    val chapters = phase2Strings.tutorialChapters
    // Indexes 0..3 = Chapters A..D; Index 4 = Completion Celebration
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    var replayKey by rememberSaveable { mutableIntStateOf(0) }

    val isCompletionStage = stepIndex >= chapters.size
    val progressTarget = ((stepIndex + 1).coerceAtMost(chapters.size + 1)).toFloat() / (chapters.size + 1).toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(if (reducedMotion) 120 else 360),
        label = "tutorialProgress"
    )

    BackHandler(enabled = stepIndex > 0) {
        stepIndex -= 1
    }

    // Voice narration automatically speaks each chapter or completion welcome
    LaunchedEffect(stepIndex, nativeLanguage) {
        if (isCompletionStage) {
            onSpeak(phase2Strings.tutorialCompleteSpokenWelcome, nativeLanguage, "tutorial_complete")
        } else {
            val chapter = chapters[stepIndex]
            onSpeak(chapter.spokenNarration, nativeLanguage, "tutorial_ch_$stepIndex")
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = PureCardSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.72f)),
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                if (isCompletionStage) {
                    Button(
                        onClick = {
                            onStopSpeaking()
                            onFinish()
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SageSuccess,
                            contentColor = PureCardSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("tutorial_finish_button")
                    ) {
                        Text(
                            text = strings.tutorialFinish,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            stepIndex = 0
                            replayKey += 1
                        },
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("tutorial_replay_all_button")
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = phase2Strings.tutorialReplayFromStart,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
                    // Large accessible Repeat button row
                    OutlinedButton(
                        onClick = {
                            replayKey += 1
                            val chapter = chapters[stepIndex]
                            onSpeak(chapter.spokenNarration, nativeLanguage, "tutorial_repeat_${stepIndex}_$replayKey")
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, SoftBlueBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tutorial_repeat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.tutorialRepeat,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    // Large Previous & Next navigation controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { if (stepIndex > 0) stepIndex -= 1 },
                            enabled = stepIndex > 0,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(0.45f)
                                .heightIn(min = 58.dp)
                                .testTag("tutorial_previous_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = phase2Strings.tutorialPrevious,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        Button(
                            onClick = { stepIndex += 1 },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CalmBluePrimary,
                                contentColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .weight(0.55f)
                                .heightIn(min = 58.dp)
                                .testTag("tutorial_next_button")
                        ) {
                            Text(
                                text = strings.tutorialNext,
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
                            0.42f to WarmWhiteBackground,
                            1.0f to SkyBlueCardSurface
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row: Progress badge, Reduced Motion toggle chip, Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftBlueContainer,
                        border = BorderStroke(1.dp, SoftBlueBorder)
                    ) {
                        val badgeLabel = if (isCompletionStage) {
                            "${chapters.size}/${chapters.size}"
                        } else {
                            "${strings.tutorialBadge} · ${stepIndex + 1}/${chapters.size}"
                        }
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = CalmBlueDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = reducedMotion,
                            onClick = { onToggleReducedMotion(!reducedMotion) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.MotionPhotosOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = phase2Strings.tutorialReducedMotionChip,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CalmBluePrimary,
                                selectedLabelColor = PureCardSurface,
                                selectedLeadingIconColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .testTag("tutorial_reduced_motion_chip")
                        )

                        TextButton(
                            onClick = {
                                onStopSpeaking()
                                onFinish()
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tutorial_skip_button")
                        ) {
                            Text(
                                text = strings.tutorialSkip,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Smooth Progress Bar
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = if (isCompletionStage) SageSuccess else CalmBluePrimary,
                    trackColor = HairlineOutline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                )

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        if (reducedMotion) {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(150))
                        } else {
                            val forward = targetState >= initialState
                            (slideInHorizontally { if (forward) it / 4 else -it / 4 } + fadeIn(tween(260))) togetherWith
                                (slideOutHorizontally { if (forward) -it / 4 else it / 4 } + fadeOut(tween(180)))
                        }
                    },
                    label = "tutorialChapterContent"
                ) { currentIdx ->
                    if (currentIdx >= chapters.size) {
                        TutorialCompletionStage(
                            phase2 = phase2Strings,
                            reducedMotion = reducedMotion,
                            isSpeaking = isSpeaking
                        )
                    } else {
                        val chapter = chapters[currentIdx]
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Chapter Title & Description
                            Text(
                                text = chapter.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = DeepInkPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("tutorial_chapter_title")
                            )
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            // Interactive Animated Phone Demonstration
                            when (currentIdx) {
                                0 -> SendMessageInteractiveDemo(
                                    strings = strings,
                                    phase2 = phase2Strings,
                                    nativeLanguage = nativeLanguage,
                                    sendingLanguage = sendingLanguage,
                                    reducedMotion = reducedMotion,
                                    replayKey = replayKey,
                                    onSpeakSample = { text, lang ->
                                        onSpeak(text, lang, "tut_sample_send")
                                    }
                                )
                                1 -> ListenMessageInteractiveDemo(
                                    strings = strings,
                                    phase2 = phase2Strings,
                                    nativeLanguage = nativeLanguage,
                                    isSpeaking = isSpeaking,
                                    reducedMotion = reducedMotion,
                                    replayKey = replayKey,
                                    onSpeakSample = { text, lang ->
                                        onSpeak(text, lang, "tut_sample_listen")
                                    }
                                )
                                2 -> NotificationsInteractiveDemo(
                                    strings = strings,
                                    phase2 = phase2Strings,
                                    nativeLanguage = nativeLanguage,
                                    reducedMotion = reducedMotion,
                                    replayKey = replayKey,
                                    onSpeakSample = { text, lang ->
                                        onSpeak(text, lang, "tut_sample_notif")
                                    }
                                )
                                else -> TapAndSpeakInteractiveDemo(
                                    strings = strings,
                                    phase2 = phase2Strings,
                                    nativeLanguage = nativeLanguage,
                                    reducedMotion = reducedMotion,
                                    replayKey = replayKey,
                                    onSpeakSample = { text, lang ->
                                        onSpeak(text, lang, "tut_sample_mic")
                                    }
                                )
                            }

                            // Interactive Prompt + Replay Animation Button
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = chapter.interactivePrompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CalmBlueDeep,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = { replayKey += 1 },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("tutorial_replay_anim_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = phase2Strings.tutorialReplayAnim,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            // Subtle Speaking Waveform Indicator
                            Box(
                                modifier = Modifier.height(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSpeaking && !reducedMotion) {
                                    AnimatedWaveformBar(rmsLevel = 0.5f)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
