package com.dvesari.stackoverflow.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.domain.model.ThemeMode
import com.dvesari.stackoverflow.presentation.components.EmptyResultsState
import com.dvesari.stackoverflow.presentation.components.ErrorState
import com.dvesari.stackoverflow.presentation.components.NoNetworkDialog
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme
import com.dvesari.stackoverflow.presentation.theme.ThemeViewModel
import com.dvesari.stackoverflow.presentation.theme.resolveDarkTheme

@Composable
fun SearchScreen(
    onQuestionClick: (Question) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val themeMode by themeViewModel.themeMode.collectAsState()
    val searchHistory by viewModel.searchHistory.collectAsState()

    SearchScreenContent(
        uiState = uiState,
        isConnected = isConnected,
        isDarkTheme = themeMode.resolveDarkTheme(),
        searchHistory = searchHistory,
        onQueryChange = viewModel::onQueryChange,
        onSearch = viewModel::onSearchTriggered,
        onQuestionClick = onQuestionClick,
        onThemeModeChange = themeViewModel::setThemeMode,
        onHistoryItemClick = viewModel::onHistoryItemSelected,
        onRemoveHistoryItem = viewModel::onRemoveHistoryItem,
        onClearHistory = viewModel::onClearHistory
    )
}

@Composable
private fun SearchScreenContent(
    uiState: SearchUiState,
    isConnected: Boolean,
    isDarkTheme: Boolean,
    searchHistory: List<SearchHistoryItem>,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onQuestionClick: (Question) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onHistoryItemClick: (SearchHistoryItem) -> Unit,
    onRemoveHistoryItem: (SearchHistoryItem) -> Unit,
    onClearHistory: () -> Unit
) {
    var showNoNetworkDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isConnected) {
        if (!isConnected) showNoNetworkDialog = true
    }

    Scaffold(
        topBar = {
            SearchTopBar(
                query = uiState.query,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                isDarkTheme = isDarkTheme,
                onThemeModeChange = onThemeModeChange
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> SearchResultsSkeleton()
                uiState.errorMessage != null -> ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onSearch
                )
                uiState.hasSearched && uiState.questions.isEmpty() -> EmptyResultsState(query = uiState.query)
                uiState.questions.isNotEmpty() -> QuestionList(
                    questions = uiState.questions,
                    onQuestionClick = onQuestionClick
                )
                else -> SearchHeroEmptyState(
                    searchHistory = searchHistory,
                    onQuickSuggestionClick = { suggestion ->
                        onQueryChange(suggestion)
                        onSearch()
                    },
                    onHistoryItemClick = onHistoryItemClick,
                    onRemoveHistoryItem = onRemoveHistoryItem,
                    onClearHistory = onClearHistory
                )
            }
        }
    }

    if (showNoNetworkDialog && !isConnected) {
        NoNetworkDialog(onDismiss = { showNoNetworkDialog = false })
    }
}

@Composable
private fun QuestionList(
    questions: List<Question>,
    onQuestionClick: (Question) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(questions, key = { it.questionId }) { question ->
            QuestionCard(
                question = question,
                onClick = { onQuestionClick(question) }
            )
        }
    }
}

// region Previews

private fun previewQuestion(id: Long) = Question(
    questionId = id,
    title = "How can I prevent N+1 query issues in GraphQL while preserving field-level authorization?",
    bodyHtml = "<p>I am building a GraphQL API where organizations contain many users, and...</p>",
    tags = listOf("graphql"),
    owner = Owner(displayName = "Tamanash Chakraborty", profileImageUrl = null, reputation = 2382),
    isAnswered = id % 2 == 0L,
    answerCount = 1,
    score = 0,
    viewCount = 46,
    creationDateEpochSeconds = 1_782_000_000L,
    link = "https://stackoverflow.com/q/$id"
)

private val previewUiState = SearchUiState(
    query = "graphql",
    isLoading = false,
    hasSearched = true,
    questions = (1..5L).map { previewQuestion(it) }
)

private val previewHistory = listOf(
    SearchHistoryItem(1L, "graphql n+1 query", 0L),
    SearchHistoryItem(2L, "apollo server typescript", 0L)
)

@Preview(name = "Search — results (light)", showBackground = true)
@Composable
private fun SearchScreenResultsPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchScreenContent(
            uiState = previewUiState,
            isConnected = true,
            isDarkTheme = false,
            searchHistory = previewHistory,
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Search — results (dark)", showBackground = true)
@Composable
private fun SearchScreenResultsDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        SearchScreenContent(
            uiState = previewUiState,
            isConnected = true,
            isDarkTheme = true,
            searchHistory = previewHistory,
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Search — empty hint with history", showBackground = true, heightDp = 1000)
@Composable
private fun SearchScreenHintPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchScreenContent(
            uiState = SearchUiState(),
            isConnected = true,
            isDarkTheme = false,
            searchHistory = previewHistory,
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Search — no results", showBackground = true)
@Composable
private fun SearchScreenEmptyPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchScreenContent(
            uiState = SearchUiState(query = "asdkfjhalksdjfh", hasSearched = true),
            isConnected = true,
            isDarkTheme = false,
            searchHistory = emptyList(),
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Search — loading", showBackground = true)
@Composable
private fun SearchScreenLoadingPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchScreenContent(
            uiState = SearchUiState(query = "kotlin", isLoading = true),
            isConnected = true,
            isDarkTheme = false,
            searchHistory = emptyList(),
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

@Preview(name = "Search — error", showBackground = true)
@Composable
private fun SearchScreenErrorPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        SearchScreenContent(
            uiState = SearchUiState(
                query = "kotlin",
                hasSearched = true,
                errorMessage = "No internet connection. Please check your network and try again."
            ),
            isConnected = false,
            isDarkTheme = false,
            searchHistory = emptyList(),
            onQueryChange = {},
            onSearch = {},
            onQuestionClick = {},
            onThemeModeChange = {},
            onHistoryItemClick = {},
            onRemoveHistoryItem = {},
            onClearHistory = {}
        )
    }
}

// endregion
