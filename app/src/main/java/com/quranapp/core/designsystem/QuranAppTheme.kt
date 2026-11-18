package com.quranapp.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF557A61),
    onPrimary = Color.White,
    secondary = Color(0xFFB28B4D),
    background = Color(0xFFFAF8F3),
    surface = Color(0xFFFFFCF7)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C9AE),
    onPrimary = Color(0xFF16351F),
    secondary = Color(0xFFD8B978),
    background = Color(0xFF0F1C16),
    surface = Color(0xFF17271F)
)

@Composable
fun QuranAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

