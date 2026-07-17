package com.dvesari.stackoverflow.domain.repository

import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun observeRecent(): Flow<List<SearchHistoryItem>>
    suspend fun record(query: String)
    suspend fun remove(item: SearchHistoryItem)
    suspend fun clear()
}
