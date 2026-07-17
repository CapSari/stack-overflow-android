package com.dvesari.stackoverflow.domain

import com.dvesari.stackoverflow.domain.model.AppError
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import com.dvesari.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SearchQuestionsUseCaseTest {

    private val repository: StackOverflowRepository = mockk()
    private lateinit var useCase: SearchQuestionsUseCase

    @Before
    fun setUp() {
        useCase = SearchQuestionsUseCase(repository)
    }

    private fun sampleQuestion() = Question(
        questionId = 1L,
        title = "Sample",
        bodyHtml = "<p>body</p>",
        tags = listOf("android"),
        owner = Owner("Alice", null, 10),
        isAnswered = true,
        answerCount = 1,
        score = 5,
        viewCount = 20,
        creationDateEpochSeconds = 1_600_000_000L,
        link = "https://stackoverflow.com/q/1"
    )

    @Test
    fun `blank query returns empty success without calling repository`() = runTest {
        val result = useCase("   ")

        assertThat(result).isEqualTo(AppResult.Success(emptyList<Question>()))
        coVerify(exactly = 0) { repository.searchQuestions(any()) }
    }

    @Test
    fun `trims query before delegating to repository`() = runTest {
        coEvery { repository.searchQuestions("kotlin") } returns AppResult.Success(listOf(sampleQuestion()))

        val result = useCase("  kotlin  ")

        coVerify { repository.searchQuestions("kotlin") }
        assertThat((result as AppResult.Success).data).hasSize(1)
    }

    @Test
    fun `propagates repository error`() = runTest {
        coEvery { repository.searchQuestions("kotlin") } returns AppResult.Error(AppError.NoNetwork)

        val result = useCase("kotlin")

        assertThat(result).isEqualTo(AppResult.Error(AppError.NoNetwork))
    }
}
