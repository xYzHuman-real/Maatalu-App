package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CalmBlueDeep
import com.example.ui.theme.CalmBluePrimary
import com.example.ui.theme.CalmBlueSoft
import com.example.ui.theme.DeepInkPrimary
import com.example.ui.theme.FrauncesFontFamily
import com.example.ui.theme.IcyBlueTopWash
import com.example.ui.theme.PureCardSurface
import com.example.ui.theme.SoftBlueBorder
import com.example.ui.theme.SoftBlueContainer
import com.example.ui.theme.WarmWhiteBackground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Minimalist Blue & White animated Splash Screen showing ONLY the letter "M"
 * and the localized tagline "Your phone, in your language."
 */
@Composable
fun SplashScreen(
    tagline: String,
    readyToAdvance: Boolean,
    reducedMotion: Boolean = false,
    onFinished: () -> Unit
) {
    val emblemScale = remember { Animatable(if (reducedMotion) 1f else 0.84f) }
    val emblemAlpha = remember { Animatable(0f) }
    val haloScale = remember { Animatable(if (reducedMotion) 1f else 0.72f) }
    val taglineAlpha = remember { Animatable(0f) }
    val taglineOffsetY = remember { Animatable(if (reducedMotion) 0f else 14f) }

    LaunchedEffect(Unit) {
        launch {
            emblemAlpha.animateTo(1f, animationSpec = tween(520, easing = FastOutSlowInEasing))
        }
        if (!reducedMotion) {
            launch {
                emblemScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }
            launch {
                haloScale.animateTo(
                    targetValue = 1.07f,
                    animationSpec = tween(1200, easing = FastOutSlowInEasing)
                )
            }
        }
        delay(if (reducedMotion) 160 else 320)
        launch {
            taglineAlpha.animateTo(1f, animationSpec = tween(560, easing = FastOutSlowInEasing))
        }
        if (!reducedMotion) {
            launch {
                taglineOffsetY.animateTo(0f, animationSpec = tween(560, easing = FastOutSlowInEasing))
            }
        }
    }

    LaunchedEffect(readyToAdvance) {
        if (readyToAdvance) {
            delay(1800)
            onFinished()
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        IcyBlueTopWash,
                        WarmWhiteBackground,
                        SoftBlueContainer.copy(alpha = 0.55f)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (readyToAdvance) onFinished() }
            )
            .padding(32.dp)
            .testTag("splash_screen")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                // Soft sky-blue concentric outer halo
                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .scale(haloScale.value)
                        .alpha(emblemAlpha.value * 0.78f)
                        .clip(CircleShape)
                        .border(1.2.dp, SoftBlueBorder, CircleShape)
                        .background(PureCardSurface.copy(alpha = 0.55f))
                )

                // Sculpted medium-to-deep blue monogram tile
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(116.dp)
                        .scale(emblemScale.value)
                        .alpha(emblemAlpha.value)
                        .shadow(
                            elevation = 20.dp,
                            shape = RoundedCornerShape(32.dp),
                            ambientColor = CalmBluePrimary.copy(alpha = 0.30f),
                            spotColor = CalmBlueDeep.copy(alpha = 0.34f)
                        )
                        .clip(RoundedCornerShape(32.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(CalmBlueSoft, CalmBluePrimary, CalmBlueDeep)
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.65f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .testTag("splash_letter_m")
                ) {
                    Text(
                        text = "M",
                        fontFamily = FrauncesFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 62.sp,
                        color = PureCardSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = tagline,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepInkPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .offset(y = taglineOffsetY.value.dp)
                    .alpha(taglineAlpha.value)
                    .testTag("splash_tagline")
            )
        }
    }
}
