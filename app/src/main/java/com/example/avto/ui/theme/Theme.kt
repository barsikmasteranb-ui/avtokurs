package com.example.autosalon.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

// Светлая палитра: индиго и фиолетовый акценты, тёмно-синие панели
val Indigo = Color(0xFF4F6BFF)
val Violet = Color(0xFF9B87F5)
val Navy = Color(0xFF262F6B)
val Bg = Color(0xFFF3F5FB)
val Surface = Color(0xFFF8FAFE)
val Ink = Color(0xFF1D2342)
val Muted = Color(0xFF8A93B2)
val Line = Color(0xFFDDE3F0)
val Coral = Color(0xFFE5484D)
val Green = Color(0xFF2E9E6F)
val Amber = Color(0xFFF59E0B)

val Mono = FontFamily.Monospace
val CardGradient = Brush.linearGradient(listOf(Color(0xFF5B6CFF), Color(0xFFA48BFF)))

private val Scheme = lightColorScheme(
    primary = Indigo, onPrimary = Color.White, secondary = Violet, onSecondary = Color.White,
    background = Bg, onBackground = Ink, surface = Color.White, onSurface = Ink,
    surfaceVariant = Surface, onSurfaceVariant = Muted, outline = Line, error = Coral,
    primaryContainer = Color(0xFFE6EAFF), onPrimaryContainer = Indigo,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color.White, surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White, surfaceContainerHighest = Surface
)

@Composable
fun AutoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme) {
        CompositionLocalProvider(LocalContentColor provides Ink, content = content)
    }
}
