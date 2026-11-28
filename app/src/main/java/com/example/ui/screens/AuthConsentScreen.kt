package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.auth.GoogleAuthController
import com.example.auth.GoogleAuthResult
import com.example.domain.AppLanguage
import com.example.localization.AuthPermissionStrings
import com.example.localization.LegalSection
import com.example.localization.LocalizedStrings
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.GentleCoralContainer
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SlateInkSecondary
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmAmber
import com.example.ui.theme.WarmAmberBorder
import com.example.ui.theme.WarmAmberContainer
import com.example.ui.theme.WarmWhiteBackground
import kotlinx.coroutines.launch

private enum class LegalDialogType {
    PRIVACY_POLICY,
    TERMS
}

@Composable
fun AuthConsentScreen(
    strings: LocalizedStrings,
    authStrings: AuthPermissionStrings,
    nativeLanguage: AppLanguage,
    initialPrivacyAccepted: Boolean,
    initialTermsAccepted: Boolean,
    isSpeaking: Boolean,
    onConsentChanged: (privacyAccepted: Boolean, termsAccepted: Boolean) -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onStopSpeaking: () -> Unit,
    onGoogleAuthSuccess: (displayName: String, email: String) -> Unit,
    onContinueDemoMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var privacyChecked by remember(initialPrivacyAccepted) { mutableStateOf(initialPrivacyAccepted) }
    var termsChecked by remember(initialTermsAccepted) { mutableStateOf(initialTermsAccepted) }
    var activeLegalDialog by remember { mutableStateOf<LegalDialogType?>(null) }

    var isSigningIn by remember { mutableStateOf(false) }
    var authStatusMessage by remember { mutableStateOf<String?>(null) }
    var authNotConfigured by remember { mutableStateOf(!GoogleAuthController.isGoogleSignInConfigured(context)) }

    val canProceed = privacyChecked && termsChecked && !isSigningIn

    DisposableEffect(Unit) {
        onDispose { onStopSpeaking() }
    }

    if (activeLegalDialog != null) {
        val isPrivacy = activeLegalDialog == LegalDialogType.PRIVACY_POLICY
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
                onSpeakText(script, nativeLanguage, "legal_dialog")
            },
            onDismiss = {
                onStopSpeaking()
                activeLegalDialog = null
            }
        )
    }

    Scaffold(containerColor = Color.Transparent) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to IcyBlueTopWash,
                            0.35f to IcyBlueMidWash,
                            0.78f to WarmWhiteBackground,
                            1.0f to SoftBlueContainer.copy(alpha = 0.55f)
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
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Brand Monogram + Welcome Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(CalmBlueSoft, CalmBluePrimary, CalmBlueDeep)
                                )
                            )
                    ) {
                        Text(
                            text = "M",
                            color = PureCardSurface,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = authStrings.authTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepInkPrimary,
                            modifier = Modifier.testTag("auth_title")
                        )
                        Text(
                            text = strings.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CalmBluePrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Welcoming Illustration Card
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = PureCardSurface,
                    border = BorderStroke(1.dp, SoftBlueBorder),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Image(
                            painter = painterResource(id = R.drawable.img_auth_welcome),
                            contentDescription = authStrings.authTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(168.dp)
                                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                        )
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = authStrings.authSubtitle,
                                style = MaterialTheme.typography.bodyLarge,
                                color = SlateInkSecondary
                            )
                            SpeakAloudButton(
                                label = strings.hearInstructions,
                                stopLabel = strings.stopAudio,
                                isPlaying = isSpeaking,
                                onClick = {
                                    onSpeakText(authStrings.authSpokenGuide, nativeLanguage, "auth_guide")
                                },
                                testTagName = "auth_hear_instructions"
                            )
                        }
                    }
                }

                // Mandatory Privacy Policy & Terms Consent Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = SkyBlueCardSurface,
                    border = BorderStroke(1.dp, SoftBlueBorder),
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
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = CalmBluePrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = authStrings.consentSectionTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = CalmBlueDeep
                            )
                        }

                        ConsentCheckboxRow(
                            checked = privacyChecked,
                            prefixText = authStrings.agreePrivacyPrefix,
                            linkText = authStrings.privacyPolicyLink,
                            checkboxTestTag = "consent_privacy_checkbox",
                            linkTestTag = "privacy_policy_link",
                            onCheckedChange = { checked ->
                                privacyChecked = checked
                                onConsentChanged(privacyChecked, termsChecked)
                            },
                            onLinkClick = { activeLegalDialog = LegalDialogType.PRIVACY_POLICY }
                        )

                        ConsentCheckboxRow(
                            checked = termsChecked,
                            prefixText = authStrings.agreeTermsPrefix,
                            linkText = authStrings.termsLink,
                            checkboxTestTag = "consent_terms_checkbox",
                            linkTestTag = "terms_conditions_link",
                            onCheckedChange = { checked ->
                                termsChecked = checked
                                onConsentChanged(privacyChecked, termsChecked)
                            },
                            onLinkClick = { activeLegalDialog = LegalDialogType.TERMS }
                        )

                        AnimatedVisibility(
                            visible = !(privacyChecked && termsChecked),
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Text(
                                text = authStrings.consentRequiredHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = CalmBlueDeep,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .testTag("consent_required_hint")
                            )
                        }
                    }
                }

                // Honest Google Sign-In Configuration / Error Card
                AnimatedVisibility(visible = authNotConfigured || authStatusMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (authNotConfigured) WarmAmberContainer else GentleCoralContainer,
                        border = BorderStroke(
                            1.dp,
                            if (authNotConfigured) WarmAmberBorder else GentleCoralError.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_status_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (authNotConfigured) Icons.Rounded.Info else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (authNotConfigured) WarmAmber else GentleCoralError,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (authNotConfigured) {
                                    Text(
                                        text = authStrings.googleNotConfiguredTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = WarmAmber
                                    )
                                }
                                Text(
                                    text = authStatusMessage ?: authStrings.googleNotConfiguredBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (authNotConfigured) WarmAmber else GentleCoralError
                                )
                            }
                        }
                    }
                }

                // ONLY Sign-In Method: Continue with Google
                Button(
                    onClick = {
                        authStatusMessage = null
                        isSigningIn = true
                        scope.launch {
                            when (val result = GoogleAuthController.signInWithGoogle(context)) {
                                is GoogleAuthResult.Success -> {
                                    isSigningIn = false
                                    onConsentChanged(true, true)
                                    onGoogleAuthSuccess(result.displayName, result.email)
                                }
                                GoogleAuthResult.Cancelled -> {
                                    isSigningIn = false
                                    authStatusMessage = authStrings.googleCancelledBody
                                }
                                GoogleAuthResult.NotConfigured -> {
                                    isSigningIn = false
                                    authNotConfigured = true
                                    authStatusMessage = authStrings.googleNotConfiguredBody
                                }
                                is GoogleAuthResult.Error -> {
                                    isSigningIn = false
                                    authStatusMessage = "${authStrings.googleErrorPrefix}${result.detail}"
                                }
                            }
                        }
                    },
                    enabled = canProceed,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CalmBluePrimary,
                        contentColor = PureCardSurface,
                        disabledContainerColor = CalmBluePrimary.copy(alpha = 0.35f),
                        disabledContentColor = PureCardSurface.copy(alpha = 0.85f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                        .testTag("continue_with_google_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureCardSurface,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = authStrings.signingInGoogle,
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(PureCardSurface)
                        ) {
                            Text(
                                text = "G",
                                color = CalmBluePrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = authStrings.continueWithGoogle,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Clearly Labeled Offline Prototype Demo Mode Fallback
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineOutline)
                    Text(
                        text = authStrings.demoModeDivider,
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateInkSecondary
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = HairlineOutline)
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureCardSurface,
                    border = BorderStroke(1.dp, HairlineOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onConsentChanged(true, true)
                                onContinueDemoMode()
                            },
                            enabled = canProceed,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (canProceed) CalmBluePrimary else HairlineOutline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SkyBlueCardSurface.copy(alpha = 0.6f),
                                contentColor = CalmBlueDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("continue_demo_mode_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = authStrings.demoModeButton,
                                style = MaterialTheme.typography.labelLarge,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = authStrings.demoModeCaption,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateInkSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ConsentCheckboxRow(
    checked: Boolean,
    prefixText: String,
    linkText: String,
    checkboxTestTag: String,
    linkTestTag: String,
    onCheckedChange: (Boolean) -> Unit,
    onLinkClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureCardSurface,
        border = BorderStroke(
            width = if (checked) 1.5.dp else 1.dp,
            color = if (checked) CalmBluePrimary else HairlineOutline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = CalmBluePrimary,
                    uncheckedColor = SlateInkSecondary,
                    checkmarkColor = PureCardSurface
                ),
                modifier = Modifier.testTag(checkboxTestTag)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = prefixText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepInkPrimary,
                    modifier = Modifier.clickable { onCheckedChange(!checked) }
                )
                Text(
                    text = linkText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = TextDecoration.Underline
                    ),
                    color = CalmBluePrimary,
                    modifier = Modifier
                        .clickable { onLinkClick() }
                        .padding(vertical = 8.dp, horizontal = 2.dp)
                        .testTag(linkTestTag)
                )
            }
            if (checked) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = CalmBluePrimary,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(20.dp)
                )
            }
        }
    }
}

@Composable
fun LegalDocumentDialog(
    title: String,
    sections: List<LegalSection>,
    closeLabel: String,
    listenLabel: String,
    stopLabel: String,
    isSpeaking: Boolean,
    onListen: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PureCardSurface,
        shape = RoundedCornerShape(26.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = CalmBluePrimary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepInkPrimary
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SpeakAloudButton(
                    label = listenLabel,
                    stopLabel = stopLabel,
                    isPlaying = isSpeaking,
                    onClick = onListen,
                    testTagName = "legal_dialog_listen_button"
                )
                sections.forEach { section ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SkyBlueCardSurface,
                        border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleSmall,
                                color = CalmBlueDeep
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepInkPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CalmBluePrimary,
                    contentColor = PureCardSurface
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("legal_dialog_close_button")
            ) {
                Text(text = closeLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}
