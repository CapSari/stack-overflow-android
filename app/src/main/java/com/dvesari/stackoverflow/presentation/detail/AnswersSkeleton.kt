package com.dvesari.stackoverflow.presentation.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dvesari.stackoverflow.presentation.components.SkeletonBlock
import com.dvesari.stackoverflow.presentation.components.SkeletonLine
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun AnswersSkeleton(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        repeat(3) {
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            AnswerListItemSkeleton()
        }
    }
}

@Composable
private fun AnswerListItemSkeleton() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(56.dp)
        ) {
            SkeletonLine(modifier = Modifier.width(24.dp), height = 18.dp)
            Spacer(modifier = Modifier.size(4.dp))
            SkeletonLine(modifier = Modifier.width(32.dp), height = 10.dp)
        }

        Column(modifier = Modifier.padding(start = 12.dp).fillMaxWidth()) {
            SkeletonLine(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.size(6.dp))
            SkeletonLine(modifier = Modifier.fillMaxWidth(0.9f))
            Spacer(modifier = Modifier.size(6.dp))
            SkeletonLine(modifier = Modifier.fillMaxWidth(0.6f))
            Spacer(modifier = Modifier.size(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                SkeletonBlock(modifier = Modifier.size(18.dp), shape = CircleShape)
                Spacer(modifier = Modifier.size(6.dp))
                SkeletonLine(modifier = Modifier.width(90.dp), height = 11.dp)
            }
        }
    }
}

@Preview(name = "Answers skeleton (light)", showBackground = true)
@Composable
private fun AnswersSkeletonPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        AnswersSkeleton()
    }
}

@Preview(name = "Answers skeleton (dark)", showBackground = true)
@Composable
private fun AnswersSkeletonDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        AnswersSkeleton()
    }
}
