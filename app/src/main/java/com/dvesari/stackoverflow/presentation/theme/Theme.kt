package com.dvesari.stackoverflow.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.dvesari.stackoverflow.domain.model.ThemeMode

private val LightColors = lightColorScheme(
    primary = SoOrange,
    onPrimary = Color.White,
    secondary = SoLinkBlue,
    background = SoPageBackgroundLight,
    surface = SoCardBackgroundLight,
    surfaceVariant = SoSurfaceVariantLight,
    onBackground = SoTextPrimary,
    onSurface = SoTextPrimary,
    error = Color(0xFFC62828)
)

private val DarkColors = darkColorScheme(
    primary = SoOrange,
    onPrimary = Color.White,
    secondary = SoLinkBlue,
    background = SoPageBackgroundDark,
    surface = SoCardBackgroundDark,
    surfaceVariant = SoSurfaceVariantDark,
    onBackground = Color(0xFFE6E8EA),
    onSurface = Color(0xFFE6E8EA),
    error = Color(0xFFEF9A9A)
)

@Composable
fun StackOverflowSearchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun ThemeMode.resolveDarkTheme(): Boolean = when (this) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}
