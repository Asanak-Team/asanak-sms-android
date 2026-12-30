package com.salim.asanaksms.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AsanakLightColorScheme = lightColorScheme(
    primary = AsanakAmber,
    onPrimary = AsanakInk,
    primaryContainer = AsanakYellow,
    onPrimaryContainer = AsanakInk,
    secondary = AsanakInk,
    onSecondary = AsanakYellow,
    background = AsanakCanvas,
    onBackground = AsanakInk,
    surface = AsanakSurface,
    onSurface = AsanakInk,
    surfaceVariant = ColorTokens.SubtleSurface,
    onSurfaceVariant = AsanakMuted,
    outline = AsanakHairline
)

private object ColorTokens {
    val SubtleSurface = androidx.compose.ui.graphics.Color(0xFFF0EDE5)
}

@Composable
fun AsanakSmsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AsanakLightColorScheme,
        typography = AsanakTypography,
        content = content
    )
}
