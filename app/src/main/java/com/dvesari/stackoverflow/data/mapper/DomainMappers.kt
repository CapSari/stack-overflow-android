package com.dvesari.stackoverflow.data.mapper

import com.dvesari.stackoverflow.data.local.SearchHistoryEntity
import com.dvesari.stackoverflow.data.remote.dto.AnswerDto
import com.dvesari.stackoverflow.data.remote.dto.OwnerDto
import com.dvesari.stackoverflow.data.remote.dto.QuestionDto
import com.dvesari.stackoverflow.domain.model.Answer
import com.dvesari.stackoverflow.domain.model.Owner
import com.dvesari.stackoverflow.domain.model.Question
import com.dvesari.stackoverflow.domain.model.SearchHistoryItem

fun OwnerDto?.toDomain(): Owner = Owner(
    displayName = this?.displayName?.takeIf { it.isNotBlank() } ?: "Anonymous",
    profileImageUrl = this?.profileImage,
    reputation = this?.reputation ?: 0
)

fun QuestionDto.toDomain(): Question = Question(
    questionId = questionId,
    title = title,
    bodyHtml = body.orEmpty(),
    tags = tags,
    owner = owner.toDomain(),
    isAnswered = isAnswered,
    answerCount = answerCount,
    score = score,
    viewCount = viewCount,
    creationDateEpochSeconds = creationDate,
    link = link
)

fun AnswerDto.toDomain(): Answer = Answer(
    answerId = answerId,
    bodyHtml = body.orEmpty(),
    owner = owner.toDomain(),
    isAccepted = isAccepted,
    score = score,
    creationDateEpochSeconds = creationDate
)

fun SearchHistoryEntity.toDomain(): SearchHistoryItem = SearchHistoryItem(
    id = id,
    query = query,
    searchedAtEpochMillis = searchedAtEpochMillis
)
