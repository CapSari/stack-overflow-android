package com.dvesari.stackoverflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Question(
    val questionId: Long,
    val title: String,
    val bodyHtml: String,
    val tags: List<String>,
    val owner: Owner,
    val isAnswered: Boolean,
    val answerCount: Int,
    val score: Int,
    val viewCount: Int,
    val creationDateEpochSeconds: Long,
    val link: String
)
