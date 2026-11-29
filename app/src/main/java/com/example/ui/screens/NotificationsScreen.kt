package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PhoneMissed
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.DemoNotification
import com.example.domain.NotificationCategory
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3LocalizedStrings
import com.example.ui.components.AudioControlStrip
import com.example.ui.components.CalmTopBar
import com.example.ui.components.ContextVoiceHelperCard
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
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
import com.example.ui.theme.WarmWhiteBackground

@Composable
fun NotificationsScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    phase3Strings: Phase3LocalizedStrings,
    nativeLanguage: AppLanguage,
    notifications: List<DemoNotification>,
    readNotificationIds: Set<String>,
    selectedNotifId: String?,
    isSpeaking: Boolean,
    isPaused: Boolean,
    activeSpeakingTag: String?,
    onSelectNotification: (String?) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearRead: () -> Unit,
    onRestoreDemoAlerts: () -> Unit,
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
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }
    var showPermissionExplainer by remember { mutableStateOf(false) }

    val selectedNotif = notifications.firstOrNull { it.id == selectedNotifId }
    val filteredNotifications = remember(notifications, selectedCategory) {
        if (selectedCategory == null) notifications
        else notifications.filter { it.category == selectedCategory }
    }
    val hasUnreadVisible = notifications.any { !readNotificationIds.contains(it.id) }
    val hasReadVisible = notifications.any { readNotificationIds.contains(it.id) }

    if (showPermissionExplainer) {
        val spokenExplainer = "${phase3Strings.notificationExplainerTitle}. " +
            "${phase3Strings.notificationExplainerBody} " +
            "${phase3Strings.notificationExplainerBullet1} " +
            "${phase3Strings.notificationExplainerBullet2} " +
            phase3Strings.notificationExplainerBullet3

        AlertDialog(
            onDismissRequest = {
                onStopSpeaking()
                showPermissionExplainer = false
            },
            containerColor = PureCardSurface,
            shape = RoundedCornerShape(26.dp),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = CalmBluePrimary,
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = phase3Strings.notificationExplainerTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CalmBlueDeep,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = phase3Strings.notificationExplainerBody,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    listOf(
                        phase3Strings.notificationExplainerBullet1,
                        phase3Strings.notificationExplainerBullet2,
                        phase3Strings.notificationExplainerBullet3
                    ).forEach { bullet ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftBlueContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "• $bullet",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CalmBlueDeep,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                    SpeakAloudButton(
                        label = phase3Strings.hearExplanationButton,
                        stopLabel = strings.stopAudio,
                        isPlaying = isSpeaking && activeSpeakingTag == "notif_perm_explainer",
                        onClick = {
                            onSpeakText(spokenExplainer, nativeLanguage, "notif_perm_explainer")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTagName = "notif_explainer_hear_button"
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onStopSpeaking()
                        showPermissionExplainer = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("notif_explainer_got_it")
                ) {
                    Text(
                        text = phase3Strings.gotItButton,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }

    BackHandler(enabled = selectedNotif != null) {
        onStopSpeaking()
        onSelectNotification(null)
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
                        0.40f to WarmWhiteBackground,
                        1.0f to SkyBlueCardSurface.copy(alpha = 0.72f)
                    )
                )
            )
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CalmTopBar(
                title = selectedNotif?.appName ?: strings.notificationsInboxTitle,
                backLabel = strings.backButton,
                onBack = {
                    onStopSpeaking()
                    if (selectedNotif != null) {
                        onSelectNotification(null)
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
            if (selectedNotif == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 118.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Transparent Demo Notification Center Banner + Permission Explainer Trigger
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = SoftBlueContainer,
                            border = BorderStroke(1.dp, SoftBlueBorder),
                            modifier = Modifier.fillMaxWidth()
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
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = CalmBluePrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = phase3Strings.demoNotificationsBanner,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CalmBlueDeep
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showPermissionExplainer = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = PureCardSurface,
                                        contentColor = CalmBluePrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("notif_about_access_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = phase3Strings.notificationAccessButton,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    // Inbox Management Actions: Mark all read + Clear read
                    if (notifications.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onMarkAllRead,
                                    enabled = hasUnreadVisible,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, SoftBlueBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("notif_mark_all_read_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = phase3Strings.markAllReadButton,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = onClearRead,
                                    enabled = hasReadVisible,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, HairlineOutline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("notif_clear_read_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteSweep,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = phase3Strings.clearReadButton,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Category Filter Row
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val filters = listOf(
                                null to strings.filterAll,
                                NotificationCategory.MESSAGE to strings.filterMessages,
                                NotificationCategory.CALL to strings.filterCalls,
                                NotificationCategory.OTHER to strings.filterOther
                            )
                            filters.forEach { (cat, label) ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CalmBluePrimary,
                                        selectedLabelColor = PureCardSurface
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("notif_filter_${cat?.name ?: "ALL"}")
                                )
                            }
                        }
                    }

                    if (notifications.isEmpty()) {
                        // All cleared empty state with easy Restore Demo Alerts button
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = PureCardSurface,
                                border = BorderStroke(1.dp, SoftBlueBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = SageSuccess,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = phase3Strings.allNotificationsClearedTitle,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = CalmBlueDeep,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = phase3Strings.allNotificationsClearedSubtitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = onRestoreDemoAlerts,
                                        shape = RoundedCornerShape(16.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 54.dp)
                                            .testTag("notif_restore_demo_button")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = phase3Strings.restoreDemoAlertsButton,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    } else if (filteredNotifications.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = PureCardSurface,
                                border = BorderStroke(1.dp, HairlineOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.noNotificationsInCategory,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(24.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredNotifications, key = { it.id }) { notif ->
                            val isRead = readNotificationIds.contains(notif.id)
                            NotificationInboxCard(
                                notification = notif,
                                nativeLanguage = nativeLanguage,
                                isRead = isRead,
                                importantTag = strings.importantTag,
                                readBadge = phase3Strings.readBadgeLabel,
                                unreadBadge = phase3Strings.unreadBadgeLabel,
                                onClick = { onSelectNotification(notif.id) }
                            )
                        }
                    }
                }
            } else {
                val translated = selectedNotif.translatedFor(nativeLanguage)
                val explanation = selectedNotif.explanationFor(nativeLanguage)
                val fullReadAloudScript = "${selectedNotif.appName}. $translated. $explanation"
                val tag = "notif_read_all_${selectedNotif.id}"

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 620.dp)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Prominent Read Aloud button + Pause / Resume / Replay / Read Slowly
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SpeakAloudButton(
                                label = strings.readAloudBigButton,
                                stopLabel = strings.readingAloudNow,
                                isPlaying = isSpeaking && activeSpeakingTag == tag,
                                filled = true,
                                onClick = { onSpeakText(fullReadAloudScript, nativeLanguage, tag) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 66.dp),
                                testTagName = "notification_read_aloud_button"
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
                                onReplay = { onSpeakText(fullReadAloudScript, nativeLanguage, tag) },
                                onReadSlowly = {
                                    onSpeakSlowly(fullReadAloudScript, nativeLanguage, "notif_slow_${selectedNotif.id}")
                                }
                            )
                        }
                    }

                    // Translated Notification Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.5.dp, SoftBlueBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = selectedNotif.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CalmBlueDeep,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = selectedNotif.timeLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SageSuccessContainer
                                ) {
                                    Text(
                                        text = phase3Strings.markAsReadLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SageSuccess,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = "${strings.translationHeader} · ${nativeLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CalmBluePrimary
                                )
                                Text(
                                    text = translated,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Simple Explanation Card
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = WarmAmberContainer,
                            border = BorderStroke(1.dp, WarmAmberBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = WarmAmber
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
                            }
                        }
                    }

                    // Context Voice Helper
                    item {
                        ContextVoiceHelperCard(
                            title = phase3Strings.askVoiceHelperLabel,
                            explainLabel = phase3Strings.whatDoesThisMeanButton,
                            repeatLabel = phase2Strings.cmdRepeatThat,
                            readSlowlyLabel = phase3Strings.readSlowlyButton,
                            goHomeLabel = phase3Strings.cmdGoHome,
                            onExplain = {
                                onSpeakText(explanation, nativeLanguage, "notif_exp_${selectedNotif.id}")
                            },
                            onRepeat = onRepeatLast,
                            onReadSlowly = {
                                onSpeakSlowly(translated, nativeLanguage, "notif_slow_${selectedNotif.id}")
                            },
                            onGoHome = onGoHome,
                            onSpeakCommand = onVoiceCommandMicClick
                        )
                    }

                    // Original English notification body
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureCardSurface,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${strings.originalTextHeader} · ${selectedNotif.appName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = selectedNotif.body,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Predefined demo transparency note
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = phase3Strings.predefinedDemoNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NotificationInboxCard(
    notification: DemoNotification,
    nativeLanguage: AppLanguage,
    isRead: Boolean,
    importantTag: String,
    readBadge: String,
    unreadBadge: String,
    onClick: () -> Unit
) {
    val (icon, iconTint, iconBg) = categoryVisuals(notification.category)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (!isRead) SkyBlueCardSurface else PureCardSurface,
        border = BorderStroke(
            width = if (!isRead) 1.5.dp else 1.dp,
            color = if (!isRead) SoftBlueBorder else HairlineOutline
        ),
        shadowElevation = if (!isRead) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("notif_item_${notification.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isRead) WarmSandSurface else CalmBluePrimary
                    ) {
                        Text(
                            text = if (isRead) readBadge else unreadBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isRead) MaterialTheme.colorScheme.onSurfaceVariant else PureCardSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${notification.appName} · ${notification.timeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.CenterVertically)
                    )
                    if (notification.isImportant) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WarmAmberContainer,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        ) {
                            Text(
                                text = importantTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmAmber,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = notification.translatedFor(nativeLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = CalmBluePrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

private fun categoryVisuals(category: NotificationCategory): Triple<ImageVector, Color, Color> {
    return when (category) {
        NotificationCategory.CALL -> Triple(Icons.Rounded.PhoneMissed, GentleCoralError, GentleCoralContainer)
        NotificationCategory.MESSAGE -> Triple(Icons.AutoMirrored.Rounded.Chat, SageSuccess, SageSuccessContainer)
        NotificationCategory.OTHER -> Triple(Icons.Rounded.Apps, CalmBluePrimary, SoftBlueContainer)
    }
}
