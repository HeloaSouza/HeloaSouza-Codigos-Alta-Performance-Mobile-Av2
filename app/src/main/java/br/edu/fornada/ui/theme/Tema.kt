package br.edu.fornada.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CoresClaras = lightColorScheme(
    primary = Color(0xFF8A4B22),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDCC2),
    onPrimaryContainer = Color(0xFF311300),
    secondary = Color(0xFF6F5B40),
    secondaryContainer = Color(0xFFF9DEBC),
    onSecondaryContainer = Color(0xFF271904),
    background = Color(0xFFFFF8F3),
    surface = Color(0xFFFFF8F3),
    surfaceVariant = Color(0xFFF3E4D8),
    surfaceContainer = Color(0xFFFAECE0),
    surfaceContainerHighest = Color(0xFFF2E2D4)
)

private val CoresEscuras = darkColorScheme(
    primary = Color(0xFFFFB783),
    onPrimary = Color(0xFF4F2500),
    primaryContainer = Color(0xFF6E350D),
    onPrimaryContainer = Color(0xFFFFDCC2),
    secondary = Color(0xFFDCC3A1),
    background = Color(0xFF19120D),
    surface = Color(0xFF19120D)
)

@Composable
fun FornadaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) CoresEscuras else CoresClaras,
        content = content
    )
}
