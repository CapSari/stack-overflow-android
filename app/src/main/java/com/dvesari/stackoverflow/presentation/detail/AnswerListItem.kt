package com.dvesari.stackoverflow.presentation.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.presentation.components.HtmlBody
import com.dvesari.stackoverflow.presentation.theme.SoAcceptedGreen
import com.dvesari.stackoverflow.presentation.theme.SoLinkBlue
import com.dvesari.stackoverflow.presentation.theme.SoTextSecondary
import com.dvesari.stackoverflow.presentation.theme.StackOverflowSearchTheme
import com.dvesari.stackoverflow.util.DateFormatter

@Composable
fun AnswerListItem(answer: Answer, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(56.dp)
        ) {
            Text(
                text = "${answer.score}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Votes",
                style = MaterialTheme.typography.bodySmall,
                color = SoTextSecondary
            )
            if (answer.isAccepted) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Accepted answer",
                    tint = SoAcceptedGreen,
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .size(22.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(start = 12.dp)) {
            HtmlBody(html = answer.bodyHtml)

            Spacer(modifier = Modifier.size(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Answered ${DateFormatter.relative(answer.creationDateEpochSeconds)}  •  ",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoTextSecondary
                )
                if (!answer.owner.profileImageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = answer.owner.profileImageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = answer.owner.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoLinkBlue,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private val previewAnswer = Answer(
    answerId = 1L,
    bodyHtml = "<p>I add an information that could be useful for someone. If you have any storyboard " +
        "segue, to go back to the old style, you need to set the kind property to Present Modally.</p>",
    owner = Owner(displayName = "Lewis Dholpin", profileImageUrl = null, reputation = 2382),
    isAccepted = true,
    score = 528,
    creationDateEpochSeconds = 1_559_520_000L
)

@Preview(name = "Answer — accepted (light)", showBackground = true)
@Composable
private fun AnswerListItemAcceptedPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        AnswerListItem(answer = previewAnswer)
    }
}

@Preview(name = "Answer — accepted (dark)", showBackground = true)
@Composable
private fun AnswerListItemAcceptedDarkPreview() {
    StackOverflowSearchTheme(darkTheme = true) {
        AnswerListItem(answer = previewAnswer)
    }
}

@Preview(name = "Answer — not accepted", showBackground = true)
@Composable
private fun AnswerListItemPlainPreview() {
    StackOverflowSearchTheme(darkTheme = false) {
        AnswerListItem(answer = previewAnswer.copy(isAccepted = false, score = 3))
    }
}
