package com.thebridge.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BridgeColors = darkColorScheme(
    primary = Color(0xFFD4A24C),
    background = Color(0xFF141210),
    surface = Color(0xFF1E1B18),
    onPrimary = Color(0xFF141210),
    onBackground = Color(0xFFF5EFE6),
    onSurface = Color(0xFFF5EFE6),
)

@Composable
fun BridgeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BridgeColors, content = content)
}
