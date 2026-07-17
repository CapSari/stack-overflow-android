package com.dvesari.stackoverflow.domain.usecase

import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import javax.inject.Inject
class SearchQuestionsUseCase @Inject constructor(
    private val repository: StackOverflowRepository
) {
    suspend operator fun invoke(query: String): AppResult<List<Question>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return AppResult.Success(emptyList())
        }
        return repository.searchQuestions(trimmed)
    }
}
