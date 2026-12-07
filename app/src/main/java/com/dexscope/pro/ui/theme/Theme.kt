package com.dexscope.pro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DexDark = darkColorScheme(
    primary = Color(0xFF32D5E7),
    onPrimary = Color(0xFF00363D),
    secondary = Color(0xFFFFB454),
    background = Color(0xFF0B1020),
    surface = Color(0xFF151D32),
    onBackground = Color(0xFFF3F5FF),
    onSurface = Color(0xFFF3F5FF)
)

private val DexLight = lightColorScheme(
    primary = Color(0xFF006874),
    secondary = Color(0xFF815500)
)

@Composable
fun DexScopeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DexDark else DexLight, content = content)
}
