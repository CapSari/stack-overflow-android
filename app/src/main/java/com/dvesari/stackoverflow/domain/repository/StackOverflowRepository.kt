package com.dvesari.stackoverflow.domain.repository

import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.AppResult
import com.dvesari.stackoverflow.domain.model.Question

interface StackOverflowRepository {
    suspend fun searchQuestions(query: String): AppResult<List<Question>>
    suspend fun getAnswers(questionId: Long): AppResult<List<Answer>>
}
