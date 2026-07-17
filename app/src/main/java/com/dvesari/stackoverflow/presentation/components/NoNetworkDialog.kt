package com.dvesari.stackoverflow.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun NoNetworkDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.CloudOff, contentDescription = null) },
        title = { Text("No Internet Connection") },
        text = {
            Text(
                "You're offline. Please check your Wi-Fi or mobile data connection and try again.",
                modifier = Modifier.padding(top = 4.dp)
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = MaterialTheme.colorScheme.primary)
            }
        }
    )
}

@Preview(name = "No network dialog (light)", showBackground = true)
@Composable
private fun NoNetworkDialogPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        NoNetworkDialog(onDismiss = {})
    }
}

@Preview(name = "No network dialog (dark)", showBackground = true)
@Composable
private fun NoNetworkDialogDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        NoNetworkDialog(onDismiss = {})
    }
}
