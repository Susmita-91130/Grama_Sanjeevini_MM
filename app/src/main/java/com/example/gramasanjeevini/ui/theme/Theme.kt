package com.example.gramasanjeevini.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF256D3C),
    onPrimary = Color.White,
    secondary = Color(0xFF33658A),
    tertiary = Color(0xFF8A5A44),
    error = Color(0xFFB3261E),
    surface = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8F5),
    outline = Color(0xFF76786F)
)

@Composable
fun GramaSanjeeviniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        content = content
    )
}
