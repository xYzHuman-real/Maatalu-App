package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentSatisfied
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.IncomingMessage
import com.example.domain.MessageTone
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3LocalizedStrings
import com.example.ui.components.AudioControlStrip
import com.example.ui.components.CalmTopBar
import com.example.ui.components.ContextVoiceHelperCard
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.SoftIndigo
import com.example.ui.theme.SoftIndigoContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmSandSurface
import com.example.ui.theme.WarmWhiteBackground

@Composable
fun ListenMessagesScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    phase3Strings: Phase3LocalizedStrings,
    nativeLanguage: AppLanguage,
    messages: List<IncomingMessage>,
    selectedMessageId: String?,
    isSpeaking: Boolean,
    isPaused: Boolean,
    activeSpeakingTag: String?,
    onSelectMessage: (String?) -> Unit,
    onReplyToSender: (String) -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onSpeakSlowly: (String, AppLanguage, String) -> Unit,
    onPauseSpeaking: () -> Unit,
    onResumeSpeaking: () -> Unit,
    onStopSpeaking: () -> Unit,
    onRepeatLast: () -> Unit,
    onGoHome: () -> Unit,
    onVoiceCommandMicClick: () -> Unit,
    onBack: () -> Unit
) {
    var showExplanation by remember(selectedMessageId) { mutableStateOf(true) }
    val selectedMessage = messages.firstOrNull { it.id == selectedMessageId }

    BackHandler(enabled = selectedMessage != null) {
        onStopSpeaking()
        onSelectMessage(null)
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to IcyBlueTopWash,
                        0.36f to WarmWhiteBackground,
                        1.0f to IcyBlueMidWash
                    )
                )
            )
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CalmTopBar(
                title = selectedMessage?.senderName ?: strings.messagesInboxTitle,
                backLabel = strings.backButton,
                onBack = {
                    onStopSpeaking()
                    if (selectedMessage != null) {
                        onSelectMessage(null)
                    } else {
                        onBack()
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (selectedMessage == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SoftBlueContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, SoftBlueBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.messagesInboxHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CalmBlueDeep
                                )
                                Text(
                                    text = phase3Strings.predefinedDemoNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CalmBluePrimary
                                )
                            }
                        }
                    }

                    items(messages, key = { it.id }) { msg ->
                        IncomingMessageRowCard(
                            message = msg,
                            nativeLanguage = nativeLanguage,
                            unreadLabel = strings.unreadLabel,
                            onClick = { onSelectMessage(msg.id) }
                        )
                    }
                }
            } else {
                val translated = selectedMessage.translatedFor(nativeLanguage)
                val explanation = selectedMessage.explanationFor(nativeLanguage)
                val toneContext = selectedMessage.toneContextFor(nativeLanguage)
                val fullSummary = "${selectedMessage.senderName}. $translated. $explanation"
                val summaryTag = "msg_full_${selectedMessage.id}"

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Sender & Tone/Context pill strip
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SoftBlueContainer
                                ) {
                                    Text(
                                        text = "${selectedMessage.relation(nativeLanguage)} · ${selectedMessage.channelLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CalmBlueDeep,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                Text(
                                    text = selectedMessage.timeLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (toneContext.isNotBlank()) {
                                val (toneIcon, toneTint, toneBg) = toneVisuals(selectedMessage.tone)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = toneBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("message_tone_context_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = toneIcon,
                                            contentDescription = null,
                                            tint = toneTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "${phase3Strings.toneContextLabel}: $toneContext",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = toneTint
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // One-tap Read Full Summary + Pause / Resume / Replay / Read Slowly strip
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SpeakAloudButton(
                                label = phase2Strings.listenEverythingButton,
                                stopLabel = strings.stopAudio,
                                isPlaying = isSpeaking && activeSpeakingTag == summaryTag,
                                filled = true,
                                onClick = { onSpeakText(fullSummary, nativeLanguage, summaryTag) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 62.dp),
                                testTagName = "listen_msg_full_summary_button"
                            )

                            AudioControlStrip(
                                isSpeaking = isSpeaking,
                                isPaused = isPaused,
                                pauseLabel = phase3Strings.pauseAudio,
                                resumeLabel = phase3Strings.resumeAudio,
                                replayLabel = phase3Strings.replayAudio,
                                readSlowlyLabel = phase3Strings.readSlowlyButton,
                                onPause = onPauseSpeaking,
                                onResume = onResumeSpeaking,
                                onReplay = { onSpeakText(fullSummary, nativeLanguage, summaryTag) },
                                onReadSlowly = { onSpeakSlowly(fullSummary, nativeLanguage, "msg_slow_${selectedMessage.id}") }
                            )
                        }
                    }

                    // Native-language translation card (highlighted first for immediate comfort!)
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.5.dp, SoftBlueBorder),
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(24.dp),
                                    ambientColor = CalmBluePrimary.copy(alpha = 0.14f),
                                    spotColor = CalmBluePrimary.copy(alpha = 0.14f)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "${strings.translationHeader} · ${nativeLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CalmBluePrimary
                                )
                                Text(
                                    text = translated,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                SpeakAloudButton(
                                    label = strings.listenTranslationButton,
                                    stopLabel = strings.stopAudio,
                                    isPlaying = isSpeaking && activeSpeakingTag == "msg_trans_${selectedMessage.id}",
                                    onClick = {
                                        onSpeakText(translated, nativeLanguage, "msg_trans_${selectedMessage.id}")
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "listen_msg_translation_button"
                                )
                            }
                        }
                    }

                    // Simple Explanation Card (Predefined Demo)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { showExplanation = !showExplanation },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, WarmAmberBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("toggle_simple_explanation")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = null,
                                    tint = WarmAmber
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (showExplanation) strings.hideSimpleExplanation else strings.showSimpleExplanation,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarmAmber
                                )
                            }

                            AnimatedVisibility(visible = showExplanation) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = WarmAmberContainer,
                                    border = BorderStroke(1.dp, WarmAmberBorder),
                                    modifier = Modifier.fillMaxWidth()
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
                                                imageVector = Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = WarmAmber,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Text(
                                                text = strings.simpleExplanationHeader,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = WarmAmber
                                            )
                                        }
                                        Text(
                                            text = explanation,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        SpeakAloudButton(
                                            label = strings.listenExplanationButton,
                                            stopLabel = strings.stopAudio,
                                            isPlaying = isSpeaking && activeSpeakingTag == "msg_exp_${selectedMessage.id}",
                                            onClick = {
                                                onSpeakText(explanation, nativeLanguage, "msg_exp_${selectedMessage.id}")
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTagName = "listen_msg_explanation_button"
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Context-aware voice assistant helper ("What does this mean?", "Repeat it", "Read slowly", "Go home")
                    item {
                        ContextVoiceHelperCard(
                            title = phase3Strings.askVoiceHelperLabel,
                            explainLabel = phase3Strings.whatDoesThisMeanButton,
                            repeatLabel = phase2Strings.cmdRepeatThat,
                            readSlowlyLabel = phase3Strings.readSlowlyButton,
                            goHomeLabel = phase3Strings.cmdGoHome,
                            onExplain = {
                                showExplanation = true
                                onSpeakText(explanation, nativeLanguage, "msg_exp_${selectedMessage.id}")
                            },
                            onRepeat = onRepeatLast,
                            onReadSlowly = {
                                onSpeakSlowly(translated, nativeLanguage, "msg_slow_${selectedMessage.id}")
                            },
                            onGoHome = onGoHome,
                            onSpeakCommand = onVoiceCommandMicClick
                        )
                    }

                    // Original Message Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "${strings.originalTextHeader} · ${selectedMessage.originalLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = selectedMessage.originalText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                SpeakAloudButton(
                                    label = strings.listenOriginalButton,
                                    stopLabel = strings.stopAudio,
                                    isPlaying = isSpeaking && activeSpeakingTag == "msg_orig_${selectedMessage.id}",
                                    onClick = {
                                        onSpeakText(
                                            selectedMessage.originalText,
                                            selectedMessage.originalLanguage,
                                            "msg_orig_${selectedMessage.id}"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTagName = "listen_msg_original_button"
                                )
                            }
                        }
                    }

                    // Transparent predefined demo notice
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = CalmBluePrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = phase3Strings.predefinedDemoNotice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Quick Reply to Sender shortcut
                    item {
                        Button(
                            onClick = {
                                onStopSpeaking()
                                onReplyToSender(selectedMessage.senderName)
                            },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SageSuccess,
                                contentColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .testTag("listen_reply_sender_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Reply,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${phase2Strings.replyToSenderButton} · ${selectedMessage.senderName}",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

private fun toneVisuals(tone: MessageTone): Triple<ImageVector, Color, Color> = when (tone) {
    MessageTone.CARING -> Triple(Icons.Rounded.Favorite, SageSuccess, SageSuccessContainer)
    MessageTone.REMINDER -> Triple(Icons.Rounded.Schedule, CalmBlueDeep, SoftBlueContainer)
    MessageTone.HAPPY -> Triple(Icons.Rounded.SentimentSatisfied, SoftIndigo, SoftIndigoContainer)
    MessageTone.IMPORTANT -> Triple(Icons.Rounded.NotificationsActive, WarmAmber, WarmAmberContainer)
}

@Composable
private fun IncomingMessageRowCard(
    message: IncomingMessage,
    nativeLanguage: AppLanguage,
    unreadLabel: String,
    onClick: () -> Unit
) {
    val toneText = message.toneContextFor(nativeLanguage)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (message.isUnread) SkyBlueCardSurface else PureCardSurface,
        border = BorderStroke(
            width = if (message.isUnread) 1.5.dp else 1.dp,
            color = if (message.isUnread) SoftBlueBorder else HairlineOutline
        ),
        shadowElevation = if (message.isUnread) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("incoming_msg_${message.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (message.isUnread) CalmBluePrimary else SoftBlueContainer)
            ) {
                Text(
                    text = message.senderName.take(2).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (message.isUnread) PureCardSurface else CalmBlueDeep
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = message.senderName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (message.isUnread) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CalmBluePrimary
                        ) {
                            Text(
                                text = unreadLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = PureCardSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = "${message.relation(nativeLanguage)} · ${message.timeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = message.translatedFor(nativeLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (toneText.isNotBlank()) {
                    Text(
                        text = toneText,
                        style = MaterialTheme.typography.labelSmall,
                        color = CalmBluePrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = CalmBluePrimary,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
