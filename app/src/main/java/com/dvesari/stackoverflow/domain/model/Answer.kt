package com.dvesari.stackoverflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Answer(
    val answerId: Long,
    val bodyHtml: String,
    val owner: Owner,
    val isAccepted: Boolean,
    val score: Int,
    val creationDateEpochSeconds: Long
)
