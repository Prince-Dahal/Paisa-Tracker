package com.example.paisatracker.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = TextOnPrimary,
    primaryContainer = MintSoft,
    onPrimaryContainer = ForestPrimaryDark,
    secondary = MintAccent,
    onSecondary = TextOnPrimary,
    secondaryContainer = MintContainer,
    onSecondaryContainer = ForestPrimaryDark,
    background = CanvasBackground,
    onBackground = TextInk,
    surface = SurfaceWhite,
    onSurface = TextInk,
    surfaceVariant = MintSoft,
    onSurfaceVariant = TextMuted,
    outline = TextSubtle,
    error = ExpenseRed
)

private val DarkColorScheme = darkColorScheme(
    primary = MintAccent,
    onPrimary = ForestPrimaryDark,
    primaryContainer = ForestPrimary,
    onPrimaryContainer = MintSoft,
    secondary = MintAccent,
    onSecondary = ForestPrimaryDark,
    background = TextInk,
    onBackground = CanvasBackground,
    surface = ForestPrimaryDark,
    onSurface = CanvasBackground,
    error = ExpenseRed
)

@Composable
fun PaisaTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.statusBarColor = colorScheme.background.toArgb()
            window?.navigationBarColor = colorScheme.background.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
