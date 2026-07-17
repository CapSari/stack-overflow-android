package com.dvesari.stackoverflow.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.usecase.GetAnswersUseCase
import com.dvesari.stackoverflow.presentation.navigation.QUESTION_JSON_ARG
import com.dvesari.stackoverflow.presentation.navigation.decodeQuestion
import com.dvesari.stackoverflow.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAnswersUseCase: GetAnswersUseCase,
    networkMonitor: NetworkMonitor
) : ViewModel() {

    private val question: Question =
        decodeQuestion(checkNotNull(savedStateHandle[QUESTION_JSON_ARG]))

    private val _uiState = MutableStateFlow(DetailUiState(question = question))
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    val isConnected: StateFlow<Boolean> = networkMonitor.observe()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = networkMonitor.isCurrentlyConnected()
        )

    init {
        loadAnswers()
    }

    fun loadAnswers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingAnswers = true, errorMessage = null) }
            when (val result = getAnswersUseCase(question.questionId)) {
                is AppResult.Success -> _uiState.update {
                    it.copy(isLoadingAnswers = false, answers = result.data)
                }
                is AppResult.Error -> _uiState.update {
                    it.copy(isLoadingAnswers = false, errorMessage = result.error.message)
                }
            }
        }
    }

    fun onSortOrderChange(order: AnswerSortOrder) {
        _uiState.update { it.copy(sortOrder = order) }
    }
}
