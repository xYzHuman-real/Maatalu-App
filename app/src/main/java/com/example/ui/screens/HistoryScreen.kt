package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SentMessageEntity
import com.example.domain.AppLanguage
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.ui.components.CalmTopBar
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmSandSurface
import com.example.ui.theme.WarmWhiteBackground
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    historyItems: List<SentMessageEntity>,
    isSpeaking: Boolean,
    activeSpeakingTag: String?,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onSendMessageClick: () -> Unit,
    onBack: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault()) }
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = PureCardSurface,
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = phase2Strings.clearHistoryDialogTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CalmBlueDeep
                )
            },
            text = {
                Text(
                    text = phase2Strings.clearHistoryDialogBody,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = PureCardSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("history_confirm_clear_yes")
                ) {
                    Text(
                        text = phase2Strings.confirmClearButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showClearDialog = false },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("history_confirm_clear_cancel")
                ) {
                    Text(
                        text = phase2Strings.cancelButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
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
                        0.38f to IcyBlueMidWash,
                        1.0f to WarmWhiteBackground
                    )
                )
            )
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CalmTopBar(
                title = strings.historyTitle,
                backLabel = strings.backButton,
                onBack = {
                    onStopSpeaking()
                    onBack()
                },
                trailingContent = if (historyItems.isNotEmpty()) {
                    {
                        TextButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("history_clear_all_button")
                        ) {
                            Text(
                                text = strings.clearHistoryButton,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                } else null
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (historyItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 520.dp)
                        .padding(32.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(SoftBlueContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = CalmBluePrimary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = strings.historyEmptyTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.historyEmptySubtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onSendMessageClick,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CalmBluePrimary,
                            contentColor = PureCardSurface
                        ),
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .testTag("history_empty_send_button")
                    ) {
                        Text(
                            text = strings.sendMessageTitle,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(historyItems, key = { it.id }) { item ->
                        val origLang = AppLanguage.fromCode(item.originalLanguageCode)
                        val sendLang = AppLanguage.fromCode(item.sendingLanguageCode)
                        val timeText = formatter.format(Date(item.timestampMillis))

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.72f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.contactName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${item.contactRelation} · $timeText",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = WarmAmberContainer
                                    ) {
                                        Text(
                                            text = strings.simulatedSentTag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmAmber,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteItem(item.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.deleteMessageDesc,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Original message block
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = WarmSandSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${strings.originalMessageLabel} (${origLang.nativeName})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = item.originalText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                // Translated message block
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = SoftBlueContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${strings.translatedMessageLabel} (${sendLang.nativeName})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CalmBluePrimary
                                        )
                                        Text(
                                            text = item.translatedText,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CalmBlueDeep
                                        )
                                    }
                                }

                                // Replay buttons for both original and translated messages
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SpeakAloudButton(
                                        label = strings.listenOriginalButton,
                                        stopLabel = strings.stopAudio,
                                        isPlaying = isSpeaking && activeSpeakingTag == "hist_orig_${item.id}",
                                        onClick = {
                                            onSpeakText(item.originalText, origLang, "hist_orig_${item.id}")
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTagName = "hist_replay_orig_${item.id}"
                                    )
                                    SpeakAloudButton(
                                        label = strings.listenTranslationButton,
                                        stopLabel = strings.stopAudio,
                                        isPlaying = isSpeaking && activeSpeakingTag == "hist_trans_${item.id}",
                                        onClick = {
                                            onSpeakText(item.translatedText, sendLang, "hist_trans_${item.id}")
                                        },
                                        modifier = Modifier.weight(1f),
                                        testTagName = "hist_replay_trans_${item.id}"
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
}
