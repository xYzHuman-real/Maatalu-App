package com.example.ui.components

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.GentleCoralError
import com.example.ui.theme.GlassActivePill
import com.example.ui.theme.GlassCapsuleBorder
import com.example.ui.theme.GlassCapsuleHighlight
import com.example.ui.theme.GlassCapsuleSurface
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SlateInkSecondary

enum class FloatingNavTab {
    HOME,
    MESSAGES,
    NOTIFICATIONS
}

private data class NavBarLocalizedLabels(
    val home: String,
    val messages: String,
    val notifications: String
)

private fun navLabelsFor(language: AppLanguage): NavBarLocalizedLabels = when (language) {
    AppLanguage.ENGLISH -> NavBarLocalizedLabels("Home", "Messages", "Alerts")
    AppLanguage.TELUGU -> NavBarLocalizedLabels("హోమ్", "మెసేజ్‌లు", "అలర్ట్‌లు")
    AppLanguage.HINDI -> NavBarLocalizedLabels("होम", "संदेश", "सूचनाएँ")
    AppLanguage.TAMIL -> NavBarLocalizedLabels("முகப்பு", "செய்திகள்", "அறிவிப்பு")
    AppLanguage.KANNADA -> NavBarLocalizedLabels("ಹೋಮ್", "ಸಂದೇಶಗಳು", "ಸೂಚನೆ")
    AppLanguage.MALAYALAM -> NavBarLocalizedLabels("ഹോം", "സന്ദേശങ്ങൾ", "അറിയിപ്പ്")
}

/**
 * Frosted white/blue translucent floating glass navigation capsule (Home, Messages, Alerts)
 * with confident blue active icons, paired with a separate, elevated rich-blue circular
 * Microphone button immediately to its right.
 */
@Composable
fun FloatingGlassBottomNavigation(
    selectedTab: FloatingNavTab,
    language: AppLanguage,
    unreadMessagesCount: Int,
    unreadNotificationsCount: Int,
    isListening: Boolean,
    rmsLevel: Float,
    reducedMotion: Boolean,
    micContentDescription: String,
    onSelectTab: (FloatingNavTab) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val labels = remember(language) { navLabelsFor(language) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(bottom = 14.dp, top = 6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Curved frosted white/blue translucent glass capsule
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .testTag("floating_glass_nav_capsule")
            ) {
                // Soft blue-white frosted atmospheric blur backdrop (Android 12+)
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(y = 2.dp)
                        .clip(RoundedCornerShape(36.dp))
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur(20.dp)
                            } else {
                                Modifier
                            }
                        )
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.78f),
                                    Color(0xFFC2DCF8).copy(alpha = 0.62f)
                                )
                            )
                        )
                )

                // Crisp foreground frosted white/blue capsule with subtle blue shadow & luminous border
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(36.dp),
                            ambientColor = CalmBluePrimary.copy(alpha = 0.22f),
                            spotColor = CalmBlueDeep.copy(alpha = 0.24f)
                        )
                        .clip(RoundedCornerShape(36.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    GlassCapsuleHighlight,
                                    GlassCapsuleSurface
                                )
                            )
                        )
                        .border(
                            width = 1.2.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    GlassCapsuleBorder
                                )
                            ),
                            shape = RoundedCornerShape(36.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GlassNavCapsuleItem(
                            label = labels.home,
                            selectedIcon = Icons.Rounded.Home,
                            unselectedIcon = Icons.Outlined.Home,
                            selected = selectedTab == FloatingNavTab.HOME,
                            badgeCount = 0,
                            onClick = { onSelectTab(FloatingNavTab.HOME) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bottom_nav_home")
                        )
                        GlassNavCapsuleItem(
                            label = labels.messages,
                            selectedIcon = Icons.Rounded.ChatBubble,
                            unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                            selected = selectedTab == FloatingNavTab.MESSAGES,
                            badgeCount = unreadMessagesCount,
                            onClick = { onSelectTab(FloatingNavTab.MESSAGES) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bottom_nav_messages")
                        )
                        GlassNavCapsuleItem(
                            label = labels.notifications,
                            selectedIcon = Icons.Rounded.Notifications,
                            unselectedIcon = Icons.Outlined.NotificationsNone,
                            selected = selectedTab == FloatingNavTab.NOTIFICATIONS,
                            badgeCount = unreadNotificationsCount,
                            onClick = { onSelectTab(FloatingNavTab.NOTIFICATIONS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("bottom_nav_notifications")
                        )
                    }
                }
            }

            // Right: Separate, larger circular Microphone button with rich blue surface & depth
            FloatingNavMicButton(
                isListening = isListening,
                rmsLevel = rmsLevel,
                reducedMotion = reducedMotion,
                contentDesc = micContentDescription,
                onClick = onMicClick
            )
        }
    }
}

@Composable
private fun GlassNavCapsuleItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navItemScale"
    )
    val pillColor by animateColorAsState(
        targetValue = if (selected) GlassActivePill else Color.Transparent,
        animationSpec = tween(220),
        label = "navPillBg"
    )
    val contentTint by animateColorAsState(
        targetValue = if (selected) CalmBluePrimary else SlateInkSecondary,
        animationSpec = tween(220),
        label = "navItemTint"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .scale(pressScale)
            .clip(RoundedCornerShape(30.dp))
            .background(pillColor)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = CalmBluePrimary.copy(alpha = 0.18f)),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = contentTint,
                    modifier = Modifier.size(24.dp)
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 5.dp, y = (-2).dp)
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(CalmBluePrimary)
                            .border(1.5.dp, PureCardSurface, CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                ),
                color = contentTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FloatingNavMicButton(
    isListening: Boolean,
    rmsLevel: Float,
    reducedMotion: Boolean,
    contentDesc: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "navMicPress"
    )

    val infinite = rememberInfiniteTransition(label = "navMicAura")
    val pulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.18f else 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isListening) 820 else 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "navMicPulse"
    )
    val rmsScale by animateFloatAsState(
        targetValue = if (isListening && !reducedMotion) (1f + rmsLevel * 0.1f) else 1f,
        animationSpec = spring(stiffness = 260f),
        label = "navMicRms"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(76.dp)
    ) {
        if (!reducedMotion) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .scale(pulse * rmsScale)
                    .clip(CircleShape)
                    .background(
                        if (isListening) GentleCoralError.copy(alpha = 0.22f)
                        else CalmBlueSoft.copy(alpha = 0.20f)
                    )
            )
        }

        // Rich multi-tone blue circular surface with crisp luminous edge & blue shadow
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(68.dp)
                .scale(pressScale)
                .shadow(
                    elevation = if (isListening) 18.dp else 16.dp,
                    shape = CircleShape,
                    ambientColor = (if (isListening) GentleCoralError else CalmBluePrimary).copy(alpha = 0.38f),
                    spotColor = (if (isListening) GentleCoralError else CalmBlueDeep).copy(alpha = 0.42f)
                )
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isListening) {
                            listOf(Color(0xFFD64B4B), GentleCoralError)
                        } else {
                            listOf(CalmBlueSoft, CalmBluePrimary, CalmBlueDeep)
                        }
                    )
                )
                .border(
                    width = 1.6.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.72f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true, color = Color.White.copy(alpha = 0.32f)),
                    role = Role.Button,
                    onClick = onClick
                )
                .semantics { contentDescription = contentDesc }
                .testTag("floating_nav_mic_button")
        ) {
            Icon(
                imageVector = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = null,
                tint = PureCardSurface,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
