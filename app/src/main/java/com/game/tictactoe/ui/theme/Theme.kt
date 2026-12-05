package com.game.tictactoe.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorScheme = darkColorScheme(
    primary = Sky,
    secondary = Violet,
    tertiary = Pink,
    background = Night,
    surface = DialogSurface,
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
)

/** The game always uses its own dark, colourful look. */
@Composable
fun TicTacToeTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, typography = Typography, content = content)
}
