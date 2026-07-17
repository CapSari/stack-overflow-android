package com.dvesari.stackoverflow.presentation.search

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dvesari.stackoverflow.domain.model.ThemeMode
import com.dvesari.stackoverflow.presentation.theme.SoOrange
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun ThemeSegmentedToggle(
    isDark: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    Switch(
        checked = isDark,
        onCheckedChange = { checked ->
            onThemeModeChange(if (checked) ThemeMode.DARK else ThemeMode.LIGHT)
        },
        thumbContent = {
            Icon(
                imageVector = if (isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                contentDescription = if (isDark) "Dark mode" else "Light mode",
                modifier = Modifier.size(16.dp)
            )
        },
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = SoOrange,
            checkedIconColor = SoOrange,
            uncheckedThumbColor = SoOrange,
            uncheckedTrackColor = SoOrange.copy(alpha = 0.2f),
            uncheckedIconColor = Color.White,
            uncheckedBorderColor = Color.Transparent,
            checkedBorderColor = Color.Transparent
        )
    )
}

@Preview(name = "Theme toggle — light", showBackground = true)
@Composable
private fun ThemeSegmentedToggleLightPreview() {
    StackOverflowSearchTheme {
        ThemeSegmentedToggle(isDark = false, onThemeModeChange = {})
    }
}

@Preview(name = "Theme toggle — dark", showBackground = true)
@Composable
private fun ThemeSegmentedToggleDarkPreview() {
    StackOverflowSearchTheme {
        ThemeSegmentedToggle(isDark = true, onThemeModeChange = {})
    }
}
