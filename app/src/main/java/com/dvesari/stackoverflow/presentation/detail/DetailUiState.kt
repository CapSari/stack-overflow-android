package com.dvesari.stackoverflow.presentation.detail

import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.Question

enum class AnswerSortOrder(val label: String) {
    ACTIVE("Active"),
    OLDEST("Oldest"),
    VOTES("Votes")
}

data class DetailUiState(
    val question: Question,
    val answers: List<Answer> = emptyList(),
    val isLoadingAnswers: Boolean = true,
    val errorMessage: String? = null,
    val sortOrder: AnswerSortOrder = AnswerSortOrder.VOTES
) {
    val sortedAnswers: List<Answer>
        get() = when (sortOrder) {
            AnswerSortOrder.VOTES -> answers.sortedByDescending { it.score }
            AnswerSortOrder.OLDEST -> answers.sortedBy { it.creationDateEpochSeconds }
            AnswerSortOrder.ACTIVE -> answers.sortedByDescending { it.creationDateEpochSeconds }
        }
}
