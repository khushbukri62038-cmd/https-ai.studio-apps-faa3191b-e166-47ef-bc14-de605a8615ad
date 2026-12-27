package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightAcademyColors = lightColorScheme(
    primary = AcademyBlue,
    onPrimary = PureWhite,
    primaryContainer = AcademyIceContainer,
    onPrimaryContainer = AcademyOnIce,
    secondary = AcademyBlueMid,
    onSecondary = PureWhite,
    secondaryContainer = AcademySkySurface,
    onSecondaryContainer = AcademyOnIce,
    tertiary = AcademicGold,
    onTertiary = InkPrimary,
    tertiaryContainer = AcademicGoldContainer,
    onTertiaryContainer = AcademicGoldOnContainer,
    background = SoftCanvas,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceVariantBlue,
    onSurfaceVariant = InkSecondary,
    outline = BorderOutline,
    outlineVariant = BorderOutlineLight,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorRedContainer,
    onErrorContainer = ErrorRed,
)

private val DarkAcademyColors = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkBlueContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = AcademyBlueLight,
    onSecondary = PureWhite,
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = AcademicGold,
    onTertiary = InkPrimary,
    tertiaryContainer = AcademicGoldOnContainer,
    onTertiaryContainer = AcademicGoldContainer,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
    error = ErrorRed,
    onError = PureWhite,
)

val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun KhushbuAcademyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkAcademyColors else LightAcademyColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AcademyTypography,
        shapes = AcademyShapes,
        content = content
    )
}
