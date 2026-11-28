package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.AuthSessionMode
import com.example.domain.PermissionSnapshot
import com.example.domain.SpeechSpeed
import com.example.domain.UserPreferences
import com.example.localization.AuthPermissionStrings
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.ui.components.CalmTopBar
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
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmSandSurface
import com.example.ui.theme.WarmWhiteBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    authStrings: AuthPermissionStrings,
    preferences: UserPreferences,
    permissionSnapshot: PermissionSnapshot,
    isSpeaking: Boolean,
    onSelectNativeLanguage: (AppLanguage) -> Unit,
    onSelectSendingLanguage: (AppLanguage) -> Unit,
    onSelectSpeechSpeed: (SpeechSpeed) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onTestVoice: () -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onReplayTutorial: () -> Unit,
    onOpenPermissionSetup: () -> Unit,
    onRequestMicPermission: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var activeLegalDoc by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    if (activeLegalDoc != null) {
        val isPrivacy = activeLegalDoc == "privacy"
        LegalDocumentDialog(
            title = if (isPrivacy) authStrings.privacyPolicyTitle else authStrings.termsTitle,
            sections = if (isPrivacy) authStrings.privacyPolicySections else authStrings.termsSections,
            closeLabel = authStrings.closeButton,
            listenLabel = authStrings.hearExplanationButton,
            stopLabel = strings.stopAudio,
            isSpeaking = isSpeaking,
            onListen = {
                val sections = if (isPrivacy) authStrings.privacyPolicySections else authStrings.termsSections
                val script = sections.joinToString(" ") { "${it.heading}. ${it.body}" }
                onSpeakText(script, preferences.nativeLanguage, "settings_legal")
            },
            onDismiss = {
                onStopSpeaking()
                activeLegalDoc = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to IcyBlueTopWash,
                        0.38f to WarmWhiteBackground,
                        1.0f to IcyBlueMidWash
                    )
                )
            )
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CalmTopBar(
                title = strings.settingsTitle,
                backLabel = strings.backButton,
                onBack = {
                    onStopSpeaking()
                    onBack()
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Native Language Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Translate,
                        title = strings.nativeLanguageSection,
                        description = strings.nativeLanguageDesc
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = preferences.nativeLanguage == lang,
                                    onClick = { onSelectNativeLanguage(lang) },
                                    label = {
                                        Text(
                                            text = "${lang.nativeName} · ${lang.englishName}",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CalmBluePrimary,
                                        selectedLabelColor = PureCardSurface
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_native_lang_${lang.code}")
                                )
                            }
                        }
                    }
                }

                // Outgoing Message Language Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Translate,
                        title = strings.outgoingLanguageSection,
                        description = strings.outgoingLanguageDesc
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = preferences.sendingLanguage == lang,
                                    onClick = { onSelectSendingLanguage(lang) },
                                    label = {
                                        Text(
                                            text = "${lang.nativeName} · ${lang.englishName}",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = CalmBluePrimary,
                                        selectedLabelColor = PureCardSurface
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_sending_lang_${lang.code}")
                                )
                            }
                        }
                    }
                }

                // Speech Speed Section (soft sky-blue voice surface)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Speed,
                        title = strings.speechSpeedSection,
                        description = null,
                        softBlueHighlight = true
                    ) {
                        // Apple-inspired segmented speed track
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = WarmSandSurface,
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                val speeds = listOf(
                                    SpeechSpeed.SLOW to strings.speedSlow,
                                    SpeechSpeed.NORMAL to strings.speedNormal,
                                    SpeechSpeed.FAST to strings.speedFast
                                )
                                speeds.forEach { (speed, label) ->
                                    val selected = preferences.speechSpeed == speed
                                    Surface(
                                        onClick = { onSelectSpeechSpeed(speed) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) PureCardSurface else androidx.compose.ui.graphics.Color.Transparent,
                                        shadowElevation = if (selected) 2.dp else 0.dp,
                                        border = if (selected) BorderStroke(1.dp, SoftBlueBorder) else null,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .testTag("settings_speed_${speed.key}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) CalmBluePrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SpeakAloudButton(
                            label = strings.testVoiceButton,
                            stopLabel = strings.stopAudio,
                            isPlaying = isSpeaking,
                            onClick = onTestVoice,
                            modifier = Modifier.fillMaxWidth(),
                            testTagName = "settings_test_voice_button"
                        )
                    }
                }

                // Comfort & Reduced Motion Accessibility Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.MotionPhotosOff,
                        title = phase2Strings.accessibilityMotionSection,
                        description = phase2Strings.reducedMotionDesc
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = phase2Strings.reducedMotionLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = preferences.reducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = PureCardSurface,
                                    checkedTrackColor = CalmBluePrimary
                                ),
                                modifier = Modifier.testTag("settings_reduced_motion_switch")
                            )
                        }
                    }
                }

                // Tutorial Replay Section (soft sky-blue featured surface)
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.School,
                        title = strings.tutorialSectionTitle,
                        description = null,
                        softBlueHighlight = true
                    ) {
                        Button(
                            onClick = onReplayTutorial,
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CalmBluePrimary,
                                contentColor = PureCardSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("settings_replay_tutorial_button")
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.replayTutorialButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Account & Privacy Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.AccountCircle,
                        title = authStrings.accountSectionTitle,
                        description = null
                    ) {
                        val isGoogle = preferences.authMode == AuthSessionMode.GOOGLE
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isGoogle) SageSuccessContainer else SkyBlueCardSurface,
                            border = BorderStroke(
                                1.dp,
                                if (isGoogle) SageSuccess.copy(alpha = 0.35f) else SoftBlueBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = if (isGoogle) authStrings.signedInGoogleBadge else authStrings.demoModeAccountBadge,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isGoogle) SageSuccess else CalmBlueDeep
                                )
                                if (isGoogle && (preferences.authDisplayName.isNotBlank() || preferences.authEmail.isNotBlank())) {
                                    Text(
                                        text = listOf(preferences.authDisplayName, preferences.authEmail)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepInkPrimary
                                    )
                                } else if (!isGoogle) {
                                    Text(
                                        text = authStrings.demoModeCaption,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { activeLegalDoc = "privacy" },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_privacy_policy_button")
                            ) {
                                Text(authStrings.privacyPolicyLink, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { activeLegalDoc = "terms" },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("settings_terms_button")
                            ) {
                                Text(authStrings.termsLink, style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, HairlineOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_sign_out_button")
                        ) {
                            Icon(Icons.Rounded.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = authStrings.signOutButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Permissions & Prototype Info Section
                item {
                    SettingsSectionCard(
                        icon = Icons.Rounded.Info,
                        title = strings.permissionsSectionTitle,
                        description = strings.futurePermissionsNote
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            PermissionStatusRow(
                                label = authStrings.labelMicrophone,
                                status = if (permissionSnapshot.micGranted) authStrings.statusGranted else authStrings.statusNotGranted,
                                positive = permissionSnapshot.micGranted
                            )
                            PermissionStatusRow(
                                label = authStrings.labelNotifications,
                                status = if (permissionSnapshot.notificationsGranted) authStrings.statusGranted else authStrings.statusNotGranted,
                                positive = permissionSnapshot.notificationsGranted
                            )
                            PermissionStatusRow(
                                label = authStrings.labelContacts,
                                status = if (permissionSnapshot.contactsGranted) authStrings.statusAvailable else authStrings.statusNotGranted,
                                positive = permissionSnapshot.contactsGranted
                            )
                            PermissionStatusRow(
                                label = authStrings.labelSpeechRecognition,
                                status = if (permissionSnapshot.speechRecognitionAvailable) authStrings.statusAvailable else authStrings.statusUnavailable,
                                positive = permissionSnapshot.speechRecognitionAvailable
                            )
                            PermissionStatusRow(
                                label = authStrings.labelTextToSpeech,
                                status = if (permissionSnapshot.ttsAvailable) authStrings.statusAvailable else authStrings.statusUnavailable,
                                positive = permissionSnapshot.ttsAvailable
                            )
                            PermissionStatusRow(
                                label = authStrings.labelAndroidNotificationAccess,
                                status = if (permissionSnapshot.notificationAccessEnabled) {
                                    authStrings.statusGranted
                                } else {
                                    authStrings.statusRequiresAndroidSettings
                                },
                                positive = permissionSnapshot.notificationAccessEnabled
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = onOpenPermissionSetup,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CalmBluePrimary,
                                    contentColor = PureCardSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("settings_open_permissions_guide_button")
                            ) {
                                Icon(Icons.Rounded.Security, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = authStrings.reviewPermissionsButton,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            if (!permissionSnapshot.micGranted) {
                                OutlinedButton(
                                    onClick = onRequestMicPermission,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("settings_grant_mic_button")
                                ) {
                                    Icon(Icons.Rounded.Mic, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.grantMicPermission,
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
    }
}

@Composable
private fun SettingsSectionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String?,
    softBlueHighlight: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (softBlueHighlight) SkyBlueCardSurface else PureCardSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (softBlueHighlight) SoftBlueBorder else HairlineOutline
        ),
        shadowElevation = if (softBlueHighlight) 2.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            if (softBlueHighlight) PureCardSurface else SoftBlueContainer,
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = CalmBluePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (softBlueHighlight) CalmBlueDeep else DeepInkPrimary
                )
            }
            if (!description.isNullOrBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            content()
        }
    }
}

@Composable
private fun PermissionStatusRow(
    label: String,
    status: String,
    positive: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = if (positive) SageSuccessContainer else WarmAmberContainer
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (positive) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = SageSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (positive) SageSuccess else WarmAmber
                )
            }
        }
    }
}
