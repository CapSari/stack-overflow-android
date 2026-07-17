package com.dvesari.stackoverflow.domain.usecase

import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import javax.inject.Inject

class GetAnswersUseCase @Inject constructor(
    private val repository: StackOverflowRepository
) {
    suspend operator fun invoke(questionId: Long): AppResult<List<Answer>> {
        return repository.getAnswers(questionId)
    }
}
