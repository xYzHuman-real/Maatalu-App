package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.localization.ReadSpeakStrings
import com.example.ui.components.CalmTopBar
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.GentleCoralContainer
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.IcyBlueMidWash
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
import com.example.ui.theme.WarmWhiteBackground
import com.example.translation.TranslationEngineKind
import com.example.translation.TranslationModelAvailability
import com.example.viewmodel.MaataluViewModel
import com.example.viewmodel.ReadSpeakUiState
import com.example.voice.ListeningState

/**
 * Phase 7 — Read & Speak (No AI, Native Device TTS & Rule-Based Voice Commands).
 * Preserves Maatalu's calm Blue & White identity with large accessible controls,
 * editable speech-to-text input, honest language-voice diagnostics, and full
 * Read Aloud / Pause / Resume / Repeat / Stop playback controls.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadSpeakScreen(
    strings: LocalizedStrings,
    readSpeakStrings: ReadSpeakStrings,
    uiState: ReadSpeakUiState,
    activeLanguage: AppLanguage,
    ttsReady: Boolean,
    supportedTtsLanguages: List<AppLanguage>,
    isSpeaking: Boolean,
    isPaused: Boolean,
    activeSpeakingTag: String?,
    playbackProgress: Pair<Int, Int>,
    lastPlaybackInterrupted: Boolean,
    listeningState: ListeningState,
    partialTranscript: String,
    isListeningForDictation: Boolean,
    isListeningForCommand: Boolean,
    speechRecognitionAvailable: Boolean,
    reducedMotion: Boolean,
    onTextChange: (String) -> Unit,
    onPasteText: (String?) -> Unit,
    onClearText: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onTranslatePreview: () -> Unit,
    onReadAloud: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRepeat: () -> Unit,
    onStop: () -> Unit,
    onLeaveScreen: () -> Unit,
    onSpeakToTypeClick: () -> Unit,
    onSpeakCommandClick: () -> Unit,
    onRunVoiceCommand: (String) -> Unit,
    onRefreshVoices: () -> Unit,
    onPlaybackInterrupted: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isReadingThis = isSpeaking && activeSpeakingTag == MaataluViewModel.READ_SPEAK_TAG
    val isPausedThis = isPaused && activeSpeakingTag == MaataluViewModel.READ_SPEAK_TAG
    val isListeningNow = listeningState is ListeningState.Listening
    val isVoiceInstalledForActive = ttsReady && supportedTtsLanguages.contains(activeLanguage)
    val hasLongText = uiState.text.trim().length >= 400
    val needsTranslation = uiState.text.isNotBlank() &&
        !uiState.isUnsupportedSourceScript &&
        uiState.detectedSourceLanguage != null &&
        uiState.detectedSourceLanguage != activeLanguage

    LaunchedEffect(ttsReady) {
        onRefreshVoices()
    }

    LaunchedEffect(lastPlaybackInterrupted) {
        if (lastPlaybackInterrupted) {
            onPlaybackInterrupted()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onLeaveScreen()
        }
    }

    Scaffold(
        containerColor = WarmWhiteBackground,
        topBar = {
            CalmTopBar(
                title = readSpeakStrings.screenTitle,
                backLabel = strings.backButton,
                onBack = {
                    onLeaveScreen()
                    onBack()
                }
            )
        }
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
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Subtitle + Reading State & Animated Waveform Stage Card
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = readSpeakStrings.screenSubtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ReadingWaveformStageCard(
                            readSpeakStrings = readSpeakStrings,
                            activeLanguage = activeLanguage,
                            ttsReady = ttsReady,
                            isVoiceInstalled = isVoiceInstalledForActive,
                            supportedTtsLanguages = supportedTtsLanguages,
                            isReading = isReadingThis,
                            isPaused = isPausedThis,
                            isTranslating = uiState.isTranslating,
                            isDownloadingModel = uiState.isDownloadingModel,
                            playbackProgress = playbackProgress,
                            reducedMotion = reducedMotion,
                            onSelectLanguage = onSelectLanguage
                        )
                    }
                }

                // 2. Honest Diagnostic / Missing Voice / Error / Command Feedback Banner
                if (uiState.statusMessage != null || uiState.commandFeedback != null || hasLongText) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AnimatedVisibility(
                                visible = uiState.statusMessage != null,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                val msg = uiState.statusMessage.orEmpty()
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (uiState.missingVoiceLanguage != null) WarmAmberContainer else GentleCoralContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (uiState.missingVoiceLanguage != null) WarmAmberBorder else GentleCoralError.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("read_speak_status_banner")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.WarningAmber,
                                                contentDescription = null,
                                                tint = if (uiState.missingVoiceLanguage != null) WarmAmber else GentleCoralError,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(22.dp)
                                            )
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DeepInkPrimary
                                            )
                                        }

                                        if (uiState.missingVoiceLanguage != null) {
                                            if (uiState.availableAlternatives.isNotEmpty()) {
                                                Text(
                                                    text = readSpeakStrings.availableAlternativesLabel,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = WarmAmber
                                                )
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    uiState.availableAlternatives.forEach { altLang ->
                                                        OutlinedButton(
                                                            onClick = { onSelectLanguage(altLang) },
                                                            shape = RoundedCornerShape(50),
                                                            border = BorderStroke(1.dp, SoftBlueBorder),
                                                            colors = ButtonDefaults.outlinedButtonColors(
                                                                containerColor = PureCardSurface,
                                                                contentColor = CalmBlueDeep
                                                            ),
                                                            modifier = Modifier
                                                                .heightIn(min = 48.dp)
                                                                .testTag("read_speak_alt_lang_${altLang.code}")
                                                        ) {
                                                            Text(
                                                                text = "${altLang.nativeName} (${altLang.englishName})",
                                                                style = MaterialTheme.typography.labelLarge
                                                            )
                                                        }
                                                    }
                                                }
                                            } else {
                                                Text(
                                                    text = readSpeakStrings.noVoicesInstalledHint,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = WarmAmber
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { openAndroidTtsSettings(context) },
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.dp, WarmAmberBorder),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = PureCardSurface,
                                                    contentColor = CalmBlueDeep
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .testTag("read_speak_open_tts_settings_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Settings,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = readSpeakStrings.openTtsSettingsButton,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = uiState.commandFeedback != null,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SageSuccessContainer,
                                    border = BorderStroke(1.dp, SageSuccess.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("read_speak_command_feedback")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SageSuccess,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = uiState.commandFeedback.orEmpty(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SageSuccess
                                        )
                                    }
                                }
                            }

                            if (hasLongText && uiState.statusMessage == null) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SkyBlueCardSurface,
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = CalmBluePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = readSpeakStrings.longTextNotice,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CalmBlueDeep
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Large Accessible Text Input Card (Type, Paste, Speak-to-Type, Clear)
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = PureCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (needsTranslation) {
                                            readSpeakStrings.originalTextLabel
                                        } else {
                                            readSpeakStrings.textFieldLabel
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepInkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    uiState.detectedSourceLanguage?.let { srcLang ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = SoftBlueContainer
                                        ) {
                                            Text(
                                                text = srcLang.englishName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = CalmBlueDeep,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${uiState.text.length}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            OutlinedTextField(
                                value = uiState.text,
                                onValueChange = onTextChange,
                                placeholder = {
                                    Text(
                                        text = readSpeakStrings.textFieldPlaceholder,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = DeepInkPrimary),
                                shape = RoundedCornerShape(18.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CalmBluePrimary,
                                    unfocusedBorderColor = SoftBlueBorder,
                                    focusedContainerColor = IcyBlueMidWash.copy(alpha = 0.55f),
                                    unfocusedContainerColor = IcyBlueMidWash.copy(alpha = 0.35f)
                                ),
                                minLines = 5,
                                maxLines = 10,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 160.dp)
                                    .testTag("read_speak_text_input")
                            )

                            AnimatedVisibility(visible = isListeningNow && isListeningForDictation) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SoftBlueContainer,
                                    border = BorderStroke(1.dp, CalmBluePrimary.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = null,
                                            tint = CalmBluePrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (partialTranscript.isNotBlank()) {
                                                "\"$partialTranscript\""
                                            } else {
                                                readSpeakStrings.listeningToTypeLabel
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CalmBlueDeep
                                        )
                                    }
                                }
                            }

                            // Large accessible Paste + Speak to Type + Clear row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onPasteText(readClipboardText(context)) },
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = SkyBlueCardSurface,
                                        contentColor = CalmBlueDeep
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("read_speak_paste_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = readSpeakStrings.pasteButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                OutlinedButton(
                                    onClick = onClearText,
                                    enabled = uiState.text.isNotEmpty() || isReadingThis || isPausedThis,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = PureCardSurface,
                                        contentColor = GentleCoralError
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 50.dp)
                                        .testTag("read_speak_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = readSpeakStrings.clearTextButton,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Speech-to-Text Input Button (honestly handles unsupported devices)
                            OutlinedButton(
                                onClick = onSpeakToTypeClick,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    width = if (isListeningNow && isListeningForDictation) 2.dp else 1.dp,
                                    color = if (isListeningNow && isListeningForDictation) CalmBluePrimary else SoftBlueBorder
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isListeningNow && isListeningForDictation) {
                                        SoftBlueContainer
                                    } else {
                                        PureCardSurface
                                    },
                                    contentColor = CalmBlueDeep
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("read_speak_dictate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = CalmBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isListeningNow && isListeningForDictation) {
                                        readSpeakStrings.listeningToTypeLabel
                                    } else {
                                        readSpeakStrings.speakToTypeButton
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }

                            if (!speechRecognitionAvailable) {
                                Text(
                                    text = readSpeakStrings.speechUnavailableNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // 3b. Translation Preview & Spoken Output Card (shown whenever target != source or translating)
                if (needsTranslation || uiState.isTranslating || !uiState.translatedText.isNullOrBlank()) {
                    item {
                        TranslationOutputCard(
                            readSpeakStrings = readSpeakStrings,
                            uiState = uiState,
                            activeLanguage = activeLanguage,
                            onTranslatePreview = onTranslatePreview
                        )
                    }
                }

                // 4. Native Text-to-Speech Controls Card (Read Aloud, Pause, Resume, Repeat, Stop)
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = PureCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder),
                        shadowElevation = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Primary Hero CTA: Read Aloud (Translates first when source != target)
                            Button(
                                onClick = onReadAloud,
                                enabled = !uiState.isTranslating,
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CalmBluePrimary,
                                    contentColor = PureCardSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp)
                                    .testTag("read_speak_read_aloud_button")
                            ) {
                                if (uiState.isTranslating) {
                                    CircularProgressIndicator(
                                        strokeWidth = 2.5.dp,
                                        color = PureCardSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (uiState.isDownloadingModel) {
                                            readSpeakStrings.statusDownloadingModel
                                        } else {
                                            readSpeakStrings.statusTranslating
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = readSpeakStrings.readAloudButton,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }

                            // Row 1: Pause & Resume
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlaybackControlTile(
                                    label = readSpeakStrings.pauseButton,
                                    icon = Icons.Rounded.Pause,
                                    enabled = isReadingThis,
                                    highlighted = isReadingThis,
                                    onClick = onPause,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("read_speak_pause_button")
                                )
                                PlaybackControlTile(
                                    label = readSpeakStrings.resumeButton,
                                    icon = Icons.Rounded.PlayArrow,
                                    enabled = isPausedThis,
                                    highlighted = isPausedThis,
                                    onClick = onResume,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("read_speak_resume_button")
                                )
                            }

                            // Row 2: Repeat & Stop
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PlaybackControlTile(
                                    label = readSpeakStrings.repeatButton,
                                    icon = Icons.Rounded.Replay,
                                    enabled = uiState.text.isNotBlank() && !uiState.isTranslating,
                                    highlighted = false,
                                    onClick = onRepeat,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("read_speak_repeat_button")
                                )
                                PlaybackControlTile(
                                    label = readSpeakStrings.stopButton,
                                    icon = Icons.Rounded.Stop,
                                    enabled = isReadingThis || isPausedThis || uiState.isTranslating,
                                    highlighted = false,
                                    isDestructive = isReadingThis || isPausedThis || uiState.isTranslating,
                                    onClick = onStop,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("read_speak_stop_button")
                                )
                            }
                        }
                    }
                }

                // 5. Rule-Based Voice Commands Card + Visible Tap Fallbacks
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = SkyBlueCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder),
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PureCardSurface)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RecordVoiceOver,
                                        contentDescription = null,
                                        tint = CalmBluePrimary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = readSpeakStrings.voiceCommandSectionTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepInkPrimary
                                    )
                                    Text(
                                        text = readSpeakStrings.voiceCommandSectionHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = onSpeakCommandClick,
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isListeningNow && isListeningForCommand) {
                                        CalmBlueDeep
                                    } else {
                                        PureCardSurface
                                    },
                                    contentColor = if (isListeningNow && isListeningForCommand) {
                                        PureCardSurface
                                    } else {
                                        CalmBlueDeep
                                    }
                                ),
                                border = BorderStroke(1.dp, SoftBlueBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("read_speak_voice_command_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isListeningNow && isListeningForCommand) {
                                        readSpeakStrings.voiceCommandListening
                                    } else {
                                        readSpeakStrings.voiceCommandButton
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }

                            // 6 Rule-Based Command Fallback Buttons (always visible & accessible)
                            val commandPairs = listOf(
                                (readSpeakStrings.cmdReadThis to "read_this") to (readSpeakStrings.cmdPause to "pause"),
                                (readSpeakStrings.cmdResume to "resume") to (readSpeakStrings.cmdRepeat to "repeat"),
                                (readSpeakStrings.cmdStopReading to "stop") to (readSpeakStrings.cmdClearText to "clear")
                            )

                            commandPairs.forEach { (left, right) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    VoiceCommandChipButton(
                                        label = left.first,
                                        onClick = { onRunVoiceCommand(left.first) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("read_speak_cmd_${left.second}")
                                    )
                                    VoiceCommandChipButton(
                                        label = right.first,
                                        onClick = { onRunVoiceCommand(right.first) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("read_speak_cmd_${right.second}")
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ReadingWaveformStageCard(
    readSpeakStrings: ReadSpeakStrings,
    activeLanguage: AppLanguage,
    ttsReady: Boolean,
    isVoiceInstalled: Boolean,
    supportedTtsLanguages: List<AppLanguage>,
    isReading: Boolean,
    isPaused: Boolean,
    isTranslating: Boolean,
    isDownloadingModel: Boolean,
    playbackProgress: Pair<Int, Int>,
    reducedMotion: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    val statusText = when {
        isDownloadingModel -> readSpeakStrings.statusDownloadingModel
        isTranslating -> readSpeakStrings.statusTranslating
        isReading -> readSpeakStrings.statusReading
        isPaused -> readSpeakStrings.statusPaused
        else -> readSpeakStrings.statusReady
    }
    val statusColor = when {
        isDownloadingModel || isTranslating -> CalmBluePrimary
        isReading -> CalmBluePrimary
        isPaused -> WarmAmber
        else -> DeepInkPrimary
    }

    val voiceBadgeText = when {
        !ttsReady -> readSpeakStrings.voiceEngineUnavailableBadge
        isVoiceInstalled -> readSpeakStrings.voiceReadyBadge
        else -> readSpeakStrings.voiceMissingBadge
    }
    val voiceBadgeBg = when {
        !ttsReady -> GentleCoralContainer
        isVoiceInstalled -> SageSuccessContainer
        else -> WarmAmberContainer
    }
    val voiceBadgeFg = when {
        !ttsReady -> GentleCoralError
        isVoiceInstalled -> SageSuccess
        else -> WarmAmber
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(28.dp),
                ambientColor = CalmBluePrimary.copy(alpha = 0.12f),
                spotColor = CalmBluePrimary.copy(alpha = 0.14f)
            )
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PureCardSurface, SkyBlueCardSurface)
                )
            )
            .border(1.dp, SoftBlueBorder, RoundedCornerShape(28.dp))
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    SpeakingWaveformIndicator(
                        isReading = isReading,
                        isPaused = isPaused,
                        reducedMotion = reducedMotion
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.titleMedium,
                            color = statusColor,
                            modifier = Modifier.testTag("read_speak_status_label")
                        )
                        if (playbackProgress.second > 1 && (isReading || isPaused)) {
                            Text(
                                text = String.format(
                                    readSpeakStrings.partProgressTemplate,
                                    playbackProgress.first,
                                    playbackProgress.second
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = CalmBlueDeep
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = voiceBadgeBg
                ) {
                    Text(
                        text = voiceBadgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = voiceBadgeFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Reading Language Selector Row
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${readSpeakStrings.languageVoiceLabel}: ${activeLanguage.nativeName} (${activeLanguage.englishName})",
                    style = MaterialTheme.typography.labelLarge,
                    color = CalmBlueDeep
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == activeLanguage
                        val installed = ttsReady && supportedTtsLanguages.contains(lang)
                        Surface(
                            onClick = { onSelectLanguage(lang) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) CalmBluePrimary else PureCardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) CalmBluePrimary else SoftBlueBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("read_speak_lang_${lang.code}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                selected -> PureCardSurface
                                                installed -> SageSuccess
                                                else -> WarmAmber
                                            }
                                        )
                                )
                                Text(
                                    text = lang.nativeName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) PureCardSurface else DeepInkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeakingWaveformIndicator(
    isReading: Boolean,
    isPaused: Boolean,
    reducedMotion: Boolean
) {
    val barHeights = if (isReading && !reducedMotion) {
        val transition = rememberInfiniteTransition(label = "read_speak_wave")
        val b0 by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar0"
        )
        val b1 by transition.animateFloat(
            initialValue = 0.85f,
            targetValue = 0.30f,
            animationSpec = infiniteRepeatable(
                animation = tween(360, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar1"
        )
        val b2 by transition.animateFloat(
            initialValue = 0.45f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar2"
        )
        val b3 by transition.animateFloat(
            initialValue = 0.90f,
            targetValue = 0.35f,
            animationSpec = infiniteRepeatable(
                animation = tween(440, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar3"
        )
        listOf(b0, b1, b2, b3)
    } else if (isReading) {
        listOf(0.55f, 0.95f, 0.70f, 0.85f)
    } else if (isPaused) {
        listOf(0.45f, 0.45f, 0.45f, 0.45f)
    } else {
        listOf(0.28f, 0.42f, 0.32f, 0.28f)
    }

    val barColor = when {
        isReading -> CalmBluePrimary
        isPaused -> WarmAmber
        else -> CalmBlueSoft.copy(alpha = 0.6f)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(
                if (isReading) SoftBlueContainer else PureCardSurface
            )
            .border(1.dp, SoftBlueBorder, CircleShape)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            barHeights.forEach { fraction ->
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height((22f * fraction).dp)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun PlaybackControlTile(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDestructive: Boolean = false
) {
    val bgColor = when {
        !enabled -> IcyBlueMidWash.copy(alpha = 0.55f)
        isDestructive -> GentleCoralContainer
        highlighted -> SoftBlueContainer
        else -> SkyBlueCardSurface
    }
    val fgColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        isDestructive -> GentleCoralError
        else -> CalmBlueDeep
    }
    val borderColor = when {
        !enabled -> SoftBlueBorder.copy(alpha = 0.45f)
        isDestructive -> GentleCoralError.copy(alpha = 0.35f)
        highlighted -> CalmBluePrimary.copy(alpha = 0.6f)
        else -> SoftBlueBorder
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.heightIn(min = 54.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VoiceCommandChipButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = PureCardSurface,
        border = BorderStroke(1.dp, SoftBlueBorder),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            Text(
                text = "\"$label\"",
                style = MaterialTheme.typography.labelLarge,
                color = CalmBlueDeep,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranslationOutputCard(
    readSpeakStrings: ReadSpeakStrings,
    uiState: ReadSpeakUiState,
    activeLanguage: AppLanguage,
    onTranslatePreview: () -> Unit
) {
    val sourceLang = uiState.translatedSourceLanguage ?: uiState.detectedSourceLanguage
    val targetLang = uiState.translatedTargetLanguage ?: activeLanguage
    val targetDisplay = "${targetLang.nativeName} (${targetLang.englishName})"

    val modelBadgeText = when (uiState.modelAvailability) {
        TranslationModelAvailability.READY_OFFLINE -> readSpeakStrings.modelReadyOfflineBadge
        TranslationModelAvailability.NOT_DOWNLOADED -> readSpeakStrings.modelNotDownloadedBadge
        TranslationModelAvailability.DOWNLOADING -> readSpeakStrings.modelDownloadingBadge
        TranslationModelAvailability.ONLINE_REQUIRED -> readSpeakStrings.onlineTranslationBadge
        else -> null
    }
    val modelBadgeBg = when (uiState.modelAvailability) {
        TranslationModelAvailability.READY_OFFLINE -> SageSuccessContainer
        TranslationModelAvailability.DOWNLOADING -> SoftBlueContainer
        TranslationModelAvailability.ONLINE_REQUIRED -> SoftBlueContainer
        else -> WarmAmberContainer
    }
    val modelBadgeFg = when (uiState.modelAvailability) {
        TranslationModelAvailability.READY_OFFLINE -> SageSuccess
        TranslationModelAvailability.DOWNLOADING -> CalmBluePrimary
        TranslationModelAvailability.ONLINE_REQUIRED -> CalmBlueDeep
        else -> WarmAmber
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SkyBlueCardSurface,
        border = BorderStroke(1.5.dp, SoftBlueBorder),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("read_speak_translation_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    tint = CalmBluePrimary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = readSpeakStrings.translatedOutputTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = CalmBlueDeep,
                    modifier = Modifier.weight(1f)
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CalmBluePrimary
                ) {
                    Text(
                        text = String.format(readSpeakStrings.willSpeakInTemplate, targetDisplay),
                        style = MaterialTheme.typography.labelSmall,
                        color = PureCardSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (sourceLang != null && sourceLang != targetLang) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder)
                    ) {
                        Text(
                            text = String.format(
                                readSpeakStrings.translateDirectionTemplate,
                                sourceLang.englishName,
                                targetLang.nativeName
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = CalmBlueDeep,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (modelBadgeText != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = modelBadgeBg
                    ) {
                        Text(
                            text = modelBadgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = modelBadgeFg,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (uiState.isTranslating) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PureCardSurface,
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("read_speak_translation_loading")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.5.dp,
                            color = CalmBluePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = uiState.translationProgressMessage
                                ?: String.format(readSpeakStrings.translatingToTemplate, targetDisplay),
                            style = MaterialTheme.typography.bodyMedium,
                            color = CalmBlueDeep
                        )
                    }
                }
            } else if (!uiState.translatedText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureCardSurface,
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.translatedText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = DeepInkPrimary,
                            modifier = Modifier.testTag("read_speak_translated_text")
                        )
                        val engineNote = when (uiState.translationEngineKind) {
                            TranslationEngineKind.ON_DEVICE_MLKIT -> readSpeakStrings.translationReadyNoteOffline
                            TranslationEngineKind.ONLINE_MYMEMORY -> readSpeakStrings.translationReadyNoteOnline
                            TranslationEngineKind.NO_TRANSLATION_NEEDED -> null
                        }
                        if (engineNote != null) {
                            Text(
                                text = engineNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onTranslatePreview,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = PureCardSurface,
                        contentColor = CalmBlueDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("read_speak_translate_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = CalmBluePrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = readSpeakStrings.translateNowButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private fun openAndroidTtsSettings(context: Context) {
    runCatching {
        val ttsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(ttsIntent)
    }.onFailure {
        runCatching {
            val fallback = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}

private fun readClipboardText(context: Context): String? {
    return runCatching {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = clipboard?.primaryClip
        if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(context)?.toString()
        } else {
            null
        }
    }.getOrNull()
}
