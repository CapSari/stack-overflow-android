package com.dvesari.stackoverflow.data.repository

import com.dvesari.stackoverflow.data.local.SearchHistoryDao
import com.dvesari.stackoverflow.data.local.SearchHistoryEntity
import com.dvesari.stackoverflow.data.mapper.toDomain
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchHistoryRepositoryImpl @Inject constructor(
    private val dao: SearchHistoryDao
) : SearchHistoryRepository {

    override fun observeRecent(): Flow<List<SearchHistoryItem>> =
        dao.observeRecent(MAX_HISTORY_ITEMS).map { entities -> entities.map { it.toDomain() } }

    override suspend fun record(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return

        dao.deleteByQuery(trimmed)
        dao.insert(SearchHistoryEntity(query = trimmed, searchedAtEpochMillis = System.currentTimeMillis()))
        dao.trimTo(MAX_HISTORY_ITEMS)
    }

    override suspend fun remove(item: SearchHistoryItem) {
        dao.deleteById(item.id)
    }

    override suspend fun clear() {
        dao.clearAll()
    }

    private companion object {
        const val MAX_HISTORY_ITEMS = 15
    }
}
