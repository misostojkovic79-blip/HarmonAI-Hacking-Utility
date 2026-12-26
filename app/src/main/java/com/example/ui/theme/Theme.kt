package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = BlickRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD9),
    onPrimaryContainer = Color(0xFF410004),
    secondary = TwentyMinBlue,
    onSecondary = Color.White,
    secondaryContainer = TwentyMinSkyTint,
    onSecondaryContainer = TwentyMinNavy,
    tertiary = AccentEmerald,
    onTertiary = Color.White,
    background = StudioBackgroundLight,
    onBackground = StudioInkLight,
    surface = StudioSurfaceLight,
    onSurface = StudioInkLight,
    surfaceVariant = StudioSurfaceVariantLight,
    onSurfaceVariant = StudioMutedLight,
    outline = StudioOutlineLight,
    outlineVariant = Color(0xFFE4E7EC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF4D5A),
    onPrimary = Color(0xFF2D0004),
    primaryContainer = Color(0xFF6B000C),
    onPrimaryContainer = Color(0xFFFFDAD9),
    secondary = Color(0xFF6BA6FF),
    onSecondary = Color(0xFF002454),
    secondaryContainer = Color(0xFF10376E),
    onSecondaryContainer = Color(0xFFD6E4FF),
    tertiary = Color(0xFF4FD1AC),
    onTertiary = Color(0xFF003829),
    background = StudioBackgroundDark,
    onBackground = StudioInkDark,
    surface = StudioSurfaceDark,
    onSurface = StudioInkDark,
    surfaceVariant = StudioSurfaceVariantDark,
    onSurfaceVariant = StudioMutedDark,
    outline = StudioOutlineDark,
    outlineVariant = Color(0xFF252A34)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TitelseiteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
