package com.dvesari.stackoverflow.presentation.search

import com.dvesari.stackoverflow.domain.model.Question

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val questions: List<Question> = emptyList(),
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)
