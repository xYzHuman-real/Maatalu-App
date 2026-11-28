package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MaataluColorScheme = lightColorScheme(
    primary = CalmBluePrimary,
    onPrimary = PureCardSurface,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = CalmBlueDeep,
    secondary = SageSuccess,
    onSecondary = PureCardSurface,
    secondaryContainer = SageSuccessContainer,
    onSecondaryContainer = SageSuccess,
    tertiary = WarmAmber,
    onTertiary = PureCardSurface,
    tertiaryContainer = WarmAmberContainer,
    onTertiaryContainer = WarmAmber,
    background = WarmWhiteBackground,
    onBackground = DeepInkPrimary,
    surface = PureCardSurface,
    onSurface = DeepInkPrimary,
    surfaceVariant = WarmSandSurface,
    onSurfaceVariant = SlateInkSecondary,
    surfaceContainerLowest = PureCardSurface,
    surfaceContainerLow = WarmWhiteBackground,
    surfaceContainer = WarmSandSurface,
    surfaceContainerHigh = WarmSandContainer,
    outline = HairlineOutline,
    outlineVariant = SoftBlueBorder,
    error = GentleCoralError,
    onError = PureCardSurface,
    errorContainer = GentleCoralContainer,
    onErrorContainer = GentleCoralError
)

val MaataluShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun MaataluTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MaataluColorScheme,
        typography = MaataluTypography,
        shapes = MaataluShapes,
        content = content
    )
}
