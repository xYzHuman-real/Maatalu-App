package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.localization.PermissionStepCopy
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.HairlineOutline
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SageSuccess
import com.example.ui.theme.SageSuccessContainer
import com.example.ui.theme.SkyBlueCardSurface
import com.example.ui.theme.SlateInkSecondary
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import kotlinx.coroutines.delay

enum class PermissionGuideType {
    MICROPHONE,
    SPEECH,
    NOTIFICATIONS,
    CONTACTS,
    TTS
}

/**
 * Interactive animated phone-settings demonstration for each permission step.
 * Clearly labeled as a visual instructional guide — never a fake system grant.
 */
@Composable
fun PermissionAnimatedGuide(
    guideType: PermissionGuideType,
    copy: PermissionStepCopy,
    visualGuideBadge: String,
    replayTrigger: Int,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    // 4-phase instructional loop:
    // 0 = Phone settings/prompt appears
    // 1 = Highlighted row focuses & finger pointer moves into position
    // 2 = Tap ripple fires on Allow / Toggle control
    // 3 = Toggle flips ON / confirmation preview shows briefly before looping
    var phase by remember(guideType, replayTrigger) {
        mutableIntStateOf(if (reducedMotion) 3 else 0)
    }

    LaunchedEffect(guideType, replayTrigger, reducedMotion) {
        if (reducedMotion) {
            phase = 3
            return@LaunchedEffect
        }
        phase = 0
        while (true) {
            delay(850)
            phase = 1
            delay(850)
            phase = 2
            delay(750)
            phase = 3
            delay(1750)
            phase = 0
        }
    }

    val icon: ImageVector = when (guideType) {
        PermissionGuideType.MICROPHONE -> Icons.Rounded.Mic
        PermissionGuideType.SPEECH -> Icons.Rounded.GraphicEq
        PermissionGuideType.NOTIFICATIONS -> Icons.Rounded.NotificationsActive
        PermissionGuideType.CONTACTS -> Icons.Rounded.Contacts
        PermissionGuideType.TTS -> Icons.Rounded.VolumeUp
    }

    val isToggleStyle = guideType == PermissionGuideType.NOTIFICATIONS ||
        guideType == PermissionGuideType.SPEECH
    val rowHighlighted = phase >= 1
    val tapActive = phase == 2
    val demoToggledOn = phase >= 3

    val rowBg by animateColorAsState(
        targetValue = when {
            demoToggledOn -> SageSuccessContainer.copy(alpha = 0.72f)
            rowHighlighted -> SoftBlueContainer
            else -> PureCardSurface
        },
        animationSpec = tween(260),
        label = "mockupRowBg"
    )
    val rowBorder by animateColorAsState(
        targetValue = when {
            demoToggledOn -> SageSuccess.copy(alpha = 0.55f)
            rowHighlighted -> CalmBluePrimary
            else -> HairlineOutline
        },
        animationSpec = tween(260),
        label = "mockupRowBorder"
    )
    val pointerOffsetX by animateDpAsState(
        targetValue = when (phase) {
            0 -> (-42).dp
            1 -> 0.dp
            2 -> 0.dp
            else -> 12.dp
        },
        animationSpec = tween(360),
        label = "pointerX"
    )
    val pointerOffsetY by animateDpAsState(
        targetValue = when (phase) {
            0 -> 26.dp
            1 -> 6.dp
            2 -> 2.dp
            else -> 16.dp
        },
        animationSpec = tween(360),
        label = "pointerY"
    )
    val rippleScale by animateFloatAsState(
        targetValue = if (tapActive) 1.35f else 0.6f,
        animationSpec = tween(300),
        label = "rippleScale"
    )
    val rippleAlpha by animateFloatAsState(
        targetValue = if (tapActive) 0.42f else 0f,
        animationSpec = tween(300),
        label = "rippleAlpha"
    )
    val toggleThumbOffset by animateDpAsState(
        targetValue = if (demoToggledOn) 20.dp else 2.dp,
        animationSpec = tween(240),
        label = "toggleThumb"
    )
    val toggleTrackColor by animateColorAsState(
        targetValue = if (demoToggledOn) CalmBluePrimary else HairlineOutline,
        animationSpec = tween(240),
        label = "toggleTrack"
    )

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = SkyBlueCardSurface,
        border = BorderStroke(1.dp, SoftBlueBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("permission_guide_${guideType.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Honest visual guide badge
            Surface(
                shape = RoundedCornerShape(50),
                color = PureCardSurface,
                border = BorderStroke(1.dp, SoftBlueBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RecordVoiceOver,
                        contentDescription = null,
                        tint = CalmBluePrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = visualGuideBadge,
                        style = MaterialTheme.typography.labelMedium,
                        color = CalmBlueDeep
                    )
                }
            }

            // Simulated Animated Phone Frame
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = PureCardSurface,
                border = BorderStroke(2.5.dp, CalmBlueDeep.copy(alpha = 0.22f)),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(PureCardSurface, SkyBlueCardSurface.copy(alpha = 0.45f))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Phone top speaker pill + mock screen title
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(46.dp)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(SoftBlueBorder)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SoftBlueContainer)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = CalmBluePrimary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Text(
                            text = copy.mockupScreenTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = CalmBlueDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Highlighted Settings / Prompt Row with animated target & pointer
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = rowBg,
                            border = BorderStroke(1.5.dp, rowBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = copy.mockupRowTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = DeepInkPrimary
                                        )
                                        Text(
                                            text = copy.mockupRowSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SlateInkSecondary
                                        )
                                    }

                                    if (isToggleStyle) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        // Animated Settings Toggle
                                        Box(
                                            modifier = Modifier
                                                .width(46.dp)
                                                .height(26.dp)
                                                .clip(CircleShape)
                                                .background(toggleTrackColor)
                                                .padding(vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .offset(x = toggleThumbOffset)
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(PureCardSurface)
                                            )
                                        }
                                    }
                                }

                                if (!isToggleStyle) {
                                    // Simulated "Allow / While using the app" button pill
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (demoToggledOn) SageSuccess else CalmBluePrimary,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            if (demoToggledOn) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = PureCardSurface,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                            }
                                            Text(
                                                text = if (demoToggledOn) copy.mockupEnabledHint else copy.mockupActionLabel,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = PureCardSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                } else if (demoToggledOn) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = SageSuccess,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = copy.mockupEnabledHint,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SageSuccess
                                        )
                                    }
                                }
                            }
                        }

                        // Animated Tap Pointer & Ripple Overlay
                        if (!reducedMotion) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .align(if (isToggleStyle) Alignment.CenterEnd else Alignment.BottomCenter)
                                    .padding(
                                        end = if (isToggleStyle) 18.dp else 0.dp,
                                        bottom = if (isToggleStyle) 0.dp else 4.dp
                                    )
                                    .offset(x = pointerOffsetX, y = pointerOffsetY)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .scale(rippleScale)
                                        .alpha(rippleAlpha)
                                        .clip(CircleShape)
                                        .background(CalmBlueSoft)
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = PureCardSurface,
                                    border = BorderStroke(1.5.dp, CalmBluePrimary),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.TouchApp,
                                            contentDescription = null,
                                            tint = CalmBluePrimary,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Step-by-step phase progress dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { dot ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(if (phase == dot) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (phase == dot) CalmBluePrimary else SoftBlueBorder
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}
