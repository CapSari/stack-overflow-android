package com.dvesari.stackoverflow.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Owner(
    val displayName: String,
    val profileImageUrl: String?,
    val reputation: Int
)
