package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.ConversationEntry
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmSandSurface

/**
 * Displays a simulated per-contact conversation thread merging sample incoming demo messages
 * and locally persisted sent messages, with accessible one-tap audio replay.
 */
@Composable
fun SimulatedConversationThreadCard(
    title: String,
    emptyText: String,
    entries: List<ConversationEntry>,
    isSpeaking: Boolean,
    activeSpeakingTag: String?,
    onSpeakEntry: (String, AppLanguage, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = WarmSandSurface,
        border = BorderStroke(1.dp, HairlineOutline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = CalmBlueDeep
            )

            if (entries.isEmpty()) {
                Text(
                    text = emptyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                entries.forEach { entry ->
                    val tag = "conv_${entry.id}"
                    val playingThis = isSpeaking && activeSpeakingTag == tag
                    val bubbleBg = if (entry.isFromUser) SoftBlueContainer else PureCardSurface
                    val bubbleBorder = if (entry.isFromUser) SoftBlueBorder else HairlineOutline

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = bubbleBg,
                        border = BorderStroke(1.dp, bubbleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.senderLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (entry.isFromUser) CalmBluePrimary else SageSuccess
                                    )
                                    Text(
                                        text = "· ${entry.timeLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = entry.translatedText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (entry.originalText != entry.translatedText) {
                                    Text(
                                        text = entry.originalText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                onClick = {
                                    onSpeakEntry(entry.translatedText, entry.translatedLanguage, tag)
                                },
                                shape = CircleShape,
                                color = if (playingThis) GentleCoralError else SoftBlueContainer,
                                border = if (playingThis) null else BorderStroke(1.dp, SoftBlueBorder),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("conv_play_${entry.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playingThis) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = entry.senderLabel,
                                        tint = if (playingThis) PureCardSurface else CalmBluePrimary,
                                        modifier = Modifier.size(22.dp)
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
