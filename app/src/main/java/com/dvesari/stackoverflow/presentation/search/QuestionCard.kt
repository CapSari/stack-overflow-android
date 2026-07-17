package com.dvesari.stackoverflow.presentation.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.presentation.theme.SoAcceptedGreen
import com.dvesari.stackoverflow.presentation.theme.SoOrange
import com.dvesari.stackoverflow.presentation.theme.SoStatusOpenTextDark
import com.dvesari.stackoverflow.presentation.theme.SoStatusOpenTextLight
import com.dvesari.stackoverflow.presentation.theme.SoTextSecondary
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme
import com.dvesari.stackoverflow.util.DateFormatter

@Composable
fun QuestionCard(
    question: Question,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
     val plainTitle = remember(question.title) {
        HtmlCompat.fromHtml(question.title, HtmlCompat.FROM_HTML_MODE_COMPACT).toString().trim()
    }
    val plainSnippet = remember(question.bodyHtml) {
        HtmlCompat.fromHtml(question.bodyHtml, HtmlCompat.FROM_HTML_MODE_COMPACT)
            .toString()
            .trim()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusLabel(isAnswered = question.isAnswered)
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = plainTitle,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = plainSnippet,
                color = SoTextSecondary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.size(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AvatarInitials(name = question.owner.displayName)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "${question.owner.displayName} · ${DateFormatter.shortDate(question.creationDateEpochSeconds)}",
                        color = SoTextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconCount(icon = Icons.AutoMirrored.Filled.Comment, count = question.answerCount)
                    IconCount(icon = Icons.Filled.ArrowOutward, count = question.score)
                    IconCount(icon = Icons.Filled.Visibility, count = question.viewCount)
                }
            }
        }
    }
}

@Composable
private fun StatusLabel(isAnswered: Boolean) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val textColor = when {
        isAnswered -> SoAcceptedGreen
        isDark -> SoStatusOpenTextDark
        else -> SoStatusOpenTextLight
    }

    Text(
        text = if (isAnswered) "Answered" else "Open",
        color = textColor,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp
    )
}

@Composable
private fun AvatarInitials(name: String) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(SoOrange),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initialsOf(name),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun IconCount(icon: androidx.compose.ui.graphics.vector.ImageVector, count: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SoTextSecondary,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.size(3.dp))
        Text(text = "$count", color = SoTextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts[0].take(1) + parts[1].take(1)).uppercase()
    }
}

private val previewQuestion = Question(
    questionId = 1L,
    title = "How can I prevent N+1 query issues in GraphQL while preserving field-level authorization?",
    bodyHtml = "<p>I am building a GraphQL API where organizations contain many users, and...</p>",
    tags = listOf("graphql"),
    owner = Owner(displayName = "Tamanash Chakraborty", profileImageUrl = null, reputation = 2382),
    isAnswered = false,
    answerCount = 1,
    score = 0,
    viewCount = 46,
    creationDateEpochSeconds = 1_782_000_000L,
    link = "https://stackoverflow.com/q/1"
)

@Preview(name = "Question card — open (light)", showBackground = true)
@Composable
private fun QuestionCardOpenPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        QuestionCard(question = previewQuestion, onClick = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Question card — answered (light)", showBackground = true)
@Composable
private fun QuestionCardAnsweredPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        QuestionCard(
            question = previewQuestion.copy(isAnswered = true, answerCount = 2, score = 3, viewCount = 726),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Question card — answered (dark)", showBackground = true)
@Composable
private fun QuestionCardAnsweredDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        QuestionCard(
            question = previewQuestion.copy(isAnswered = true, answerCount = 2, score = 3, viewCount = 726),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
