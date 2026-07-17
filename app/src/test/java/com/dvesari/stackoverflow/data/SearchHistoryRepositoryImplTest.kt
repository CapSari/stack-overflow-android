package com.dvesari.stackoverflow.data

import com.dvesari.stackoverflow.data.local.SearchHistoryDao
import com.dvesari.stackoverflow.data.local.SearchHistoryEntity
import com.dvesari.stackoverflow.data.repository.SearchHistoryRepositoryImpl
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SearchHistoryRepositoryImplTest {

    private val dao: SearchHistoryDao = mockk()
    private lateinit var repository: SearchHistoryRepositoryImpl

    @Before
    fun setUp() {
        repository = SearchHistoryRepositoryImpl(dao)
        coEvery { dao.deleteByQuery(any()) } just Runs
        coEvery { dao.insert(any()) } just Runs
        coEvery { dao.trimTo(any()) } just Runs
        coEvery { dao.deleteById(any()) } just Runs
        coEvery { dao.clearAll() } just Runs
    }

    @Test
    fun `recording a query dedupes then inserts then trims, in order`() = runTest {
        repository.record("  kotlin  ")

        coVerifyOrder {
            dao.deleteByQuery("kotlin")
            dao.insert(any())
            dao.trimTo(15)
        }
    }

    @Test
    fun `blank query is not recorded`() = runTest {
        repository.record("   ")

        coVerify(exactly = 0) { dao.insert(any()) }
    }

    @Test
    fun `remove delegates to dao by id`() = runTest {
        repository.remove(SearchHistoryItem(id = 7L, query = "kotlin", searchedAtEpochMillis = 0L))

        coVerify { dao.deleteById(7L) }
    }

    @Test
    fun `clear delegates to dao`() = runTest {
        repository.clear()

        coVerify { dao.clearAll() }
    }
}
