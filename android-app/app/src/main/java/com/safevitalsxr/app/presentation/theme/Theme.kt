package com.safevitalsxr.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkSlateBg = Color(0xC80C101B) // Translucent deep slate
val SurfaceGlass = Color(0x32FFFFFF) // Frosted glass overlay
val PrimaryTeal = Color(0xFF0D9488) // Safe Calm Teal
val SecondaryTeal = Color(0xFF0F766E)
val AlertAmber = Color(0xFFD97706)
val CriticalCrimson = Color(0xFFDC2626)
val TextLight = Color(0xFFF8FAFC)
val TextMuted = Color(0xFF94A3B8)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryTeal,
    secondary = SecondaryTeal,
    background = Color(0xFF0C101B),
    surface = Color(0xFF1E293B),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextLight,
    onSurface = TextLight
)

@Composable
fun SafeVitalsXRTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
