package com.dvesari.stackoverflow.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.presentation.components.ErrorState
import com.dvesari.stackoverflow.presentation.components.HtmlBody
import com.dvesari.stackoverflow.presentation.components.NoNetworkDialog
import com.dvesari.stackoverflow.presentation.components.TagChip
import com.dvesari.stackoverflow.presentation.theme.SoOrange
import com.dvesari.stackoverflow.presentation.theme.SoTextSecondary
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme
import com.dvesari.stackoverflow.util.DateFormatter

private val HORIZONTAL_PAGE_PADDING = 16.dp

@Composable
fun DetailScreen(
    onBack: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()

    DetailScreenContent(
        uiState = uiState,
        isConnected = isConnected,
        onSortOrderChange = viewModel::onSortOrderChange,
        onRetry = viewModel::loadAnswers,
        onBack = onBack
    )
}

@Composable
private fun DetailScreenContent(
    uiState: DetailUiState,
    isConnected: Boolean,
    onSortOrderChange: (AnswerSortOrder) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    var showNoNetworkDialog by remember { mutableStateOf(!isConnected) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("More Info", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoadingAnswers && uiState.answers.isEmpty() && uiState.errorMessage == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = HORIZONTAL_PAGE_PADDING, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuestionCard(question = uiState.question)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 1.dp
                        ) {
                            AnswersSkeleton()
                        }
                    }
                }
                uiState.errorMessage != null && uiState.answers.isEmpty() -> {
                    Column(modifier = Modifier.padding(horizontal = HORIZONTAL_PAGE_PADDING, vertical = 12.dp)) {
                        QuestionCard(question = uiState.question)
                    }
                    ErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRetry
                    )
                }
                else -> DetailContent(
                    uiState = uiState,
                    onSortOrderChange = onSortOrderChange
                )
            }
        }
    }

    if (showNoNetworkDialog && !isConnected) {
        NoNetworkDialog(onDismiss = { showNoNetworkDialog = false })
    }
}

@Composable
private fun DetailContent(
    uiState: DetailUiState,
    onSortOrderChange: (AnswerSortOrder) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = HORIZONTAL_PAGE_PADDING, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { QuestionCard(question = uiState.question) }

        item {
            AnswersCard(
                answerCount = uiState.answers.size,
                sortOrder = uiState.sortOrder,
                onSortOrderChange = onSortOrderChange,
                answers = uiState.sortedAnswers
            )
        }
    }
}

@Composable
private fun QuestionCard(question: Question) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
             val plainTitle = remember(question.title) {
                HtmlCompat.fromHtml(question.title, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()
            }
            Text(
                text = plainTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Asked ${DateFormatter.relative(question.creationDateEpochSeconds)}  •  " +
                    "Viewed ${question.viewCount} times",
                style = MaterialTheme.typography.bodySmall,
                color = SoTextSecondary
            )
            Spacer(modifier = Modifier.size(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
            Spacer(modifier = Modifier.size(12.dp))

            HtmlBody(html = question.bodyHtml, fontSizeSp = 16f)

            if (question.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.size(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    question.tags.forEach { tag -> TagChip(text = tag) }
                }
            }

            Spacer(modifier = Modifier.size(16.dp))
            Text(
                text = "Asked ${DateFormatter.fullDate(question.creationDateEpochSeconds)}",
                style = MaterialTheme.typography.bodySmall,
                color = SoTextSecondary
            )
            Spacer(modifier = Modifier.size(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!question.owner.profileImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = question.owner.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Column {
                    Text(
                        text = question.owner.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${question.owner.reputation}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun AnswersCard(
    answerCount: Int,
    sortOrder: AnswerSortOrder,
    onSortOrderChange: (AnswerSortOrder) -> Unit,
    answers: List<Answer>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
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
                    text = "$answerCount Answers",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AnswerSortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = sortOrder == order,
                            onClick = { onSortOrderChange(order) },
                            label = { Text(order.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SoOrange,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            answers.forEachIndexed { index, answer ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                }
                AnswerListItem(answer = answer)
            }
        }
    }
}

// region Previews

private val previewQuestion = Question(
    questionId = 1L,
    title = "Presenting modal in iOS 13 fullscreen",
    bodyHtml = "<p>In iOS 13 there is a new behaviour for modal view controller when being presented.</p>" +
        "<p>Now it's not fullscreen by default and when I try to slide down, the app just dismisses " +
        "the View Controller automatically.</p><p>How can I prevent this behaviour?</p>",
    tags = listOf("ios", "viewcontroller", "modalviewcontroller"),
    owner = Owner(displayName = "Lewis Dholpin", profileImageUrl = null, reputation = 2382),
    isAnswered = true,
    answerCount = 2,
    score = 430,
    viewCount = 678,
    creationDateEpochSeconds = 1_559_520_000L,
    link = "https://stackoverflow.com/q/1"
)

private fun previewAnswer(id: Long, score: Int, accepted: Boolean) = Answer(
    answerId = id,
    bodyHtml = "<p>I add an information that could be useful for someone. If you have any storyboard " +
        "segue, to go back to the old style, you need to set the kind property to Present Modally.</p>",
    owner = Owner(displayName = "Lewis Dholpin", profileImageUrl = null, reputation = 2382),
    isAccepted = accepted,
    score = score,
    creationDateEpochSeconds = 1_559_520_000L
)

private val previewUiState = DetailUiState(
    question = previewQuestion,
    answers = listOf(
        previewAnswer(1, score = 528, accepted = true),
        previewAnswer(2, score = 12, accepted = false)
    ),
    isLoadingAnswers = false
)

@Preview(name = "Detail — with answers (light)", showBackground = true, heightDp = 1400)
@Composable
private fun DetailScreenPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        DetailScreenContent(
            uiState = previewUiState,
            isConnected = true,
            onSortOrderChange = {},
            onRetry = {},
            onBack = {}
        )
    }
}

@Preview(name = "Detail — with answers (dark)", showBackground = true, heightDp = 1400)
@Composable
private fun DetailScreenDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        DetailScreenContent(
            uiState = previewUiState,
            isConnected = true,
            onSortOrderChange = {},
            onRetry = {},
            onBack = {}
        )
    }
}

@Preview(name = "Detail — loading answers", showBackground = true)
@Composable
private fun DetailScreenLoadingPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        DetailScreenContent(
            uiState = DetailUiState(question = previewQuestion, isLoadingAnswers = true),
            isConnected = true,
            onSortOrderChange = {},
            onRetry = {},
            onBack = {}
        )
    }
}

@Preview(name = "Detail — error loading answers", showBackground = true)
@Composable
private fun DetailScreenErrorPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        DetailScreenContent(
            uiState = DetailUiState(
                question = previewQuestion,
                isLoadingAnswers = false,
                errorMessage = "No internet connection. Please check your network and try again."
            ),
            isConnected = false,
            onSortOrderChange = {},
            onRetry = {},
            onBack = {}
        )
    }
}

// endregion
