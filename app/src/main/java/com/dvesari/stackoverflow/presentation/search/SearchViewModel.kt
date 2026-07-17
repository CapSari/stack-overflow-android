package com.dvesari.stackoverflow.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.domain.usecase.ClearSearchHistoryUseCase
import com.dvesari.stackoverflow.domain.usecase.ObserveSearchHistoryUseCase
import com.dvesari.stackoverflow.domain.usecase.RecordSearchUseCase
import com.dvesari.stackoverflow.domain.usecase.RemoveSearchHistoryItemUseCase
import com.dvesari.stackoverflow.domain.usecase.SearchQuestionsUseCase
import com.dvesari.stackoverflow.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchQuestionsUseCase: SearchQuestionsUseCase,
    private val observeSearchHistoryUseCase: ObserveSearchHistoryUseCase,
    private val recordSearchUseCase: RecordSearchUseCase,
    private val removeSearchHistoryItemUseCase: RemoveSearchHistoryItemUseCase,
    private val clearSearchHistoryUseCase: ClearSearchHistoryUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val liveQuery = MutableStateFlow("")

    val isConnected: StateFlow<Boolean> = networkMonitor.observe()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = networkMonitor.isCurrentlyConnected()
        )

    val searchHistory: StateFlow<List<SearchHistoryItem>> = observeSearchHistoryUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            liveQuery
                .debounce(LIVE_SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.trim().length > LIVE_SEARCH_MIN_LENGTH) {
                        performSearch(query)
                    }
                }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update {
            if (newQuery.isBlank()) {
                 SearchUiState(query = newQuery)
            } else {
                it.copy(query = newQuery)
            }
        }
        liveQuery.value = newQuery
    }

    fun onSearchTriggered() {
        val query = _uiState.value.query
        viewModelScope.launch { performSearch(query) }
    }

    fun onHistoryItemSelected(item: SearchHistoryItem) {
        _uiState.update { it.copy(query = item.query) }
        viewModelScope.launch { performSearch(item.query) }
    }

    fun onRemoveHistoryItem(item: SearchHistoryItem) {
        viewModelScope.launch { removeSearchHistoryItemUseCase(item) }
    }

    fun onClearHistory() {
        viewModelScope.launch { clearSearchHistoryUseCase() }
    }

    private suspend fun performSearch(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isBlank()) return

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        recordSearchUseCase(query)
        when (val result = searchQuestionsUseCase(query)) {
            is AppResult.Success -> _uiState.update {
                it.copy(isLoading = false, questions = result.data, hasSearched = true)
            }
            is AppResult.Error -> _uiState.update {
                it.copy(isLoading = false, errorMessage = result.error.message, hasSearched = true)
            }
        }
    }

    private companion object {
        const val LIVE_SEARCH_MIN_LENGTH = 3
        const val LIVE_SEARCH_DEBOUNCE_MS = 450L
    }
}
