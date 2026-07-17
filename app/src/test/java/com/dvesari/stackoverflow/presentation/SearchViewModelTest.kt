package com.dvesari.stackoverflow.presentation

import app.cash.turbine.test
import com.dvesari.stackoverflow.MainDispatcherRule
import com.dvesari.stackoverflow.domain.model.AppError
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.domain.usecase.ClearSearchHistoryUseCase
import com.dvesari.stackoverflow.domain.usecase.ObserveSearchHistoryUseCase
import com.dvesari.stackoverflow.domain.usecase.RecordSearchUseCase
import com.dvesari.stackoverflow.domain.usecase.RemoveSearchHistoryItemUseCase
import com.dvesari.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.dvesari.stackoverflow.presentation.search.SearchViewModel
import com.dvesari.stackoverflow.util.NetworkMonitor
import com.google.common.truth.Truth.assertThat
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val searchQuestionsUseCase: SearchQuestionsUseCase = mockk()
    private val observeSearchHistoryUseCase: ObserveSearchHistoryUseCase = mockk {
        every { this@mockk() } returns flowOf(emptyList())
    }
    private val recordSearchUseCase: RecordSearchUseCase = mockk()
    private val removeSearchHistoryItemUseCase: RemoveSearchHistoryItemUseCase = mockk()
    private val clearSearchHistoryUseCase: ClearSearchHistoryUseCase = mockk()
    private val networkMonitor: NetworkMonitor = mockk {
        every { isCurrentlyConnected() } returns true
        every { observe() } returns flowOf(true)
    }

    @Before
    fun setUp() {
        coEvery { recordSearchUseCase(any()) } just Runs
        coEvery { removeSearchHistoryItemUseCase(any()) } just Runs
        coEvery { clearSearchHistoryUseCase() } just Runs
    }

    private fun viewModel() = SearchViewModel(
        searchQuestionsUseCase,
        observeSearchHistoryUseCase,
        recordSearchUseCase,
        removeSearchHistoryItemUseCase,
        clearSearchHistoryUseCase,
        networkMonitor
    )

    private fun sampleQuestion(id: Long = 1L) = Question(
        questionId = id,
        title = "Sample $id",
        bodyHtml = "<p>body</p>",
        tags = listOf("android"),
        owner = Owner("Alice", null, 10),
        isAnswered = true,
        answerCount = 1,
        score = 5,
        viewCount = 20,
        creationDateEpochSeconds = 1_600_000_000L,
        link = "https://stackoverflow.com/q/$id"
    )

    @Test
    fun `blank query does not trigger loading`() = runTest {
        val viewModel = viewModel()

        viewModel.onSearchTriggered()

        assertThat(viewModel.uiState.value.isLoading).isFalse()
        assertThat(viewModel.uiState.value.hasSearched).isFalse()
        coVerify(exactly = 0) { recordSearchUseCase(any()) }
    }

    @Test
    fun `clearing the query also clears stale results`() = runTest {
        coEvery { searchQuestionsUseCase("kotlin") } returns AppResult.Success(listOf(sampleQuestion()))
        val viewModel = viewModel()

        viewModel.onQueryChange("kotlin")
        viewModel.onSearchTriggered()
        advanceUntilIdle()
        assertThat(viewModel.uiState.value.questions).isNotEmpty()

        viewModel.onQueryChange("")

        val cleared = viewModel.uiState.value
        assertThat(cleared.query).isEmpty()
        assertThat(cleared.questions).isEmpty()
        assertThat(cleared.hasSearched).isFalse()
        assertThat(cleared.errorMessage).isNull()
    }

    @Test
    fun `successful search populates questions and clears loading`() = runTest {
        // 3 chars: at/under the live-search threshold, so only the explicit
        // trigger below fires — isolates this test from the debounced
        // auto-search pipeline (covered separately) to keep the emission
        // count deterministic.
        coEvery { searchQuestionsUseCase("aaa") } returns AppResult.Success(listOf(sampleQuestion()))
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1) // initial state emitted on collection start

            viewModel.onQueryChange("aaa")
            skipItems(1) // query change emission

            viewModel.onSearchTriggered()
            skipItems(1) // loading = true emission

            val loaded = awaitItem()
            assertThat(loaded.isLoading).isFalse()
            assertThat(loaded.questions).hasSize(1)
            assertThat(loaded.hasSearched).isTrue()
        }
        coVerify { recordSearchUseCase("aaa") }
    }

    @Test
    fun `failed search surfaces error message`() = runTest {
        coEvery { searchQuestionsUseCase("aaa") } returns AppResult.Error(AppError.NoNetwork)
        val viewModel = viewModel()

        viewModel.uiState.test {
            skipItems(1) // initial state emitted on collection start

            viewModel.onQueryChange("aaa")
            skipItems(1)

            viewModel.onSearchTriggered()
            skipItems(1)

            val errored = awaitItem()
            assertThat(errored.errorMessage).isEqualTo(AppError.NoNetwork.message)
            assertThat(errored.isLoading).isFalse()
        }
    }

    @Test
    fun `typing more than 3 characters auto-searches after the debounce window and records history`() = runTest {
        coEvery { searchQuestionsUseCase("kotl") } returns AppResult.Success(listOf(sampleQuestion()))
        val viewModel = viewModel()

        viewModel.onQueryChange("kotl") // 4 chars — over the live-search threshold
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.isLoading).isFalse()
        assertThat(state.questions).hasSize(1)
        coVerify { searchQuestionsUseCase("kotl") }
        // The settled (debounced) query is a real completed search from the
        // user's perspective, not a raw keystroke, so it belongs in recent
        // searches same as an explicit submit.
        coVerify { recordSearchUseCase("kotl") }
    }

    @Test
    fun `typing 3 or fewer characters does not auto-search`() = runTest {
        val viewModel = viewModel()

        viewModel.onQueryChange("kot") // 3 chars — at the threshold, not over it
        advanceUntilIdle()

        coVerify(exactly = 0) { searchQuestionsUseCase(any()) }
    }

    @Test
    fun `rapid typing only searches for the latest query, not every keystroke`() = runTest {
        coEvery { searchQuestionsUseCase(any()) } returns AppResult.Success(emptyList())
        val viewModel = viewModel()

        viewModel.onQueryChange("kotl")
        viewModel.onQueryChange("kotli")
        viewModel.onQueryChange("kotlin")
        advanceUntilIdle()

        coVerify(exactly = 0) { searchQuestionsUseCase("kotl") }
        coVerify(exactly = 0) { searchQuestionsUseCase("kotli") }
        coVerify(exactly = 1) { searchQuestionsUseCase("kotlin") }
    }

    @Test
    fun `selecting a history item runs that search`() = runTest {
        val historyItem = SearchHistoryItem(id = 1L, query = "kotlin", searchedAtEpochMillis = 0L)
        coEvery { searchQuestionsUseCase("kotlin") } returns AppResult.Success(emptyList())
        val viewModel = viewModel()

        viewModel.onHistoryItemSelected(historyItem)
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.query).isEqualTo("kotlin")
        coVerify { searchQuestionsUseCase("kotlin") }
    }

    @Test
    fun `removing and clearing history delegate to use cases`() = runTest {
        val historyItem = SearchHistoryItem(id = 1L, query = "kotlin", searchedAtEpochMillis = 0L)
        val viewModel = viewModel()

        viewModel.onRemoveHistoryItem(historyItem)
        viewModel.onClearHistory()
        advanceUntilIdle()

        coVerify { removeSearchHistoryItemUseCase(historyItem) }
        coVerify { clearSearchHistoryUseCase() }
    }
}
