package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

@Immutable
data class ArsamExtraColors(
    val isDark: Boolean,
    val bgBrush: Brush,
    val cardBorder: Color,
    val glassCard: Color,
    val mintAccent: Color,
    val mintCardBg: Color,
    val lavenderCardBg: Color,
    val bottomBarBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val tileBlueTint: Color,
    val tileGreenTint: Color,
    val tilePurpleTint: Color,
    val tileOrangeTint: Color,
    val tileCyanTint: Color,
    val badgeRed: Color,
    val heroOverlayFade: Color,
)

private val LightExtraColors = ArsamExtraColors(
    isDark = false,
    bgBrush = Brush.verticalGradient(listOf(LightBgTop, Color(0xFFF1F5FE), LightBgBottom)),
    cardBorder = LightCardBorder,
    glassCard = Color(0xF5FFFFFF),
    mintAccent = ArsamMint,
    mintCardBg = ArsamMintSoftLight,
    lavenderCardBg = ArsamLavenderSoftLight,
    bottomBarBg = Color(0xF7FFFFFF),
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    tileBlueTint = Color(0xFFE8F1FF),
    tileGreenTint = Color(0xFFE0F8EF),
    tilePurpleTint = Color(0xFFEEE8FF),
    tileOrangeTint = Color(0xFFFFF0E2),
    tileCyanTint = Color(0xFFE0F6FC),
    badgeRed = ArsamRose,
    heroOverlayFade = Color(0xFFF1F5FE),
)

private val DarkExtraColors = ArsamExtraColors(
    isDark = true,
    bgBrush = Brush.verticalGradient(listOf(DarkBgTop, DarkBgMid, DarkBgBottom)),
    cardBorder = DarkCardBorder,
    glassCard = Color(0xEB12213B),
    mintAccent = ArsamMintBright,
    mintCardBg = ArsamMintSoftDark,
    lavenderCardBg = ArsamLavenderSoftDark,
    bottomBarBg = Color(0xF50C1830),
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    tileBlueTint = Color(0xFF15294A),
    tileGreenTint = Color(0xFF103138),
    tilePurpleTint = Color(0xFF202247),
    tileOrangeTint = Color(0xFF2F2420),
    tileCyanTint = Color(0xFF102E44),
    badgeRed = Color(0xFFFF4D6D),
    heroOverlayFade = DarkBgTop,
)

val LocalArsamColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = ArsamBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E8FF),
    onPrimaryContainer = Color(0xFF0A2A66),
    secondary = ArsamMint,
    onSecondary = Color.White,
    secondaryContainer = ArsamMintSoftLight,
    onSecondaryContainer = Color(0xFF0A4735),
    tertiary = ArsamPurple,
    onTertiary = Color.White,
    tertiaryContainer = ArsamLavenderSoftLight,
    onTertiaryContainer = Color(0xFF2D166B),
    background = LightBgBottom,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightCardBorder,
    error = ArsamRose,
    onError = Color.White,
)

private val DarkColorScheme = darkColorScheme(
    primary = ArsamBlueGlow,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF153670),
    onPrimaryContainer = Color(0xFFD9E8FF),
    secondary = ArsamMintBright,
    onSecondary = Color(0xFF042B1E),
    secondaryContainer = ArsamMintSoftDark,
    onSecondaryContainer = Color(0xFFAAF5DA),
    tertiary = Color(0xFF9C7AFF),
    onTertiary = Color.White,
    tertiaryContainer = ArsamLavenderSoftDark,
    onTertiaryContainer = Color(0xFFE3D8FF),
    background = DarkBgBottom,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkCardBorder,
    error = Color(0xFFFF6B86),
    onError = Color(0xFF3E0013),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun KafinetArsamTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    easyMode: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors
    val baseDensity = androidx.compose.ui.platform.LocalDensity.current
    val effectiveDensity = if (easyMode) {
        androidx.compose.ui.unit.Density(
            density = baseDensity.density,
            fontScale = (baseDensity.fontScale * 1.16f).coerceAtMost(1.45f),
        )
    } else {
        baseDensity
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalArsamColors provides extraColors,
        androidx.compose.ui.platform.LocalDensity provides effectiveDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object ArsamTheme {
    val colors: ArsamExtraColors
        @Composable get() = LocalArsamColors.current
}
