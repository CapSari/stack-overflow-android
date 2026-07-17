package com.dvesari.stackoverflow.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dvesari.stackoverflow.presentation.components.SkeletonBlock
import com.dvesari.stackoverflow.presentation.components.SkeletonLine
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

@Composable
fun SearchResultsSkeleton(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(6) {
            QuestionCardSkeleton()
        }
    }
}

@Composable
private fun QuestionCardSkeleton() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SkeletonLine(modifier = Modifier.fillMaxWidth(0.55f), height = 16.dp)
            Spacer(modifier = Modifier.height(14.dp))
            SkeletonLine(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            SkeletonLine(modifier = Modifier.fillMaxWidth(0.4f))
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.32f)
                        .height(28.dp),
                    shape = RoundedCornerShape(50)
                )
                SkeletonBlock(
                    modifier = Modifier
                        .fillMaxWidth(0.46f)
                        .height(28.dp),
                    shape = RoundedCornerShape(50)
                )
            }
        }
    }
}

@Preview(name = "Search results skeleton (light)", showBackground = true)
@Composable
private fun SearchResultsSkeletonPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchResultsSkeleton()
    }
}

@Preview(name = "Search results skeleton (dark)", showBackground = true)
@Composable
private fun SearchResultsSkeletonDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        SearchResultsSkeleton()
    }
}
