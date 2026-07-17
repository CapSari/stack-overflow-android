package com.dvesari.stackoverflow.domain.usecase

import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import com.dvesari.stackoverflow.domain.repository.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    operator fun invoke(): Flow<List<SearchHistoryItem>> = repository.observeRecent()
}

class RecordSearchUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(query: String) = repository.record(query)
}

class RemoveSearchHistoryItemUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke(item: SearchHistoryItem) = repository.remove(item)
}

class ClearSearchHistoryUseCase @Inject constructor(
    private val repository: SearchHistoryRepository
) {
    suspend operator fun invoke() = repository.clear()
}
