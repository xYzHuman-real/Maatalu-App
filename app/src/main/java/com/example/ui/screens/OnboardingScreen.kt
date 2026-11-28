package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.localization.AppLocalization
import com.example.ui.components.LanguageChoiceCard
import com.example.ui.components.SpeakAloudButton
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.IcyBlueMidWash
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmWhiteBackground

@Composable
fun OnboardingScreen(
    initialNativeLanguage: AppLanguage,
    initialSendingLanguage: AppLanguage,
    isSpeaking: Boolean,
    onSelectNativeLanguage: (AppLanguage) -> Unit,
    onSelectSendingLanguage: (AppLanguage) -> Unit,
    onSpeakText: (String, AppLanguage, String) -> Unit,
    onComplete: (AppLanguage, AppLanguage) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedNative by remember(initialNativeLanguage) { mutableStateOf(initialNativeLanguage) }
    var selectedSending by remember(initialSendingLanguage) { mutableStateOf(initialSendingLanguage) }

    val strings = remember(selectedNative) { AppLocalization.stringsFor(selectedNative) }
    val pill1Width by animateDpAsState(
        targetValue = if (step == 0) 36.dp else 14.dp,
        animationSpec = tween(260),
        label = "stepPill1"
    )
    val pill2Width by animateDpAsState(
        targetValue = if (step == 1) 36.dp else 14.dp,
        animationSpec = tween(260),
        label = "stepPill2"
    )

    BackHandler(enabled = step == 1) {
        step = 0
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Surface(
                color = PureCardSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, SoftBlueBorder.copy(alpha = 0.7f)),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (step == 1) {
                        OutlinedButton(
                            onClick = { step = 0 },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, HairlineOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureCardSurface,
                                contentColor = DeepInkPrimary
                            ),
                            modifier = Modifier
                                .weight(0.42f)
                                .heightIn(min = 58.dp)
                                .testTag("onboarding_back_button")
                        ) {
                            Text(
                                text = strings.backButton,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (step == 0) {
                                step = 1
                                onSpeakText(
                                    "${strings.onboardingStep2Title}. ${strings.onboardingStep2Subtitle}",
                                    selectedNative,
                                    "onboard_step2"
                                )
                            } else {
                                onComplete(selectedNative, selectedSending)
                            }
                        },
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CalmBluePrimary,
                            contentColor = PureCardSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 58.dp)
                            .testTag("onboarding_continue_button")
                    ) {
                        Text(
                            text = strings.continueButton,
                            style = MaterialTheme.typography.labelLarge
                        )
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
                            0.38f to IcyBlueMidWash,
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
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 18.dp)
            ) {
                // Refined animated step pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(pill1Width)
                            .clip(CircleShape)
                            .background(CalmBluePrimary)
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(pill2Width)
                            .clip(CircleShape)
                            .background(if (step == 1) CalmBluePrimary else HairlineOutline)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SoftBlueContainer,
                        border = BorderStroke(1.dp, SoftBlueBorder)
                    ) {
                        Text(
                            text = "${step + 1} / 2",
                            style = MaterialTheme.typography.labelMedium,
                            color = CalmBlueDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                    label = "onboardingHeader"
                ) { currentStep ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (currentStep == 0) strings.onboardingStep1Title else strings.onboardingStep2Title,
                            style = MaterialTheme.typography.displayMedium,
                            color = DeepInkPrimary,
                            modifier = Modifier.testTag("onboarding_title")
                        )
                        Text(
                            text = if (currentStep == 0) strings.onboardingStep1Subtitle else strings.onboardingStep2Subtitle,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                SpeakAloudButton(
                    label = strings.hearInstructions,
                    stopLabel = strings.stopAudio,
                    isPlaying = isSpeaking,
                    onClick = {
                        val script = if (step == 0) {
                            "${strings.onboardingStep1Title}. ${strings.onboardingStep1Subtitle}"
                        } else {
                            "${strings.onboardingStep2Title}. ${strings.onboardingStep2Subtitle}"
                        }
                        onSpeakText(script, selectedNative, "onboard_help")
                    },
                    testTagName = "onboarding_hear_instructions"
                )

                Spacer(modifier = Modifier.height(20.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(AppLanguage.entries) { language ->
                        val isSelected = if (step == 0) {
                            selectedNative == language
                        } else {
                            selectedSending == language
                        }
                        LanguageChoiceCard(
                            language = language,
                            selected = isSelected,
                            onClick = {
                                if (step == 0) {
                                    selectedNative = language
                                    onSelectNativeLanguage(language)
                                } else {
                                    selectedSending = language
                                    onSelectSendingLanguage(language)
                                }
                            },
                            testTagName = "onboarding_lang_${step}_${language.code}"
                        )
                    }
                }
            }
        }
    }
}
