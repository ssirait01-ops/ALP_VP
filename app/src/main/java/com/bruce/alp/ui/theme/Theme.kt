package com.bruce.alp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Lime,
    onPrimary = Color(0xFF151A00),
    primaryContainer = LimeContainer,
    onPrimaryContainer = Color(0xFFE7F9B5),
    secondary = BurntOrange,
    onSecondary = Color(0xFF2A0D00),
    secondaryContainer = Color(0xFF4A1D08),
    onSecondaryContainer = Color(0xFFFFDBCC),
    tertiary = Lime,
    onTertiary = Color(0xFF151A00),
    background = Ink,
    onBackground = InkOnSurface,
    surface = InkSurface,
    onSurface = InkOnSurface,
    surfaceVariant = InkSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = InkSurface,
    surfaceContainer = InkSurfaceVariant,
    surfaceContainerHigh = InkSurfaceVariant,
    outline = InkOutline,
    outlineVariant = Color(0xFF282C33),
    error = ErrorRedDark,
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

private val LightColorScheme = lightColorScheme(
    primary = LimeDark,
    onPrimary = Color.White,
    primaryContainer = LimeContainerLight,
    onPrimaryContainer = Color(0xFF1A2400),
    secondary = BurntOrangeDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBCC),
    onSecondaryContainer = Color(0xFF3A1200),
    tertiary = LimeDark,
    onTertiary = Color.White,
    background = Paper,
    onBackground = PaperOnSurface,
    surface = PaperSurface,
    onSurface = PaperOnSurface,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = PaperMuted,
    surfaceContainerLow = Color(0xFFF1F3EC),
    surfaceContainer = PaperSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE5E8DE),
    outline = PaperOutline,
    outlineVariant = Color(0xFFD5D9CE),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

/**
 * Tema aplikasi. Dynamic color sengaja dimatikan supaya warna brand
 * (lime + burnt orange) tetap konsisten di semua perangkat.
 */
@Composable
fun ALPTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content,
    )
}
