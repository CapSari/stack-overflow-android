package com.dvesari.stackoverflow.presentation

import androidx.lifecycle.SavedStateHandle
import com.dvesari.stackoverflow.MainDispatcherRule
import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.AppError
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.usecase.GetAnswersUseCase
import com.dvesari.stackoverflow.presentation.detail.AnswerSortOrder
import com.dvesari.stackoverflow.presentation.detail.DetailViewModel
import com.dvesari.stackoverflow.presentation.navigation.QUESTION_JSON_ARG
import com.dvesari.stackoverflow.util.NetworkMonitor
import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val getAnswersUseCase: GetAnswersUseCase = mockk()
    private val networkMonitor: NetworkMonitor = mockk {
        every { isCurrentlyConnected() } returns true
        every { observe() } returns flowOf(true)
    }

    private val question = Question(
        questionId = 42L,
        title = "Sample question",
        bodyHtml = "<p>body</p>",
        tags = listOf("android"),
        owner = Owner("Alice", null, 10),
        isAnswered = true,
        answerCount = 2,
        score = 5,
        viewCount = 20,
        creationDateEpochSeconds = 1_600_000_000L,
        link = "https://stackoverflow.com/q/42"
    )

    // Navigation Compose auto-decodes the URL-encoded route segment before
    // exposing it via SavedStateHandle, so by the time the ViewModel reads
    // it, it's already the raw JSON — NOT the URL-encoded route string.
    private fun savedStateHandleFor(question: Question): SavedStateHandle {
        val json = Json.encodeToString(question)
        return SavedStateHandle(mapOf(QUESTION_JSON_ARG to json))
    }

    private fun answer(id: Long, score: Int, createdAt: Long) = Answer(
        answerId = id,
        bodyHtml = "<p>answer $id</p>",
        owner = Owner("Bob", null, 5),
        isAccepted = false,
        score = score,
        creationDateEpochSeconds = createdAt
    )

    @Test
    fun `loads answers for the decoded question on init`() = runTest {
        coEvery { getAnswersUseCase(42L) } returns AppResult.Success(
            listOf(answer(1, score = 3, createdAt = 100), answer(2, score = 9, createdAt = 200))
        )

        val viewModel = DetailViewModel(savedStateHandleFor(question), getAnswersUseCase, networkMonitor)
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.question.questionId).isEqualTo(42L)
        assertThat(state.isLoadingAnswers).isFalse()
        assertThat(state.answers).hasSize(2)
    }

    @Test
    fun `sorted answers respect votes order by default`() = runTest {
        coEvery { getAnswersUseCase(42L) } returns AppResult.Success(
            listOf(answer(1, score = 3, createdAt = 100), answer(2, score = 9, createdAt = 200))
        )

        val viewModel = DetailViewModel(savedStateHandleFor(question), getAnswersUseCase, networkMonitor)
        advanceUntilIdle()

        val sorted = viewModel.uiState.value.sortedAnswers
        assertThat(sorted.first().answerId).isEqualTo(2L)
    }

    @Test
    fun `changing sort order to oldest reorders answers`() = runTest {
        coEvery { getAnswersUseCase(42L) } returns AppResult.Success(
            listOf(answer(1, score = 3, createdAt = 200), answer(2, score = 9, createdAt = 100))
        )

        val viewModel = DetailViewModel(savedStateHandleFor(question), getAnswersUseCase, networkMonitor)
        advanceUntilIdle()

        viewModel.onSortOrderChange(AnswerSortOrder.OLDEST)

        val sorted = viewModel.uiState.value.sortedAnswers
        assertThat(sorted.first().answerId).isEqualTo(2L)
    }

    @Test
    fun `repository error surfaces as error message`() = runTest {
        coEvery { getAnswersUseCase(42L) } returns AppResult.Error(AppError.Http(500))

        val viewModel = DetailViewModel(savedStateHandleFor(question), getAnswersUseCase, networkMonitor)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.errorMessage).isEqualTo(AppError.Http(500).message)
    }
}
