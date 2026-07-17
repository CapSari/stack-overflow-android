package com.dvesari.stackoverflow.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.presentation.theme.SoOrange
import com.dvesari.stackoverflow.presentation.theme.SoOrangeTint
import com.dvesari.stackoverflow.presentation.theme.SoTextSecondary
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme

private val QUICK_SUGGESTIONS = listOf("JavaScript", "Python", "GraphQL", "React")
private val HORIZONTAL_PAGE_PADDING = 20.dp

@Composable
fun SearchHeroEmptyState(
    searchHistory: List<SearchHistoryItem>,
    onQuickSuggestionClick: (String) -> Unit,
    onHistoryItemClick: (SearchHistoryItem) -> Unit,
    onRemoveHistoryItem: (SearchHistoryItem) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(SoOrangeTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = SoOrange,
                modifier = Modifier.size(32.dp)
            )
        }

        Spacer(modifier = Modifier.size(20.dp))
        Text(
            text = "Find your answer",
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = HORIZONTAL_PAGE_PADDING)
        )

        Spacer(modifier = Modifier.size(10.dp))
        Text(
            text = "Search by keyword, error message, or library — millions of dev questions, one tap away.",
            color = SoTextSecondary,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = HORIZONTAL_PAGE_PADDING)
        )

        Spacer(modifier = Modifier.size(20.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = HORIZONTAL_PAGE_PADDING),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(QUICK_SUGGESTIONS) { suggestion ->
                QuickSuggestionChip(text = suggestion, onClick = { onQuickSuggestionClick(suggestion) })
            }
        }

        if (searchHistory.isNotEmpty()) {
            Spacer(modifier = Modifier.size(24.dp))
            RecentSearchesCard(
                items = searchHistory,
                onItemClick = onHistoryItemClick,
                onRemoveItem = onRemoveHistoryItem,
                onClear = onClearHistory,
                modifier = Modifier.padding(horizontal = HORIZONTAL_PAGE_PADDING)
            )
        }
    }
}

@Composable
private fun QuickSuggestionChip(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun RecentSearchesCard(
    items: List<SearchHistoryItem>,
    onItemClick: (SearchHistoryItem) -> Unit,
    onRemoveItem: (SearchHistoryItem) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RECENT SEARCHES",
                    color = SoTextSecondary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "Clear",
                    color = SoOrange,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onClear)
                )
            }

            items.forEachIndexed { index, item ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                }
                HistoryRow(item = item, onClick = { onItemClick(item) }, onRemove = { onRemoveItem(item) })
            }
        }
    }
}

@Composable
private fun HistoryRow(
    item: SearchHistoryItem,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Schedule,
                contentDescription = null,
                tint = SoTextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = item.query,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Remove from history",
                tint = SoTextSecondary.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// region Previews

private val previewHistory = listOf(
    SearchHistoryItem(1L, "graphql n+1 query", 0L),
    SearchHistoryItem(2L, "apollo server typescript", 0L),
    SearchHistoryItem(3L, "react useEffect cleanup", 0L),
    SearchHistoryItem(4L, "webstorm graphql plugin", 0L)
)

@Preview(name = "Hero — with history (light)", showBackground = true, heightDp = 1000)
@Composable
private fun SearchHeroEmptyStatePreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchHeroEmptyState(
            searchHistory = previewHistory,
            onQuickSuggestionClick = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Hero — with history (dark)", showBackground = true, heightDp = 1000)
@Composable
private fun SearchHeroEmptyStateDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        SearchHeroEmptyState(
            searchHistory = previewHistory,
            onQuickSuggestionClick = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Hero — no history", showBackground = true)
@Composable
private fun SearchHeroEmptyStateNoHistoryPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchHeroEmptyState(
            searchHistory = emptyList(),
            onQuickSuggestionClick = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

// endregion
