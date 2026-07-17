package com.dvesari.stackoverflow.domain.model

data class SearchHistoryItem(
    val id: Long,
    val query: String,
    val searchedAtEpochMillis: Long
)
