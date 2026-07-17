package com.dvesari.stackoverflow.data.repository

import com.dvesari.stackoverflow.data.mapper.toDomain
import com.dvesari.stackoverflow.data.remote.StackExchangeApi
import com.dvesari.stackoverflow.di.IoDispatcher
import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.AppError
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.repository.StackOverflowRepository
import com.dvesari.stackoverflow.util.NetworkMonitor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StackOverflowRepositoryImpl @Inject constructor(
    private val api: StackExchangeApi,
    private val networkMonitor: NetworkMonitor,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : StackOverflowRepository {

    override suspend fun searchQuestions(query: String): AppResult<List<Question>> =
        safeApiCall { api.searchQuestions(title = query).items.map { it.toDomain() } }

    override suspend fun getAnswers(questionId: Long): AppResult<List<Answer>> =
        safeApiCall { api.getAnswers(questionId = questionId).items.map { it.toDomain() } }

    private suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> {
        if (!networkMonitor.isCurrentlyConnected()) {
            return AppResult.Error(AppError.NoNetwork)
        }
        return withContext(ioDispatcher) {
            try {
                AppResult.Success(block())
            } catch (e: CancellationException) {
                throw e
            } catch (e: SocketTimeoutException) {
                AppResult.Error(AppError.Timeout)
            } catch (e: HttpException) {
                AppResult.Error(AppError.Http(e.code()))
            } catch (e: IOException) {
                AppResult.Error(AppError.NoNetwork)
            } catch (e: Exception) {
                AppResult.Error(AppError.Unknown(e.message))
            }
        }
    }
}
