package com.dvesari.stackoverflow.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dvesari.stackoverflow.presentation.theme.SoOrange
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun TagChip(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        style = MaterialTheme.typography.labelMedium,
        textAlign = TextAlign.Center,
        modifier = modifier
            .background(color = SoOrange, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    )
}

@Preview(name = "Tag chip", showBackground = true)
@Composable
private fun TagChipPreview() {
    StackOverflowSearchTheme {
        Surface {
            Row(modifier = Modifier.padding(16.dp)) {
                TagChip(text = "Android")
            }
        }
    }
}
