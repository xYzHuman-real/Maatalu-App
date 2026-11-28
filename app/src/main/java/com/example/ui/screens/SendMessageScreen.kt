package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.ConversationEntry
import com.example.domain.DemoContact
import com.example.localization.LocalizedStrings
import com.example.localization.Phase2LocalizedStrings
import com.example.localization.Phase3LocalizedStrings
import com.example.ui.components.CalmTopBar
import com.example.ui.components.LargeVoiceMicButton
import com.example.ui.components.PrototypeSimulationBanner
import com.example.ui.components.SimulatedConversationThreadCard
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.GentleCoralContainer
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmSandSurface
import com.example.ui.theme.WarmWhiteBackground
import com.example.viewmodel.SendMessageUiState
import com.example.viewmodel.SendStep
import com.example.voice.ListeningState

@Composable
fun SendMessageScreen(
    strings: LocalizedStrings,
    phase2Strings: Phase2LocalizedStrings,
    phase3Strings: Phase3LocalizedStrings,
    nativeLanguage: AppLanguage,
    defaultSendingLanguage: AppLanguage,
    uiState: SendMessageUiState,
    contacts: List<DemoContact>,
    recentContactIds: List<String>,
    conversationForContact: (DemoContact) -> List<ConversationEntry>,
    listeningState: ListeningState,
    partialTranscript: String,
    rmsLevel: Float,
    isSpeaking: Boolean,
    activeSpeakingTag: String?,
    reducedMotion: Boolean = false,
    onBackToHome: () -> Unit,
    onSelectContact: (DemoContact) -> Unit,
    onGoBackToContacts: () -> Unit,
    onDraftChange: (String) -> Unit,
    onClearDraft: () -> Unit,
    onDictateClick: () -> Unit,
    onReRecordVoice: () -> Unit,
    onVoiceEditFromReview: () -> Unit,
    onPreviewTranslation: (AppLanguage?) -> Unit,
    onEditDraft: () -> Unit,
    onConfirmSend: () -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onSendAnother: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val activeSendingLang = uiState.overrideSendingLanguage ?: defaultSendingLanguage
    val isListening = listeningState is ListeningState.Listening
    val isProcessingVoice = listeningState is ListeningState.Processing
    var showConfirmSendDialog by remember { mutableStateOf(false) }
    var expandedContactChatId by remember { mutableStateOf<String?>(null) }
    var showComposeChatHistory by remember(uiState.selectedContact?.id) { mutableStateOf(false) }

    val recentContacts = remember(contacts, recentContactIds) {
        recentContactIds.mapNotNull { id -> contacts.firstOrNull { it.id == id } }
    }

    if (showConfirmSendDialog) {
        val targetContact = uiState.selectedContact
        AlertDialog(
            onDismissRequest = { showConfirmSendDialog = false },
            containerColor = PureCardSurface,
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    text = phase2Strings.confirmSendDialogTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CalmBlueDeep
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (targetContact != null) {
                        Text(
                            text = "${strings.toLabel}: ${targetContact.name}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftBlueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.translatedMessage,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CalmBlueDeep,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Text(
                        text = phase2Strings.confirmSendDialogBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSendDialog = false
                        onConfirmSend()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SageSuccess,
                        contentColor = PureCardSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("dialog_confirm_send_yes")
                ) {
                    Text(
                        text = phase2Strings.confirmSendDialogYes,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showConfirmSendDialog = false },
                    modifier = Modifier
                        .heightIn(min = 50.dp)
                        .testTag("dialog_confirm_send_cancel")
                ) {
                    Text(
                        text = phase2Strings.confirmSendDialogCancel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }

    BackHandler(enabled = uiState.step != SendStep.PICK_CONTACT) {
        when (uiState.step) {
            SendStep.COMPOSE_MESSAGE -> onGoBackToContacts()
            SendStep.REVIEW_TRANSLATION -> onEditDraft()
            SendStep.SENT_SUCCESS -> onBackToHome()
            SendStep.PICK_CONTACT -> onBackToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to IcyBlueTopWash,
                        0.32f to IcyBlueMidWash,
                        1.0f to WarmWhiteBackground
                    )
                )
            )
    ) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CalmTopBar(
                title = strings.sendMessageTitle,
                backLabel = strings.backButton,
                onBack = {
                    when (uiState.step) {
                        SendStep.PICK_CONTACT, SendStep.SENT_SUCCESS -> onBackToHome()
                        SendStep.COMPOSE_MESSAGE -> onGoBackToContacts()
                        SendStep.REVIEW_TRANSLATION -> onEditDraft()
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Minimalist 3-step visual progress bar
                if (uiState.step != SendStep.SENT_SUCCESS) {
                    item {
                        val stepNum = when (uiState.step) {
                            SendStep.PICK_CONTACT -> 0
                            SendStep.COMPOSE_MESSAGE -> 1
                            SendStep.REVIEW_TRANSLATION -> 2
                            SendStep.SENT_SUCCESS -> 2
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (0..2).forEach { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (idx <= stepNum) CalmBluePrimary else HairlineOutline
                                        )
                                )
                            }
                        }
                    }
                }

                // Always display transparent Prototype Simulation banner
                item {
                    PrototypeSimulationBanner(
                        title = strings.prototypeBannerTitle,
                        subtitle = strings.prototypeBannerSubtitle
                    )
                }

                when (uiState.step) {
                    SendStep.PICK_CONTACT -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = strings.stepChooseContact,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CalmBlueDeep
                                )
                                Text(
                                    text = phase3Strings.demoContactsPrivacyNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (recentContacts.isNotEmpty()) {
                            item {
                                Text(
                                    text = phase3Strings.recentContactsHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CalmBluePrimary,
                                    modifier = Modifier.testTag("recent_contacts_header")
                                )
                            }
                            items(recentContacts, key = { "recent_${it.id}" }) { contact ->
                                val thread = conversationForContact(contact)
                                val isExpanded = expandedContactChatId == "recent_${contact.id}"
                                ContactSelectionCard(
                                    contact = contact,
                                    relationText = contact.relation(nativeLanguage),
                                    demoBadge = strings.demoContactBadge,
                                    lastPreview = thread.lastOrNull()?.translatedText,
                                    lastPreviewLabel = phase3Strings.lastConversationPreviewLabel,
                                    viewChatLabel = if (isExpanded) phase3Strings.hideConversationButton else phase3Strings.viewConversationButton,
                                    isChatExpanded = isExpanded,
                                    conversationTitle = "${phase3Strings.simulatedConversationTitle} · ${contact.name}",
                                    noConversationText = phase3Strings.noConversationYet,
                                    conversationEntries = thread,
                                    isSpeaking = isSpeaking,
                                    activeSpeakingTag = activeSpeakingTag,
                                    onToggleChat = {
                                        expandedContactChatId = if (isExpanded) null else "recent_${contact.id}"
                                    },
                                    onSpeakEntry = onSpeakText,
                                    onClick = { onSelectContact(contact) },
                                    testTagPrefix = "recent_contact"
                                )
                            }

                            item {
                                Text(
                                    text = phase3Strings.allDemoContactsHeader,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        items(contacts, key = { it.id }) { contact ->
                            val thread = conversationForContact(contact)
                            val isExpanded = expandedContactChatId == contact.id
                            ContactSelectionCard(
                                contact = contact,
                                relationText = contact.relation(nativeLanguage),
                                demoBadge = strings.demoContactBadge,
                                lastPreview = thread.lastOrNull()?.translatedText,
                                lastPreviewLabel = phase3Strings.lastConversationPreviewLabel,
                                viewChatLabel = if (isExpanded) phase3Strings.hideConversationButton else phase3Strings.viewConversationButton,
                                isChatExpanded = isExpanded,
                                conversationTitle = "${phase3Strings.simulatedConversationTitle} · ${contact.name}",
                                noConversationText = phase3Strings.noConversationYet,
                                conversationEntries = thread,
                                isSpeaking = isSpeaking,
                                activeSpeakingTag = activeSpeakingTag,
                                onToggleChat = {
                                    expandedContactChatId = if (isExpanded) null else contact.id
                                },
                                onSpeakEntry = onSpeakText,
                                onClick = { onSelectContact(contact) }
                            )
                        }
                    }

                    SendStep.COMPOSE_MESSAGE -> {
                        val contact = uiState.selectedContact
                        val contactThread = if (contact != null) conversationForContact(contact) else emptyList()

                        item {
                            Text(
                                text = strings.stepSpeakOrType,
                                style = MaterialTheme.typography.titleLarge,
                                color = CalmBlueDeep
                            )
                        }

                        if (contact != null) {
                            item {
                                SelectedContactPill(
                                    toLabel = strings.toLabel,
                                    contact = contact,
                                    relation = contact.relation(nativeLanguage),
                                    changeLabel = strings.changeContact,
                                    onChange = onGoBackToContacts
                                )
                            }

                            if (contactThread.isNotEmpty()) {
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { showComposeChatHistory = !showComposeChatHistory },
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, SoftBlueBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("compose_toggle_conversation")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                                contentDescription = null,
                                                tint = CalmBluePrimary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (showComposeChatHistory) {
                                                    phase3Strings.hideConversationButton
                                                } else {
                                                    "${phase3Strings.viewConversationButton} (${contactThread.size})"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CalmBlueDeep
                                            )
                                        }
                                        AnimatedVisibility(visible = showComposeChatHistory) {
                                            SimulatedConversationThreadCard(
                                                title = "${phase3Strings.simulatedConversationTitle} · ${contact.name}",
                                                emptyText = phase3Strings.noConversationYet,
                                                entries = contactThread,
                                                isSpeaking = isSpeaking,
                                                activeSpeakingTag = activeSpeakingTag,
                                                onSpeakEntry = onSpeakText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.draftMessage.isNotBlank()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = SageSuccessContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = phase3Strings.resumeDraftBanner,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SageSuccess,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        // Voice dictation card with soft sky-blue stage & live transcription status
                        item {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.dp, SoftBlueBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(28.dp),
                                        ambientColor = CalmBluePrimary.copy(alpha = 0.14f),
                                        spotColor = CalmBluePrimary.copy(alpha = 0.14f)
                                    )
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                PureCardSurface,
                                                SkyBlueCardSurface
                                            )
                                        )
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    LargeVoiceMicButton(
                                        isListening = isListening,
                                        rmsLevel = rmsLevel,
                                        label = strings.tapToSpeakMessage,
                                        stopLabel = if (isProcessingVoice) strings.processingVoice else strings.tapToStop,
                                        onClick = onDictateClick,
                                        reducedMotion = reducedMotion,
                                        testTagName = "send_dictate_mic_button"
                                    )
                                    if (isListening || isProcessingVoice) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = when {
                                                isProcessingVoice -> strings.processingVoice
                                                partialTranscript.isNotBlank() -> "\"$partialTranscript\""
                                                else -> phase2Strings.dictatingNowHint
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CalmBlueDeep,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    if (uiState.draftMessage.isNotBlank() && !isListening) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        OutlinedButton(
                                            onClick = onReRecordVoice,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(1.dp, SoftBlueBorder),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("send_rerecord_voice_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = null,
                                                tint = CalmBluePrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = phase3Strings.reRecordVoiceButton,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = CalmBlueDeep
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Manual text input + draft playback/clear + validation error
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = strings.orTypeMessage,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (uiState.draftMessage.isNotBlank()) {
                                        TextButton(
                                            onClick = onClearDraft,
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("send_clear_draft_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = phase2Strings.clearDraftButton,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = uiState.draftMessage,
                                    onValueChange = onDraftChange,
                                    placeholder = {
                                        Text(
                                            text = strings.messageInputPlaceholder,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    },
                                    textStyle = MaterialTheme.typography.bodyLarge,
                                    minLines = 3,
                                    maxLines = 6,
                                    shape = RoundedCornerShape(20.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = PureCardSurface,
                                        unfocusedContainerColor = PureCardSurface,
                                        focusedBorderColor = CalmBluePrimary,
                                        unfocusedBorderColor = HairlineOutline
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("send_message_text_input")
                                )

                                if (uiState.draftMessage.isNotBlank()) {
                                    SpeakAloudButton(
                                        label = phase2Strings.listenDraftButton,
                                        stopLabel = strings.stopAudio,
                                        isPlaying = isSpeaking && activeSpeakingTag == "compose_draft",
                                        onClick = {
                                            onSpeakText(uiState.draftMessage, nativeLanguage, "compose_draft")
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTagName = "send_listen_draft_button"
                                    )
                                }

                                AnimatedVisibility(visible = uiState.validationError != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = GentleCoralContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = uiState.validationError.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GentleCoralError,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Everyday quick phrases for one-tap elderly convenience
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = strings.quickPhrasesLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                strings.quickPhrases.forEachIndexed { idx, phrase ->
                                    Surface(
                                        onClick = { onDraftChange(phrase) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = SkyBlueCardSurface,
                                        border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.72f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("quick_phrase_$idx")
                                    ) {
                                        Text(
                                            text = phrase,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = { onPreviewTranslation(null) },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CalmBluePrimary,
                                    contentColor = PureCardSurface
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .testTag("send_preview_translation_button")
                            ) {
                                Text(
                                    text = strings.previewTranslationButton,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    SendStep.REVIEW_TRANSLATION -> {
                        val contact = uiState.selectedContact
                        item {
                            Text(
                                text = strings.stepReviewAndSend,
                                style = MaterialTheme.typography.titleLarge,
                                color = CalmBlueDeep
                            )
                        }

                        if (contact != null) {
                            item {
                                SelectedContactPill(
                                    toLabel = strings.toLabel,
                                    contact = contact,
                                    relation = contact.relation(nativeLanguage),
                                    changeLabel = strings.changeContact,
                                    onChange = onGoBackToContacts
                                )
                            }
                        }

                        // Sending language selector chips right on review screen
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = strings.sendingLanguageLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AppLanguage.entries.forEach { lang ->
                                        FilterChip(
                                            selected = lang == activeSendingLang,
                                            onClick = { onPreviewTranslation(lang) },
                                            label = {
                                                Text(
                                                    text = lang.nativeName,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = CalmBluePrimary,
                                                selectedLabelColor = PureCardSurface
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("review_target_lang_${lang.code}")
                                        )
                                    }
                                }
                            }
                        }

                        // Original message card + Replay
                        item {
                            MessagePreviewCard(
                                header = "${strings.originalMessageLabel} · ${nativeLanguage.nativeName}",
                                body = uiState.draftMessage,
                                accentContainer = WarmSandSurface,
                                replayLabel = strings.replayOriginal,
                                stopLabel = strings.stopAudio,
                                isPlaying = isSpeaking && activeSpeakingTag == "review_orig",
                                onReplay = {
                                    onSpeakText(uiState.draftMessage, nativeLanguage, "review_orig")
                                },
                                testTagName = "replay_original_button"
                            )
                        }

                        // Translated message card + Loading state + Replay
                        item {
                            if (uiState.isTranslating) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = SoftBlueContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(22.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = CalmBluePrimary,
                                            modifier = Modifier.size(28.dp),
                                            strokeWidth = 3.dp
                                        )
                                        Text(
                                            text = strings.translatingMessage,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CalmBlueDeep
                                        )
                                    }
                                }
                            } else {
                                MessagePreviewCard(
                                    header = "${strings.translatedMessageLabel} · ${activeSendingLang.nativeName}",
                                    body = uiState.translatedMessage,
                                    accentContainer = SoftBlueContainer,
                                    replayLabel = strings.replayTranslation,
                                    stopLabel = strings.stopAudio,
                                    isPlaying = isSpeaking && activeSpeakingTag == "review_trans",
                                    onReplay = {
                                        onSpeakText(uiState.translatedMessage, activeSendingLang, "review_trans")
                                    },
                                    testTagName = "replay_translation_button"
                                )
                            }
                        }

                        // Edit, Voice Edit, and Confirm & Send buttons
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                AnimatedVisibility(visible = uiState.validationError != null) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = GentleCoralContainer,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("review_validation_error")
                                    ) {
                                        Text(
                                            text = uiState.validationError.orEmpty(),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GentleCoralError,
                                            modifier = Modifier.padding(14.dp)
                                        )
                                    }
                                }

                                Button(
                                    onClick = { showConfirmSendDialog = true },
                                    enabled = !uiState.isTranslating && !uiState.isSending && uiState.translatedMessage.isNotBlank(),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = SageSuccess,
                                        contentColor = PureCardSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 60.dp)
                                        .testTag("confirm_send_demo_button")
                                ) {
                                    if (uiState.isSending) {
                                        CircularProgressIndicator(
                                            color = PureCardSurface,
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = strings.confirmAndSendButton,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onVoiceEditFromReview,
                                        shape = RoundedCornerShape(18.dp),
                                        border = BorderStroke(1.5.dp, SoftBlueBorder),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("voice_edit_message_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Mic,
                                            contentDescription = null,
                                            tint = CalmBluePrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = phase2Strings.speakToEditButton,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = onEditDraft,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 56.dp)
                                            .testTag("edit_message_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.editMessageButton,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SendStep.SENT_SUCCESS -> {
                        val contact = uiState.selectedContact
                        item {
                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                color = PureCardSurface,
                                border = BorderStroke(1.dp, HairlineOutline),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("sent_success_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(CircleShape)
                                            .background(SageSuccessContainer)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SageSuccess,
                                            modifier = Modifier.size(50.dp)
                                        )
                                    }

                                    Text(
                                        text = strings.sentSuccessTitle,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = SageSuccess,
                                        textAlign = TextAlign.Center
                                    )

                                    if (contact != null) {
                                        Text(
                                            text = "${strings.toLabel}: ${contact.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    Text(
                                        text = strings.sentSuccessSubtitle,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = WarmSandSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = uiState.draftMessage,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = uiState.translatedMessage,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = CalmBlueDeep
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(
                                    onClick = onSendAnother,
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CalmBluePrimary,
                                        contentColor = PureCardSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .testTag("send_another_button")
                                ) {
                                    Text(
                                        text = strings.sendAnotherButton,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                OutlinedButton(
                                    onClick = onOpenHistory,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .testTag("sent_view_history_button")
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.viewHistoryButton,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                TextButton(
                                    onClick = onBackToHome,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("sent_go_home_button")
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.goHomeButton,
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
private fun ContactSelectionCard(
    contact: DemoContact,
    relationText: String,
    demoBadge: String,
    lastPreview: String?,
    lastPreviewLabel: String,
    viewChatLabel: String,
    isChatExpanded: Boolean,
    conversationTitle: String,
    noConversationText: String,
    conversationEntries: List<ConversationEntry>,
    isSpeaking: Boolean,
    activeSpeakingTag: String?,
    onToggleChat: () -> Unit,
    onSpeakEntry: (String, AppLanguage, String) -> Unit,
    onClick: () -> Unit,
    testTagPrefix: String = "contact"
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(22.dp),
            color = PureCardSurface,
            border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.65f)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .testTag("${testTagPrefix}_card_${contact.id}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(SoftBlueContainer)
                    ) {
                        Text(
                            text = contact.initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = CalmBlueDeep
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$relationText · $demoBadge",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!lastPreview.isNullOrBlank()) {
                            Text(
                                text = "$lastPreviewLabel: $lastPreview",
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmBluePrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = CalmBluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                if (conversationEntries.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onToggleChat,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SoftBlueBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_chat_toggle_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = null,
                            tint = CalmBluePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$viewChatLabel (${conversationEntries.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = CalmBlueDeep
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = isChatExpanded) {
            SimulatedConversationThreadCard(
                title = conversationTitle,
                emptyText = noConversationText,
                entries = conversationEntries,
                isSpeaking = isSpeaking,
                activeSpeakingTag = activeSpeakingTag,
                onSpeakEntry = onSpeakEntry
            )
        }
    }
}

@Composable
private fun SelectedContactPill(
    toLabel: String,
    contact: DemoContact,
    relation: String,
    changeLabel: String,
    onChange: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SoftBlueContainer,
        border = BorderStroke(1.dp, SoftBlueBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = toLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = CalmBluePrimary
                )
                Text(
                    text = "${contact.name} ($relation)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CalmBlueDeep
                )
            }
            TextButton(
                onClick = onChange,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = changeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CalmBluePrimary
                )
            }
        }
    }
}

@Composable
private fun MessagePreviewCard(
    header: String,
    body: String,
    accentContainer: androidx.compose.ui.graphics.Color,
    replayLabel: String,
    stopLabel: String,
    isPlaying: Boolean,
    onReplay: () -> Unit,
    testTagName: String
) {
    val isHighlighted = accentContainer == SoftBlueContainer
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isHighlighted) PureCardSurface else SkyBlueCardSurface,
        border = BorderStroke(
            width = if (isHighlighted) 1.5.dp else 1.dp,
            color = SoftBlueBorder
        ),
        shadowElevation = if (isHighlighted) 3.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = accentContainer
            ) {
                Text(
                    text = header,
                    style = MaterialTheme.typography.labelMedium,
                    color = CalmBlueDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            Text(
                text = body,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            SpeakAloudButton(
                label = replayLabel,
                stopLabel = stopLabel,
                isPlaying = isPlaying,
                onClick = onReplay,
                modifier = Modifier.fillMaxWidth(),
                testTagName = testTagName
            )
        }
    }
}
