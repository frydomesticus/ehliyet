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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

@Immutable
data class EhliyetimExtraColors(
    val success: Color,
    val warning: Color,
    val danger: Color,
    val cardSurface: Color,
    val subtleSurface: Color,
    val mutedText: Color,
    val frostedTabBg: Color,
    val frostedTabBorder: Color,
    val isDark: Boolean
)

val LocalEhliyetimColors = staticCompositionLocalOf {
    EhliyetimExtraColors(
        success = AppleGreen,
        warning = AppleOrange,
        danger = AppleRed,
        cardSurface = LightCard,
        subtleSurface = LightSurfaceVariant,
        mutedText = LightTextSecondary,
        frostedTabBg = Color(0xEBFFFFFF),
        frostedTabBorder = Color(0x1F000000),
        isDark = false
    )
}

private val EhliyetimLightColorScheme = lightColorScheme(
    primary = AppleBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F0FF),
    onPrimaryContainer = Color(0xFF003266),
    secondary = AppleTeal,
    onSecondary = Color.White,
    tertiary = AppleOrange,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE5E5EA),
    error = AppleRed,
    onError = Color.White
)

private val EhliyetimDarkColorScheme = darkColorScheme(
    primary = AppleBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0A2E52),
    onPrimaryContainer = Color(0xFFD0E7FF),
    secondary = AppleTeal,
    onSecondary = Color.Black,
    tertiary = AppleOrange,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCard,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    outlineVariant = Color(0xFF2C2C2E),
    error = AppleRed,
    onError = Color.White
)

private val EhliyetimShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EhliyetimTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) EhliyetimDarkColorScheme else EhliyetimLightColorScheme
    val extraColors = if (darkTheme) {
        EhliyetimExtraColors(
            success = AppleGreen,
            warning = AppleOrange,
            danger = AppleRed,
            cardSurface = DarkCard,
            subtleSurface = DarkSurfaceVariant,
            mutedText = DarkTextSecondary,
            frostedTabBg = Color(0xE01C1C1E),
            frostedTabBorder = Color(0x28FFFFFF),
            isDark = true
        )
    } else {
        EhliyetimExtraColors(
            success = AppleGreen,
            warning = AppleOrange,
            danger = AppleRed,
            cardSurface = LightCard,
            subtleSurface = LightSurfaceVariant,
            mutedText = LightTextSecondary,
            frostedTabBg = Color(0xE8FFFFFF),
            frostedTabBorder = Color(0x18000000),
            isDark = false
        )
    }

    CompositionLocalProvider(LocalEhliyetimColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = EhliyetimTypography,
            shapes = EhliyetimShapes,
            content = content
        )
    }
}
