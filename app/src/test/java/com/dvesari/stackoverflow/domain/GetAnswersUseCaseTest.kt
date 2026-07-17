package com.dvesari.stackoverflow.domain

import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import com.dvesari.stackoverflow.domain.usecase.GetAnswersUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class GetAnswersUseCaseTest {

    private val repository: StackOverflowRepository = mockk()
    private val useCase = GetAnswersUseCase(repository)

    @Test
    fun `delegates to repository with the given question id`() = runTest {
        val answer = Answer(
            answerId = 99L,
            bodyHtml = "<p>answer</p>",
            owner = Owner("Bob", null, 5),
            isAccepted = false,
            score = 3,
            creationDateEpochSeconds = 1_600_000_000L
        )
        coEvery { repository.getAnswers(123L) } returns AppResult.Success(listOf(answer))

        val result = useCase(123L)

        assertThat((result as AppResult.Success).data).containsExactly(answer)
    }
}
