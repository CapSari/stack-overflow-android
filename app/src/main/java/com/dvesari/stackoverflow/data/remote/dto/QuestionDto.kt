package com.dvesari.stackoverflow.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    @SerialName("items") val items: List<QuestionDto> = emptyList(),
    @SerialName("has_more") val hasMore: Boolean = false,
    @SerialName("quota_remaining") val quotaRemaining: Int? = null
)

@Serializable
data class QuestionDto(
    @SerialName("question_id") val questionId: Long,
    @SerialName("title") val title: String = "",
    @SerialName("body") val body: String? = null,
    @SerialName("tags") val tags: List<String> = emptyList(),
    @SerialName("owner") val owner: OwnerDto? = null,
    @SerialName("is_answered") val isAnswered: Boolean = false,
    @SerialName("answer_count") val answerCount: Int = 0,
    @SerialName("score") val score: Int = 0,
    @SerialName("view_count") val viewCount: Int = 0,
    @SerialName("creation_date") val creationDate: Long = 0L,
    @SerialName("link") val link: String = ""
)
